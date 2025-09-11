package com.zb.kl.kldtcommons.entity.dto;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * @Author: wyt
 * @CreateTime: 2024-12-18  17:51
 * @Description: TODO
 */
@Getter
@Setter
@ToString
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DataBaseTableInfo {
    // 列名
    String columnName;
    // 类型 VARCHAR(100)
    String columnType;
    // 长度
    Integer columnLength;

    Object columnValue;

    public DataBaseTableInfo(String columnName, String columnType){
        this.columnName = columnName;
        this.columnType = columnType;
        this.columnLength = extractLength(columnType);
    }

    public void setColumnType(String columnType) {
        this.columnType = columnType;
        this.columnLength = extractLength(columnType);
    }

    private Integer extractLength(String columnType) {
        Pattern pattern = Pattern.compile("\\((\\d+)\\)");
        Matcher matcher = pattern.matcher(columnType);
        if (matcher.find()) {
            return Integer.parseInt(matcher.group(1));
        }
        return null;
    }
}
