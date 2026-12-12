package com.baseltrack.repository; import com.baseltrack.entity.ConfigurationHistory; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface ConfigurationHistoryRepository extends JpaRepository<ConfigurationHistory,Long>{List<ConfigurationHistory> findByConfigurationIdOrderByChangedAtDesc(Long id);}
