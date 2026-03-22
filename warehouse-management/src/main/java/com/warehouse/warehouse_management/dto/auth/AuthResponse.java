package com.warehouse.warehouse_management.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
@Schema(description = "Response payload containing authentication information for the signed-in user")
public class AuthResponse {
    private String accessToken;
    private String tokenType;
    private String username;
    private List<String> roles;
}
