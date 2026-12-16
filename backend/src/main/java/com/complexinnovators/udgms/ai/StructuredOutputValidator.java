package com.complexinnovators.udgms.ai;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import java.util.Locale;
import java.util.Map;

@Component
public class StructuredOutputValidator {
    public Map<String, Object> validate(Map<String, Object> output) {
        if (output == null || output.size() > 100) throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "AI provider returned invalid structured output");
        for (String key : output.keySet()) {
            String normalized = key.replaceAll("[^A-Za-z]", "").toLowerCase(Locale.ROOT);
            if (normalized.contains("approval") || normalized.contains("signature") || normalized.contains("verifiedsource"))
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "AI provider returned a protected field");
        }
        return Map.copyOf(output);
    }
}
