package com.complexinnovators.udgms.documenttype.dto;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.UUID;
public record CreateDocumentTypeRequest(@NotNull UUID categoryId,
        @NotBlank @Size(max=60) @Pattern(regexp="[A-Za-z0-9_-]+") String code,
        @NotBlank @Size(max=200) String name,@NotNull JsonNode fieldSchema,JsonNode config) {}
