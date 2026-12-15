package com.complexinnovators.udgms.category.dto;
import com.complexinnovators.udgms.category.entity.Category;
import java.util.Set;
import java.util.UUID;
public record CategoryResponse(UUID id,UUID parentId,String code,String name,String icon,int sortOrder,
                               Set<String> visibleToRoles,String status,boolean system) {
    public static CategoryResponse from(Category c){return new CategoryResponse(c.getId(),c.getParentId(),c.getCode(),c.getName(),c.getIcon(),c.getSortOrder(),c.getVisibilityRoles(),c.getStatus(),c.isSystemCategory());}
}
