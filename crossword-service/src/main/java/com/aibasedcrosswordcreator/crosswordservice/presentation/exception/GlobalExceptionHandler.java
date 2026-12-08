package com.aibasedcrosswordcreator.crosswordservice.presentation.exception;

import com.aibasedcrosswordcreator.crosswordservice.application.exception.AiException;
import com.aibasedcrosswordcreator.crosswordservice.domain.exception.*;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler({
            CrosswordNotFoundException.class,
            ThemeNotFoundException.class,
            LanguageNotFoundException.class,
            ProviderNotFoundException.class,
            ModelNotFoundException.class
    })
    public ProblemDetail notFoundException(Exception ex) {
        log.warn("Not found exception: {}", ex.getMessage());

        var problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problemDetail.setTitle("Not Found Exception");

        return problemDetail;
    }

    @ExceptionHandler(AiException.class)
    public ProblemDetail aiException(AiException ex) {
        log.warn("AI exception: {}", ex.getMessage());

        var problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage());
        problemDetail.setTitle("AI Exception");

        return problemDetail;
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<Void> handleConstraintViolationException() {
        return ResponseEntity.badRequest().build();
    }
}
