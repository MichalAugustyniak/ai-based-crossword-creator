package com.aibasedcrosswordcreator.crosswordservice.handler;

import com.aibasedcrosswordcreator.crosswordservice.exception.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class ApiExceptionHandler {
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

    @ExceptionHandler(ServerException.class)
    public ProblemDetail serverException(ServerException ex) {
        log.warn("Sever exception: {}", ex.getMessage());

        var problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage());
        problemDetail.setTitle("Server Exception");

        return problemDetail;
    }

    @ExceptionHandler(RegistryException.class)
    public ProblemDetail registryException(RegistryException ex) {
        log.warn("Registry Exception: {}", ex.getMessage());

        var problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        problemDetail.setTitle("Registry Exception");

        return problemDetail;
    }
}
