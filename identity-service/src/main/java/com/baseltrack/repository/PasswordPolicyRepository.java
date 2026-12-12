package com.baseltrack.repository; import com.baseltrack.entity.PasswordPolicy; import org.springframework.data.jpa.repository.JpaRepository;
public interface PasswordPolicyRepository extends JpaRepository<PasswordPolicy,Long>{}
