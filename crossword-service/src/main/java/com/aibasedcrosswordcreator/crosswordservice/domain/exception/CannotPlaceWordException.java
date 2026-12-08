package com.aibasedcrosswordcreator.crosswordservice.domain.exception;

import lombok.NoArgsConstructor;

@NoArgsConstructor
public class CannotPlaceWordException extends RuntimeException {
    public CannotPlaceWordException(String message) {
        super(message);
    }
}
