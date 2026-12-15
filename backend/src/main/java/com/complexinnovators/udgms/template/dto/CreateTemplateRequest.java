package com.complexinnovators.udgms.template.dto;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.UUID;
public record CreateTemplateRequest(@NotNull UUID documentTypeId,@NotBlank @Size(max=200) String name,
        @Size(max=1000) String description,@Pattern(regexp="ORG|WORKSPACE|PERSONAL") String scope,
        @NotNull JsonNode layout) {}
