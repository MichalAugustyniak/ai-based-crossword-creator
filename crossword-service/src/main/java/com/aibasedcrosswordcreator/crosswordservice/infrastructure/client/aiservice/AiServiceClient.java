package com.aibasedcrosswordcreator.crosswordservice.infrastructure.client.aiservice;

import com.aibasedcrosswordcreator.crosswordservice.infrastructure.client.shared.config.FeignClientConfiguration;
import com.aibasedcrosswordcreator.crosswordservice.infrastructure.client.aiservice.model.PromptRequestClientRequestDto;
import com.aibasedcrosswordcreator.crosswordservice.infrastructure.client.aiservice.model.PromptResponseClientResponseDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(
        name = "aiServiceClient",
        url = "https://ai-service",
        configuration = FeignClientConfiguration.class
)
public interface AiServiceClient {
    @PostMapping("/api/ai")
    PromptResponseClientResponseDto sendMessage(@RequestBody PromptRequestClientRequestDto request);
}
