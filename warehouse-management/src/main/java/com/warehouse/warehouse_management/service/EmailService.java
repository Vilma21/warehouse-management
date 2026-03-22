package com.warehouse.warehouse_management.service;

public interface EmailService {
    void sendPasswordResetEmail(String to, String token);
}
