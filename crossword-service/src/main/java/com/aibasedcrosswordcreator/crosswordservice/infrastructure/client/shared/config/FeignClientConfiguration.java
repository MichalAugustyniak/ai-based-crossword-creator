package com.aibasedcrosswordcreator.crosswordservice.infrastructure.client.shared.config;

import feign.RequestInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpHeaders;
import org.springframework.security.oauth2.client.OAuth2AuthorizeRequest;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager;

public class FeignClientConfiguration {
    @Bean
    public RequestInterceptor requestInterceptor(
            OAuth2AuthorizedClientManager manager) {

        return requestTemplate -> {
            OAuth2AuthorizeRequest request =
                    OAuth2AuthorizeRequest
                            .withClientRegistrationId("keycloak")
                            .principal("crossword-service")
                            .build();

            OAuth2AuthorizedClient client =
                    manager.authorize(request);

            assert client != null;
            requestTemplate.header(
                    HttpHeaders.AUTHORIZATION,
                    "Bearer " + client.getAccessToken().getTokenValue()
            );
        };
    }
}
