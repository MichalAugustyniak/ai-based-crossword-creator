package com.aibasedcrosswordcreator.starter.config;

import com.aibasedcrosswordcreator.starter.security.JwtConverter;
import com.aibasedcrosswordcreator.starter.security.JwtConverterProperties;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;

@AutoConfiguration
@EnableConfigurationProperties(JwtConverterProperties.class)
public class SecurityAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean(JwtConverter.class)
    public JwtConverter jwtConverter(JwtConverterProperties jwtConverterProperties) {
        return new JwtConverter(jwtConverterProperties);
    }

    @Bean
    @ConditionalOnMissingBean(name = "baseHttpSecurityCustomizer")
    public Customizer<HttpSecurity> baseHttpSecurityCustomizer(JwtConverter jwtConverter) {
        return http -> http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                .sessionManagement(sess -> sess.sessionCreationPolicy(
                        SessionCreationPolicy.STATELESS))
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtConverter)));
    }
}
