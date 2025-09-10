package com.zb.kl.kldtskeleton.utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @Author: wyt
 * @CreateTime: 2025-09-03  10:36
 * @Description: TODO
 */
public class JsonOptimizer {
    private static final ObjectMapper mapper = new ObjectMapper();

    /**
     * 全面优化JSON格式
     */
    public static String optimizeJson(String rawJson) {
        if (rawJson == null) return "{}";

        String optimized = rawJson;

        // 第一阶段：基础清理
        optimized = cleanBasicFormat(optimized);

        try {
            // 第二阶段：使用Jackson解析并修复节点
            JsonNode rootNode = mapper.readTree(optimized);
            fixAllNumericValues(rootNode);
            optimized = mapper.writeValueAsString(rootNode);
        } catch (Exception e) {
            // 如果解析失败，使用字符串级别的修复
            optimized = fixAllDecimalFormatsAtStringLevel(optimized);
        }

        return optimized;
    }

    /**
     * 递归修复JSON节点中的所有数值
     */
    private static void fixAllNumericValues(JsonNode node) {
        if (node.isObject()) {
            ObjectNode objectNode = (ObjectNode) node;
            var fieldNames = objectNode.fieldNames();

            while (fieldNames.hasNext()) {
                String fieldName = fieldNames.next();
                JsonNode value = objectNode.get(fieldName);

                if (value.isTextual() && isNumericValue(value.asText())) {
                    // 处理字符串形式的数值
                    String fixedValue = DecimalFormatter.normalizeDecimalString(value.asText());
                    try {
                        double numericValue = Double.parseDouble(fixedValue);
                        objectNode.put(fieldName, numericValue);
                    } catch (NumberFormatException e) {
                        // 保持原值
                    }
                } else if (value.isNumber()) {
                    // 处理数字形式的数值（包括 .75 这种格式）
                    double numericValue = value.asDouble();
                    String formattedValue = DecimalFormatter.normalizeDecimalString(Double.toString(numericValue));
                    try {
                        double finalValue = Double.parseDouble(formattedValue);
                        objectNode.put(fieldName, finalValue);
                    } catch (NumberFormatException e) {
                        // 保持原值
                    }
                } else if (value.isObject() || value.isArray()) {
                    fixAllNumericValues(value);
                }
            }
        } else if (node.isArray()) {
            for (JsonNode element : node) {
                fixAllNumericValues(element);
            }
        }
    }

    /**
     * 字符串级别的JSON修复（当JSON解析失败时使用）
     */
    private static String fixAllDecimalFormatsAtStringLevel(String json) {
        // 处理非字符串形式的数值（如：.75, 0,75 等）
        Pattern nakedPattern = Pattern.compile("\"([^\"]+)\"\\s*:\\s*([^\\s,\\]\\}]+)");
        Matcher nakedMatcher = nakedPattern.matcher(json);
        StringBuffer result = new StringBuffer();

        while (nakedMatcher.find()) {
            String fieldName = nakedMatcher.group(1);
            String fieldValue = nakedMatcher.group(2);

            if (isNumericValue(fieldValue) && isNumericFieldName(fieldName)) {
                String fixedValue = DecimalFormatter.normalizeDecimalString(fieldValue);
                nakedMatcher.appendReplacement(result, "\"" + fieldName + "\":" + fixedValue);
            } else {
                nakedMatcher.appendReplacement(result, nakedMatcher.group());
            }
        }
        nakedMatcher.appendTail(result);

        String intermediate = result.toString();

        // 处理字符串形式的数值
        Pattern stringPattern = Pattern.compile("\"([^\"]+)\"\\s*:\\s*\"([^\"]*[0-9][^\\\"]*)\"");
        Matcher stringMatcher = stringPattern.matcher(intermediate);
        result = new StringBuffer();

        while (stringMatcher.find()) {
            String fieldName = stringMatcher.group(1);
            String fieldValue = stringMatcher.group(2);

            if (isNumericValue(fieldValue) || isNumericFieldName(fieldName)) {
                String fixedValue = DecimalFormatter.normalizeDecimalString(fieldValue);
                stringMatcher.appendReplacement(result, "\"" + fieldName + "\":" + fixedValue);
            } else {
                stringMatcher.appendReplacement(result, stringMatcher.group());
            }
        }
        stringMatcher.appendTail(result);

        return result.toString();
    }

    /**
     * 基础格式清理
     */
    private static String cleanBasicFormat(String json) {
        return json.replaceAll("//.*", "")           // 移除单行注释
                .replaceAll("/\\*.*?\\*/", "")    // 移除多行注释
                .replaceAll("'([^']*)'", "\"$1\"") // 单引号转双引号
                .replaceAll(",\\s*}", "}")        // 修复尾随逗号
                .replaceAll(",\\s*\\]", "]");     // 修复数组尾随逗号
    }

    /**
     * 判断是否为数值内容
     */
    private static boolean isNumericValue(String value) {
        if (value == null) return false;

        // 检查是否包含数字和常见数值分隔符
        return value.matches(".*[0-9]+.*") &&
                (value.contains(".") || value.contains(",") ||
                        value.contains("·") || value.contains("/") ||
                        value.contains("_") || value.matches("^\\.[0-9]+$"));
    }

    /**
     * 判断字段名是否为数值字段
     */
    private static boolean isNumericFieldName(String fieldName) {
        if (fieldName == null) return false;

        String lowerName = fieldName.toLowerCase();
        return lowerName.contains("index") || lowerName.contains("value") ||
                lowerName.contains("rate") || lowerName.contains("score") ||
                lowerName.contains("ratio") || lowerName.contains("percent") ||
                lowerName.contains("coefficient") || lowerName.contains("weight") ||
                lowerName.contains("intensity") || lowerName.contains("level");
    }
}
