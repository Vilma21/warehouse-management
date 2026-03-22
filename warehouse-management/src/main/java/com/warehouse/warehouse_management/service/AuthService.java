package com.warehouse.warehouse_management.service;

import com.warehouse.warehouse_management.dto.auth.AuthResponse;
import com.warehouse.warehouse_management.dto.auth.LoginRequest;
import com.warehouse.warehouse_management.security.CustomUserPrincipal;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.core.Authentication;


public interface AuthService {
    AuthResponse login(LoginRequest request, HttpServletRequest httpRequest);
}
