package com.complexinnovators.udgms.generator.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.Iterator;
import java.util.regex.*;

@Service
public class GenerationRenderer {
 private static final Pattern VARIABLE=Pattern.compile("\\{\\{\\s*([A-Za-z][A-Za-z0-9_.]*)(?:\\s*\\|[^}]*)?\\s*}}");
 private final ObjectMapper mapper;public GenerationRenderer(ObjectMapper mapper){this.mapper=mapper;}
 public JsonNode render(JsonNode layout,JsonNode values){return renderNode(layout,values,null);}
 private JsonNode renderNode(JsonNode node,JsonNode values,JsonNode row){if(node.isObject()){
  String type=node.path("type").asText("");if("section".equalsIgnoreCase(type)&&node.has("if")&&!condition(node.path("if").asText(),values,row))return null;
  ObjectNode out=mapper.createObjectNode();Iterator<String> names=node.fieldNames();while(names.hasNext()){String name=names.next();if("renderedRows".equals(name))continue;JsonNode child=node.get(name);if("repeatingTable".equalsIgnoreCase(type)&&"columns".equals(name)){out.set(name,renderNode(child,values,row));continue;}JsonNode rendered=renderNode(child,values,row);if(rendered!=null)out.set(name,rendered);}
  if("repeatingTable".equalsIgnoreCase(type)){String source=node.path("source").asText();JsonNode rows=values.path(source),columns=node.path("columns");ArrayNode renderedRows=mapper.createArrayNode();if(rows.isArray())for(JsonNode item:rows){ObjectNode renderedRow=mapper.createObjectNode();if(columns.isArray())for(JsonNode col:columns){String header=col.path("header").asText(col.path("key").asText("column"));renderedRow.put(header,substitute(col.path("value").asText(""),values,item));}renderedRows.add(renderedRow);}out.set("renderedRows",renderedRows);}
  return out;
 }if(node.isArray()){ArrayNode arr=mapper.createArrayNode();for(JsonNode child:node){JsonNode rendered=renderNode(child,values,row);if(rendered!=null)arr.add(rendered);}return arr;}
 if(node.isTextual())return mapper.getNodeFactory().textNode(substitute(node.asText(),values,row));return node.deepCopy();}
 private String substitute(String text,JsonNode values,JsonNode row){Matcher m=VARIABLE.matcher(text);StringBuffer out=new StringBuffer();while(m.find()){JsonNode value=resolve(m.group(1),values,row);String replacement=value==null||value.isNull()?"":value.isValueNode()?value.asText():value.toString();m.appendReplacement(out,Matcher.quoteReplacement(replacement));}m.appendTail(out);return out.toString();}
 private JsonNode resolve(String path,JsonNode values,JsonNode row){String[] parts=path.split("\\.");JsonNode current="row".equals(parts[0])?row:values;int start="row".equals(parts[0])?1:0;for(int i=start;i<parts.length&&current!=null;i++)current=current.get(parts[i]);return current;}
 private boolean condition(String expr,JsonNode values,JsonNode row){try{return FormulaEvaluator.evaluate(expr,values,row).signum()!=0;}catch(Exception ignored){return false;}}
}
