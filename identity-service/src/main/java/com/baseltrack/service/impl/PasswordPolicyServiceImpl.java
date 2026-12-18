package com.baseltrack.service.impl;
import com.baseltrack.dto.request.PasswordPolicyRequest;import com.baseltrack.dto.response.*;import com.baseltrack.entity.*;import com.baseltrack.exception.*;import com.baseltrack.mapper.IdentityMapper;import com.baseltrack.repository.*;import com.baseltrack.service.*;import org.springframework.data.domain.*;import org.springframework.security.access.prepost.PreAuthorize;import org.springframework.stereotype.Service;import org.springframework.transaction.annotation.Transactional;
/**
 * Implements password policy business operations.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Applies domain rules and coordinates persistence and dependent components.
 */
@Service @Transactional public class PasswordPolicyServiceImpl implements PasswordPolicyService{private final PasswordPolicyRepository policies;private final PasswordHistoryRepository history;private final AuditService audit;private final IdentityMapper identityMapper;public PasswordPolicyServiceImpl(PasswordPolicyRepository p,PasswordHistoryRepository h,AuditService a,IdentityMapper identityMapper){policies=p;history=h;audit=a;this.identityMapper=identityMapper;}
 @Override @Transactional(readOnly=true)@PreAuthorize("hasAuthority('PASSWORD_POLICY_READ')")public PasswordPolicyResponse get(){return identityMapper.policy(policy());}
 @Override @PreAuthorize("hasAuthority('PASSWORD_POLICY_UPDATE')")public PasswordPolicyResponse update(PasswordPolicyRequest r,String trace){if(r.minLength()>r.maxLength())throw new InvalidRequestException("Minimum password length exceeds maximum");PasswordPolicy p=policy();p.setMinimumLength(r.minLength());p.setMaximumLength(r.maxLength());p.setExpiryDays(r.passwordExpiryDays());p.setLockoutAttempts(r.lockoutAttempts());p.setRequireUppercase(r.complexityRules().uppercase());p.setRequireLowercase(r.complexityRules().lowercase());p.setRequireDigit(r.complexityRules().digit());p.setRequireSpecial(r.complexityRules().special());policies.save(p);audit.record(null,"PASSWORD_POLICY_UPDATED","PASSWORD_POLICY","1",trace);return identityMapper.policy(p);}
 @Override @Transactional(readOnly=true)@PreAuthorize("hasAuthority('PASSWORD_HISTORY_READ')")public PageResponse<PasswordHistoryResponse> history(Long uid,int page,int size){java.util.List<PasswordHistory> all=history.findByUserIdOrderByChangedAtDesc(uid);int from=Math.min(page*size,all.size());int to=Math.min(from+size,all.size());Page<PasswordHistory> result=new org.springframework.data.domain.PageImpl<>(all.subList(from,to),PageRequest.of(page,size),all.size());return new PageResponse<>(result.getContent().stream().map(h->new PasswordHistoryResponse(h.getId(),h.getChangedAt())).toList(),page,size,result.getTotalElements(),result.getTotalPages(),result.isFirst(),result.isLast());}
 private PasswordPolicy policy(){return policies.findById(1L).orElseThrow(()->new ResourceNotFoundException("Password policy not found"));}}
