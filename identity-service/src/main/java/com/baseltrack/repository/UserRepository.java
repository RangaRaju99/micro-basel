package com.baseltrack.repository;
import com.baseltrack.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Query;
import jakarta.persistence.LockModeType;
import java.util.Optional;
/**
 * Provides persistence access for user records.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface UserRepository extends JpaRepository<User,Long>{
 @Lock(LockModeType.PESSIMISTIC_WRITE) Optional<User> findByUsername(String username);
 @Query("select user from User user where user.username = :username")
 Optional<User> findByUsernameWithoutLock(@Param("username") String username);
 @Lock(LockModeType.PESSIMISTIC_WRITE)
 @Query("select user from User user where user.id = :id")
 Optional<User> findLockedById(@Param("id") Long id);
 Optional<User> findByEmail(String email);
 boolean existsByUsername(String username);
 boolean existsByEmail(String email);
 boolean existsByEmailIgnoreCase(String email);
 Page<User> findByStatus(String status, Pageable pageable);
 long countByStatus(String status);
 long countByAccountLocked(boolean accountLocked);
 @Query(value = """
         select u.* from identity_schema.users u
         where (:status is null or u.status = :status)
         and (:roleId is null or exists (
             select 1 from identity_schema.user_roles ur
             where ur.user_id = u.id and ur.role_id = :roleId))
         and (:bankId is null or exists (
             select 1 from identity_schema.user_bank_access uba
             where uba.user_id = u.id and uba.bank_id = :bankId and uba.status = 'ACTIVE'))
         """, countQuery = """
         select count(*) from identity_schema.users u
         where (:status is null or u.status = :status)
         and (:roleId is null or exists (
             select 1 from identity_schema.user_roles ur
             where ur.user_id = u.id and ur.role_id = :roleId))
         and (:bankId is null or exists (
             select 1 from identity_schema.user_bank_access uba
             where uba.user_id = u.id and uba.bank_id = :bankId and uba.status = 'ACTIVE'))
         """, nativeQuery = true)
 Page<User> search(@Param("roleId") Long roleId, @Param("bankId") Long bankId,
                  @Param("status") String status, Pageable pageable);
}
