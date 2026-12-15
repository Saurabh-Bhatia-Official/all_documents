package com.complexinnovators.udgms.template.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class TemplateLayoutValidator {
    private static final Set<String> COMPONENTS=Set.of("heading","paragraph","repeatingtable","section","signatureblock","qrcode","pagenumber","image","table","text","pagebreak");
    private static final Pattern VARIABLE=Pattern.compile("\\{\\{\\s*([A-Za-z][A-Za-z0-9_.]*)");
    public void validate(JsonNode layout,JsonNode fieldSchema){
        if(layout==null||!layout.isObject()||!layout.path("body").isArray()||layout.path("body").isEmpty())
            throw invalid("Template layout requires a non-empty body array");
        Set<String> fields=new HashSet<>();for(JsonNode field:fieldSchema.path("fields"))fields.add(field.path("key").asText());
        inspect(layout,fields);
    }
    private void inspect(JsonNode node,Set<String> fields){
        if(node.isObject()){
            JsonNode type=node.get("type");if(type!=null&&!COMPONENTS.contains(type.asText().toLowerCase()))throw invalid("Unsupported template component: "+type.asText());
            node.fields().forEachRemaining(e->inspect(e.getValue(),fields));
        } else if(node.isArray())node.forEach(child->inspect(child,fields));
        else if(node.isTextual()){
            Matcher matcher=VARIABLE.matcher(node.asText());while(matcher.find()){
                String variable=matcher.group(1);String root=variable.contains(".")?variable.substring(0,variable.indexOf('.')):variable;
                if(Set.of("verification","branding","row","n","N").contains(root))continue;
                if(!fields.contains(root))throw invalid("Template variable is missing from the document type schema: "+root);
            }
        }
    }
    private static ResponseStatusException invalid(String message){return new ResponseStatusException(HttpStatus.UNPROCESSABLE_ENTITY,message);}
}
