package com.aibasedcrosswordcreator.crosswordservice.infrastructure.security;

import com.aibasedcrosswordcreator.crosswordservice.application.port.CurrentUserIdRetriever;
import com.aibasedcrosswordcreator.starter.security.SecurityContextCurrentUserIdRetriever;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class DefaultSecurityContextCurrentUserIdRetriever implements CurrentUserIdRetriever {
    private final SecurityContextCurrentUserIdRetriever securityContextCurrentUserIdRetriever =
            new SecurityContextCurrentUserIdRetriever();

    @Override
    public Optional<String> retrieve() {
        return securityContextCurrentUserIdRetriever.retrieve();
    }
}
