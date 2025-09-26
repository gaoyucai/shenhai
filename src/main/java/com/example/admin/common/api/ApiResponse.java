// common/api/ApiResponse.java
package com.example.admin.common.api;

import java.time.OffsetDateTime;

public class ApiResponse<T> {
    public boolean success;
    public String message;
    public T data;
    public ErrorInfo error;
    public String timestamp;

    public static class ErrorInfo {
        public String code;
        public String message;
        public Object details;
        public ErrorInfo(){}
        public ErrorInfo(String code, String message){ this.code=code; this.message=message; }
        public ErrorInfo(String code, String message, Object details){ this.code=code; this.message=message; this.details=details; }
    }

    public static <T> ApiResponse<T> ok(T data){
        ApiResponse<T> r = new ApiResponse<>();
        r.success = true;
        r.data = data;
        r.message = "OK";
        r.timestamp = OffsetDateTime.now().toString();
        return r;
    }

    public static <T> ApiResponse<T> ok(T data, String message){
        ApiResponse<T> r = new ApiResponse<>();
        r.success = true;
        r.data = data;
        r.message = message;
        r.timestamp = OffsetDateTime.now().toString();
        return r;
    }

    public static <T> ApiResponse<T> fail(String msg){
        ApiResponse<T> r = new ApiResponse<>();
        r.success = false;
        r.message = msg;
        r.error = new ErrorInfo("BAD_REQUEST", msg);
        r.timestamp = OffsetDateTime.now().toString();
        return r;
    }

    public static <T> ApiResponse<T> fail(String code, String msg, Object details){
        ApiResponse<T> r = new ApiResponse<>();
        r.success = false;
        r.message = msg;
        r.error = new ErrorInfo(code, msg, details);
        r.timestamp = OffsetDateTime.now().toString();
        return r;
    }
}