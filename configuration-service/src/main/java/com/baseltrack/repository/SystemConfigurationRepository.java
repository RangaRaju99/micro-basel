package com.baseltrack.repository; import com.baseltrack.entity.SystemConfiguration; import org.springframework.data.jpa.repository.JpaRepository; import java.util.Optional;
public interface SystemConfigurationRepository extends JpaRepository<SystemConfiguration,Long>{Optional<SystemConfiguration> findByConfigKey(String key);}
