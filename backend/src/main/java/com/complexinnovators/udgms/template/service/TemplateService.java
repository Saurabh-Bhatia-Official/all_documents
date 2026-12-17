package com.complexinnovators.udgms.template.service;

import com.complexinnovators.udgms.documenttype.entity.DocumentType;
import com.complexinnovators.udgms.documenttype.repository.DocumentTypeRepository;
import com.complexinnovators.udgms.security.WorkspacePermissionService;
import com.complexinnovators.udgms.subscription.service.FeatureEntitlementService;
import com.complexinnovators.udgms.template.dto.*;
import com.complexinnovators.udgms.template.entity.Template;
import com.complexinnovators.udgms.template.entity.TemplateVersion;
import com.complexinnovators.udgms.template.repository.TemplateRepository;
import com.complexinnovators.udgms.template.repository.TemplateVersionRepository;
import com.complexinnovators.udgms.workspace.repository.WorkspaceRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.time.Instant;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class TemplateService {
    private static final Pattern VAR=Pattern.compile("\\{\\{\\s*([A-Za-z][A-Za-z0-9_.]*)\\s*}}" );
    private final TemplateRepository templates; private final TemplateVersionRepository versions;
    private final DocumentTypeRepository types; private final WorkspaceRepository workspaces;
    private final WorkspacePermissionService permissions; private final TemplateLayoutValidator validator;
    private final FeatureEntitlementService entitlements;
    private final ObjectMapper mapper;
    public TemplateService(TemplateRepository templates,TemplateVersionRepository versions,DocumentTypeRepository types,
            WorkspaceRepository workspaces,WorkspacePermissionService permissions,TemplateLayoutValidator validator,
            ObjectMapper mapper,FeatureEntitlementService entitlements){
        this.templates=templates;this.versions=versions;this.types=types;this.workspaces=workspaces;this.permissions=permissions;this.validator=validator;this.mapper=mapper;this.entitlements=entitlements;
    }
    @Transactional(readOnly=true) public List<TemplateResponse> list(UUID ws,UUID user){permissions.require(ws,user,"template:read");UUID org=org(ws);
        return templates.findAllByOrganizationIdOrderByNameAsc(org).stream().filter(t->accessible(t,ws,user)).filter(t->!"ARCHIVED".equals(t.getStatus())).map(TemplateResponse::from).toList();}
    @Transactional(readOnly=true) public TemplateResponse get(UUID ws,UUID id,UUID user){permissions.require(ws,user,"template:read");Template t=required(ws,id);if(!accessible(t,ws,user))throw missing();return TemplateResponse.from(t);}
    @Transactional(readOnly=true) public List<TemplateVersionResponse> listVersions(UUID ws,UUID id,UUID user){permissions.require(ws,user,"template:read");Template t=required(ws,id);if(!accessible(t,ws,user))throw missing();return versions.findAllByTemplateIdOrderByVersionNoDesc(id).stream().map(TemplateVersionResponse::from).toList();}
    @Transactional public TemplateResponse create(UUID ws,UUID user,CreateTemplateRequest r){permissions.require(ws,user,"template:create");requireBuilder(ws);UUID org=org(ws);DocumentType type=requireType(org,r.documentTypeId());validator.validate(r.layout(),type.getFieldSchema());String scope=scope(r.scope());
        Template t=templates.save(new Template(org,"ORG".equals(scope)?null:ws,"ORG".equals(scope)?null:type.getId(),"PERSONAL".equals(scope)?user:null,r.name().trim(),r.description(),scope));
        TemplateVersion v=versions.save(new TemplateVersion(org,t.getId(),1,r.layout()));t.setCurrentVersionNo(v.getVersionNo());return TemplateResponse.from(t);}
    @Transactional public TemplateVersionResponse createVersion(UUID ws,UUID id,UUID user,CreateTemplateVersionRequest r){permissions.require(ws,user,"template:update");requireBuilder(ws);Template t=editable(ws,id,user);validator.validate(r.layout(),requireType(t.getOrganizationId(),t.getDocumentTypeId()).getFieldSchema());int next=versions.findTopByTemplateIdOrderByVersionNoDesc(id).map(v->v.getVersionNo()+1).orElse(1);return TemplateVersionResponse.from(versions.save(new TemplateVersion(t.getOrganizationId(),id,next,r.layout())));}
    @Transactional public TemplateVersionResponse updateLayout(UUID ws,UUID id,int no,UUID user,CreateTemplateVersionRequest r){permissions.require(ws,user,"template:update");requireBuilder(ws);Template t=editable(ws,id,user);TemplateVersion v=version(id,no);validator.validate(r.layout(),requireType(t.getOrganizationId(),t.getDocumentTypeId()).getFieldSchema());try{v.updateLayout(r.layout());}catch(IllegalStateException ex){throw new ResponseStatusException(HttpStatus.CONFLICT,ex.getMessage());}return TemplateVersionResponse.from(v);}
    @Transactional public TemplateResponse publish(UUID ws,UUID id,int no,UUID user){permissions.require(ws,user,"template:publish");requireBuilder(ws);Template t=editable(ws,id,user);TemplateVersion v=version(id,no);validator.validate(v.getLayout(),requireType(t.getOrganizationId(),t.getDocumentTypeId()).getFieldSchema());try{v.publish(Instant.now());}catch(IllegalStateException ex){throw new ResponseStatusException(HttpStatus.CONFLICT,ex.getMessage());}t.publish(no);return TemplateResponse.from(t);}
    @Transactional public TemplateResponse duplicate(UUID ws,UUID id,UUID user,DuplicateTemplateRequest r){permissions.require(ws,user,"template:create");requireBuilder(ws);Template src=required(ws,id);if(!accessible(src,ws,user))throw missing();String scope=scope(r.scope());Template copy=templates.save(new Template(src.getOrganizationId(),"ORG".equals(scope)?null:ws,src.getDocumentTypeId(),"PERSONAL".equals(scope)?user:null,r.name().trim(),src.getDescription(),scope));
        TemplateVersion source=src.getCurrentVersionNo()==null?versions.findTopByTemplateIdOrderByVersionNoDesc(id).orElseThrow(TemplateService::missing):version(id,src.getCurrentVersionNo());TemplateVersion v=versions.save(new TemplateVersion(src.getOrganizationId(),copy.getId(),1,source.getLayout()));copy.setCurrentVersionNo(1);return TemplateResponse.from(copy);}
    @Transactional public TemplateResponse archive(UUID ws,UUID id,UUID user){permissions.require(ws,user,"template:archive");requireBuilder(ws);Template t=editable(ws,id,user);t.archive();return TemplateResponse.from(t);}
    @Transactional public TemplateResponse importTemplate(UUID ws,UUID user,CreateTemplateRequest r){return create(ws,user,r);}
    @Transactional(readOnly=true) public JsonNode preview(UUID ws,UUID id,UUID user,int no,PreviewTemplateRequest r){permissions.require(ws,user,"template:read");Template t=required(ws,id);if(!accessible(t,ws,user))throw missing();TemplateVersion v=version(id,no);ObjectNode response=mapper.createObjectNode();response.put("version",no);response.set("renderedLayout",render(v.getLayout(),r.sampleData()));return response;}
    @Transactional(readOnly=true) public Map<String,Object> validateLayout(UUID ws,UUID id,int no,UUID user){permissions.require(ws,user,"template:update");requireBuilder(ws);Template t=required(ws,id);if(!accessible(t,ws,user))throw missing();TemplateVersion v=version(id,no);try{validator.validate(v.getLayout(),requireType(t.getOrganizationId(),t.getDocumentTypeId()).getFieldSchema());return Map.of("valid",true,"errors",List.of());}catch(ResponseStatusException ex){return Map.of("valid",false,"errors",List.of(Map.of("message",Objects.requireNonNullElse(ex.getReason(),"Invalid template layout"))));}}
    private JsonNode render(JsonNode node,JsonNode data){if(node.isObject()){ObjectNode out=mapper.createObjectNode();node.fields().forEachRemaining(e->out.set(e.getKey(),render(e.getValue(),data)));return out;}if(node.isArray()){ArrayNode out=mapper.createArrayNode();node.forEach(v->out.add(render(v,data)));return out;}if(!node.isTextual())return node.deepCopy();Matcher m=VAR.matcher(node.asText());StringBuffer b=new StringBuffer();while(m.find()){JsonNode value=data;for(String part:m.group(1).split("\\."))value=value==null?null:value.get(part);String replacement=value==null||value.isContainerNode()?m.group():value.asText();m.appendReplacement(b,Matcher.quoteReplacement(replacement));}m.appendTail(b);return mapper.getNodeFactory().textNode(b.toString());}
    private boolean accessible(Template t,UUID ws,UUID user){return switch(t.getScope()){case "ORG"->true;case "WORKSPACE"->Objects.equals(t.getWorkspaceId(),ws);case "PERSONAL"->Objects.equals(t.getWorkspaceId(),ws)&&Objects.equals(t.getOwnerId(),user);default->false;};}
    private Template editable(UUID ws,UUID id,UUID user){Template t=required(ws,id);if(!accessible(t,ws,user)||"ARCHIVED".equals(t.getStatus()))throw missing();return t;}
    private Template required(UUID ws,UUID id){return templates.findByIdAndOrganizationId(id,org(ws)).orElseThrow(TemplateService::missing);}
    private DocumentType requireType(UUID org,UUID id){return types.findByIdAndOrganizationId(id,org).orElseThrow(TemplateService::missing);}
    private TemplateVersion version(UUID id,int no){return versions.findByTemplateIdAndVersionNo(id,no).orElseThrow(TemplateService::missing);}
    private UUID org(UUID ws){return workspaces.findById(ws).orElseThrow(TemplateService::missing).getOrganization().getId();}
    private void requireBuilder(UUID workspaceId){entitlements.require(workspaceId,"template.builder");}
    private static String scope(String s){return s==null?"WORKSPACE":s;}
    private static ResponseStatusException missing(){return new ResponseStatusException(HttpStatus.NOT_FOUND,"Template was not found");}
}
