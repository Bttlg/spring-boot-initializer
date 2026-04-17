package com.hades.whitelabel.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class HttpExceptionResponse {
    private int status;
    private long timestamp;
    private String error;
    private String message;
    private String path;
}
