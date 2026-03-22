package com.warehouse.warehouse_management.security;

import com.warehouse.warehouse_management.exception.RestAuthenticationEntryPoint;
import com.warehouse.warehouse_management.exception.SessionNotActiveException;
import com.warehouse.warehouse_management.service.SessionService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final CustomUserDetailsService customUserDetailsService;
    private final SessionService sessionService;
    private final RestAuthenticationEntryPoint restAuthenticationEntryPoint;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        final String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        final String jwt = authHeader.substring(7);

        try {
            Claims claims = jwtService.extractAllClaims(jwt);
            String username = claims.getSubject();
            String sessionId = claims.get("sid", String.class);

            if (username == null || username.isBlank()) {
                log.warn("JWT subject missing for path={}", request.getRequestURI());
                throw new BadCredentialsException("JWT subject is missing");
            }

            if (sessionId == null || sessionId.isBlank()) {
                log.warn("JWT session id missing for username={} path={}", username, request.getRequestURI());
                throw new BadCredentialsException("JWT session id is missing");
            }

            if (SecurityContextHolder.getContext().getAuthentication() == null) {
                UserDetails userDetails = customUserDetailsService.loadUserByUsername(username);

                if (!jwtService.isTokenValid(jwt, userDetails)) {
                    log.warn("Invalid JWT token for username={} path={}", username, request.getRequestURI());
                    throw new BadCredentialsException("Invalid JWT token");
                }

                sessionService.validateActiveSession(sessionId, username);

                UsernamePasswordAuthenticationToken authentication =
                        new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,
                                userDetails.getAuthorities()
                        );

                authentication.setDetails(
                        new WebAuthenticationDetailsSource().buildDetails(request)
                );

                SecurityContextHolder.getContext().setAuthentication(authentication);
                log.debug("Authenticated user={} path={}", username, request.getRequestURI());
            }

            filterChain.doFilter(request, response);
        } catch (SessionNotActiveException ex) {
            log.warn("Inactive or revoked session for path={}: {}", request.getRequestURI(), ex.getMessage());
            SecurityContextHolder.clearContext();
            restAuthenticationEntryPoint.commence(
                    request,
                    response,
                    new BadCredentialsException("Session is inactive or revoked", ex)
            );
        } catch (AuthenticationException ex) {
            log.warn("Authentication failed for path={}: {}", request.getRequestURI(), ex.getMessage());
            SecurityContextHolder.clearContext();
            restAuthenticationEntryPoint.commence(request, response, ex);
        } catch (JwtException | IllegalArgumentException ex) {
            log.warn("JWT processing failed for path={}: {}", request.getRequestURI(), ex.getMessage());
            SecurityContextHolder.clearContext();
            restAuthenticationEntryPoint.commence(
                    request,
                    response,
                    new BadCredentialsException("Invalid JWT token", ex)
            );
        }
    }
}
