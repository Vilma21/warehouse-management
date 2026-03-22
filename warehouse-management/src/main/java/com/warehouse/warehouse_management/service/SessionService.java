package com.warehouse.warehouse_management.service;

import com.warehouse.warehouse_management.entity.user.UserSession;
import java.time.Instant;

public interface SessionService {
    UserSession createSession(String username, Instant expiresAt);
    void validateActiveSession(String sessionId, String username);
    void revokeSession(String sessionId, String reason);
}
