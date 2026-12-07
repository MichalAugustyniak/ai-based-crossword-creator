package com.aibasedcrosswordcreator.crosswordservice.presentation.config;

import com.aibasedcrosswordcreator.crosswordservice.presentation.controller.model.mapper.GetStandardCrosswordResponseDtoMapper;
import com.aibasedcrosswordcreator.crosswordservice.presentation.controller.model.mapper.GetStandardCrosswordResponseDtoMapperImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GetStandardCrosswordResponseDtoMappersConfig {
    @Bean
    public GetStandardCrosswordResponseDtoMapper getStandardCrosswordResponseDtoMapper() {
        return new GetStandardCrosswordResponseDtoMapperImpl();
    }
}
