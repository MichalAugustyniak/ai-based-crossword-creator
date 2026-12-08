package com.aibasedcrosswordcreator.crosswordservice.infrastructure.security;

import com.aibasedcrosswordcreator.crosswordservice.application.port.CurrentUserIdRetriever;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.JwtClaimNames;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class SecurityContextCurrentUserIdRetriever implements CurrentUserIdRetriever {
    @Override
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
        } catch (ClassCastException ignored) {

        }
        return Optional.ofNullable(id);
    }
}
