package com.baseltrack.repository; import com.baseltrack.entity.ModuleMaster; import org.springframework.data.jpa.repository.JpaRepository; import java.util.Optional;
public interface ModuleMasterRepository extends JpaRepository<ModuleMaster,Long>{Optional<ModuleMaster> findByCode(String code);}
