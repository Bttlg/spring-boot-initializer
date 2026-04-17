package com.hades.whitelabel.service;

import com.hades.whitelabel.dto.response.HttpExceptionResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.catalina.connector.ClientAbortException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.SocketTimeoutException;
import java.time.Instant;

@Slf4j
@RequiredArgsConstructor
@Component
public class AuthService {
    private static final String ERR_MSG = " error : {}";

    private final ObjectMapper objectMapper;

    public void sendResponse(
            HttpServletRequest request,
            HttpServletResponse response,
            Exception exception,
            int status,
            String errMessage,
            String type) {
        log.error("{}" + ERR_MSG, type, errMessage);
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        try {
            objectMapper.writeValue(response.getOutputStream(), HttpExceptionResponse.builder()
                    .status(status)
                    .timestamp(Instant.now().toEpochMilli())
                    .error(exception.getClass().getSimpleName())
                    .message(errMessage)
                    .path(request.getRequestURI())
                    .build());
        } catch (IOException e) {
            log.error("{}" + ERR_MSG, type, e.getMessage());
        }
    }

    public void forbiddenResponse(
            HttpServletRequest request,
            HttpServletResponse response,
            Exception exception) {
        // Check if a response is already committed
        if (response.isCommitted()) {
            log.warn("Response already committed, cannot send permission error response");
            return;
        }

        response.setStatus(HttpStatus.FORBIDDEN.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        try {
            objectMapper.writeValue(response.getOutputStream(), HttpExceptionResponse.builder()
                    .status(HttpStatus.FORBIDDEN.value())
                    .timestamp(Instant.now().toEpochMilli())
                    .error(exception.getClass().getSimpleName())
                    .message(
                            ObjectUtils.isEmpty(exception.getMessage())
                                    ? "Permission denied!"
                                    : exception.getMessage())
                    .path(request.getRequestURI())
                    .build());
        } catch (ClientAbortException | SocketTimeoutException e) {
            log.warn("Client disconnected while sending permission error response: {}", e.getMessage());
        } catch (IOException e) {
            log.error("auth permission error: {}", e.getMessage(), e);
        }
    }

    public void unauthorizedResponse(
            HttpServletRequest request,
            HttpServletResponse response) {
        if (response.isCommitted()) {
            log.warn("Response already committed, cannot send authorization error response");
            return;
        }

        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        try {
            objectMapper.writeValue(response.getOutputStream(), HttpExceptionResponse.builder()
                    .status(HttpStatus.UNAUTHORIZED.value())
                    .timestamp(Instant.now().toEpochMilli())
                    .error("AuthorizationException")
                    .message("Unauthorized")
                    .path(request.getRequestURI())
                    .build());
        } catch (ClientAbortException | SocketTimeoutException e) {
            log.warn("Client disconnected while sending authorization error response: {}", e.getMessage());
        } catch (IOException e) {
            log.error("authorization error: {}", e.getMessage(), e);
        }
    }
}
