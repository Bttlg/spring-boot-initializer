package com.hades.whitelabel.exception.auth;

public class AuthorizationException extends RuntimeException {

    public AuthorizationException(String msg, Throwable cause) {
        super(msg, cause);
    }

    public AuthorizationException(String msg) {
        super(msg);
    }
}
