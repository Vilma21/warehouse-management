package com.warehouse.warehouse_management.service.serviceImpl;

import com.warehouse.warehouse_management.security.JwtService;
import com.warehouse.warehouse_management.service.LogoutService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Log4j2
@Service
@RequiredArgsConstructor
public class LogoutServiceImpl implements LogoutService {

    private static final String BEARER_PREFIX = "Bearer ";
    private static final String LOGOUT_REASON = "USER_LOGOUT";

    private final JwtService jwtService;
    private final SessionServiceImpl sessionService;

    @Override
    public void logout(HttpServletRequest request) {
        log.debug("Logout requested");
        String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);

        if (authHeader != null && authHeader.startsWith(BEARER_PREFIX)) {
            String token = authHeader.substring(BEARER_PREFIX.length());
            String sessionId = jwtService.extractSessionId(token);
            log.info("Revoking session during logout. sessionId={}, reason={}", sessionId, LOGOUT_REASON);
            sessionService.revokeSession(sessionId, LOGOUT_REASON);
        } else {
            log.debug("Logout request does not contain a valid Bearer token");
        }

        SecurityContextHolder.clearContext();
        log.debug("Security context cleared after logout");
    }
}
