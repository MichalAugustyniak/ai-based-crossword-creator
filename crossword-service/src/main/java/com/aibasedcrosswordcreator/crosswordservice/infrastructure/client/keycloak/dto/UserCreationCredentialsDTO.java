package com.aibasedcrosswordcreator.crosswordservice.infrastructure.client.keycloak.dto;

public record UserCreationCredentialsDTO(
        String type,
        String value,
        boolean temporary
) {
}
