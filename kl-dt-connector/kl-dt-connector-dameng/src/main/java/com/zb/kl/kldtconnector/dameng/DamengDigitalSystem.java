package com.zb.kl.kldtconnector.dameng;

import cn.hutool.core.bean.BeanUtil;
import com.zb.kl.kldtmetadata.metadata.annotations.*;
import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtmetadata.utils.JSONUtilities;
import com.zb.kl.kldtskeleton.digital_system.definition.DigitalSystem;
import com.zb.kl.kldtskeleton.digital_system.digital_system.database.DatabaseDigitalSystemConnParam;
import com.zb.kl.kldtskeleton.digital_system.digital_system.database.DatabaseServer;
import com.zb.kl.kldtskeleton.utils.ThreadLocalUtil;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author: guo hao
 * @date: 2024/5/29 15:05
 * @description: dameng digital system
 */
@KLConfigurationTable(code = "authentication", name = "authentication", description = "认证信息", items = {
        @KLFieldDefinition(code = "host", name = "IP主机名", dataType = "STRING", ordinal = 0),
        @KLFieldDefinition(code = "port", name = "端口", dataType = "STRING", ordinal = 1),
        @KLFieldDefinition(code = "user", name = "用户名", dataType = "STRING", ordinal = 2),
        @KLFieldDefinition(code = "password", name = "密码", dataType = "STRING", ordinal = 3),
        @KLFieldDefinition(code = "database", name = "数据库名", dataType = "STRING", ordinal = 4),
})
@KLDigitalSystem(code = "DAMENG")
@KLDigitalTwin(code = "DAMENG", name = "达梦数字系统", description = "达梦数字系统")
@Slf4j
public class DamengDigitalSystem extends DigitalSystem<DatabaseDigitalSystemConnParam> {
    private final Map<String, DatabaseServer> databaseServerMap = new ConcurrentHashMap<>();

    @Override
    public void init(DatabaseDigitalSystemConnParam connParam) {

        this.setConnParam(connParam);

        connParam.init();

        databaseServerMap.put(ThreadLocalUtil.getEntityCode(), new DamengDatabaseServer(connParam));
    }

    @Override
    public boolean checkConnected() {
        return true;
    }

    /*@KLServiceDefinition(code = "select", name = "select", description = "查询数据列表")
    @KLServiceResult(code = "select", name = "select", dataType = "DataSet")
    public DataSet select(
            @KLServiceParameter(code = "select", name = "select", dataType = "STRING", extraInfos = {"isRequired: true"}) String database,
            @KLServiceParameter(code = "tableName", name = "tableName", dataType = "STRING", extraInfos = {"isRequired: true"}) String tableName,
            @KLServiceParameter(code = "condition", name = "condition", dataType = "ARRAY", extraInfos = {"isRequired: false"},
                    description = "[{\"column\": \"column1\"; \"value\": \"%value1%\"; \"type\": 1,\"condition\": \"like\"}]")
            List<JSONObject> condition) throws Exception {

        if (!this.checkParams(database, tableName)) {
            throw new RuntimeException("Parameter database or tableName cannot be empty!");
        }

        return databaseServerMap.get(ThreadLocalUtil.getEntityCode()).select(database, tableName, this.jsonArrayToListMap(condition));
    }

    @KLServiceDefinition(code = "selectPage", name = "selectPage", description = "分页查询数据列表")
    @KLServiceResult(code = "result", name = "result", dataType = "DataSet")
    public DataSet selectPage(
            @KLServiceParameter(code = "database", name = "database", dataType = "STRING", extraInfos = {"isRequired: true"}) String database,
            @KLServiceParameter(code = "tableName", name = "tableName", dataType = "STRING", extraInfos = {"isRequired: true"}) String tableName,
            @KLServiceParameter(code = "currentPage", name = "currentPage", dataType = "LONG", extraInfos = {"isRequired: true"}) long currentPage,
            @KLServiceParameter(code = "pageSize", name = "pageSize", dataType = "LONG", extraInfos = {"isRequired: true"}) long pageSize,
            @KLServiceParameter(code = "condition", name = "condition", dataType = "JSON", extraInfos = {"isRequired: false"},
                    description = "[{\"column\": \"column1\"; \"value\": \"%value1%\"; \"type\": 1,\"condition\": \"like\"}]")
            List<JSONObject> condition) throws Exception {

        if (!this.checkParams(database, tableName)) {
            throw new RuntimeException("Parameter database or tableName cannot be empty!");
        }

        return databaseServerMap.get(ThreadLocalUtil.getEntityCode()).selectPage(database, tableName, currentPage, pageSize, this.jsonArrayToListMap(condition));
    }*/

    @KLServiceDefinition(code = "select", name = "查询数据列表", description = "查询数据列表")
    @KLServiceResult(code = "result", name = "result", dataType = "DataSet")
    public DataSet select(
            @KLServiceParameter(code = "database", name = "database", dataType = "STRING", extraInfos = {"isRequired: true"}) String database,
            @KLServiceParameter(code = "tableName", name = "tableName", dataType = "STRING", extraInfos = {"isRequired: true"}) String tableName,
            @KLServiceParameter(code = "columns", name = "columns", dataType = "STRING", extraInfos = {"isRequired: false"}) String columns,
            @KLServiceParameter(code = "condition", name = "condition", dataType = "JSON", extraInfos = {"isRequired: false"},
                    description = "[{\"column\": \"column1\"; \"value\": \"%value1%\"; \"type\": 1,\"condition\": \"like\"}]")
            List<JSONObject> condition) throws Exception {

        if (!this.checkParams(database, tableName)) {
            throw new RuntimeException("Parameter database or tableName cannot be empty!");
        }

        init();
        if (null == columns) {
            return databaseServerMap.get(ThreadLocalUtil.getEntityCode()).select(database, tableName, this.jsonArrayToListMap(condition));
        }

        return databaseServerMap.get(ThreadLocalUtil.getEntityCode()).selectSpecialColumn(database, tableName, columns, this.jsonArrayToListMap(condition));
    }

