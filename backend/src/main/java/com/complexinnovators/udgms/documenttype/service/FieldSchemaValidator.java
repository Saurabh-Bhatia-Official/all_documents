package com.complexinnovators.udgms.documenttype.service;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.stereotype.Component;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class FieldSchemaValidator {
    private static final Set<String> TYPES=Set.of("text","textarea","richtext","number","decimal","currency","percentage","email","phone","date","time","datetime","dropdown","multiselect","radio","checkbox","boolean","file","image","signature","address","table","repeating_table","calculated");
    private static final Set<String> RULES=Set.of("REQUIRED","MIN","MAX","MIN_LENGTH","MAX_LENGTH","EMAIL","PHONE","REGEX","DATE_NOT_BEFORE","DATE_NOT_AFTER","MATCHES_FIELD");
    private static final Set<String> FUNCTIONS=Set.of("sum","round","if","min","max");
    private static final Pattern IDENT=Pattern.compile("[A-Za-z][A-Za-z0-9_]*(?:\\.[A-Za-z][A-Za-z0-9_]*)*");
    private static final Pattern SAFE_EXPR=Pattern.compile("[A-Za-z0-9_\\s.+*/%(),<>!=\\-]*");

    public List<Map<String,Object>> validate(JsonNode schema){
        List<Map<String,Object>> errors=new ArrayList<>();
        if(schema==null||!schema.isObject()||!schema.path("fields").isArray()||schema.path("fields").isEmpty()){
            add(errors,"fields","Schema must contain a non-empty fields array");return errors;
        }
        if(schema.path("fields").size()>250)add(errors,"fields","A schema cannot contain more than 250 fields");
        Map<String,JsonNode> fields=new LinkedHashMap<>();int index=0;
        for(JsonNode f:schema.path("fields")){
            String path="fields["+index+"]",key=f.path("key").asText("").trim(),type=f.path("type").asText("").toLowerCase(Locale.ROOT);
            if(!key.matches("[A-Za-z][A-Za-z0-9_]*"))add(errors,path+".key","Field keys must start with a letter and contain only letters, digits, and underscores");
            else if(fields.putIfAbsent(key,f)!=null)add(errors,path+".key","Field keys must be unique");
            if(!TYPES.contains(type))add(errors,path+".type","Unsupported field type: "+type);
            if(Set.of("dropdown","multiselect","radio").contains(type)&&(!f.path("options").isArray()||f.path("options").isEmpty()))add(errors,path+".options","Choice fields require a non-empty options array");
            if("repeating_table".equals(type)||"table".equals(type))validateColumns(f,path,errors);
            index++;
        }
        validateGroups(schema.path("groups"),fields,errors);
        if(schema.path("groups").isArray()){Set<String> groups=new HashSet<>();for(JsonNode g:schema.path("groups"))groups.add(g.path("key").asText(g.path("id").asText("")));for(JsonNode f:schema.path("fields")){String group=f.path("group").asText("");if(!group.isBlank()&&!groups.contains(group))add(errors,"fields."+f.path("key").asText()+".group","Field references an unknown group: "+group);}}
        for(JsonNode f:schema.path("fields"))validateRules(f.path("validations"),f.path("key").asText(),"fields."+f.path("key").asText()+".validations",fields,errors);
        validateConditionals(schema.path("conditionals"),fields,errors);
        validateCalculations(schema.path("calculations"),fields,errors);
        return errors;
    }
    private void validateColumns(JsonNode f,String path,List<Map<String,Object>> errors){JsonNode columns=f.has("columns")?f.get("columns"):f.get("fields");if(columns==null||!columns.isArray()||columns.isEmpty()){add(errors,path+".columns","Repeating fields require a non-empty columns array");return;}Set<String> keys=new HashSet<>();for(JsonNode c:columns){String k=c.path("key").asText("");if(!k.matches("[A-Za-z][A-Za-z0-9_]*")||!keys.add(k))add(errors,path+".columns","Repeating column keys must be valid and unique");}}
    private void validateGroups(JsonNode groups,Map<String,JsonNode> fields,List<Map<String,Object>> errors){if(groups.isMissingNode())return;if(!groups.isArray()){add(errors,"groups","Groups must be an array");return;}Set<String> ids=new HashSet<>();int i=0;for(JsonNode g:groups){String id=g.path("key").asText(g.path("id").asText(""));if(id.isBlank()||!ids.add(id))add(errors,"groups["+i+"].key","Group keys must be present and unique");if(g.has("fieldKeys")&&g.path("fieldKeys").isArray())for(JsonNode f:g.path("fieldKeys"))if(!fields.containsKey(f.asText()))add(errors,"groups["+i+"].fieldKeys","Group references an unknown field: "+f.asText());i++;}}
    private void validateRules(JsonNode rules,String fieldKey,String path,Map<String,JsonNode> fields,List<Map<String,Object>> errors){if(rules.isMissingNode())return;if(!rules.isArray()){add(errors,path,"Validations must be an array");return;}int i=0;for(JsonNode r:rules){String kind=r.path("kind").asText("").toUpperCase(Locale.ROOT);if(!RULES.contains(kind))add(errors,path+"["+i+"].kind","Unsupported validation rule: "+kind);if("REGEX".equals(kind)){String pattern=r.path("value").asText("");if(pattern.length()>200||pattern.contains("(?")||pattern.matches(".*[\\\\][1-9].*"))add(errors,path+"["+i+"].value","Regex uses unsupported or unsafe features");else try{Pattern.compile(pattern);}catch(Exception e){add(errors,path+"["+i+"].value","Regex is invalid");}}if("MATCHES_FIELD".equals(kind)&&!fields.containsKey(r.path("value").asText()))add(errors,path+"["+i+"].value","Rule references an unknown field");i++;}}
    private void validateConditionals(JsonNode conditionals,Map<String,JsonNode> fields,List<Map<String,Object>> errors){if(conditionals.isMissingNode())return;if(!conditionals.isArray()){add(errors,"conditionals","Conditionals must be an array");return;}int i=0;for(JsonNode c:conditionals){String target=c.path("targetKey").asText("");if(!fields.containsKey(target))add(errors,"conditionals["+i+"].targetKey","Conditional target is not a schema field");checkCondition(c.path("visibleIf"),"conditionals["+i+"].visibleIf",fields,errors);i++;}}
    private void checkCondition(JsonNode node,String path,Map<String,JsonNode> fields,List<Map<String,Object>> errors){if(node.isObject()){JsonNode ref=node.get("field"),op=node.get("op");if(ref!=null&&!fields.containsKey(ref.asText()))add(errors,path,"Condition references an unknown field: "+ref.asText());if(op!=null&&!Set.of("EQ","NE","GT","GTE","LT","LTE","AND","OR","NOT","IN","CONTAINS").contains(op.asText().toUpperCase(Locale.ROOT)))add(errors,path+".op","Unsupported condition operator: "+op.asText());node.fields().forEachRemaining(e->checkCondition(e.getValue(),path+"."+e.getKey(),fields,errors));}else if(node.isArray()){for(JsonNode c:node)checkCondition(c,path,fields,errors);}}
    private void validateCalculations(JsonNode calculations,Map<String,JsonNode> fields,List<Map<String,Object>> errors){if(calculations.isMissingNode())return;if(!calculations.isArray()){add(errors,"calculations","Calculations must be an array");return;}Map<String,Set<String>> graph=new LinkedHashMap<>();int i=0;for(JsonNode calc:calculations){JsonNode steps=calc.path("steps");if(steps.isArray()&&!steps.isEmpty()){for(JsonNode step:steps){String key=step.path("key").asText("");if(!fields.containsKey(key))add(errors,"calculations["+i+"].steps","Calculation target is not a schema field: "+key);graph.put(key,expressionRefs(step.path("expr").asText(""),"calculations["+i+"].steps."+key,fields,errors));}}else{String key=calc.path("targetKey").asText("");if(!fields.containsKey(key))add(errors,"calculations["+i+"].targetKey","Calculation target is not a schema field: "+key);graph.put(key,expressionRefs(calc.path("expr").asText(""),"calculations["+i+"].expr",fields,errors));}i++;}Set<String> done=new HashSet<>(),active=new HashSet<>();for(String key:graph.keySet())visit(key,graph,done,active,errors);}
    private Set<String> expressionRefs(String expr,String path,Map<String,JsonNode> fields,List<Map<String,Object>> errors){Set<String> refs=new LinkedHashSet<>();if(expr.isBlank()||expr.length()>500||!SAFE_EXPR.matcher(expr).matches()){add(errors,path,"Expression is empty, too long, or contains unsupported syntax");return refs;}Matcher m=IDENT.matcher(expr);while(m.find()){String token=m.group(),root=token.contains(".")?token.substring(0,token.indexOf('.')):token;int end=m.end();while(end<expr.length()&&Character.isWhitespace(expr.charAt(end)))end++;if(end<expr.length()&&expr.charAt(end)=='('){if(!FUNCTIONS.contains(token))add(errors,path,"Unsupported expression function: "+token);continue;}if(Set.of("true","false","null","row").contains(root))continue;JsonNode f=fields.get(root);if(f==null){add(errors,path,"Expression references an unknown field: "+root);continue;}if(token.contains(".")){String child=token.substring(token.indexOf('.')+1);JsonNode cols=f.has("columns")?f.get("columns"):f.path("fields");if(!cols.isArray()||!containsKey(cols,child))add(errors,path,"Expression references an unknown repeating column: "+token);}refs.add(root);}return refs;}
    private boolean containsKey(JsonNode nodes,String key){for(JsonNode n:nodes)if(key.equals(n.path("key").asText()))return true;return false;}
    private void visit(String key,Map<String,Set<String>> graph,Set<String> done,Set<String> active,List<Map<String,Object>> errors){if(done.contains(key))return;if(!active.add(key)){add(errors,"calculations","Calculation dependency cycle detected at: "+key);return;}for(String ref:graph.getOrDefault(key,Set.of()))if(graph.containsKey(ref))visit(ref,graph,done,active,errors);active.remove(key);done.add(key);}
    private void add(List<Map<String,Object>> errors,String path,String message){errors.add(Map.of("path",path,"message",message));}
}
