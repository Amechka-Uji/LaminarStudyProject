package org.example.laminartest.exceptionHandler;

import org.example.laminartest.dataTransferObjects.laminarErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class globalExceptionHandler {

    @ExceptionHandler(laminarViolationException.class)
    public ResponseEntity<laminarErrorResponse> handleLaminarViolation(laminarViolationException ex) {
        laminarErrorResponse response = new laminarErrorResponse(
                ex.getMessage(),
                ex.getConflictingSetId(),
                ex.getMissingSets()
        );
        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, String>> handleRuntimeException(RuntimeException ex) {
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(Map.of("error", ex.getMessage()));
    }
}