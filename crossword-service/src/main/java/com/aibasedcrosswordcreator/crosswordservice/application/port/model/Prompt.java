package com.aibasedcrosswordcreator.crosswordservice.application.port.model;

public record Prompt(String text, Class<?> responseType) {
    public Prompt {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Prompt text must be not null or blank");
        }
    }
}
