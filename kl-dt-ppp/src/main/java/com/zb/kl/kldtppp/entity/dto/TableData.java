package com.zb.kl.kldtppp.entity.dto;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

import java.io.*;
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
public class TableData implements Serializable {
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

    /**
     * 深拷贝方法
     * @return TableData的深拷贝副本
     */
    public TableData deepCopy() {
        try {
            // 使用序列化进行深拷贝
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            ObjectOutputStream oos = new ObjectOutputStream(bos);
            oos.writeObject(this);
            oos.flush();
            oos.close();

            ByteArrayInputStream bis = new ByteArrayInputStream(bos.toByteArray());
            ObjectInputStream ois = new ObjectInputStream(bis);
            TableData copy = (TableData) ois.readObject();
            ois.close();

            return copy;
        } catch (Exception e) {
            throw new RuntimeException("深拷贝失败", e);
        }
    }
}
