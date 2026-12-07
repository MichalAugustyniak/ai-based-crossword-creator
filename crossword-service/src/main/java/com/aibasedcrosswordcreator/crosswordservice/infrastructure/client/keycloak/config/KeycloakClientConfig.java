package com.aibasedcrosswordcreator.crosswordservice.infrastructure.client.keycloak.config;

import com.aibasedcrosswordcreator.crosswordservice.infrastructure.client.keycloak.api.KeycloakApi;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class KeycloakClientConfig {
    @Bean
    public KeycloakApi keycloakApi(
            @Value("${keycloak.realm.client.id}") String clientId,
            @Value("${keycloak.server.url}") String hostUrl,
            @Value("${keycloak.realm.client.secret}") String clientSecret,
            @Value("${keycloak.admin.username}") String username,
            @Value("${keycloak.admin.password}") String password,
            @Value("${keycloak.realm.name}") String realmName
    ) {
        return new KeycloakApi(clientId, clientSecret, hostUrl, username, password, realmName);
    }
}
