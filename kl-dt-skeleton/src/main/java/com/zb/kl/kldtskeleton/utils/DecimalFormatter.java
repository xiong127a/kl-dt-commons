package com.zb.kl.kldtskeleton.utils;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @Author: wyt
 * @CreateTime: 2025-09-03  10:37
 * @Description: TODO
 */
public class DecimalFormatter {
    private static final Pattern DECIMAL_PATTERN =
            Pattern.compile("[-_]?[0-9]*[.,·/]?[0-9]+");
    private static final DecimalFormat DF = new DecimalFormat("0.00");

    /**
     * 修复并格式化小数格式
     *
     * @param text 输入的文本格式数字
     * @return 修复后的Double值，如果无法解析则返回null
     */
    public static Double fixDecimalFormat(String text) {
        if (text == null || text.trim().isEmpty()) {
            return null;
        }

        try {
            // 清理和标准化数字格式
            String normalized = normalizeDecimalString(text.trim());
            if (normalized != null) {
                return Double.parseDouble(normalized);
            }
        } catch (NumberFormatException e) {
            // 如果标准解析失败，尝试其他方法
            try {
                // 尝试使用BigDecimal进行更精确的解析
                String cleaned = cleanNumberString(text);
                if (!cleaned.isEmpty()) {
                    BigDecimal bd = new BigDecimal(cleaned);
                    return bd.doubleValue();
                }
            } catch (Exception ex) {
                // 忽略异常，返回null
            }
        }

        return null;
    }
    /**
     * 清理数字字符串，移除特殊字符
     *
     * @param text 输入文本
     * @return 清理后的数字字符串
     */
    private static String cleanNumberString(String text) {
        if (text == null) {
            return "";
        }

        // 替换常见的特殊字符
        String cleaned = text.trim()
                .replace("·", ".")      // 中点替换为小数点
                .replace(",", ".")      // 逗号替换为小数点
                .replace("/", ".")      // 斜杠替换为小数点
                .replaceAll("[^0-9.+-]", ""); // 移除其他非数字字符

        // 处理多个小数点的情况，只保留第一个
        int firstDot = cleaned.indexOf('.');
        if (firstDot != -1) {
            String beforeDot = cleaned.substring(0, firstDot + 1);
            String afterDot = cleaned.substring(firstDot + 1).replace(".", "");
            cleaned = beforeDot + afterDot;
        }

        // 处理多个正负号的情况，只保留开头的一个
        if (cleaned.length() > 1) {
            String sign = cleaned.startsWith("-") ? "-" :
                    cleaned.startsWith("+") ? "+" : "";
            String rest = cleaned.replaceAll("[+-]", "");
            cleaned = sign + rest;
        }

        return cleaned;
    }


    /**
     * 标准化小数字符串
     */
    public static String normalizeDecimalString(String input) {
        if (input == null || input.trim().isEmpty()) {
            return "0.00";
        }

        String cleaned = input.trim();

        // 处理特殊格式：.75 → 0.75
        if (cleaned.startsWith(".") && cleaned.length() > 1) {
            cleaned = "0" + cleaned;
        }

        // 替换各种分隔符为小数点
        cleaned = cleaned.replaceAll(",", ".")
                .replaceAll("·", ".")
                .replaceAll("/", ".");

        // 处理下划线表示负数的情况
        if (cleaned.startsWith("_")) {
            cleaned = "-" + cleaned.substring(1);
        }

        // 提取数字部分
        Matcher matcher = DECIMAL_PATTERN.matcher(cleaned);
        if (matcher.find()) {
            String numberStr = matcher.group();
            try {
                double number = Double.parseDouble(numberStr);
                return formatToTwoDecimals(number);
            } catch (NumberFormatException e) {
                return "0.00";
            }
        }

        return "0.00";
    }

    /**
     * 格式化到两位小数
     */
    private static String formatToTwoDecimals(double number) {
        try {
            return DF.format(number);
        } catch (Exception e) {
            return "0.00";
        }
    }
}
