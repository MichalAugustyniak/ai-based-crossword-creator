package com.aibasedcrosswordcreator.crosswordservice.exception;

public class CrosswordNotFoundException extends RuntimeException {
    public CrosswordNotFoundException(String message) {
        super(message);
    }
}
