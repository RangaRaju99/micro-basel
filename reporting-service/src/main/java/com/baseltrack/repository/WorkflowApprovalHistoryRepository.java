package com.baseltrack.repository; import com.baseltrack.entity.WorkflowApprovalHistory; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface WorkflowApprovalHistoryRepository extends JpaRepository<WorkflowApprovalHistory,Long>{List<WorkflowApprovalHistory> findByWorkflowStageIdOrderByCreatedAtDesc(Long id);}
