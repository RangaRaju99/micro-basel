package com.baseltrack.response;

import java.time.Instant;
import java.util.Map;

/** Stable JSON envelope shared by all business API responses.
 *
 * Module: Regulatory Reporting & Workflow Service
 *
 * Module Owner(s): Sohail, Yuvan, Raju, Lakshmi
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public class ApiResponse<T> {
    private boolean success;
    private String message;
    private String code;
    private T data;
    private Map<String, String> errors;
    private int status;
    private String path;
    private String method;
    private String traceId;
    private Instant timestamp;

    public ApiResponse() { this.timestamp = Instant.now(); }

    public ApiResponse(boolean success, String message, String code, T data,
                       Map<String, String> errors, int status, String path,
                       String method, String traceId) {
        this.success = success;
        this.message = message;
        this.code = code;
        this.data = data;
        this.errors = errors;
        this.status = status;
        this.path = path;
        this.method = method;
        this.traceId = traceId;
        this.timestamp = Instant.now();
    }

    public static <T> ApiResponse<T> ok(String message, String traceId, T data) {
        return new ApiResponse<>(true, message, "OPERATION_COMPLETED", data, null,
                200, null, null, traceId);
    }

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public T getData() { return data; }
    public void setData(T data) { this.data = data; }
    public Map<String, String> getErrors() { return errors; }
    public void setErrors(Map<String, String> errors) { this.errors = errors; }
    public int getStatus() { return status; }
    public void setStatus(int status) { this.status = status; }
    public String getPath() { return path; }
    public void setPath(String path) { this.path = path; }
    public String getMethod() { return method; }
    public void setMethod(String method) { this.method = method; }
    public String getTraceId() { return traceId; }
    public void setTraceId(String traceId) { this.traceId = traceId; }
    public Instant getTimestamp() { return timestamp; }
    public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }
}
