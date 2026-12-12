package com.baseltrack.repository;
import com.baseltrack.entity.ReportTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface ReportTemplateRepository extends JpaRepository<ReportTemplate,Long>{Optional<ReportTemplate> findByCode(String code);}
