package com.warehouse.warehouse_management.repository;

import com.warehouse.warehouse_management.entity.user.PasswordResetToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {
    Optional<PasswordResetToken> findByTokenAndUsedFalse(String token);

    @Modifying
    @Query("""
        update PasswordResetToken t
        set t.used = true
        where t.user.id = :userId
          and t.used = false
          and t.expiresAt > :now
    """)
    void invalidateAllActiveTokensByUserId(@Param("userId") Long userId,
                                           @Param("now") Instant now);
}
