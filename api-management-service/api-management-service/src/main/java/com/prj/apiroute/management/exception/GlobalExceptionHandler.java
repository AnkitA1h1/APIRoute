package com.prj.apiroute.management.exception;

import com.prj.apiroute.management.dto.responseDto.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ErrorResponse> handleApiException(ApiException exception){
        return response(exception.getHttpStatus(),exception.getMessage(),null);
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleMethodArgumentNotValidException(MethodArgumentNotValidException exception){
        Map<String,String> errors = new LinkedHashMap<>();

        exception.getBindingResult().getFieldErrors().forEach(error ->
                errors.put(error.getField(),error.getDefaultMessage()));

        return response(HttpStatus.BAD_REQUEST,"Request validation failed",errors);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleException(Exception exception){
        return  response(HttpStatus.INTERNAL_SERVER_ERROR,"Internal Server Error",null);
    }

    public ResponseEntity<ErrorResponse> response(HttpStatus status, String message, Map<String, String> errors){
        ErrorResponse body = new ErrorResponse(status.value(),message,errors, LocalDateTime.now());
        return ResponseEntity.status(status).body(body);
    }
}
