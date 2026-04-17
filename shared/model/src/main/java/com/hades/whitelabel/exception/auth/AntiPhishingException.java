package com.hades.whitelabel.exception.auth;

public class AntiPhishingException extends RuntimeException {

    public AntiPhishingException(String msg) {
        super(msg);
    }
}
