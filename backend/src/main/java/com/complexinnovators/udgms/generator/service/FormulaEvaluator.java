package com.complexinnovators.udgms.generator.service;

import com.fasterxml.jackson.databind.JsonNode;
import java.math.*;
import java.util.*;

/** Small arithmetic parser; never evaluates user text as Java, JavaScript, or SpEL. */
public final class FormulaEvaluator {
 private final String input;private final JsonNode values,row;private int pos;
 private FormulaEvaluator(String input,JsonNode values,JsonNode row){this.input=input;this.values=values;this.row=row;}
 public static BigDecimal evaluate(String expression,JsonNode values,JsonNode row){FormulaEvaluator p=new FormulaEvaluator(expression,values,row);BigDecimal result=p.comparison();p.space();if(p.pos!=p.input.length())throw new IllegalArgumentException("Unexpected expression token");return result;}
 private BigDecimal comparison(){BigDecimal left=add();space();for(String op:List.of(">=","<=","==","!=",">","<")){if(take(op)){BigDecimal right=add();int cmp=left.compareTo(right);return switch(op){case ">="->bool(cmp>=0);case "<="->bool(cmp<=0);case "=="->bool(cmp==0);case "!="->bool(cmp!=0);case ">"->bool(cmp>0);default->bool(cmp<0);};}}return left;}
 private BigDecimal add(){BigDecimal n=multiply();while(true){space();if(take("+"))n=n.add(multiply());else if(take("-"))n=n.subtract(multiply());else return n;}}
 private BigDecimal multiply(){BigDecimal n=unary();while(true){space();if(take("*"))n=n.multiply(unary());else if(take("/")){BigDecimal d=unary();if(d.signum()==0)throw new ArithmeticException("Division by zero");n=n.divide(d,12,RoundingMode.HALF_UP).stripTrailingZeros();}else if(take("%")){BigDecimal d=unary();if(d.signum()==0)throw new ArithmeticException("Division by zero");n=n.remainder(d);}else return n;}}
 private BigDecimal unary(){space();if(take("-"))return unary().negate();if(take("+"))return unary();return primary();}
 private BigDecimal primary(){space();if(take("(")){BigDecimal n=comparison();space();expect(")");return n;}if(pos<input.length()&&(Character.isDigit(input.charAt(pos))||input.charAt(pos)=='.'))return number();String name=identifier();space();if(take("(")){List<BigDecimal> args=new ArrayList<>();space();if(!take(")")){do{args.add(comparison());space();}while(take(","));expect(")");}return function(name,args);}return resolve(name);}
 private BigDecimal function(String name,List<BigDecimal> a){return switch(name){case "sum"->{if(a.size()!=1)throw new IllegalArgumentException("sum expects one argument");yield a.get(0);}case "round"->{if(a.isEmpty()||a.size()>2)throw new IllegalArgumentException("round expects one or two arguments");int scale=a.size()==2?a.get(1).intValueExact():0;if(scale<0||scale>8)throw new IllegalArgumentException("round scale must be between 0 and 8");yield a.get(0).setScale(scale,RoundingMode.HALF_UP);}case "min"->{if(a.isEmpty())throw new IllegalArgumentException("min expects an argument");yield a.stream().min(BigDecimal::compareTo).orElseThrow();}case "max"->{if(a.isEmpty())throw new IllegalArgumentException("max expects an argument");yield a.stream().max(BigDecimal::compareTo).orElseThrow();}case "if"->{if(a.size()!=3)throw new IllegalArgumentException("if expects three arguments");yield a.get(0).signum()!=0?a.get(1):a.get(2);}default->throw new IllegalArgumentException("Unsupported function: "+name);};}
 private BigDecimal resolve(String path){String[] parts=path.split("\\.");if(parts.length>1&&"row".equals(parts[0]))return decimal(walk(row,Arrays.copyOfRange(parts,1,parts.length)),path);JsonNode root=values.get(parts[0]);if(root!=null&&root.isArray()&&parts.length==2){BigDecimal total=BigDecimal.ZERO;for(JsonNode item:root){JsonNode child=item.get(parts[1]);if(child!=null&&!child.isNull())total=total.add(decimal(child,path));}return total;}return decimal(walk(values,parts),path);}
 private JsonNode walk(JsonNode node,String[] parts){JsonNode current=node;for(String part:parts){if(current==null)return null;current=current.get(part);}return current;}
 private BigDecimal decimal(JsonNode n,String path){if(n==null||n.isNull())throw new IllegalArgumentException("Missing calculation value: "+path);if(n.isNumber())return n.decimalValue();if(n.isBoolean())return n.asBoolean()?BigDecimal.ONE:BigDecimal.ZERO;try{return new BigDecimal(n.asText());}catch(Exception e){throw new IllegalArgumentException("Calculation value is not numeric: "+path);}}
 private BigDecimal number(){int start=pos;while(pos<input.length()&&(Character.isDigit(input.charAt(pos))||input.charAt(pos)=='.'))pos++;return new BigDecimal(input.substring(start,pos));}
 private String identifier(){space();int start=pos;while(pos<input.length()&&(Character.isLetterOrDigit(input.charAt(pos))||input.charAt(pos)=='_'||input.charAt(pos)=='.'))pos++;if(start==pos)throw new IllegalArgumentException("Expected a number, field, or function");return input.substring(start,pos);}
 private void expect(String token){space();if(!take(token))throw new IllegalArgumentException("Expected '"+token+"'");}
 private boolean take(String token){if(input.startsWith(token,pos)){pos+=token.length();return true;}return false;}
 private void space(){while(pos<input.length()&&Character.isWhitespace(input.charAt(pos)))pos++;}
 private static BigDecimal bool(boolean b){return b?BigDecimal.ONE:BigDecimal.ZERO;}
}
