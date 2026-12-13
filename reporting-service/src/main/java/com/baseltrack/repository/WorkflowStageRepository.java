package com.baseltrack.repository;

import com.baseltrack.entity.WorkflowStage;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface WorkflowStageRepository extends JpaRepository<WorkflowStage, Long> {
    List<WorkflowStage> findByWorkflowIdOrderBySequenceNumber(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select stage from WorkflowStage stage where stage.workflowId = :workflowId order by stage.sequenceNumber")
    List<WorkflowStage> findByWorkflowIdForUpdate(@Param("workflowId") Long workflowId);
}