    @KLServiceDefinition(code = "selectPage", name = "分页查询数据列表", description = "分页查询数据列表")
    @KLServiceResult(code = "result", name = "result", dataType = "DataSet")
    public DataSet selectPage(
            @KLServiceParameter(code = "database", name = "database", dataType = "STRING", extraInfos = {"isRequired: true"}) String database,
            @KLServiceParameter(code = "tableName", name = "tableName", dataType = "STRING", extraInfos = {"isRequired: true"}) String tableName,
            @KLServiceParameter(code = "columns", name = "columns", dataType = "STRING", extraInfos = {"isRequired: false"}) String columns,
            @KLServiceParameter(code = "currentPage", name = "currentPage", dataType = "LONG", extraInfos = {"isRequired: true"}) long currentPage,
            @KLServiceParameter(code = "pageSize", name = "pageSize", dataType = "LONG", extraInfos = {"isRequired: true"}) long pageSize,
            @KLServiceParameter(code = "condition", name = "condition", dataType = "JSON", extraInfos = {"isRequired: false"},
                    description = "[{\"column\": \"column1\"; \"value\": \"%value1%\"; \"type\": 1,\"condition\": \"like\"}]")
            List<JSONObject> condition) throws Exception {

        if (!this.checkParams(database, tableName)) {
            throw new RuntimeException("Parameter database or tableName cannot be empty!");
        }
        init();
        if (null == columns) {
            return databaseServerMap.get(ThreadLocalUtil.getEntityCode()).selectPage(database, tableName, currentPage, pageSize, this.jsonArrayToListMap(condition));
        }

        return databaseServerMap.get(ThreadLocalUtil.getEntityCode()).selectPageSpecialColumn(database, tableName, columns, currentPage, pageSize,
                this.jsonArrayToListMap(condition));
    }

    @KLServiceDefinition(code = "selectBySql", name = "根据sql查询数据列表", description = "查询数据列表 根据 sql")
    @KLServiceResult(code = "result", name = "result", dataType = "DataSet")
    public DataSet selectBySql(
            @KLServiceParameter(code = "database", name = "database", dataType = "STRING", extraInfos = {"isRequired: true"}) String database,
            @KLServiceParameter(code = "sql", name = "sql", dataType = "STRING", extraInfos = {"isRequired: true"}) String sql) throws Exception {

        if (!this.checkParams(database, sql)) {
            throw new RuntimeException("Parameter database or sql cannot be empty!");
        }

        init();
        return databaseServerMap.get(ThreadLocalUtil.getEntityCode()).selectBySql(database, sql);
    }

    @KLServiceDefinition(code = "selectPageBySql", name = "根据sql分页查询数据列表", description = "分页查询数据列表 根据 sql")
    @KLServiceResult(code = "result", name = "result", dataType = "DataSet")
    public DataSet selectPageBySql(
            @KLServiceParameter(code = "database", name = "database", dataType = "STRING", extraInfos = {"isRequired: true"}) String database,
            @KLServiceParameter(code = "sql", name = "sql", dataType = "STRING", extraInfos = {"isRequired: true"}) String sql,
            @KLServiceParameter(code = "currentPage", name = "currentPage", dataType = "LONG", extraInfos = {"isRequired: true"}) long currentPage,
            @KLServiceParameter(code = "pageSize", name = "pageSize", dataType = "LONG", extraInfos = {"isRequired: true"}) long pageSize) throws Exception {

        if (!this.checkParams(database, sql)) {
            throw new RuntimeException("Parameter database or sql cannot be empty!");
        }

        init();
        return databaseServerMap.get(ThreadLocalUtil.getEntityCode()).selectPageBySql(database, sql, currentPage, pageSize);
    }

    @Override
    public void init() {
        if (noUpdateDigitalSystem()) {
            return;
        }

        JSONObject jsonObject = JSONUtilities.readJSON(configInfoMap.get(ThreadLocalUtil.getEntityCode()));

        DatabaseDigitalSystemConnParam digitalSystemConnParam = new DatabaseDigitalSystemConnParam();

        BeanUtil.copyProperties(jsonObject.getJSONArray("authentication").getJSONObject(0).toMap(), digitalSystemConnParam);
        digitalSystemConnParam.setDriverClassName("dm.jdbc.driver.DmDriver");
        digitalSystemConnParam.setValidationQuery("select 1");
        String jdbcUrl = String.format("jdbc:dm://%s:%s/%s", digitalSystemConnParam.getHost(), digitalSystemConnParam.getPort(), digitalSystemConnParam.getDatabase());
        digitalSystemConnParam.setJdbcUrl(jdbcUrl);
        digitalSystemConnParam.setAddress(jdbcUrl);

        init(digitalSystemConnParam);
    }
}
