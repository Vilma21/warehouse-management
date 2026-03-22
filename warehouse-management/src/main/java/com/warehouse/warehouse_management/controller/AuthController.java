package com.warehouse.warehouse_management.controller;

import com.warehouse.warehouse_management.dto.auth.AuthResponse;
import com.warehouse.warehouse_management.dto.auth.LoginRequest;
import com.warehouse.warehouse_management.dto.response.ApiErrorResponse;
import com.warehouse.warehouse_management.dto.response.MessageResponse;
import com.warehouse.warehouse_management.dto.user.ForgotPasswordRequest;
import com.warehouse.warehouse_management.dto.user.ResetPasswordRequest;
import com.warehouse.warehouse_management.service.AuthService;
import com.warehouse.warehouse_management.service.LogoutService;
import com.warehouse.warehouse_management.service.PasswordResetService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Authentication and password recovery operations")
public class AuthController {

    private final AuthService authService;
    private final LogoutService logoutService;
    private final PasswordResetService passwordResetService;

    @Operation(
            summary = "Login",
            description = "Authenticates the user and returns authentication details"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Login successful",
                    content = @Content(schema = @Schema(implementation = AuthResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Invalid credentials",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest) {
        return ResponseEntity.ok(authService.login(request, httpRequest));
    }

    @Operation(
            summary = "Logout",
            description = "Logs out the current user"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Logout successful",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))),
            @ApiResponse(responseCode = "401", description = "Unauthorized",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PostMapping("/logout")
    public ResponseEntity<MessageResponse> logout(HttpServletRequest request) {
        logoutService.logout(request);
        return ResponseEntity.ok(new MessageResponse("Logged out successfully"));
    }

    @Operation(
            summary = "Forgot password",
            description = "Sends a password reset token if the account exists"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Request processed successfully",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid request",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PostMapping("/forgot-password")
    public ResponseEntity<MessageResponse> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request) {

        passwordResetService.forgotPassword(request);

        return ResponseEntity.ok(
                new MessageResponse("If the account exists, a reset token has been sent.")
        );
    }

    @Operation(
            summary = "Reset password",
            description = "Resets the password using the provided reset token"
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Password reset successful",
                    content = @Content(schema = @Schema(implementation = MessageResponse.class))),
            @ApiResponse(responseCode = "400", description = "Invalid token or request",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PostMapping("/reset-password")
    public ResponseEntity<MessageResponse> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request) {

        passwordResetService.resetPassword(request);

        return ResponseEntity.ok(new MessageResponse("Password reset successfully"));
    }
}
