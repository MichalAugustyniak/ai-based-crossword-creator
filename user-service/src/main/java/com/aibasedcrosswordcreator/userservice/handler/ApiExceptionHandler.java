package com.aibasedcrosswordcreator.userservice.handler;

import com.aibasedcrosswordcreator.userservice.exception.NotImplementedException;
import com.aibasedcrosswordcreator.userservice.exception.UserNotFoundException;
import com.fasterxml.jackson.core.JsonProcessingException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(UserNotFoundException.class)
    public ProblemDetail userNotFoundException(UserNotFoundException ex) {
        log.warn("User not found exception: {}", ex.getMessage());

        var problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problemDetail.setTitle("User Not Found");

        return problemDetail;
    }

    @ExceptionHandler(NotImplementedException.class)
    public ProblemDetail notImplementedException(NotImplementedException ex) {
        log.warn("Not implemented exception: {}", ex.getMessage());

        var problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_IMPLEMENTED, ex.getMessage());
        problemDetail.setTitle("Not Implemented");

        return problemDetail;
    }

    @ExceptionHandler(JsonProcessingException.class)
    public ProblemDetail jsonProcessingException(JsonProcessingException ex) {
        log.warn("JSON processing error: {}", ex.getMessage());

        var problemDetail = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR, "Server-side JSON processing error");
        problemDetail.setTitle("Server Error");

        return problemDetail;
    }
}
