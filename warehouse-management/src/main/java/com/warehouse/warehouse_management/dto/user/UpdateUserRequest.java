package com.warehouse.warehouse_management.dto.user;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter
@Schema(description = "Request payload for updating a user")
public class UpdateUserRequest {
    private String username;
    private String email;
    private Boolean enabled;
    private Set<String> roles;
}
