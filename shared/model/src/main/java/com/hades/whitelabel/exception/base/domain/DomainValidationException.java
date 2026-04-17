package com.hades.whitelabel.exception.base.domain;

import com.hades.whitelabel.exception.base.BusinessException;
import org.springframework.http.HttpStatus;

public class DomainValidationException extends BusinessException {
    public DomainValidationException(String message) {
        super(message);
    }

    @Override
    protected HttpStatus getErrorStatus() {
        return HttpStatus.BAD_REQUEST;
    }
}
