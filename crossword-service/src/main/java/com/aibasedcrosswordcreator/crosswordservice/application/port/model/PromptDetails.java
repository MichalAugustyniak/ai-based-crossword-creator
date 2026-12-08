package com.aibasedcrosswordcreator.crosswordservice.application.port.model;

public record PromptDetails(String provider, String model) {
    public PromptDetails {
        if (provider == null || provider.isBlank()) {
            throw new IllegalArgumentException("Provider must be not null or blank");
        }
        if (model == null || model.isBlank()) {
            throw new IllegalArgumentException("Model must be not null or blank");
        }
    }
}
