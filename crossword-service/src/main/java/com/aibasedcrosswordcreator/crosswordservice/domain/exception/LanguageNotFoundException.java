package com.aibasedcrosswordcreator.crosswordservice.domain.exception;

public class LanguageNotFoundException extends RuntimeException {
    public LanguageNotFoundException(String message) {
        super(message);
    }
}
