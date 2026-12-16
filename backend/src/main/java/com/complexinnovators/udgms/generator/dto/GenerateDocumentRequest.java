package com.complexinnovators.udgms.generator.dto;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.UUID;
public record GenerateDocumentRequest(@NotNull UUID documentTypeId,@NotNull UUID templateId,Integer templateVersion,
        @Size(max=10) String language,@Size(max=5) List<String> formats,@NotNull JsonNode values) {}
