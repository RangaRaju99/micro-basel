package com.baseltrack.repository;
import com.baseltrack.entity.SourceSystem;
import org.springframework.data.jpa.repository.*;
import java.util.Optional;
public interface SourceSystemRepository extends JpaRepository<SourceSystem,Long>, JpaSpecificationExecutor<SourceSystem>{Optional<SourceSystem> findByCode(String code);}
