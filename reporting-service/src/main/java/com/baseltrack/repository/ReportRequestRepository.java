package com.baseltrack.repository; import com.baseltrack.entity.ReportRequest; import org.springframework.data.jpa.repository.JpaRepository; import java.time.LocalDate; import java.util.List;
public interface ReportRequestRepository extends JpaRepository<ReportRequest,Long>{List<ReportRequest> findByBankIdAndReportingPeriod(Long bankId,LocalDate period);}
