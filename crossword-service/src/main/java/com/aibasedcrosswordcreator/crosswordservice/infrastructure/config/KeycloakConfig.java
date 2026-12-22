package com.aibasedcrosswordcreator.crosswordservice.infrastructure.config;

import org.keycloak.OAuth2Constants;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.KeycloakBuilder;
import org.keycloak.admin.client.resource.RealmResource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class KeycloakConfig {
    @Bean
    public Keycloak keycloak(
            @Value("${keycloak.server.url}") String serverUrl,
            @Value("${keycloak.realm.name}") String realmName,
            @Value("${keycloak.realm.client.id}") String clientId,
            @Value("${keycloak.realm.client.secret}") String clientSecret
    ) {
        return KeycloakBuilder.builder()
                .serverUrl(serverUrl)
                .realm(realmName)
                .clientId(clientId)
                .clientSecret(clientSecret)
                .grantType(OAuth2Constants.CLIENT_CREDENTIALS)
                .build();
    }

    @Bean
    public RealmResource realmResource(Keycloak keycloak, @Value("${keycloak.realm.name}") String realmName) {
        return keycloak.realm(realmName);
    }
}
