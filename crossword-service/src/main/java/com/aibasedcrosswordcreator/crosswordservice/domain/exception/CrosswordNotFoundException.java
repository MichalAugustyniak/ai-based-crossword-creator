package com.aibasedcrosswordcreator.crosswordservice.domain.exception;

public class CrosswordNotFoundException extends RuntimeException {
    public CrosswordNotFoundException(String message) {
        super(message);
    }
}
