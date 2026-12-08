package com.aibasedcrosswordcreator.crosswordservice.domain.exception;

public class ProviderNotFoundException extends RuntimeException {
    public ProviderNotFoundException(String message) {
        super(message);
    }
}
