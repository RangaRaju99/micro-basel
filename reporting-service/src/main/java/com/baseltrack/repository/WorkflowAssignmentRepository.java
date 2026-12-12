package com.baseltrack.repository; import com.baseltrack.entity.WorkflowAssignment; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface WorkflowAssignmentRepository extends JpaRepository<WorkflowAssignment,Long>{List<WorkflowAssignment> findByStatus(String status);}
