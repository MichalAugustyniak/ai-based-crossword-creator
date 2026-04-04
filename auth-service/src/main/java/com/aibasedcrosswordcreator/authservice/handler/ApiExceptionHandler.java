package com.aibasedcrosswordcreator.authservice.handler;

import com.aibasedcrosswordcreator.authservice.exception.ApiClientException;
import com.aibasedcrosswordcreator.authservice.exception.ApiServerException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(ApiServerException.class)
    public ProblemDetail serverException(ApiServerException ex) {
        log.warn("External API server-side error: {}", ex.getMessage());

        var problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage());
        problemDetail.setTitle("Server Error");

        return problemDetail;
    }

    @ExceptionHandler(ApiClientException.class)
    public ProblemDetail clientError(ApiClientException ex) {
        log.warn("External API client-side error: {}", ex.getMessage());

        var problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, ex.getMessage());
        problemDetail.setTitle("Server Error");

        return problemDetail;
    }
}
