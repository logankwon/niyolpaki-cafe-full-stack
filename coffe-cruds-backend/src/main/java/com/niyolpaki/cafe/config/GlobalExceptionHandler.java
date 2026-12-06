package com.niyolpaki.cafe.config;

import com.niyolpaki.cafe.exception.HandledException;
import com.niyolpaki.cafe.utilities.ApiProblems;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(HandledException.class)
    public ResponseEntity<ProblemDetail> handleBusiness(HandledException ex, HttpServletRequest request) {
        log.warn("HandledException {} - {}", ex.getCode(), ex.getMessage());
        return ResponseEntity.badRequest().body(ApiProblems.of(
                HttpStatus.BAD_REQUEST,
                ex.getCode(),
                ex.getMessage(),
                request.getRequestURI()
        ));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .orElse("Solicitud inválida");
        return ResponseEntity.badRequest().body(ApiProblems.of(
                HttpStatus.BAD_REQUEST,
                "VALIDATION",
                message,
                request.getRequestURI()
        ));
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ResponseEntity<ProblemDetail> handleConflict(OptimisticLockingFailureException ex, HttpServletRequest request) {
        log.warn("Conflicto de versión: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT).body(ApiProblems.of(
                HttpStatus.CONFLICT,
                "CONFLICTO_VERSION",
                "El registro cambió. Vuelve a cargarlo.",
                request.getRequestURI()
        ));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ProblemDetail> handleDenied(AccessDeniedException ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiProblems.of(
                HttpStatus.FORBIDDEN,
                "ACCESS_DENIED",
                "Acceso denegado",
                request.getRequestURI()
        ));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ProblemDetail> handleUnexpected(Exception ex, HttpServletRequest request) {
        log.error("Error no controlado", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ApiProblems.of(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "INTERNAL_ERROR",
                "Ocurrió un error inesperado. Intenta de nuevo.",
                request.getRequestURI()
        ));
    }
}
