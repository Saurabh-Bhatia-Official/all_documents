package com.complexinnovators.udgms.editor.dto;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record UpdateDocumentContentRequest(
        @NotNull @PositiveOrZero Long expectedVersion,
        @NotNull JsonNode layout) {
}
