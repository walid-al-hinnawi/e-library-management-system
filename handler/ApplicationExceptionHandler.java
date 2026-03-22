package com.testingSecurity.beCareful.handler;


import com.testingSecurity.beCareful.exception.BusinessException;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.CredentialsExpiredException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;


import java.util.ArrayList;
import java.util.List;

import static com.testingSecurity.beCareful.exception.ErrorCode.*;
import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@RestControllerAdvice
@RequiredArgsConstructor
@Slf4j
public class ApplicationExceptionHandler {
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleException(final BusinessException ex) {

        final ErrorResponse body = ErrorResponse.builder()
                .code(ex.getErrorCode().getCode())
                .message(ex.getMessage())
                .build();
        log.info("BusinessException: {}", ex.getMessage());
        log.debug(ex.getMessage(), ex);


        return ResponseEntity.status(ex.getErrorCode()
                .getStatus()!= null ? ex.getErrorCode()
                .getStatus() : HttpStatus.BAD_REQUEST)
                .body(body);
    }

    @ExceptionHandler(DisabledException.class)
    public ResponseEntity<ErrorResponse> handleException(final DisabledException ex) {
        final ErrorResponse body = ErrorResponse.builder()
                .code(ERROR_USER_DISABLED.getCode())
                .message(ERROR_USER_DISABLED.getDefaultMessage())
                .build();
        return  ResponseEntity.status(ERROR_USER_DISABLED.getStatus())
                .body(body);

    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleException(final BadCredentialsException ex) {
        log.debug(ex.getMessage(), ex);

        final ErrorResponse response = ErrorResponse.builder()
                .code(BAD_CREDENTIALS.getCode())
                .message(BAD_CREDENTIALS.getDefaultMessage())
                .build();

        return ResponseEntity.status(BAD_CREDENTIALS.getStatus())
                .body(response);

    }

    @ExceptionHandler(UsernameNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleException(final UsernameNotFoundException ex) {
        log.debug(ex.getMessage(), ex);

        final ErrorResponse response = ErrorResponse.builder()
                .code(USER_NAME_NOT_FOUND.getCode())
                .message(USER_NAME_NOT_FOUND.getDefaultMessage())
                .build();

        return new ResponseEntity<>(response, NOT_FOUND);
    }
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleException ( final Exception ex){
        log.error(ex.getMessage(), ex);

        final ErrorResponse response = ErrorResponse.builder()
                .code(INTERNAL_EXCEPTION.getCode())
                .message(INTERNAL_EXCEPTION.getDefaultMessage())
                .build();

        return ResponseEntity.status(INTERNAL_EXCEPTION.getStatus())
                .body(response);
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleException( final EntityNotFoundException ex){
        log.debug(ex.getMessage(), ex);

        final ErrorResponse response = ErrorResponse.builder()
                .code("ENTITY_NOT_FOUND.getCode")
                .message(ex.getMessage())
                .build();
        return new ResponseEntity<>(response, NOT_FOUND);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleException( final MethodArgumentNotValidException ex){
        final List<ErrorResponse.validationError> errors = new ArrayList<>();
        ex.getBindingResult()
                .getAllErrors()
                .forEach(error-> {
                    final  String fieldName = ((FieldError)error).getField();
                    final String errorCode = error.getDefaultMessage();
                    errors.add(ErrorResponse.validationError.builder()
                            .field(fieldName)
                            .code(errorCode)
                            .message(errorCode)
                            .build());
                });
                    final ErrorResponse errorResponse = ErrorResponse.builder()
                            .validationErrors(errors)
                            .build();
                    return ResponseEntity.status(BAD_REQUEST).body(errorResponse);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponse> handleException(final AuthenticationException ex) {
        final ErrorResponse response = ErrorResponse.builder()
                .code(BAD_CREDENTIALS.getCode())
                .message(BAD_CREDENTIALS.getDefaultMessage())
                .build();
        return ResponseEntity.status(BAD_CREDENTIALS.getStatus()).body(response);
    }

    @ExceptionHandler(CredentialsExpiredException.class)
    public ResponseEntity<ErrorResponse> handleException(final CredentialsExpiredException ex) {
        final ErrorResponse response = ErrorResponse.builder()
                .code("CREDENTIALS_EXPIRED")
                .message("Account credentials expired")
                .build();
        return ResponseEntity.status(BAD_REQUEST).body(response);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleException(final IllegalArgumentException ex) {
        final ErrorResponse response = ErrorResponse.builder()
                .code("BAD_REQUEST")
                .message(ex.getMessage())
                .build();
        return ResponseEntity.status(BAD_REQUEST).body(response);
    }

    @ExceptionHandler(SecurityException.class)
    public ResponseEntity<ErrorResponse> handleException(final SecurityException ex) {
        final ErrorResponse response = ErrorResponse.builder()
                .code("FORBIDDEN")
                .message(ex.getMessage())
                .build();
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErrorResponse> handleException(final IllegalStateException ex) {
        final ErrorResponse response = ErrorResponse.builder()
                .code("BAD_REQUEST")
                .message(ex.getMessage())
                .build();
        return ResponseEntity.status(BAD_REQUEST).body(response);
    }

}
