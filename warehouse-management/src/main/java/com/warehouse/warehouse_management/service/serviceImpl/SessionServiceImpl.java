package com.warehouse.warehouse_management.service.serviceImpl;

import com.warehouse.warehouse_management.entity.user.UserSession;
import com.warehouse.warehouse_management.exception.SessionNotActiveException;
import com.warehouse.warehouse_management.repository.UserSessionRepository;
import com.warehouse.warehouse_management.service.SessionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Log4j2
@Service
@RequiredArgsConstructor
public class SessionServiceImpl implements SessionService {

    private final UserSessionRepository userSessionRepository;

    @Override
    @Transactional
    public UserSession createSession(String username, Instant expiresAt) {
        Instant now = Instant.now();

        log.info("Creating session for username={}, expiresAt={}", username, expiresAt);

        UserSession session = UserSession.builder()
                .sessionId(UUID.randomUUID().toString())
                .username(username)
                .issuedAt(now)
                .expiresAt(expiresAt)
                .active(true)
                .revoked(false)
                .build();

        UserSession savedSession = userSessionRepository.save(session);

        log.info("Session created successfully. sessionId={}, username={}",
                savedSession.getSessionId(), savedSession.getUsername());

        return savedSession;
    }

    @Override
    @Transactional(readOnly = true)
    public void validateActiveSession(String sessionId, String username) {
        log.debug("Validating active session. sessionId={}, username={}", sessionId, username);
        UserSession session = userSessionRepository.findBySessionId(sessionId)
                .orElseThrow(() -> {
                    log.warn("Session validation failed: session not found. sessionId={}", sessionId);
                    return new SessionNotActiveException("Session not found");
                });

        if (!session.getUsername().equals(username)) {
            log.warn("Session validation failed: session does not belong to user. sessionId={}, expectedUsername={}, actualUsername={}",
                    sessionId, username, session.getUsername());
            throw new SessionNotActiveException("Session does not belong to user");
        }

        if (!session.isActive() || session.isRevoked() || session.getExpiresAt().isBefore(Instant.now())) {
            log.warn("Session validation failed: session is not active. sessionId={}, active={}, revoked={}, expiresAt={}",
                    sessionId, session.isActive(), session.isRevoked(), session.getExpiresAt());
            throw new SessionNotActiveException("Session is not active");
        }

        log.debug("Session validated successfully. sessionId={}, username={}", sessionId, username);
    }

    @Override
    @Transactional
    public void revokeSession(String sessionId, String reason) {
        log.info("Revoking session. sessionId={}, reason={}", sessionId, reason);
        int updated = userSessionRepository.revokeSession(sessionId, Instant.now());

        if (updated == 0) {
            log.warn("Session revocation failed: session already inactive or not found. sessionId={}, reason={}",
                    sessionId, reason);
            throw new SessionNotActiveException("Session already inactive or not found");
        }
        log.info("Session revoked successfully. sessionId={}, reason={}", sessionId, reason);
    }
}
