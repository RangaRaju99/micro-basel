package com.baseltrack.service.impl;

import com.baseltrack.dto.request.DqRequests;
import com.baseltrack.dto.response.DqResponses;
import com.baseltrack.entity.*;
import com.baseltrack.enums.*;
import com.baseltrack.exception.*;
import com.baseltrack.mapper.*;
import com.baseltrack.repository.*;
import com.baseltrack.service.DqValidationService;
import com.baseltrack.service.WorkflowAuditService;
import com.baseltrack.util.SafeValidationRuleEngine;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

/**
 * Implements dq validation business operations.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Applies domain rules and coordinates persistence and dependent components.
 */
@Service
@Transactional
@Slf4j
public class DqValidationServiceImpl implements DqValidationService {
    private static final String VALIDATED_INPUTS_BLOCKED_REASON =
            "Approved validated-input contract and reconciliation approval evidence are unavailable";

    private final DataQualityFileRepository files;
    private final ValidationRuleRepository rules;
    private final ValidationRunRepository runs;
    private final ValidationResultRepository results;
    private final ValidationIssueRepository issues;
    private final SafeValidationRuleEngine ruleEngine;
    private final DqFileMapper fileMapper;
    private final ValidationRuleMapper ruleMapper;
    private final ValidationRunMapper runMapper;
    private final ValidationResultMapper resultMapper;
    private final ValidationIssueMapper issueMapper;
    private final WorkflowAuditService audit;

    public DqValidationServiceImpl(
            DataQualityFileRepository files,
            ValidationRuleRepository rules,
            ValidationRunRepository runs,
            ValidationResultRepository results,
            ValidationIssueRepository issues,
            SafeValidationRuleEngine ruleEngine,
            DqFileMapper fileMapper,
            ValidationRuleMapper ruleMapper,
            ValidationRunMapper runMapper,
            ValidationResultMapper resultMapper,
            ValidationIssueMapper issueMapper,
            WorkflowAuditService audit) {
        this.files = files;
        this.rules = rules;
        this.runs = runs;
        this.results = results;
        this.issues = issues;
        this.ruleEngine = ruleEngine;
        this.fileMapper = fileMapper;
        this.ruleMapper = ruleMapper;
        this.runMapper = runMapper;
        this.resultMapper = resultMapper;
        this.issueMapper = issueMapper;
        this.audit = audit;
    }

