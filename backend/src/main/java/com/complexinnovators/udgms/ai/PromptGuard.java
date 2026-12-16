package com.complexinnovators.udgms.ai;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Component
public class PromptGuard {
    private static final Set<String> PROTECTED_KEYS = Set.of("verifiedsourceonly", "approval", "signature", "signatureurl", "financialvalue", "employeeid");

    public String instruction(String raw) {
        if (raw == null || raw.isBlank() || raw.length() > 4000) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Instruction must contain 1 to 4000 characters");
        return raw.strip();
    }

    public Map<String, Object> minimize(Map<String, Object> input) {
        if (input == null || input.size() > 100) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Input must contain at most 100 fields");
        for (String key : input.keySet()) {
            String normalized = key.replaceAll("[^A-Za-z]", "").toLowerCase(Locale.ROOT);
            if (PROTECTED_KEYS.contains(normalized) || normalized.contains("verifiedsource"))
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Protected or verified-source fields cannot be supplied to AI");
        }
        return Map.copyOf(input);
    }
}
