package com.baseltrack.repository; import com.baseltrack.entity.UserBankAccess; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
/**
 * Provides persistence access for user bank access records.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface UserBankAccessRepository extends JpaRepository<UserBankAccess,Long>{List<UserBankAccess> findByUserId(Long userId); boolean existsByUserIdAndBankId(Long userId,Long bankId); void deleteByUserId(Long userId);}
