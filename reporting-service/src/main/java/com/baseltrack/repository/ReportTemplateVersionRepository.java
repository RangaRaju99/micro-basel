package com.baseltrack.repository; import com.baseltrack.entity.ReportTemplateVersion; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface ReportTemplateVersionRepository extends JpaRepository<ReportTemplateVersion,Long>{List<ReportTemplateVersion> findByTemplateIdOrderByVersionDesc(Long id);}
