package com.complexinnovators.udgms.category.dto;
import jakarta.validation.constraints.Size;
import java.util.Set;
import java.util.UUID;
public record UpdateCategoryRequest(@Size(max=120) String name,@Size(max=80) String icon,UUID parentId,
                                   Integer sortOrder,Set<@Size(max=80) String> visibleToRoles) {}
