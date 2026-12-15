package com.baseltrack.repository; import com.baseltrack.entity.PasswordResetToken; import org.springframework.data.jpa.repository.*; import jakarta.persistence.LockModeType; import java.util.Optional;
public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken,Long>{
 @Lock(LockModeType.PESSIMISTIC_WRITE) Optional<PasswordResetToken> findByTokenHash(String tokenHash);
 Optional<PasswordResetToken> findFirstByTokenHash(String tokenHash);
 java.util.List<PasswordResetToken> findByUserIdAndConsumedAtIsNull(Long userId);
}
