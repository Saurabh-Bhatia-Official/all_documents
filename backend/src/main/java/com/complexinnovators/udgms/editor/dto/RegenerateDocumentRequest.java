package com.complexinnovators.udgms.editor.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record RegenerateDocumentRequest(@NotNull @PositiveOrZero Long expectedVersion) {
}
