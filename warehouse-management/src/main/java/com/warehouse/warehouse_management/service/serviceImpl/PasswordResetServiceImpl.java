package com.warehouse.warehouse_management.service.serviceImpl;

import com.warehouse.warehouse_management.dto.user.ForgotPasswordRequest;
import com.warehouse.warehouse_management.dto.user.ResetPasswordRequest;
import com.warehouse.warehouse_management.entity.user.PasswordResetToken;
import com.warehouse.warehouse_management.entity.user.User;
import com.warehouse.warehouse_management.exception.ExpiredResetTokenException;
import com.warehouse.warehouse_management.exception.InvalidResetTokenException;
import com.warehouse.warehouse_management.repository.PasswordResetTokenRepository;
import com.warehouse.warehouse_management.repository.UserRepository;
import com.warehouse.warehouse_management.service.EmailService;
import com.warehouse.warehouse_management.service.PasswordResetService;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

@Log4j2
@Service
@RequiredArgsConstructor
public class PasswordResetServiceImpl implements PasswordResetService {

    private static final long TOKEN_EXPIRATION_MINUTES = 15;

    private final UserRepository userRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    @Override
    @Transactional
    public void forgotPassword(ForgotPasswordRequest request) {
        String email = request.getEmail().trim().toLowerCase();
        log.info("Password reset requested for email={}", maskEmail(email));

        userRepository.findByEmailAndEnabledTrue(email).ifPresent(user -> {
            log.debug("Active user found for password reset. userId={}", user.getId());
            passwordResetTokenRepository.invalidateAllActiveTokensByUserId(user.getId(), Instant.now());

            log.debug("Existing active reset tokens invalidated for userId={}", user.getId());
            String token = UUID.randomUUID().toString();

            PasswordResetToken resetToken = new PasswordResetToken();
            resetToken.setToken(token);
            resetToken.setUser(user);
            resetToken.setExpiresAt(Instant.now().plus(Duration.ofMinutes(TOKEN_EXPIRATION_MINUTES)));
            resetToken.setUsed(false);

            passwordResetTokenRepository.save(resetToken);

            log.info("Password reset token created for userId={}, expiresInMinutes={}",
                    user.getId(), TOKEN_EXPIRATION_MINUTES);

            emailService.sendPasswordResetEmail(user.getEmail(), token);

            log.info("Password reset email sent to userId={}, email={}",
                    user.getId(), maskEmail(user.getEmail()));
        });
    }

    @Override
    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        log.info("Password reset attempt started");
        PasswordResetToken resetToken = passwordResetTokenRepository.findByTokenAndUsedFalse(request.getToken())
                .orElseThrow(() -> {
                    log.warn("Password reset failed: invalid token");
                    return new InvalidResetTokenException("Invalid reset token");
                });

        if (resetToken.isExpired()) {
            log.warn("Password reset failed: expired token for userId={}", resetToken.getUser().getId());
            throw new ExpiredResetTokenException("Reset token has expired");
        }

        User user = resetToken.getUser();
        log.info("Resetting password for userId={}, email={}", user.getId(), maskEmail(user.getEmail()));
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        user.setUpdatedAt(LocalDateTime.now());

        resetToken.setUsed(true);

        userRepository.save(user);
        passwordResetTokenRepository.save(resetToken);
        passwordResetTokenRepository.invalidateAllActiveTokensByUserId(user.getId(), Instant.now());

        log.info("Password reset completed successfully for userId={}", user.getId());

    }

    private String maskEmail(String email) {
        if (email == null || !email.contains("@")) {
            return "***";
        }

        int atIndex = email.indexOf('@');
        if (atIndex <= 1) {
            return "***" + email.substring(atIndex);
        }

        return email.charAt(0) + "***" + email.substring(atIndex);
    }
}
