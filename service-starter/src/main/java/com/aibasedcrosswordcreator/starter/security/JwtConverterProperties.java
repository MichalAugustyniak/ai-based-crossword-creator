package com.aibasedcrosswordcreator.starter.security;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "jwt.auth.converter")
public record JwtConverterProperties(
    String resourceId,
    String principalAttribute
) {
}