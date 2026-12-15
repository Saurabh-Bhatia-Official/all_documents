package com.complexinnovators.udgms.category.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.Set;
import java.util.UUID;
public record CreateCategoryRequest(@NotBlank @Size(max=40) @Pattern(regexp="[A-Za-z0-9_-]+") String code,
                                    @NotBlank @Size(max=120) String name,
                                    @Size(max=80) String icon, UUID parentId, Integer sortOrder,
                                    Set<@Size(max=80) String> visibleToRoles) {}
