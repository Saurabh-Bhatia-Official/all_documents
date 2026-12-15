package com.complexinnovators.udgms.category.dto;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.UUID;
public record ReorderCategoriesRequest(@NotNull List<UUID> categoryIds) {}
