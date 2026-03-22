package com.warehouse.warehouse_management.service.serviceImpl;

import com.warehouse.warehouse_management.dto.auth.AuthResponse;
import com.warehouse.warehouse_management.dto.auth.LoginRequest;
import com.warehouse.warehouse_management.entity.user.UserSession;
import com.warehouse.warehouse_management.security.CustomUserPrincipal;
import com.warehouse.warehouse_management.security.JwtProperties;
import com.warehouse.warehouse_management.security.JwtService;
import com.warehouse.warehouse_management.service.AuthService;
import com.warehouse.warehouse_management.service.SessionService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Log4j2
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final JwtProperties jwtProperties;
    private final SessionService sessionService;

    @Override
    public AuthResponse login(LoginRequest request, HttpServletRequest httpRequest) {
        log.info("Login attempt for username={}", request.getUsername());

        try {
            Authentication authentication = authenticate(request);
            CustomUserPrincipal principal = extractPrincipal(authentication);
            Instant expiresAt = Instant.now().plusMillis(jwtProperties.expiration());

            UserSession session = sessionService.createSession(
                    principal.getUsername(),
                    expiresAt
            );

            String token = jwtService.generateToken(
                    principal.getUsername(),
                    principal.getAuthorities(),
                    session.getSessionId()
            );

            log.info("Login successful for username={}", principal.getUsername());
            log.debug("Session created for username={} expiresAt={}", principal.getUsername(), expiresAt);

            return buildAuthResponse(principal, token);

        } catch (AuthenticationException ex) {
            log.warn("Login failed for username={}: {}", request.getUsername(), ex.getMessage());
            throw ex;
        }
    }

    private Authentication authenticate(LoginRequest request) {
        return authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );
    }

    private CustomUserPrincipal extractPrincipal(Authentication authentication) {
        return (CustomUserPrincipal) authentication.getPrincipal();
    }

    private AuthResponse buildAuthResponse(CustomUserPrincipal principal, String token) {
        List<String> roles = new ArrayList<>();

        for (GrantedAuthority authority : principal.getAuthorities()) {
            String role = authority.getAuthority().replace("ROLE_", "");
            roles.add(role);
        }

        return new AuthResponse(
                token,
                "Bearer",
                principal.getUsername(),
                roles
        );
    }
}
