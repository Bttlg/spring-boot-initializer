package com.hades.whitelabel.handler;

import com.hades.whitelabel.dto.response.HttpExceptionResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.time.Instant;

@Slf4j
@Component
@RequiredArgsConstructor
public class AuthAccessDeniedHandler implements AccessDeniedHandler, AuthenticationFailureHandler {
    private final ObjectMapper objectMapper;

    @Override
    public void handle(
            HttpServletRequest request,
            HttpServletResponse response,
            AccessDeniedException exception) {
        response.setStatus(403);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        try {
            objectMapper.writeValue(response.getOutputStream(), HttpExceptionResponse.builder()
                    .status(403)
                    .timestamp(Instant.now().toEpochMilli())
                    .error(exception.getClass().getSimpleName())
                    .message("Permission denied")
                    .path(request.getRequestURI())
                    .build());
        } catch (IOException ex) {
            log.error("auth access denied handler error: {}", ex.getMessage(), ex);
        }
    }

    @Override
    public void onAuthenticationFailure(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException exception) {
        response.setStatus(403);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        try {
            objectMapper.writeValue(response.getOutputStream(), HttpExceptionResponse.builder()
                    .status(403)
                    .timestamp(Instant.now().toEpochMilli())
                    .error(exception.getClass().getSimpleName())
                    .message("PermissionDenied")
                    .path(request.getRequestURI())
                    .build());
        } catch (IOException ex) {
            log.error("auth authentication failure handler error: {}", ex.getMessage(), ex);
        }
    }
}
