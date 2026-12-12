package com.baseltrack.repository; import com.baseltrack.entity.SupportingDocument; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface SupportingDocumentRepository extends JpaRepository<SupportingDocument,Long>{List<SupportingDocument> findByReportId(Long id);}
