package com.zb.kl.kldtskeleton.digital_system.digital_system.database;

import com.zb.kl.kldtmetadata.types.DataSet;

import java.util.List;
import java.util.Map;

/**
 * @author: guo hao
 * @date: 2024/5/22 10:55
 * @description: select server
 */
public interface SelectServer {

    /**
     * 查询数据列表
     * @param database
     * @param tableName
     * @param condition default and
     *      [
     *          {
     *              "column": "column1";   not null, eg: username、user_type...
     *              "value": "value1";   eg: "momo"、"zed,fizz, ..."]...
     *              "type": 1;   not null, eg: 1、2、3...
     *              "condition": "="   eg: "="、"like"、"in"...
     *          }
     *      ]
     *
     *      type:
     *          1: '=' '<' '>' '<=' '>=' '!=' like;
     *              eg: [{"column": "column1"; "value": "%value1%"; "type": 1,"condition": "like"}]
     *          2: 'in' 'not in';
     *              eg: [{"column": "column2"; "value": "item1,item2,item3,..."]; "type": 2,"condition": "in"}]
     *          3: 'between and';
     *              eg: [{"column": "column3"; "value": "item1,item2"]; "type": 3, "condition": null}] value.length() == 2
     *          4: 'is null' 'is not null';
     *              eg: [{"column": "column4"; "value": null; "type": 4, "condition": "is not null"}]
     *
     * @return
     * @throws Exception
     */
    DataSet select(String database, String tableName, List<Map<String, Object>> condition) throws Exception;

    /**
     * 查询数据列表 分页
     * @param database
     * @param tableName
     * @param currentPage
     * @param pageSize
     * @param condition
     * @return
     * @throws Exception
     */
    DataSet selectPage(String database, String tableName, long currentPage, long pageSize, List<Map<String, Object>> condition) throws Exception;

    /**
     * 查询数据列表 指定列
     * @param database
     * @param tableName
     * @param columns 逗号隔开 可指定别名
     * @param condition
     * @return
     * @throws Exception
     */
    DataSet selectSpecialColumn(String database, String tableName, String columns, List<Map<String, Object>> condition) throws Exception;

    /**
     * 分页查询数据列表 指定列
     * @param database
     * @param tableName
     * @param columns 逗号隔开 可指定别名
     * @param currentPage
     * @param pageSize
     * @param condition
     * @return
     * @throws Exception
     */
    DataSet selectPageSpecialColumn(String database, String tableName, String columns, long currentPage, long pageSize,
                                    List<Map<String, Object>> condition) throws Exception;

    /**
     * 查询数据列表 根据 sql
     * @param database
     * @param sql
     * @return
     * @throws Exception
     */
    DataSet selectBySql(String database, String sql) throws Exception;

    /**
     * 分页查询数据列表 根据 sql
     * @param database
     * @param sql
     * @param currentPage
     * @param pageSize
     * @return
     * @throws Exception
     */
    DataSet selectPageBySql(String database, String sql, long currentPage, long pageSize) throws Exception;
}
