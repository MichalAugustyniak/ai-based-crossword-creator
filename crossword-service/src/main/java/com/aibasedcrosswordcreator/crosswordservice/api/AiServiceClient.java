package com.aibasedcrosswordcreator.crosswordservice.api;

import com.aibasedcrosswordcreator.crosswordservice.dto.AiRequest;
import com.aibasedcrosswordcreator.crosswordservice.dto.AiResponse;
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
    AiResponse sendMessage(@RequestBody AiRequest request);
}
