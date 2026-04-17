package com.hades.whitelabel.exception.handler;

import com.hades.whitelabel.dto.response.HttpExceptionResponse;
import com.hades.whitelabel.exception.MessageException;
import com.hades.whitelabel.exception.base.BusinessException;
import com.hades.whitelabel.exception.permission.PermissionException;
import com.mongodb.MongoException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.util.ObjectUtils;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.NoHandlerFoundException;
import tools.jackson.databind.exc.InvalidFormatException;
import tools.jackson.databind.exc.MismatchedInputException;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestControllerAdvice
@RequiredArgsConstructor
public class GlobalExceptionHandler {

//    protected final LocalizationUtil localizationUtil;

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<?> handleBusinessException(BusinessException ex, WebRequest request) {
        if (ex.getStatus().equals(HttpStatus.INTERNAL_SERVER_ERROR))
            log.error("Internal server error: {}", ex.getMessage(), ex);

        return buildResponse(
                ex,
                ex.getMessage(),
                ex.getStatus(),
                request);
    }

    @ExceptionHandler({MessageException.class})
    protected ResponseEntity<?> handleMessageException(Exception ex, WebRequest request) {
        return buildResponse(
                ex,
                ObjectUtils.isEmpty(ex.getMessage())
                        ? "Bad request."
                        : ex.getMessage(),
                HttpStatus.BAD_REQUEST,
                request);
    }

    @ExceptionHandler({MongoException.class})
    protected ResponseEntity<?> handleMongoException(Exception ex, WebRequest request) {
        log.error("mongo exception error : {}", ex.getMessage(), ex);
        return buildResponse(
                ex,
                "Error database.",
                HttpStatus.INTERNAL_SERVER_ERROR,
                request);
    }

    @ExceptionHandler({
            java.nio.file.AccessDeniedException.class,
            PermissionException.class
    })
    protected ResponseEntity<?> handleResourceException(Exception ex, WebRequest request) {
        return buildResponse(
                ex,
                ObjectUtils.isEmpty(ex.getMessage())
                        ? "Internal server error."
                        : ex.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                request);
    }

    @ExceptionHandler({
            IllegalArgumentException.class,
            MismatchedInputException.class
    })
    protected ResponseEntity<?> handleAllRequestBodyError(Exception ex, WebRequest request) {
        log.error("request body error : {}", ex.getMessage(), ex);
        return buildResponse(
                ex,
                "Error bad request.",
                HttpStatus.BAD_REQUEST,
                request);
    }

    @ExceptionHandler({HttpRequestMethodNotSupportedException.class})
    protected ResponseEntity<?> handleMethodNotSupported(Exception ex, WebRequest request) {
        return buildResponse(
                ex,
                ex.getMessage(),
                HttpStatus.METHOD_NOT_ALLOWED,
                request);
    }

    @ExceptionHandler({MethodArgumentNotValidException.class})
    protected ResponseEntity<?> handleMethodArgumentNotValid(MethodArgumentNotValidException ex, WebRequest request) {
        Map<String, String> errorMap = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error -> {
            errorMap.put(error.getField(), error.getDefaultMessage());
        });

        log.error("method argument not valid error : {}", ex.getMessage(), ex);
        return buildResponse(
                ex,
                errorMap.toString(),
                HttpStatus.BAD_REQUEST,
                request);
    }

    @ExceptionHandler({HttpMessageNotReadableException.class})
    protected ResponseEntity<?> handleHttpMessageNotReadableException(
            HttpMessageNotReadableException exception, WebRequest request) {
        String errorDetails = "Message converter error: " + exception.getMessage();
        if (exception.getCause() instanceof InvalidFormatException ifx) {
            if (ifx.getTargetType() != null && ifx.getTargetType().isEnum()) {
                errorDetails = String.format(
                        "Invalid enum value: '%s' for the field: '%s'. The value must be one of: %s.",
                        ifx.getValue(),
                        ifx.getPath().getLast().getDescription(),
                        Arrays.toString(ifx.getTargetType().getEnumConstants()));
            }
        } else {
            errorDetails = "Error bad request.";
        }

        log.error("message not readable error : {}", errorDetails, exception);
        return buildResponse(
                exception,
                errorDetails,
                HttpStatus.BAD_REQUEST,
                request);
    }

    @ExceptionHandler({NoHandlerFoundException.class})
    protected ResponseEntity<?> handleNoHandlerFoundException(Exception ex, WebRequest request) {
        return buildResponse(
                ex,
                ObjectUtils.isEmpty(ex.getMessage())
                        ? "Not found."
                        : ex.getMessage(),
                HttpStatus.NOT_FOUND,
                request);
    }

    @ExceptionHandler({Exception.class})
    protected ResponseEntity<?> handleGenericException(Exception ex, WebRequest request) {
        log.error("unhandled exception: {}", ex.getMessage(), ex);

        if (ex instanceof InterruptedException)
            Thread.currentThread().interrupt();

        return buildResponse(
                ex,
                ObjectUtils.isEmpty(ex.getMessage())
                        ? "Internal server error."
                        : ex.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR,
                request);
    }

    protected ResponseEntity<HttpExceptionResponse> buildResponse(
            Exception exception,
            String message,
            HttpStatus status,
            WebRequest request
    ) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAcceptCharset(List.of(StandardCharsets.UTF_8));
        return new ResponseEntity<>(
                HttpExceptionResponse.builder()
                        .status(status.value())
                        .timestamp(Instant.now().toEpochMilli())
                        .error(exception.getClass().getSimpleName())
                        .message(message != null ? message : exception.getMessage())
                        .path(request.getContextPath())
                        .build(),
                headers,
                status);
    }
}
