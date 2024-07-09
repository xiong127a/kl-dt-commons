package com.zb.kl.kldtskeleton.digital_system.digital_system.database;

import com.zb.kl.kldtmetadata.types.DataSet;

/**
 * @author: guo hao
 * @date: 2024/5/22 10:31
 * @description: table server
 */
public interface TableServer {

    /**
     * 获取指定数据表定义语言
     * @param database
     * @param tableName
     * @return
     * @throws Exception
     */
    default DataSet getTableDDL(String database, String tableName) throws Exception {
        return null;
    }

    /**
     * 创建数据表
     * @param database
     * @param ddl
     * @throws Exception
     */
    default void createTable(String database, String ddl) throws Exception {
    }

    /**
     * 删除数据表
     * @param database
     * @param tableName
     * @throws Exception
     */
    default void deleteTable(String database, String tableName) throws Exception {
    }

    /**
     * 修改数据表
     * @param database
     * @param ddl
     * @throws Exception
     */
    default void updateTable(String database, String ddl) throws Exception {
    }
}
