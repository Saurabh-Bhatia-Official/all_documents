package com.complexinnovators.udgms.generator.service;

import com.complexinnovators.udgms.documenttype.entity.DocumentType;
import com.complexinnovators.udgms.documenttype.repository.DocumentTypeRepository;
import com.complexinnovators.udgms.generator.dto.GenerateDocumentRequest;
import com.complexinnovators.udgms.generator.entity.*;
import com.complexinnovators.udgms.generator.repository.*;
import com.complexinnovators.udgms.localization.service.LocalizationService;
import com.complexinnovators.udgms.security.WorkspacePermissionService;
import com.complexinnovators.udgms.template.entity.Template;
import com.complexinnovators.udgms.template.entity.TemplateVersion;
import com.complexinnovators.udgms.template.repository.TemplateRepository;
import com.complexinnovators.udgms.template.repository.TemplateVersionRepository;
import com.complexinnovators.udgms.workspace.entity.Workspace;
import com.complexinnovators.udgms.workspace.repository.WorkspaceRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.*;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class GenerationService {
 private static final Pattern SEQUENCE=Pattern.compile("\\{SEQ(?::([0-9]{1,8}))?}");
 private final WorkspaceRepository workspaces;private final DocumentTypeRepository types;private final TemplateRepository templates;private final TemplateVersionRepository templateVersions;
 private final GeneratedDocumentRepository documents;private final GeneratedDocumentVersionRepository documentVersions;private final GenerationJobRepository jobs;private final GenerationErrorRepository errors;
 private final IdempotencyRecordRepository idempotency;private final NumberingSequenceRepository sequences;private final WorkspacePermissionService permissions;
 private final GenerationValueService valueService;private final CalculationService calculations;private final GenerationRenderer renderer;private final ObjectMapper mapper;
 private final LocalizationService localization;
 public GenerationService(WorkspaceRepository workspaces,DocumentTypeRepository types,TemplateRepository templates,TemplateVersionRepository templateVersions,
   GeneratedDocumentRepository documents,GeneratedDocumentVersionRepository documentVersions,GenerationJobRepository jobs,GenerationErrorRepository errors,
   IdempotencyRecordRepository idempotency,NumberingSequenceRepository sequences,WorkspacePermissionService permissions,GenerationValueService valueService,
   CalculationService calculations,GenerationRenderer renderer,ObjectMapper mapper,LocalizationService localization){this.workspaces=workspaces;this.types=types;this.templates=templates;this.templateVersions=templateVersions;this.documents=documents;this.documentVersions=documentVersions;this.jobs=jobs;this.errors=errors;this.idempotency=idempotency;this.sequences=sequences;this.permissions=permissions;this.valueService=valueService;this.calculations=calculations;this.renderer=renderer;this.mapper=mapper;this.localization=localization;}

 @Transactional(readOnly=true) public Map<String,Object> validate(UUID ws,UUID user,GenerateDocumentRequest request){permissions.require(ws,user,"generate:run");localization.forWorkspace(ws,request.language());Context c=resolve(ws,user,request);GenerationValueService.Result result=valueService.validate(c.type.getFieldSchema(),request.values());if(!result.valid())return Map.of("valid",false,"errors",result.errors(),"calculatedValues",Map.of());try{ObjectNode calculated=calculations.calculate(c.type.getFieldSchema(),result.values());return Map.of("valid",true,"errors",List.of(),"calculatedValues",calculated);}catch(RuntimeException ex){return Map.of("valid",false,"errors",List.of(error("CAL-001","values",safeMessage(ex))),"calculatedValues",Map.of());}}

 @Transactional public Outcome generate(UUID ws,UUID user,String key,GenerateDocumentRequest request){permissions.require(ws,user,"generate:run");localization.forWorkspace(ws,request.language());if(key==null||!key.matches("[A-Za-z0-9._~-]{8,128}"))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Idempotency-Key must contain 8 to 128 safe characters");String hash=hash(canonical(mapper.valueToTree(request)));UUID org=organization(ws);
  idempotency.reserve(UUID.randomUUID(),org,ws,key,hash);IdempotencyRecord record=idempotency.lockScoped(org,ws,key).orElseThrow(()->new ResponseStatusException(HttpStatus.CONFLICT,"Idempotency reservation is unavailable"));
  if(record.getExpiresAt().isBefore(Instant.now())){idempotency.delete(record);idempotency.flush();idempotency.reserve(UUID.randomUUID(),org,ws,key,hash);record=idempotency.lockScoped(org,ws,key).orElseThrow(()->new ResponseStatusException(HttpStatus.CONFLICT,"Idempotency reservation is unavailable"));}
  if(!record.getRequestHash().equals(hash))return new Outcome(422,mapper.valueToTree(Map.of("error","IDEMPOTENCY_KEY_REUSED","message","This key was already used with a different request")));
  if(record.getResponseStatus()!=null)return new Outcome(record.getResponseStatus(),record.getResponse());
  Context context=resolve(ws,user,request);JsonNode input=mapper.valueToTree(request);GenerationJob job=jobs.save(new GenerationJob(org,ws,context.type.getId(),context.template.getId(),context.version.getVersionNo(),user,key,input));Outcome outcome=run(context,request,user,job);record.complete(outcome.status(),outcome.data());return outcome;
 }

 @Transactional(readOnly=true) public Map<String,Object> getJob(UUID ws,UUID user,UUID id){permissions.require(ws,user,"generate:run");UUID org=organization(ws);GenerationJob job=jobs.findByIdAndOrganizationIdAndWorkspaceId(id,org,ws).orElseThrow(GenerationService::missingJob);return jobData(job);}

 @Transactional public Outcome retry(UUID ws,UUID user,UUID id){permissions.require(ws,user,"generate:run");UUID org=organization(ws);GenerationJob job=jobs.lockByIdAndScope(id,org,ws).orElseThrow(GenerationService::missingJob);if(!"FAILED".equals(job.getStatus())||job.getRetryCount()>=3||"VAL-001".equals(job.getErrorCode())||"CAL-001".equals(job.getErrorCode()))throw new ResponseStatusException(HttpStatus.CONFLICT,"Only transient failed jobs can be retried, up to three times");
  GenerateDocumentRequest request;try{request=mapper.treeToValue(job.getInputValues(),GenerateDocumentRequest.class);}catch(Exception e){throw new ResponseStatusException(HttpStatus.CONFLICT,"Saved generation input cannot be recovered");}Context context=resolve(ws,user,request);job.retry();Outcome outcome=run(context,request,user,job);if(job.getIdempotencyKey()!=null){IdempotencyRecord record=idempotency.findByOrganizationIdAndWorkspaceIdAndIdempotencyKey(org,ws,job.getIdempotencyKey()).orElse(null);if(record!=null)record.complete(outcome.status(),outcome.data());}return outcome;
 }

 private Outcome run(Context c,GenerateDocumentRequest request,UUID user,GenerationJob job){job.start();String lang;try{lang=localization.forWorkspace(c.workspace.getId(),request.language());}catch(ResponseStatusException ex){return fail(job,"VAL-013",ex.getReason(),List.of(error("VAL-013","language",ex.getReason())),422);}GenerationValueService.Result validated=valueService.validate(c.type.getFieldSchema(),request.values());if(!validated.valid())return fail(job,"VAL-001","Generation values failed validation",validated.errors(),422);
  ObjectNode values;try{values=calculations.calculate(c.type.getFieldSchema(),validated.values());}catch(RuntimeException ex){return fail(job,"CAL-001",safeMessage(ex),List.of(error("CAL-001","values",safeMessage(ex))),422);}
  LocalizationService.LocalizedLayout localized=localization.localizedLayout(c.template.getId(),c.version.getVersionNo(),lang,c.version.getLayout());JsonNode rendered;try{rendered=renderer.render(localized.layout(),values);}catch(RuntimeException ex){return fail(job,"GEN-RENDER",safeMessage(ex),List.of(error("GEN-RENDER","template",safeMessage(ex))),500);}
  String number=allocateNumber(c);GeneratedDocument document=documents.save(new GeneratedDocument(c.workspace.getOrganization().getId(),c.workspace.getId(),c.type.getId(),c.template.getId(),c.version.getVersionNo(),number,lang,user));
  ObjectNode content=mapper.createObjectNode();content.put("templateId",c.template.getId().toString());content.put("templateVersion",c.version.getVersionNo());content.put("language",lang);content.set("layout",rendered);content.set("warnings",mapper.valueToTree(localized.warnings()));String contentHash=hash(canonical(content));documentVersions.save(new GeneratedDocumentVersion(c.workspace.getOrganization().getId(),document.getId(),1,content,values,contentHash,user));
  ObjectNode data=mapper.createObjectNode();data.put("jobId",job.getId().toString());data.put("documentId",document.getId().toString());data.put("state",document.getState());data.put("templateVersion",c.version.getVersionNo());if(number==null)data.putNull("number");else data.put("number",number);data.set("files",mapper.createArrayNode());data.set("renderModel",content);job.succeed(data);return new Outcome(201,data);
 }
 private Outcome fail(GenerationJob job,String code,String message,List<Map<String,Object>> details,int status){JsonNode data=mapper.valueToTree(Map.of("jobId",job.getId().toString(),"state","FAILED","errorCode",code,"message",message,"errors",details));job.fail(code,message,data);for(Map<String,Object> e:details)errors.save(new GenerationError(job.getId(),String.valueOf(e.get("code")),String.valueOf(e.get("path")),String.valueOf(e.get("message"))));return new Outcome(status,data);}

 private Context resolve(UUID ws,UUID user,GenerateDocumentRequest request){Workspace workspace=workspaces.findById(ws).orElseThrow(GenerationService::missingJob);UUID org=workspace.getOrganization().getId();DocumentType type=types.findByIdAndOrganizationId(request.documentTypeId(),org).orElseThrow(GenerationService::missingJob);if(!"ACTIVE".equals(type.getStatus()))throw new ResponseStatusException(HttpStatus.CONFLICT,"Document type must be active before generation");Template template=templates.findByIdAndOrganizationId(request.templateId(),org).orElseThrow(GenerationService::missingJob);if(!template.getDocumentTypeId().equals(type.getId())||!"PUBLISHED".equals(template.getStatus())||!visible(template,ws,user))throw GenerationService.missingJob();int version=request.templateVersion()==null?(template.getCurrentVersionNo()==null?0:template.getCurrentVersionNo()):request.templateVersion();TemplateVersion templateVersion=templateVersions.findByTemplateIdAndVersionNo(template.getId(),version).orElseThrow(GenerationService::missingJob);if(!"PUBLISHED".equals(templateVersion.getStatus()))throw new ResponseStatusException(HttpStatus.CONFLICT,"Requested template version is not published");return new Context(workspace,type,template,templateVersion);}
 private boolean visible(Template t,UUID ws,UUID user){return switch(t.getScope()){case "ORG"->true;case "WORKSPACE"->Objects.equals(t.getWorkspaceId(),ws);case "PERSONAL"->Objects.equals(t.getWorkspaceId(),ws)&&Objects.equals(t.getOwnerId(),user);default->false;};}
 private String allocateNumber(Context c){JsonNode rule=c.type.getConfig().path("numbering");if(!rule.isObject()||!"GENERATE".equalsIgnoreCase(rule.path("allocateAt").asText("GENERATE")))return null;String reset=rule.path("resetPolicy").asText("NEVER").toUpperCase(Locale.ROOT);LocalDate today=LocalDate.now(ZoneId.of("Asia/Kolkata"));String fy=(today.getMonthValue()>=4?today.getYear():today.getYear()-1)+"-"+String.format(Locale.ROOT,"%02d",(today.getMonthValue()>=4?today.getYear()+1:today.getYear())%100);String period="FISCAL_YEAR".equals(reset)?fy:"ALL";sequences.reserve(UUID.randomUUID(),c.workspace.getOrganization().getId(),c.type.getId(),period);NumberingSequence sequence=sequences.findByDocumentTypeIdAndPeriodKey(c.type.getId(),period).orElseThrow(()->new IllegalStateException("Numbering sequence could not be reserved"));long n=sequence.next(rule.path("startAt").asLong(1));String pattern=rule.path("pattern").asText("{TYPECODE}-{FY}-{SEQ:5}").replace("{ORG}",c.workspace.getOrganization().getSlug()).replace("{TYPECODE}",c.type.getCode()).replace("{FY}",fy);Matcher matcher=SEQUENCE.matcher(pattern);StringBuffer out=new StringBuffer();while(matcher.find()){int width=matcher.group(1)==null?0:Integer.parseInt(matcher.group(1));matcher.appendReplacement(out,Matcher.quoteReplacement(width==0?Long.toString(n):String.format(Locale.ROOT,"%0"+width+"d",n)));}matcher.appendTail(out);return out.toString();}
 private Map<String,Object> jobData(GenerationJob j){Map<String,Object> out=new LinkedHashMap<>();out.put("jobId",j.getId());out.put("status",j.getStatus());out.put("documentTypeId",j.getDocumentTypeId());out.put("templateId",j.getTemplateId());out.put("templateVersion",j.getTemplateVersionNo());out.put("retryCount",j.getRetryCount());out.put("createdAt",j.getCreatedAt());out.put("startedAt",j.getStartedAt());out.put("finishedAt",j.getFinishedAt());out.put("errorCode",j.getErrorCode());out.put("errorMessage",j.getErrorMessage());out.put("result",j.getResult());return out;}
 private UUID organization(UUID ws){return workspaces.findById(ws).orElseThrow(GenerationService::missingJob).getOrganization().getId();}
 private JsonNode canonical(JsonNode n){if(n.isObject()){ObjectNode sorted=mapper.createObjectNode();List<String> names=new ArrayList<>();n.fieldNames().forEachRemaining(names::add);Collections.sort(names);for(String name:names)sorted.set(name,canonical(n.get(name)));return sorted;}if(n.isArray()){var arr=mapper.createArrayNode();n.forEach(v->arr.add(canonical(v)));return arr;}return n.deepCopy();}
 private String hash(JsonNode n){try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(mapper.writeValueAsBytes(n)));}catch(Exception ex){throw new IllegalStateException("Could not hash generation request",ex);}}
 private static Map<String,Object> error(String code,String path,String message){return Map.of("code",code,"path",path,"message",message);}
 private static String safeMessage(Exception e){String message=e.getMessage();return message==null||message.isBlank()?"Generation step failed":message.substring(0,Math.min(1000,message.length()));}
 private static ResponseStatusException missingJob(){return new ResponseStatusException(HttpStatus.NOT_FOUND,"Generation resource was not found");}
 private record Context(Workspace workspace,DocumentType type,Template template,TemplateVersion version){}
 public record Outcome(int status,JsonNode data){}
}
