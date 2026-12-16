package com.complexinnovators.udgms.generator.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.*;
import java.util.regex.*;

@Service
public class CalculationService {
 private static final Pattern ROW_REF=Pattern.compile("row\\.([A-Za-z][A-Za-z0-9_]*)");private final ObjectMapper mapper;public CalculationService(ObjectMapper mapper){this.mapper=mapper;}
 public ObjectNode calculate(JsonNode schema,ObjectNode original){ObjectNode values=original.deepCopy();List<JsonNode> pending=new ArrayList<>();for(JsonNode calc:schema.path("calculations")){JsonNode steps=calc.path("steps");if(steps.isArray()&&!steps.isEmpty())steps.forEach(pending::add);else pending.add(calc);}
  for(Iterator<JsonNode> it=pending.iterator();it.hasNext();){JsonNode step=it.next();if(!"ROW".equalsIgnoreCase(step.path("scope").asText()))continue;String expr=step.path("expr").asText(),target=step.path("key").asText();Matcher refs=ROW_REF.matcher(expr);Set<String> needed=new HashSet<>();while(refs.find())needed.add(refs.group(1));Iterator<Map.Entry<String,JsonNode>> roots=values.fields();while(roots.hasNext()){var entry=roots.next();if(!entry.getValue().isArray())continue;ArrayNode rows=(ArrayNode)entry.getValue();for(JsonNode rowNode:rows){if(!rowNode.isObject()||!needed.stream().allMatch(rowNode::has))continue;BigDecimal result=FormulaEvaluator.evaluate(expr,values,rowNode);((ObjectNode)rowNode).put(target,result.stripTrailingZeros());}}it.remove();}
  int prior=pending.size()+1;while(!pending.isEmpty()&&pending.size()<prior){prior=pending.size();for(Iterator<JsonNode> it=pending.iterator();it.hasNext();){JsonNode step=it.next();String expr=step.path("expr").asText(),target=step.path("key").asText(step.path("targetKey").asText());try{BigDecimal value=FormulaEvaluator.evaluate(expr,values,null);values.put(target,value.stripTrailingZeros());it.remove();}catch(IllegalArgumentException ex){if(!ex.getMessage().startsWith("Missing calculation value:"))throw ex;}}}if(!pending.isEmpty())throw new IllegalArgumentException("Calculation references unresolved values or dependencies");return values;}
}
