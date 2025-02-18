package com.zb.kl.kldtskeleton.utils;

import cn.hutool.core.util.StrUtil;
import org.json.JSONObject;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * @Author: wyt
 * @CreateTime: 2025-02-12  18:20
 * @Description: TODO
 */
public class QueryConverter {

    public static void main(String[] args) throws JsonProcessingException {
        String json = """
                {
                	"filters": [
                		{
                			"filters": [
                				{
                					"fieldName": "weight",
                					"type": "GE",
                					"value": 50
                				},
                				{
                					"fieldName": "weight",
                					"type": "LE",
                					"value": 60
                				}
                			],
                			"type": "AND"
                		},
                		{
                			"fieldName": "name",
                			"type": "EQ",
                			"value": "小红"
                		},
                		{
                			"fieldName": "name",
                			"expression": "小吕",
                			"isCaseSensitive": true,
                			"type": "MATCHES"
                		},
                		{
                			"fieldName": "name",
                			"values": [
                				"a",
                				"b"
                			],
                			"type": "IN"
                		}
                	],
                	"type": "And"
                }
                """;

        String sqlWhereClause = convertToSqlWhereClause(json, true);
        System.out.println("Generated WHERE clause: " + sqlWhereClause);

        List<Object> values = convertToSqlWhereValue(json);
        values.forEach(System.out::println);

        List<String> list = new ArrayList<>();
        list.add("a1");
        list.add("b1");
        list.add("c1");
        list.add("d1");
        System.out.println(String.join(",", list));
    }

    @Data
    // 定义数据模型
    public static class Filter {
        List<Filter> filters;
        String fieldName;
        Object value;
        List<Object> values;
        String expression;
        Boolean isCaseSensitive;
        String type;
    }
    @Data
    // 定义根过滤器类
    public static class RootFilter {
        List<Filter> filters;
        String type;
    }

    private static String formatValue(Object value) {
        if (value instanceof String) {
            return "'" + value + "'";
        } else if (value instanceof Number) {
            return value.toString();
        } else {
            // 默认处理方式，假设其他类型也需要加引号
            return "'" + value + "'";
        }
    }

    private static String formatValuesList(List<Object> values) {
        return values.stream()
                .map(QueryConverter::formatValue)
                .reduce((a, b) -> a + ", " + b)
                .orElse("");
    }

    public static String convertToSqlWhereClause(String json, boolean isShowVale){
        if(StrUtil.isEmpty(json)){
            return null;
        }
        try {
            ObjectMapper mapper = new ObjectMapper();
            RootFilter rootFilter = mapper.readValue(json, RootFilter.class);

            StringBuilder sqlWhereClause = new StringBuilder();
            buildSqlWhereClause(rootFilter.getFilters(), sqlWhereClause, rootFilter.getType(), isShowVale);

            return sqlWhereClause.toString();
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    public static List<Object> convertToSqlWhereValue(String json){
        if(StrUtil.isEmpty(json)){
            return null;
        }
        try {
            ObjectMapper mapper = new ObjectMapper();
            RootFilter rootFilter = mapper.readValue(json, RootFilter.class);
            List<Object> values = new ArrayList<>();
            buildSqlWhereValue(rootFilter.getFilters(), values);
            return values;
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 构建SQL WHERE子句值
     * @param filters 过滤器列表
     * @param value 值列表
     */
    public static void buildSqlWhereValue(List<Filter> filters, List<Object> value){
        for (Filter filter : filters) {
            if (filter.getFilters() != null && !filter.getFilters().isEmpty()) {
                buildSqlWhereValue(filter.getFilters(), value);
            } else {
                switch (filter.getType().toUpperCase()) {
                    case "IN":
                    case "NOTIN":
                        value.addAll(filter.getValues());
                        break;
                    case "MATCHES":
                        value.add(filter.getExpression());
                        break;
                    default:
                        value.add(filter.getValue());
                        break;
                }
            }
        }
    }

    /**
     * 构建SQL WHERE子句
     * @param filters      过滤器列表
     * @param whereClause  WHERE子句构建器
     * @param outerType    外层类型（AND或OR）
     * @param isShowVale   是否显示值
     */
    private static void buildSqlWhereClause(List<Filter> filters, StringBuilder whereClause, String outerType, boolean isShowVale) {
        for (int i = 0; i < filters.size(); i++) {
            if (i > 0) {
                whereClause.append(" ").append(outerType).append(" ");
            }
            Filter filter = filters.get(i);
            if (filter.getFilters() != null && !filter.getFilters().isEmpty()) {
                whereClause.append("(");
                buildSqlWhereClause(filter.getFilters(), whereClause, filter.getType(), isShowVale);
                whereClause.append(")");
            } else {
                switch (filter.getType().toUpperCase()) {
                    case "EQ":
                        whereClause.append(filter.getFieldName()).append(" = ").append(isShowVale ? formatValue(filter.getValue()) : "?");
                        break;
                    case "NE":
                        whereClause.append(filter.getFieldName()).append(" != ").append(isShowVale ? formatValue(filter.getValue()) : "?");
                        break;
                    case "GT":
                        whereClause.append(filter.getFieldName()).append(" > ").append(isShowVale ? formatValue(filter.getValue()) : "?");
                        break;
                    case "LT":
                        whereClause.append(filter.getFieldName()).append(" < ").append(isShowVale ? formatValue(filter.getValue()) : "?");
                        break;
                    case "GE":
                        whereClause.append(filter.getFieldName()).append(" >= ").append(isShowVale ? formatValue(filter.getValue()) : "?");
                        break;
                    case "LE":
                        whereClause.append(filter.getFieldName()).append(" <= ").append(isShowVale ? formatValue(filter.getValue()) : "?");
                        break;
                    case "LIKE":
                        whereClause.append(filter.getFieldName()).append(" LIKE ").append(isShowVale ? formatValue("%" + filter.getValue() + "%") : "?");
                        break;
                    case "NOTLIKE":
                        whereClause.append(filter.getFieldName()).append(" NOT LIKE ").append(isShowVale ? formatValue("%" + filter.getValue() + "%") : "?");
                        break;
                    case "IN":
                        whereClause.append(filter.getFieldName()).append(" IN (");
                        if(isShowVale){
                            whereClause.append(formatValuesList(filter.getValues()));
                        }else{
                            whereClause.append("?,".repeat(filter.getValues().size()));
                            whereClause.deleteCharAt(whereClause.length() - 1);
                        }
                        whereClause.append(")");
                        break;
                    case "NOTIN":
                        whereClause.append(filter.getFieldName()).append(" NOT IN (");
                        if(isShowVale){
                            whereClause.append(formatValuesList(filter.getValues()));
                        }else{
                            whereClause.append("?,".repeat(filter.getValues().size()));
                            whereClause.deleteCharAt(whereClause.length() - 1);
                        }
                        whereClause.append(")");
                        break;
                    case "MATCHES":
                        whereClause.append(filter.getFieldName());
                        if (filter.getIsCaseSensitive() != null && filter.getIsCaseSensitive()) {
                            whereClause.append(" = ").append(isShowVale ? formatValue(filter.getExpression()) : "?");
                        } else {
                            whereClause.append(" = LOWER('").append(filter.getExpression()).append("')");
                        }
                        break;
                    default:
                        throw new IllegalArgumentException("Unsupported operator: " + filter.getType());
                }
            }
        }
    }
}
