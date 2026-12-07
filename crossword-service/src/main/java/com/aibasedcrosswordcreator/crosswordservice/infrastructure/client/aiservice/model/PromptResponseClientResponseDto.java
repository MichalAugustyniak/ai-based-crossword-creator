package com.aibasedcrosswordcreator.crosswordservice.infrastructure.client.aiservice.model;


import com.aibasedcrosswordcreator.crosswordservice.application.port.model.PromptResponse;
import jakarta.validation.constraints.Size;

public record PromptResponseClientResponseDto(
        @Size(min = 5, max = 500)
        String message,
        String provider,
        String model
) {
        public PromptResponse toApplication() {
                return new PromptResponse(message);
        }
}
