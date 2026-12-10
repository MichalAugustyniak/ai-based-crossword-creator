package com.aibasedcrosswordcreator.starter.security;

import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.JwtClaimNames;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.util.Optional;

public class SecurityContextCurrentUserIdRetriever {

    public Optional<String> retrieve() {
        String id = null;
        SecurityContext securityContext = SecurityContextHolder.getContext();
        try {
            JwtAuthenticationToken token = (JwtAuthenticationToken) securityContext.getAuthentication();
            if (token == null) {
                return Optional.empty();
            }
            if (token.isAuthenticated()) {
                id = (String) token.getTokenAttributes().get(JwtClaimNames.SUB);
            }
        } catch (ClassCastException _) {

        }
        return Optional.ofNullable(id);
    }
}
