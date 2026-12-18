package com.baseltrack.repository;

import com.baseltrack.entity.DataQualityFile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Queries DQ files within the owning bank boundary.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface DataQualityFileRepository extends JpaRepository<DataQualityFile, Long> {
    List<DataQualityFile> findByBankIdOrderByCreatedAtDesc(Long bankId);
}
