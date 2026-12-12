package com.baseltrack.repository; import com.baseltrack.entity.WorkflowInstance; import org.springframework.data.jpa.repository.JpaRepository;
public interface WorkflowInstanceRepository extends JpaRepository<WorkflowInstance,Long>{}