    /**
     * Creates a validation rule after checking that its expression can be evaluated.
     *
     * @param request validation-rule definition
     * @param actorId authenticated actor recorded in the audit event
     * @return created rule and its current version
     * @throws DuplicateResourceException when a rule with the same code exists
     * @throws InvalidRuleExpressionException when the expression is invalid
     */
    @Override
    @PreAuthorize("hasAuthority('DQ_UPDATE')")
    public DqResponses.FileEnvelope createFile(DqRequests.CreateFileRequest request, Long bankId, Long actorId) {
        requireActor(actorId);
        DataQualityFile file = new DataQualityFile();
        file.setBankId(bankId);
        file.setOriginalFileName(request.originalFileName());
        file.setChecksum(request.checksum());
        file.setStatus(DqFileStatus.QUARANTINED.name());
        file = files.save(file);
        audit.record("DQ_FILE", "CREATE_QUARANTINED", actorId,
                new AuditPayload(file.getId(), bankId, file.getChecksum()));
        log.info("DQ_FILE_QUARANTINED fileId={} bankId={}", file.getId(), bankId);
        return new DqResponses.FileEnvelope(fileMapper.toResponse(file));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('DQ_READ')")
    public DqResponses.FileEnvelope getFile(Long fileId, Long bankId) {
        return new DqResponses.FileEnvelope(fileMapper.toResponse(file(fileId, bankId)));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('DQ_READ')")
    public DqResponses.FilesEnvelope listFiles(Long bankId) {
        return new DqResponses.FilesEnvelope(fileMapper.toResponses(files.findByBankIdOrderByCreatedAtDesc(bankId)));
    }

    /**
     * Validates and applies a rule update, then increments its version.
     *
     * @param ruleId rule to update
     * @param request replacement rule definition
     * @param actorId authenticated actor recorded in the audit event
     * @return updated rule and version
     * @throws ValidationRuleNotFoundException when the rule does not exist
     * @throws InvalidRuleExpressionException when the expression is invalid
     */
    @Override
    @PreAuthorize("hasAuthority('DQ_UPDATE')")
    public DqResponses.RuleEnvelope createRule(DqRequests.CreateRuleRequest request, Long actorId) {
        requireActor(actorId);
        if (rules.findByCode(request.ruleCode()).isPresent()) {
            throw new DuplicateResourceException("Validation rule already exists");
        }
        try {
            ruleEngine.evaluate(request.ruleDefinition(), java.util.Map.of());
        } catch (IllegalArgumentException exception) {
            throw new InvalidRuleExpressionException();
        }
        ValidationRule rule = rules.save(ruleMapper.toEntity(request));
        audit.record("VALIDATION_RULE", "CREATE", actorId, new AuditPayload(rule.getId(), null, rule.getCode()));
        log.info("DQ_RULE_CREATED ruleId={} version={}", rule.getId(), rule.getVersion());
        return new DqResponses.RuleEnvelope(ruleMapper.toResponse(rule));
    }

    /**
     * Creates a validation-run record for an eligible clean file. The current
     * implementation records a blocked run when the validated content source is unavailable.
     *
     * @param request file and optional rule-version selection
     * @param bankId bank scope for the file
     * @param actorId authenticated actor recorded in the audit event
     * @return persisted validation-run state
     * @throws InvalidStateException when the file is not eligible for validation
     */
    @Override
    @PreAuthorize("hasAuthority('DQ_UPDATE')")
    public DqResponses.RuleEnvelope updateRule(Long ruleId, DqRequests.UpdateRuleRequest request, Long actorId) {
        requireActor(actorId);
        ValidationRule rule = rules.findById(ruleId)
                .orElseThrow(() -> new ValidationRuleNotFoundException(ruleId));
        try {
            ruleEngine.evaluate(request.ruleDefinition(), java.util.Map.of());
        } catch (IllegalArgumentException exception) {
            throw new InvalidRuleExpressionException();
        }
        ruleMapper.update(request, rule);
        rule.setVersion(rule.getVersion() + 1);
        rule = rules.save(rule);
        audit.record("VALIDATION_RULE", "UPDATE", actorId, new AuditPayload(rule.getId(), null, rule.getStatus()));
        log.info("DQ_RULE_UPDATED ruleId={} version={}", rule.getId(), rule.getVersion());
        return new DqResponses.RuleEnvelope(ruleMapper.toResponse(rule));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('DQ_READ')")
    public DqResponses.RuleEnvelope getRule(Long ruleId) {
        return new DqResponses.RuleEnvelope(ruleMapper.toResponse(rules.findById(ruleId)
                .orElseThrow(() -> new ValidationRuleNotFoundException(ruleId))));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('DQ_READ')")
    public DqResponses.RulesEnvelope listRules() {
        return new DqResponses.RulesEnvelope(ruleMapper.toResponses(rules.findAll()));
    }

    @Override
    @PreAuthorize("hasAuthority('DQ_UPDATE')")
    public DqResponses.RunEnvelope executeValidation(DqRequests.CreateRunRequest request, Long bankId, Long actorId) {
        requireActor(actorId);
        DataQualityFile file = file(request.dataQualityFileId(), bankId);
        DqFileStatus status = DqFileStatus.valueOf(file.getStatus());
        if (status != DqFileStatus.CLEAN && status != DqFileStatus.ELIGIBLE) {
            throw new InvalidStateException("DQ file is not eligible for validation");
        }

        ValidationRun run = new ValidationRun();
        run.setDataQualityFileId(file.getId());
        run.setRuleVersion(request.ruleVersion() == null || request.ruleVersion().isBlank()
                ? "1" : request.ruleVersion());
        run.setStatus(ValidationRunStatus.BLOCKED.name());
        run.setFailureDetails("VALIDATED_FILE_CONTENT_SOURCE_UNAVAILABLE");
        run.setEndedAt(Instant.now());
        run = runs.save(run);
        audit.record("VALIDATION_RUN", "CREATE_BLOCKED_RUN", actorId,
                new AuditPayload(run.getId(), bankId, run.getStatus()));
        log.info("DQ_VALIDATION_RUN_RECORDED runId={} fileId={} bankId={} outcome=BLOCKED",
                run.getId(), file.getId(), bankId);
        return new DqResponses.RunEnvelope(runMapper.toResponse(run));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('DQ_READ')")
    public DqResponses.RunEnvelope getRun(Long runId, Long bankId) {
        ValidationRun run = run(runId);
        requireBank(run.getDataQualityFileId(), bankId);
        return new DqResponses.RunEnvelope(runMapper.toResponse(run));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('DQ_READ')")
    public DqResponses.ResultsEnvelope listResults(Long bankId) {
        return new DqResponses.ResultsEnvelope(resultMapper.toResponses(results.findByBankId(bankId)));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('DQ_READ')")
    public DqResponses.FailuresEnvelope listFailures(Long bankId) {
        List<ValidationResult> failures = results.findByBankId(bankId).stream()
                .filter(result -> ValidationResultStatus.FAIL.name().equals(result.getResultStatus()))
                .toList();
        return new DqResponses.FailuresEnvelope(resultMapper.toResponses(failures));
    }

    @Override
    @PreAuthorize("hasAuthority('DQ_UPDATE')")
    public DqResponses.IssueEnvelope createIssue(DqRequests.CreateIssueRequest request, Long bankId, Long actorId) {
        requireActor(actorId);
        ValidationRun run = run(request.validationRunId());
        requireBank(run.getDataQualityFileId(), bankId);
        ValidationIssue issue = new ValidationIssue();
        issue.setValidationRunId(run.getId());
        issue.setIssueCode(request.issueCode());
        issue.setDescription(request.description());
        issue.setAssignedUserId(request.assignedUserId());
        issue.setStatus(IssueStatus.OPEN.name());
        issue = issues.save(issue);
        audit.record("VALIDATION_ISSUE", "CREATE", actorId, new AuditPayload(issue.getId(), bankId, issue.getStatus()));
        log.info("DQ_ISSUE_CREATED issueId={} runId={} bankId={}",
                issue.getId(), run.getId(), bankId);
        return new DqResponses.IssueEnvelope(issueMapper.toResponse(issue));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('DQ_READ')")
    public DqResponses.IssueEnvelope getIssue(Long issueId, Long bankId) {
        ValidationIssue issue = issue(issueId);
        requireIssueBank(issue, bankId);
        return new DqResponses.IssueEnvelope(issueMapper.toResponse(issue));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('DQ_READ')")
    public DqResponses.IssuesEnvelope listIssues(Long bankId) {
        return new DqResponses.IssuesEnvelope(issueMapper.toResponses(issues.findByBankId(bankId)));
    }

    @Override
    @PreAuthorize("hasAuthority('DQ_UPDATE')")
    public DqResponses.IssueEnvelope resolveIssue(
            Long issueId,
            DqRequests.ResolveIssueRequest request,
            Long bankId,
            Long actorId) {
        requireActor(actorId);
        ValidationIssue issue = issue(issueId);
        requireIssueBank(issue, bankId);
        if (IssueStatus.valueOf(issue.getStatus()) != IssueStatus.OPEN) {
            throw new InvalidIssueStateException("Only open issues may be resolved");
        }
        issue.setStatus(IssueStatus.RESOLVED.name());
        issue.setResolutionNote(request.resolutionNote());
        issue.setResolvedAt(Instant.now());
        issue = issues.save(issue);
        audit.record("VALIDATION_ISSUE", "RESOLVE", actorId,
                new AuditPayload(issue.getId(), bankId, issue.getStatus()));
        log.info("DQ_ISSUE_RESOLVED issueId={} bankId={}", issue.getId(), bankId);
        return new DqResponses.IssueEnvelope(issueMapper.toResponse(issue));
    }

    @Override
    @PreAuthorize("hasAuthority('DQ_UPDATE')")
    public DqResponses.RevalidationResponse revalidate(
            DqRequests.RevalidationRequest request, Long bankId, Long actorId) {
        requireActor(actorId);
        ValidationIssue issue = issue(request.issueId());
        requireIssueBank(issue, bankId);
        if (IssueStatus.valueOf(issue.getStatus()) != IssueStatus.RESOLVED) {
            throw new InvalidIssueStateException("Only resolved issues may be revalidated");
        }
        issue.setStatus(IssueStatus.OPEN.name());
        issue.setResolutionNote(null);
        issue.setResolvedAt(null);
        issue = issues.save(issue);
        audit.record("VALIDATION_ISSUE", "REVALIDATE", actorId,
                new AuditPayload(issue.getId(), bankId, issue.getStatus()));
        log.info("DQ_ISSUE_REVALIDATION_QUEUED issueId={} bankId={}", issue.getId(), bankId);
        return new DqResponses.RevalidationResponse("QUEUED", issueMapper.toResponse(issue));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('DQ_READ')")
    public DqResponses.ReadinessResponse reportingReadiness(Long bankId) {
        boolean hasCompletedRun = runs.countByBankIdAndStatus(bankId, ValidationRunStatus.COMPLETED.name()) > 0;
        boolean hasOpenIssue = issues.countByBankIdAndStatus(bankId, IssueStatus.OPEN.name()) > 0;
        boolean ready = hasCompletedRun && !hasOpenIssue;
        return new DqResponses.ReadinessResponse(
                ready,
                ready ? "All validation gates passed" : "Open validation issues or no completed validation run");
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('DQ_READ')")
    public DqResponses.ValidatedRiskInputsResponse validatedRiskInputs(Long bankId) {
        return new DqResponses.ValidatedRiskInputsResponse(
                false, RiskInputEligibilityStatus.BLOCKED.name(), VALIDATED_INPUTS_BLOCKED_REASON);
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('DQ_READ')")
    public DqResponses.DashboardResponse dashboard(Long bankId) {
        return new DqResponses.DashboardResponse(
                rules.count(),
                issues.countByBankIdAndStatus(bankId, IssueStatus.OPEN.name()),
                runs.countByBankId(bankId));
    }

    private DataQualityFile file(Long fileId, Long bankId) {
        DataQualityFile file = files.findById(fileId)
                .orElseThrow(() -> new ResourceNotFoundException("DQ file not found"));
        if (!bankId.equals(file.getBankId())) {
            throw new BankAccessDeniedException("DQ file is outside bank scope");
        }
        return file;
    }

    private ValidationRun run(Long runId) {
        return runs.findById(runId).orElseThrow(() -> new ValidationRunNotFoundException(runId));
    }

    private ValidationIssue issue(Long issueId) {
        return issues.findById(issueId).orElseThrow(() -> new ValidationIssueNotFoundException(issueId));
    }

    private void requireBank(Long fileId, Long bankId) {
        file(fileId, bankId);
    }

    private void requireIssueBank(ValidationIssue issue, Long bankId) {
        ValidationRun run = run(issue.getValidationRunId());
        requireBank(run.getDataQualityFileId(), bankId);
    }

    private static void requireActor(Long actorId) {
        if (actorId == null || actorId <= 0) {
            throw new BankAccessDeniedException("Authenticated user identity is unavailable");
        }
    }

        /**
     * Defines or coordinates audit payload business operations.
     *
     * Module: Data Quality & Reconciliation Service
     *
     * Module Owner(s): Yogapriya, Sathish
     *
     * Responsibilities:
     * - Provides the service-level contract or workflow for this module.
     */
    private record AuditPayload(Long resourceId, Long bankId, String state) {
    }
}
