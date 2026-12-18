package com.baseltrack.repository;

import com.baseltrack.entity.InvestigationCase;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;

import java.util.List;

/** Bank-scoped investigation queries via the associated business exception.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface InvestigationCaseRepository extends JpaRepository<InvestigationCase, Long> {
    @Query("""
            select investigation from InvestigationCase investigation
            join BusinessExceptionRecord exception on exception.id = investigation.exceptionId
            where exception.bankId in :bankIds
              and (:status is null or investigation.status = :status)
            """)
    Page<InvestigationCase> findScoped(
            @Param("bankIds") List<Long> bankIds,
            @Param("status") String status,
            Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select investigation from InvestigationCase investigation where investigation.id = :id")
    java.util.Optional<InvestigationCase> findForUpdateById(@Param("id") Long id);

    @Query("""
            select investigation from InvestigationCase investigation
            join BusinessExceptionRecord exception on exception.id = investigation.exceptionId
            where exception.bankId in :bankIds
            """)
    List<InvestigationCase> findAllScoped(@Param("bankIds") List<Long> bankIds);

    long countByStatus(String status);

    @Query("""
            select count(investigation) from InvestigationCase investigation
            join BusinessExceptionRecord exception on exception.id = investigation.exceptionId
            where exception.bankId in :bankIds and investigation.status = :status
            """)
    long countScopedByStatus(@Param("bankIds") List<Long> bankIds, @Param("status") String status);
}
