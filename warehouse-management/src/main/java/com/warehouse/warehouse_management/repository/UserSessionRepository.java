package com.warehouse.warehouse_management.repository;

import com.warehouse.warehouse_management.entity.user.UserSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.Optional;

@Repository
public interface UserSessionRepository extends JpaRepository<UserSession, Long> {

    Optional<UserSession> findBySessionId(String sessionId);

    @Modifying
    @Query("""
        update UserSession s
           set s.active = false,
               s.revoked = true,
               s.revokedAt = :revokedAt
         where s.sessionId = :sessionId
           and s.active = true
    """)
    int revokeSession(@Param("sessionId") String sessionId,
                      @Param("revokedAt") Instant revokedAt);
}
