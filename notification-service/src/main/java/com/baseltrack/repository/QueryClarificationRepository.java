package com.baseltrack.repository; import com.baseltrack.entity.QueryClarification; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface QueryClarificationRepository extends JpaRepository<QueryClarification,Long>{List<QueryClarification> findByQueryId(Long id);}
