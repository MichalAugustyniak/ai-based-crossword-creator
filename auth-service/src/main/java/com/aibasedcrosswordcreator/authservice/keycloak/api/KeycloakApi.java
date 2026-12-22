package com.aibasedcrosswordcreator.authservice.keycloak.api;

import com.aibasedcrosswordcreator.authservice.keycloak.dto.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class KeycloakApi {
    private final String clientId;
    private final String clientSecret;
    private final String hostUrl;

    public KeycloakApi(
            @Value("${keycloak.realm.client.id}") String clientId,
            @Value("${keycloak.realm.client.secret}") String clientSecret,
            @Value("${keycloak.server.url}") String serverUrl) {
        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.hostUrl = serverUrl;
    }

    public Token getUserAccessToken(String username, String password) {
        WebClient webClient = WebClient.create(hostUrl);
        MultiValueMap<String, String> map = new LinkedMultiValueMap<>();
        map.add("client_id", clientId);
        map.add("client_secret", clientSecret);
        map.add("grant_type", "password");
        map.add("password", password);
        map.add("username", username);
        map.add("scope", "openid");
        return webClient.post()
                .uri("/realms/app/protocol/openid-connect/token")
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .bodyValue(map)
                .retrieve()
                .bodyToMono(Token.class)
                .block();
    }
}
