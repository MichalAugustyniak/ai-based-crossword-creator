package com.aibasedcrosswordcreator.crosswordservice.infrastructure;

import com.aibasedcrosswordcreator.crosswordservice.application.exception.AiException;
import com.aibasedcrosswordcreator.crosswordservice.application.port.PromptSender;
import com.aibasedcrosswordcreator.crosswordservice.application.port.model.Prompt;
import com.aibasedcrosswordcreator.crosswordservice.application.port.model.PromptDetails;
import com.aibasedcrosswordcreator.crosswordservice.application.port.model.PromptResponse;
import com.aibasedcrosswordcreator.crosswordservice.infrastructure.client.aiservice.AiServiceClient;
import com.aibasedcrosswordcreator.crosswordservice.infrastructure.client.aiservice.model.PromptRequestClientRequestDto;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DefaultPromptSender implements PromptSender {
    private final AiServiceClient client;

    @Override
    public PromptResponse send(Prompt prompt, PromptDetails details) {
        var body = new PromptRequestClientRequestDto(details.provider(), details.model(), prompt.text());
        try {
            return client.sendMessage(body).toApplication();
        } catch (FeignException e) {
            throw new AiException("AI Client error: " + e.getMessage());
        }
    }
}
