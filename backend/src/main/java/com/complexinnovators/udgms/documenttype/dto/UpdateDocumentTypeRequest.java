package com.complexinnovators.udgms.documenttype.dto;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.validation.constraints.Size;
import java.util.UUID;
public record UpdateDocumentTypeRequest(UUID categoryId,@Size(max=200) String name,JsonNode fieldSchema,JsonNode config) {}
