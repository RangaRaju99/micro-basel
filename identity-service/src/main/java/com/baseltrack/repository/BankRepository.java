package com.baseltrack.repository; import com.baseltrack.entity.Bank; import org.springframework.data.jpa.repository.JpaRepository; import java.util.Optional;
/**
 * Provides persistence access for bank records.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface BankRepository extends JpaRepository<Bank,Long>{Optional<Bank> findByCode(String code);}
