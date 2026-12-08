package com.aibasedcrosswordcreator.crosswordservice.infrastructure.client.aiservice.model;

public record PromptRequestClientRequestDto(String provider, String model, String message) {
}
