package com.baseltrack.exception;

import com.baseltrack.response.ApiResponse;
import com.baseltrack.util.ResponseUtil;
import lombok.extern.slf4j.Slf4j;
import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Represents or handles global exception failures.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Provides a consistent error type or response for the owning service.
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> notFound(ResourceNotFoundException e) {
        return error(e.getMessage(), "RESOURCE_NOT_FOUND", HttpStatus.NOT_FOUND, null);
    }
    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ApiResponse<Void>> duplicate(DuplicateResourceException e) {
        return error(e.getMessage(), "DUPLICATE_RESOURCE", HttpStatus.CONFLICT, null);
    }
    @ExceptionHandler({InvalidRequestException.class, IllegalArgumentException.class})
    public ResponseEntity<ApiResponse<Void>> invalid(IllegalArgumentException e) {
        return error(e.getMessage(), "INVALID_REQUEST", HttpStatus.BAD_REQUEST, null);
    }
    @ExceptionHandler(InvalidStateException.class)
    public ResponseEntity<ApiResponse<Void>> invalidState(InvalidStateException e) {
        return error(e.getMessage(), "INVALID_STATE", HttpStatus.CONFLICT, null);
    }
    @ExceptionHandler(DataConflictException.class)
    public ResponseEntity<ApiResponse<Void>> conflict(DataConflictException e) {
        return error(e.getMessage(), "DATA_CONFLICT", HttpStatus.CONFLICT, null);
    }
    @ExceptionHandler(BankAccessDeniedException.class)
    public ResponseEntity<ApiResponse<Void>> bankDenied(BankAccessDeniedException e) {
        return error(e.getMessage(), "BANK_ACCESS_DENIED", HttpStatus.FORBIDDEN, null);
    }
    @ExceptionHandler(DownstreamServiceException.class)
    public ResponseEntity<ApiResponse<Void>> downstream(DownstreamServiceException e) {
        return error("Required service is temporarily unavailable", "SERVICE_UNAVAILABLE",
                HttpStatus.SERVICE_UNAVAILABLE, null);
    }
    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<ApiResponse<Void>> invalidCredentials(InvalidCredentialsException e){return error("Invalid username or password","INVALID_CREDENTIALS",HttpStatus.UNAUTHORIZED,null);}
    @ExceptionHandler(AccountLockedException.class)
    public ResponseEntity<ApiResponse<Void>> locked(AccountLockedException e){return error(e.getMessage(),"ACCOUNT_LOCKED",HttpStatus.LOCKED,null);}
    @ExceptionHandler(AccountDisabledException.class)
    public ResponseEntity<ApiResponse<Void>> disabled(AccountDisabledException e){return error(e.getMessage(),"ACCOUNT_DISABLED",HttpStatus.UNAUTHORIZED,null);}
    @ExceptionHandler({SessionExpiredException.class,SessionRevokedException.class})
    public ResponseEntity<ApiResponse<Void>> session(RuntimeException e){return error(e.getMessage(),"SESSION_EXPIRED",HttpStatus.UNAUTHORIZED,null);}
    @ExceptionHandler(InvalidRefreshTokenException.class)
    public ResponseEntity<ApiResponse<Void>> refresh(InvalidRefreshTokenException e){return error(e.getMessage(),"INVALID_REFRESH_TOKEN",HttpStatus.UNAUTHORIZED,null);}
    @ExceptionHandler(InvalidResetTokenException.class)
    public ResponseEntity<ApiResponse<Void>> reset(InvalidResetTokenException e){return error(e.getMessage(),"INVALID_RESET_TOKEN",HttpStatus.BAD_REQUEST,null);}
    @ExceptionHandler({InvalidPasswordException.class,PasswordPolicyViolationException.class})
    public ResponseEntity<ApiResponse<Void>> password(RuntimeException e){return error(e.getMessage(),"PASSWORD_POLICY_VIOLATION",HttpStatus.BAD_REQUEST,null);}
    @ExceptionHandler(ServiceUnavailableException.class)
    public ResponseEntity<ApiResponse<Void>> unavailable(ServiceUnavailableException e){return error(e.getMessage(),"SERVICE_UNAVAILABLE",HttpStatus.SERVICE_UNAVAILABLE,null);}
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> validation(MethodArgumentNotValidException e) {
        return error("Request body validation failed", "VALIDATION_FAILED", HttpStatus.BAD_REQUEST,
                fieldErrors(e.getBindingResult().getFieldErrors()));
    }
    @ExceptionHandler(HandlerMethodValidationException.class)
    public ResponseEntity<ApiResponse<Void>> methodValidation(HandlerMethodValidationException e) {
        Map<String, String> errors = new LinkedHashMap<>();
        e.getParameterValidationResults().forEach(result -> result.getResolvableErrors()
                .forEach(error -> errors.putIfAbsent(
                        result.getMethodParameter().getParameterName(), error.getDefaultMessage())));
        e.getCrossParameterValidationResults().forEach(error ->
                errors.putIfAbsent("_global", error.getDefaultMessage()));
        return error("Request parameter validation failed", "METHOD_VALIDATION_FAILED",
                HttpStatus.BAD_REQUEST, errors);
    }
    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponse<Void>> constraint(ConstraintViolationException e) {
        Map<String, String> errors = new LinkedHashMap<>();
        e.getConstraintViolations().forEach(v -> errors.putIfAbsent(v.getPropertyPath().toString(), v.getMessage()));
        return error("Request constraint validation failed", "CONSTRAINT_VIOLATION",
                HttpStatus.BAD_REQUEST, errors);
    }
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse<Void>> unreadable(HttpMessageNotReadableException e) {
        return error("Invalid or malformed request body", "INVALID_REQUEST_BODY", HttpStatus.BAD_REQUEST, null);
    }
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponse<Void>> typeMismatch(MethodArgumentTypeMismatchException e) {
        return error("Invalid parameter type", "INVALID_PARAMETER_TYPE", HttpStatus.BAD_REQUEST, null);
    }
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiResponse<Void>> missingParameter(MissingServletRequestParameterException e) {
        return error("Required request parameter is missing", "MISSING_REQUEST_PARAMETER",
                HttpStatus.BAD_REQUEST, null);
    }
    @ExceptionHandler(MissingServletRequestPartException.class)
    public ResponseEntity<ApiResponse<Void>> missingPart(MissingServletRequestPartException e) {
        return error("Required request part is missing", "MISSING_REQUEST_PART",
                HttpStatus.BAD_REQUEST, null);
    }
    @ExceptionHandler(MissingRequestHeaderException.class)
    public ResponseEntity<ApiResponse<Void>> missingHeader(MissingRequestHeaderException e) {
        return error("Required request header is missing", "MISSING_REQUEST_HEADER",
                HttpStatus.BAD_REQUEST, null);
    }
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiResponse<Void>> methodNotAllowed(HttpRequestMethodNotSupportedException e) {
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED)
                .header(HttpHeaders.ALLOW, String.join(", ", e.getSupportedMethods()))
                .body(ResponseUtil.<Void>error("HTTP method is not supported", "METHOD_NOT_ALLOWED",
                        HttpStatus.METHOD_NOT_ALLOWED, null).getBody());
    }
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ApiResponse<Void>> mediaType(HttpMediaTypeNotSupportedException e) {
        return error("Unsupported media type", "UNSUPPORTED_MEDIA_TYPE",
                HttpStatus.UNSUPPORTED_MEDIA_TYPE, null);
    }
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiResponse<Void>> noResource(NoResourceFoundException e) {
        return error("Requested resource was not found", "RESOURCE_NOT_FOUND", HttpStatus.NOT_FOUND, null);
    }
    @ExceptionHandler({AuthenticationException.class, org.springframework.security.authentication.BadCredentialsException.class})
    public ResponseEntity<ApiResponse<Void>> authentication(AuthenticationException e) {
        return error("Authentication is required", "AUTHENTICATION_REQUIRED",
                HttpStatus.UNAUTHORIZED, null);
    }
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Void>> denied(AccessDeniedException e) {
        return error("You do not have permission to access this resource", "ACCESS_DENIED",
                HttpStatus.FORBIDDEN, null);
    }
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResponse<Void>> integrity(DataIntegrityViolationException e) {
        return error("The request conflicts with existing data", "DATA_CONFLICT",
                HttpStatus.CONFLICT, null);
    }
    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ResponseEntity<ApiResponse<Void>> optimistic(OptimisticLockingFailureException e) {
        return error("The resource changed concurrently", "DATA_CONFLICT", HttpStatus.CONFLICT, null);
    }
    @ExceptionHandler(DataAccessResourceFailureException.class)
    public ResponseEntity<ApiResponse<Void>> unavailable(DataAccessResourceFailureException e) {
        return error("Required data service is temporarily unavailable", "SERVICE_UNAVAILABLE",
                HttpStatus.SERVICE_UNAVAILABLE, null);
    }
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> unexpected(Exception e) {
        log.error("UNEXPECTED_FAILURE", e);
        return error("Something went wrong. Please try again later.", "INTERNAL_SERVER_ERROR",
                HttpStatus.INTERNAL_SERVER_ERROR, null);
    }

    private static Map<String, String> fieldErrors(java.util.List<org.springframework.validation.FieldError> errors) {
        Map<String, String> result = new LinkedHashMap<>();
        errors.forEach(error -> result.putIfAbsent(error.getField(), error.getDefaultMessage()));
        return result;
    }

    private ResponseEntity<ApiResponse<Void>> error(String message, String code,
            HttpStatus status, Map<String, String> errors) {
        if (status == HttpStatus.UNAUTHORIZED || status == HttpStatus.FORBIDDEN
                || status == HttpStatus.CONFLICT) {
            log.warn("REQUEST_REJECTED code={} status={}", code, status.value());
        } else if (status.is4xxClientError()) {
            log.debug("REQUEST_REJECTED code={} status={}", code, status.value());
        }
        return ResponseUtil.error(message, code, status, errors);
    }
}
