package com.aibasedcrosswordcreator.configmanagementservice.handler;

import com.aibasedcrosswordcreator.configmanagementservice.exception.NotImplementedException;
import com.aibasedcrosswordcreator.configmanagementservice.exception.PropertyNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(PropertyNotFoundException.class)
    public ProblemDetail notFoundException(Exception ex) {
        log.warn("Not found exception: {}", ex.getMessage());

        var problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problemDetail.setTitle("Not Found");

        return problemDetail;
    }

    @ExceptionHandler(NotImplementedException.class)
    public ProblemDetail notImplementedException(NotImplementedException ex) {
        log.warn("Not implemented exception: {}", ex.getMessage());

        var problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_IMPLEMENTED, ex.getMessage());
        problemDetail.setTitle("Not Implemented");

        return problemDetail;
    }
}
