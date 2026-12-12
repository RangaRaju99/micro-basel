package com.baseltrack.repository; import com.baseltrack.entity.CodeMaster; import org.springframework.data.jpa.repository.JpaRepository; import java.util.Optional;
public interface CodeMasterRepository extends JpaRepository<CodeMaster,Long>{Optional<CodeMaster> findByCodeTypeAndCodeValue(String type,String value);}
