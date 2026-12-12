package com.baseltrack.repository; import com.baseltrack.entity.UserBankAccess; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface UserBankAccessRepository extends JpaRepository<UserBankAccess,Long>{List<UserBankAccess> findByUserId(Long userId); boolean existsByUserIdAndBankId(Long userId,Long bankId); void deleteByUserId(Long userId);}
