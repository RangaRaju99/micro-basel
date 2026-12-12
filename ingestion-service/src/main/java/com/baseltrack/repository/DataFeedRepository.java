package com.baseltrack.repository;
import com.baseltrack.entity.DataFeed;
import org.springframework.data.jpa.repository.*;
import java.util.*;
public interface DataFeedRepository extends JpaRepository<DataFeed,Long>, JpaSpecificationExecutor<DataFeed>{Optional<DataFeed> findByCode(String code); List<DataFeed> findBySourceSystemId(Long id); long countByStatus(String status);}
