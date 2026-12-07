package com.aibasedcrosswordcreator.crosswordservice.application.config;

import com.aibasedcrosswordcreator.crosswordservice.domain.model.CrosswordGenerator;
import com.aibasedcrosswordcreator.crosswordservice.domain.model.DefaultCrosswordGenerator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class StandardCrosswordGeneratorsConfig {
    @Bean
    public CrosswordGenerator standardCrosswordGenerator() {
        return new DefaultCrosswordGenerator();
    }
}
