package com.baseltrack.repository;

import com.baseltrack.entity.ApprovalCase;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/** Queries approval cases through their investigation and bank-owned exception.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface ApprovalCaseRepository extends JpaRepository<ApprovalCase, Long> {
    boolean existsByInvestigationId(Long investigationId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select approval from ApprovalCase approval
            join InvestigationCase investigation on investigation.id = approval.investigationId
            join BusinessExceptionRecord exception on exception.id = investigation.exceptionId
            where approval.id = :approvalId and exception.bankId in :bankIds
            """)
    java.util.Optional<ApprovalCase> findScopedForUpdate(
            @Param("approvalId") Long approvalId,
            @Param("bankIds") List<Long> bankIds);

    @Query("""
            select approval from ApprovalCase approval
            join InvestigationCase investigation on investigation.id = approval.investigationId
            join BusinessExceptionRecord exception on exception.id = investigation.exceptionId
            where approval.id = :approvalId and exception.bankId in :bankIds
            """)
    java.util.Optional<ApprovalCase> findScoped(
            @Param("approvalId") Long approvalId,
            @Param("bankIds") List<Long> bankIds);

    @Query("""
            select count(approval) from ApprovalCase approval
            join InvestigationCase investigation on investigation.id = approval.investigationId
            join BusinessExceptionRecord exception on exception.id = investigation.exceptionId
            where exception.bankId in :bankIds and approval.status = :status
            """)
    long countScopedByStatus(@Param("bankIds") List<Long> bankIds, @Param("status") String status);
}
