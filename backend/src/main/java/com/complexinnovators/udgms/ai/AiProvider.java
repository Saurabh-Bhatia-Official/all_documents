package com.complexinnovators.udgms.ai;

import java.util.Map;

public interface AiProvider {
    String name();
    AiResult generate(AiOperation operation, String instruction, Map<String, Object> input);

    record AiResult(Map<String, Object> output, int inputTokens, int outputTokens, double estimatedCost) {}
}
