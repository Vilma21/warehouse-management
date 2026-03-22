package com.warehouse.warehouse_management.service;

import com.warehouse.warehouse_management.dto.user.ForgotPasswordRequest;
import com.warehouse.warehouse_management.dto.user.ResetPasswordRequest;

public interface PasswordResetService {

    void forgotPassword(ForgotPasswordRequest request);
    void resetPassword(ResetPasswordRequest request);
}
