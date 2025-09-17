package com.zb.kl.kldtppp.entity.dto;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

import java.util.List;

/**
 * @Author: wyt
 * @CreateTime: 2025-08-07  15:03
 * @Description: TODO
 */
@Getter
@Setter
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TableData {
    /**
     * 目标表名
     */
    private String tableName;

    /**
     * 文档数据
     */
    private List<ColumnValue> documentData;


    // 添加辅助方法
    public void addColumnValue(String columnName, Object columnValue, boolean isVector) {
        ColumnValue column = new ColumnValue();
        column.setColumnName(columnName);
        column.setColumnValue(columnValue);
        column.setIsVector(isVector);
        documentData.add(column);
    }

}
