package com.aibasedcrosswordcreator.aiservice.handler;

import com.aibasedcrosswordcreator.aiservice.exception.RateLimitException;
import com.aibasedcrosswordcreator.aiservice.exception.RegistryException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(RateLimitException.class)
    public ProblemDetail rateLimitException(RateLimitException ex) {
        log.warn("Rate limit error: {}", ex.getMessage());

        var problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "Server error");
        problemDetail.setTitle("Server Error");

        return problemDetail;
    }

    @ExceptionHandler(RegistryException.class)
    public ProblemDetail registryException(RegistryException ex) {
        log.warn("Registry exception: {}", ex.getMessage());

        var problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        problemDetail.setTitle("Registry Exception");

        return problemDetail;
    }
}
