package com.hades.whitelabel.exception.auth;

public class BusinessRoleException extends RuntimeException {

    public BusinessRoleException(String message) {
        super(message);
    }

    public BusinessRoleException(String message, Throwable cause) {
        super(message, cause);
    }
}
