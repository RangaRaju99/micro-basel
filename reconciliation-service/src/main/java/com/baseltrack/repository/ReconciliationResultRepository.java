package com.baseltrack.repository;

import com.baseltrack.entity.ReconciliationResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/** Persistence queries for reconciliation results belonging to a scoped run. */
public interface ReconciliationResultRepository extends JpaRepository<ReconciliationResult, Long> {
    List<ReconciliationResult> findByReconciliationRunIdOrderByIdAsc(Long id);

    @Query("""
            select count(result) from ReconciliationResult result
            join ReconciliationRun run on run.id = result.reconciliationRunId
            where run.bankId in :bankIds
              and result.status = 'UNMATCHED'
            """)
    long countUnmatchedByBankIds(@Param("bankIds") List<Long> bankIds);
}
