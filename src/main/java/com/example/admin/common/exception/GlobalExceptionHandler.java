// common/exception/GlobalExceptionHandler.java
package com.example.admin.common.exception;

import com.example.admin.common.api.ApiResponse;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ApiResponse<?> handleValid(MethodArgumentNotValidException ex){
        String msg = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getField()+": "+e.getDefaultMessage())
                .findFirst().orElse("参数校验失败");
        return ApiResponse.fail(msg);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ApiResponse<?> handleBiz(IllegalArgumentException ex){
        java.util.Map<String,Object> details = new java.util.LinkedHashMap<>();
        details.put("exception", ex.getClass().getName());
        details.put("message", ex.getMessage());
        return ApiResponse.fail("BAD_REQUEST", ex.getMessage(), details);
    }

    @ExceptionHandler(Exception.class)
    public ApiResponse<?> handleSys(Exception ex){
        ex.printStackTrace();
        java.util.Map<String,Object> details = new java.util.LinkedHashMap<>();
        details.put("exception", ex.getClass().getName());
        details.put("message", ex.getMessage());
        return ApiResponse.fail("INTERNAL_ERROR", "系统错误", details);
    }
}