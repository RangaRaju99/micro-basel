package com.baseltrack.repository; import com.baseltrack.entity.RegulatoryQuery; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface RegulatoryQueryRepository extends JpaRepository<RegulatoryQuery,Long>{List<RegulatoryQuery> findByStatus(String status); List<RegulatoryQuery> findByAssignedUserIdAndStatus(Long id,String status);}
