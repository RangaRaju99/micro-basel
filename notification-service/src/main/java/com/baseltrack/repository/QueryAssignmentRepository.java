package com.baseltrack.repository; import com.baseltrack.entity.QueryAssignment; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface QueryAssignmentRepository extends JpaRepository<QueryAssignment,Long>{List<QueryAssignment> findByQueryId(Long id);}
