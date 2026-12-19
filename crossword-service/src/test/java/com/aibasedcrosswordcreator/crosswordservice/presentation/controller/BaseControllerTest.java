package com.aibasedcrosswordcreator.crosswordservice.presentation.controller;

import com.aibasedcrosswordcreator.crosswordservice.infrastructure.security.SecurityConfig;
import com.aibasedcrosswordcreator.starter.config.RequestLoggingAutoConfiguration;
import com.aibasedcrosswordcreator.starter.config.SecurityAutoConfiguration;
import com.aibasedcrosswordcreator.starter.security.JwtConverterProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

@WebMvcTest
@ActiveProfiles("test")
@Import({
        SecurityConfig.class,
        BaseControllerTest.TestConfig.class,
        SecurityAutoConfiguration.class,
        RequestLoggingAutoConfiguration.class
})
public abstract class BaseControllerTest {

    @TestConfiguration
    @EnableConfigurationProperties(JwtConverterProperties.class)
    static class TestConfig {
    }
}
