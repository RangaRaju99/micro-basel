package com.baseltrack.repository; import com.baseltrack.entity.QueryStatusHistory; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface QueryStatusHistoryRepository extends JpaRepository<QueryStatusHistory,Long>{List<QueryStatusHistory> findByQueryIdOrderByCreatedAtDesc(Long id);}
