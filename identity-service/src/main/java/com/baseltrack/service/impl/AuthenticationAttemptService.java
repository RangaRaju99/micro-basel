package com.baseltrack.service.impl;
import com.baseltrack.entity.*; import com.baseltrack.repository.*; import org.springframework.stereotype.Service; import org.springframework.transaction.annotation.*;
/**
 * Defines or coordinates authentication attempt business operations.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Provides the service-level contract or workflow for this module.
 */
@Service public class AuthenticationAttemptService {
 private final UserRepository users; private final PasswordPolicyRepository policies;
 public AuthenticationAttemptService(UserRepository users,PasswordPolicyRepository policies){this.users=users;this.policies=policies;}
@Transactional
 public void failed(User user){int attempts=user.getFailedLoginAttempts()+1;user.setFailedLoginAttempts(attempts);PasswordPolicy policy=policies.findById(1L).orElseThrow();if(attempts>=policy.getLockoutAttempts()){user.setAccountLocked(true);user.setStatus("LOCKED");}users.save(user);}
 @Transactional public void succeeded(User user){user.setFailedLoginAttempts(0);user.setAccountLocked(false);user.setLastLoginAt(java.time.Instant.now());users.save(user);}
}
