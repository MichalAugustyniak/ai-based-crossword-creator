package com.aibasedcrosswordcreator.crosswordservice.infrastructure.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            Customizer<HttpSecurity> baseHttpSecurityCustomizer
    ) {
        baseHttpSecurityCustomizer.customize(http);

        http.authorizeHttpRequests(auth ->
                auth.requestMatchers("/api/words/generate", "/api/words/save-and-generate-clues", "/api/words/save-with-clues").hasAnyRole("admin")
                        .anyRequest().permitAll()
        );

        return http.build();
    }
}
