package com.baseltrack.repository; import com.baseltrack.entity.RegulatoryReport; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface RegulatoryReportRepository extends JpaRepository<RegulatoryReport,Long>{List<RegulatoryReport> findByBankIdAndReportingPeriod(Long bankId,java.time.LocalDate period);}
