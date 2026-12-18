package com.baseltrack.repository; import com.baseltrack.entity.ValidationRule; import org.springframework.data.jpa.repository.JpaRepository; import java.util.Optional;
/**
 * Provides persistence access for validation rule records.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface ValidationRuleRepository extends JpaRepository<ValidationRule,Long>{Optional<ValidationRule> findByCode(String code);}
