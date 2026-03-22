package com.warehouse.warehouse_management.enums;
import lombok.Getter;

public enum ErrorCode {
    AUTHENTICATION_ERROR,
    UNAUTHORIZED,
    FORBIDDEN,
    USER_NOT_FOUND,
    RESOURCE_NOT_FOUND,
    SESSION_NOT_ACTIVE,
    DUPLICATE_RECORD,
    EXPIRED_RESET_TOKEN,
    INVALID_RESET_TOKEN,
    BAD_REQUEST,
    INTERNAL_SERVER_ERROR,
    BUSINESS_EXCEPTION;

    public String getCode() {
        return name();
    }
}
