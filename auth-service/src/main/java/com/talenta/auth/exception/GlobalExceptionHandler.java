package com.talenta.auth.exception;

import com.talenta.auth.dto.response.ApplicationResponse;
import com.talenta.auth.dto.response.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ApplicationResponse<List<ErrorResponse>>> handleNotFoundException(NotFoundException e) {
        ErrorResponse errorResponse = new ErrorResponse(e.getMessage(), Instant.now(), HttpStatus.NOT_FOUND.value());
        ApplicationResponse<List<ErrorResponse>> applicationResponse = new ApplicationResponse<>(List.of(errorResponse));
        return new ResponseEntity<>(applicationResponse, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(AlreadyExistException.class)
    public ResponseEntity<ApplicationResponse<List<ErrorResponse>>> handleAlreadyExistException(AlreadyExistException e) {
        ErrorResponse errorResponse = new ErrorResponse(e.getMessage(), Instant.now(), HttpStatus.CONFLICT.value());
        ApplicationResponse<List<ErrorResponse>> applicationResponse = new ApplicationResponse<>(List.of(errorResponse));
        return new ResponseEntity<>(applicationResponse, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApplicationResponse<List<ErrorResponse>>> handleAuthenticationException(AuthenticationException e) {
        ErrorResponse errorResponse = new ErrorResponse(e.getMessage(), Instant.now(), HttpStatus.UNAUTHORIZED.value());
        ApplicationResponse<List<ErrorResponse>> applicationResponse = new ApplicationResponse<>(List.of(errorResponse));
        return new ResponseEntity<>(applicationResponse, HttpStatus.UNAUTHORIZED);
    }

    @ExceptionHandler(ForbiddenException.class)
    public ResponseEntity<ApplicationResponse<List<ErrorResponse>>> handleForbiddenException(ForbiddenException e) {
        ErrorResponse errorResponse = new ErrorResponse(e.getMessage(), Instant.now(), HttpStatus.FORBIDDEN.value());
        ApplicationResponse<List<ErrorResponse>> applicationResponse = new ApplicationResponse<>(List.of(errorResponse));
        return new ResponseEntity<>(applicationResponse, HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ApplicationResponse<List<ErrorResponse>>> handleRuntimeException(RuntimeException e) {
        ErrorResponse errorResponse = new ErrorResponse(e.getMessage(), Instant.now(), HttpStatus.INTERNAL_SERVER_ERROR.value());
        ApplicationResponse<List<ErrorResponse>> applicationResponse = new ApplicationResponse<>(List.of(errorResponse));
        return new ResponseEntity<>(applicationResponse, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationException(MethodArgumentNotValidException e) {
        Map<String, String> errors = new HashMap<>();
        e.getBindingResult()
                .getFieldErrors()
                .forEach(error -> errors.put(error.getField(), error.getDefaultMessage()));
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errors);
    }
}
