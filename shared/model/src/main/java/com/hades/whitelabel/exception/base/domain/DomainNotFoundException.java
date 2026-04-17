package com.hades.whitelabel.exception.base.domain;

import com.hades.whitelabel.exception.base.BusinessException;
import org.springframework.http.HttpStatus;

public class DomainNotFoundException extends BusinessException {
    public DomainNotFoundException(String message) {
        super(message);
    }

    @Override
    protected HttpStatus getErrorStatus() {
        return HttpStatus.NOT_FOUND;
    }
}
