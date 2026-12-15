package com.complexinnovators.udgms.template.dto;
import com.complexinnovators.udgms.template.entity.Template;
import java.util.UUID;
public record TemplateResponse(UUID id,UUID documentTypeId,String name,String description,String scope,String status,Integer currentVersionNo){
    public static TemplateResponse from(Template t){return new TemplateResponse(t.getId(),t.getDocumentTypeId(),t.getName(),t.getDescription(),t.getScope(),t.getStatus(),t.getCurrentVersionNo());}
}
