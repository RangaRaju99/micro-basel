package com.baseltrack.repository; import com.baseltrack.entity.ValidationRule; import org.springframework.data.jpa.repository.JpaRepository; import java.util.Optional;
public interface ValidationRuleRepository extends JpaRepository<ValidationRule,Long>{Optional<ValidationRule> findByCode(String code);}
