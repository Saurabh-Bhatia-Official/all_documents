package com.complexinnovators.udgms.template.dto;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.constraints.NotNull;
public record CreateTemplateVersionRequest(@NotNull JsonNode layout) {}
