package com.hades.whitelabel.exception.base;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public abstract class BusinessException extends RuntimeException {
    private final HttpStatus status;
    private final String message;

    protected BusinessException(String message) {
        super(message);
        this.status = getErrorStatus();
        this.message = message;
    }

    protected abstract HttpStatus getErrorStatus();
}