package com.baseltrack.repository;

import com.baseltrack.entity.BusinessExceptionRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/** Bank-scoped business exception persistence queries.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface BusinessExceptionRecordRepository extends JpaRepository<BusinessExceptionRecord, Long> {
    Page<BusinessExceptionRecord> findByBankIdIn(List<Long> bankIds, Pageable pageable);

    @Query("""
            select exception from BusinessExceptionRecord exception
            where exception.bankId in :bankIds
              and (:status is null or exception.status = :status)
            """)
    Page<BusinessExceptionRecord> findScoped(
            @Param("bankIds") List<Long> bankIds,
            @Param("status") String status,
            Pageable pageable);

    List<BusinessExceptionRecord> findByBankIdIn(List<Long> bankIds);

    long countByBankIdInAndStatus(List<Long> bankIds, String status);
}
