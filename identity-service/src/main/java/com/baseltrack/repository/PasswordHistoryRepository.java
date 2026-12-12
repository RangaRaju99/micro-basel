package com.baseltrack.repository; import com.baseltrack.entity.PasswordHistory; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface PasswordHistoryRepository extends JpaRepository<PasswordHistory,Long>{List<PasswordHistory> findByUserIdOrderByChangedAtDesc(Long userId);}
