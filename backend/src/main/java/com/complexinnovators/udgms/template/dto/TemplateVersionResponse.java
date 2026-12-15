package com.complexinnovators.udgms.template.dto;
import com.fasterxml.jackson.databind.JsonNode;
import com.complexinnovators.udgms.template.entity.TemplateVersion;
import java.time.Instant;
public record TemplateVersionResponse(int version,String status,JsonNode layout,Instant publishedAt){
    public static TemplateVersionResponse from(TemplateVersion v){return new TemplateVersionResponse(v.getVersionNo(),v.getStatus(),v.getLayout(),v.getPublishedAt());}
}
