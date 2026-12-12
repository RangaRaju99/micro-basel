package com.baseltrack.repository; import com.baseltrack.entity.WorkflowStage; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface WorkflowStageRepository extends JpaRepository<WorkflowStage,Long>{List<WorkflowStage> findByWorkflowIdOrderBySequenceNumber(Long id);}
