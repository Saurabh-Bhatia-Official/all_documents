package com.complexinnovators.udgms.ai;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import java.util.Map;

@Component
@ConditionalOnMissingBean(AiProvider.class)
public class UnconfiguredAiProvider implements AiProvider {
    public String name() { return "unconfigured"; }
    public AiResult generate(AiOperation operation, String instruction, Map<String, Object> input) {
        throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "No AI provider is configured");
    }
}
