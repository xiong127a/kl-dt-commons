package com.zb.kl.kldtcommons.digital_system.digital_system.database;

import com.zb.kl.kldtcommons.types.DataSet;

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
    DataSet getTableDDL(String database, String tableName) throws Exception;

    /**
     * 创建数据表
     * @param database
     * @param ddl
     * @throws Exception
     */
    void createTable(String database, String ddl) throws Exception;

    /**
     * 删除数据表
     * @param database
     * @param tableName
     * @throws Exception
     */
    void deleteTable(String database, String tableName) throws Exception;

    /**
     * 修改数据表
     * @param database
     * @param ddl
     * @throws Exception
     */
    void updateTable(String database, String ddl) throws Exception;
}
