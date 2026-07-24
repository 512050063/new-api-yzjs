package com.newapi.yzjs.exception;

import com.newapi.yzjs.common.ErrorDetail;
import com.newapi.yzjs.common.Result;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import com.newapi.exception.BusinessException;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.LocalDateTime;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @Value("${spring.profiles.active:prod}")
    private String activeProfile;

    @ExceptionHandler(JwtAuthenticationException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public Result<ErrorDetail> handleJwtAuthenticationException(JwtAuthenticationException e, WebRequest request) {
        log.error("JwtAuthenticationException - Code: {}, Message: {}", e.getCode(), e.getMessage());
        ErrorDetail errorDetail = buildErrorDetail(e, request, true);
        return Result.error(e.getCode(), e.getMessage(), errorDetail);
    }

    @ExceptionHandler(BusinessException.class)
    @ResponseStatus(HttpStatus.OK)
    public Result<ErrorDetail> handleBusinessException(BusinessException e, WebRequest request) {
        log.error("BusinessException - Code: {}, Message: {}", e.getCode(), e.getMessage());
        ErrorDetail errorDetail = buildErrorDetail(e, request, true);
        return Result.error(e.getCode(), e.getMessage(), errorDetail);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<ErrorDetail> handleValidationException(MethodArgumentNotValidException e, WebRequest request) {
        String message = e.getBindingResult().getFieldError() != null 
            ? e.getBindingResult().getFieldError().getDefaultMessage() 
            : "Validation failed";
        log.error("ValidationException: {}", message, e);
        ErrorDetail errorDetail = buildErrorDetail(e, request, true);
        errorDetail.setMessage(message);
        return Result.error(400, message, errorDetail);
    }

    @ExceptionHandler(BindException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<ErrorDetail> handleBindException(BindException e, WebRequest request) {
        String message = e.getFieldError() != null 
            ? e.getFieldError().getDefaultMessage() 
            : "Bind failed";
        log.error("BindException: {}", message, e);
        ErrorDetail errorDetail = buildErrorDetail(e, request, true);
        errorDetail.setMessage(message);
        return Result.error(400, message, errorDetail);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<ErrorDetail> handleMethodArgumentTypeMismatch(
            MethodArgumentTypeMismatchException e,
            WebRequest request
    ) {
        String requiredType = e.getRequiredType() == null
                ? "the expected type"
                : e.getRequiredType().getSimpleName();
        String message = "Invalid value for request parameter '" + e.getName()
                + "', expected " + requiredType;
        log.warn("Request parameter type mismatch: parameter={}, expectedType={}",
                e.getName(), requiredType);
        ErrorDetail errorDetail = buildErrorDetail(e, request, true);
        errorDetail.setMessage(message);
        return Result.error(400, message, errorDetail);
    }

    @ExceptionHandler(BadCredentialsException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public Result<ErrorDetail> handleBadCredentialsException(BadCredentialsException e, WebRequest request) {
        log.error("BadCredentialsException: {}", e.getMessage(), e);
        ErrorDetail errorDetail = buildErrorDetail(e, request, true);
        return Result.error(401, "Invalid credentials", errorDetail);
    }

    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public Result<ErrorDetail> handleAccessDeniedException(AccessDeniedException e, WebRequest request) {
        log.error("AccessDeniedException: {}", e.getMessage(), e);
        ErrorDetail errorDetail = buildErrorDetail(e, request, true);
        return Result.error(403, "Access denied", errorDetail);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Result<ErrorDetail> handleIllegalArgumentException(IllegalArgumentException e, WebRequest request) {
        log.error("IllegalArgumentException: {}", e.getMessage(), e);
        ErrorDetail errorDetail = buildErrorDetail(e, request, true);
        return Result.error(400, e.getMessage(), errorDetail);
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Result<ErrorDetail> handleException(Exception e, WebRequest request) {
        log.error("Exception: ", e);
        ErrorDetail errorDetail = buildErrorDetail(e, request, false);
        return Result.error(500, "Internal server error", errorDetail);
    }

    private ErrorDetail buildErrorDetail(Exception e, WebRequest request, boolean includeStackTrace) {
        String requestUri = request.getDescription(false);
        String path = requestUri.startsWith("uri=") ? requestUri.substring(4) : requestUri;
        
        ErrorDetail.ErrorDetailBuilder builder = ErrorDetail.builder()
                .timestamp(LocalDateTime.now())
                .path(path)
                .method(request.getHeader("X-HTTP-Method-Override") != null 
                    ? request.getHeader("X-HTTP-Method-Override") 
                    : request.getDescription(false).split(";")[0])
                .exception(e.getClass().getSimpleName())
                .message(e.getMessage());

        if (includeStackTrace && !"prod".equals(activeProfile)) {
            builder.stackTrace(getStackTrace(e));
        }

        return builder.build();
    }

    private String getStackTrace(Exception e) {
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        e.printStackTrace(pw);
        String stackTrace = sw.toString();
        if (stackTrace.length() > 2000) {
            stackTrace = stackTrace.substring(0, 2000) + "\n... (truncated)";
        }
        return stackTrace;
    }
}
