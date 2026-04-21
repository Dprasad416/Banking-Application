package com.banking.exception;

import com.banking.dto.BankingDTO;
import org.springframework.http.*;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(Exceptions.ResourceNotFoundException.class)
    public ResponseEntity<BankingDTO.ApiResponse<Object>> notFound(Exceptions.ResourceNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(BankingDTO.ApiResponse.error(ex.getMessage()));
    }

    @ExceptionHandler(Exceptions.InsufficientFundsException.class)
    public ResponseEntity<BankingDTO.ApiResponse<Object>> insufficientFunds(Exceptions.InsufficientFundsException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(BankingDTO.ApiResponse.error(ex.getMessage()));
    }

    @ExceptionHandler(Exceptions.AccountFrozenException.class)
    public ResponseEntity<BankingDTO.ApiResponse<Object>> frozen(Exceptions.AccountFrozenException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(BankingDTO.ApiResponse.error(ex.getMessage()));
    }

    @ExceptionHandler(Exceptions.DuplicateResourceException.class)
    public ResponseEntity<BankingDTO.ApiResponse<Object>> duplicate(Exceptions.DuplicateResourceException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(BankingDTO.ApiResponse.error(ex.getMessage()));
    }

    @ExceptionHandler(Exceptions.UnauthorizedAccessException.class)
    public ResponseEntity<BankingDTO.ApiResponse<Object>> unauthorized(Exceptions.UnauthorizedAccessException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(BankingDTO.ApiResponse.error(ex.getMessage()));
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<BankingDTO.ApiResponse<Object>> badCreds(BadCredentialsException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(BankingDTO.ApiResponse.error("Invalid username or password"));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<BankingDTO.ApiResponse<Map<String, String>>> validation(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(e -> errors.put(((FieldError) e).getField(), e.getDefaultMessage()));
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(BankingDTO.ApiResponse.<Map<String,String>>builder()
                        .success(false).message("Validation failed").data(errors).build());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<BankingDTO.ApiResponse<Object>> general(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(BankingDTO.ApiResponse.error("Unexpected error: " + ex.getMessage()));
    }
}
