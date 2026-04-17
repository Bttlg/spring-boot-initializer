package com.hades.whitelabel.exception;

import lombok.Getter;

@Getter
public class MessageException extends RuntimeException {

    public MessageException(String msg, Throwable cause) {
        super(msg, cause);
    }

    public MessageException(String msg) {
        super(msg);
    }

    public MessageException(String msg, Object... args) {
        super(String.format(msg, args));
    }
}
