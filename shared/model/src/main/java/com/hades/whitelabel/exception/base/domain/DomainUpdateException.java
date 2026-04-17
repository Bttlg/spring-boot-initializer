package com.hades.whitelabel.exception.base.domain;

import com.hades.whitelabel.exception.base.BusinessException;
import org.springframework.http.HttpStatus;

public class DomainUpdateException extends BusinessException {
    public DomainUpdateException(String message) {
        super(message);
    }

    @Override
    protected HttpStatus getErrorStatus() {
        return HttpStatus.INTERNAL_SERVER_ERROR;
    }
}
