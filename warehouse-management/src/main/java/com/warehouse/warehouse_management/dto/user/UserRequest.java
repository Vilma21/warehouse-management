package com.warehouse.warehouse_management.dto.user;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter
@Schema(description = "Request payload for creating a user")
public class UserRequest {
    @NotBlank
    private String username;

    @NotBlank
    @Email
    private String email;

    @NotBlank
    @Size(min = 8, max = 100)
    private String password;

    private Boolean enabled = true;

    @NotNull(message = "Roles are required")
    @NotEmpty(message = "User must have at least one role")
    private Set<@NotBlank(message = "Role name cannot be blank") String> roles;
}
