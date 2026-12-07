package com.aibasedcrosswordcreator.crosswordservice.infrastructure.client.keycloak.dto;

public record KeycloakUserResponse(
        String id,
        long createdTimestamp,
        String username,
        boolean enabled,
        boolean emailVerified,
        String firstName,
        String lastName
) {
}
