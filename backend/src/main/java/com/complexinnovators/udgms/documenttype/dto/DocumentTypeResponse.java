package com.complexinnovators.udgms.documenttype.dto;
import com.complexinnovators.udgms.documenttype.entity.DocumentType;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.UUID;
public record DocumentTypeResponse(UUID id,UUID categoryId,String code,String name,JsonNode fieldSchema,
                                   JsonNode config,int configVersion,String status){
    public static DocumentTypeResponse from(DocumentType type){return new DocumentTypeResponse(type.getId(),type.getCategoryId(),type.getCode(),type.getName(),type.getFieldSchema(),type.getConfig(),type.getConfigVersion(),type.getStatus());}
}
