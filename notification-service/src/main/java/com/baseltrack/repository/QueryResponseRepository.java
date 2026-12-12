package com.baseltrack.repository; import com.baseltrack.entity.QueryResponse; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface QueryResponseRepository extends JpaRepository<QueryResponse,Long>{List<QueryResponse> findByQueryIdOrderByCreatedAtDesc(Long id);}
