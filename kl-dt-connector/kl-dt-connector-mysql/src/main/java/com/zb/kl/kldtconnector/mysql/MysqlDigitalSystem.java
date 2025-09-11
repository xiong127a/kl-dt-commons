package com.zb.kl.kldtconnector.mysql;

import cn.hutool.core.bean.BeanUtil;
import com.zb.kl.kldtmetadata.metadata.annotations.*;
import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtmetadata.utils.JSONUtilities;
import com.zb.kl.kldtskeleton.digital_system.checker.DigitalSystemCheckerProvider;
import com.zb.kl.kldtskeleton.digital_system.checker.MysqlDigitalSystemChecker;
import com.zb.kl.kldtskeleton.digital_system.definition.DigitalSystem;
import com.zb.kl.kldtskeleton.digital_system.digital_system.database.DatabaseDigitalSystemConnParam;
import com.zb.kl.kldtskeleton.digital_system.digital_system.database.DatabaseServer;
import com.zb.kl.kldtskeleton.utils.ThreadLocalUtil;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;

import java.util.List;
import java.util.Map;

/**
 * Mysql数字系统
 *
 * @author qianyue ❤ qingyun
 * @since 2024-05-20
 */

@KLConfigurationTables(definitions = {
        @KLConfigurationTable(code = "authentication", name = "authentication", description = "认证信息", items = {
                @KLFieldDefinition(code = "host", name = "IP主机名", dataType = "STRING", ordinal = 0),
                @KLFieldDefinition(code = "port", name = "端口", dataType = "STRING", ordinal = 1),
                @KLFieldDefinition(code = "user", name = "用户名", dataType = "STRING", ordinal = 2),
                @KLFieldDefinition(code = "password", name = "密码", dataType = "STRING", ordinal = 3),
                @KLFieldDefinition(code = "database", name = "数据库名", dataType = "STRING", ordinal = 4),
        })
})
@Slf4j
@KLDigitalSystem(code = "MYSQL")
@KLDigitalTwin(code = "MYSQL", name = "MYSQL数字系统", description = "MYSQL数字系统")
public class MysqlDigitalSystem extends DigitalSystem<DatabaseDigitalSystemConnParam, DatabaseServer> {

    @Override
    public void init(DatabaseDigitalSystemConnParam connParam) {

        this.setConnParam(connParam);

        connParam.init();
        datasource = new MysqlDatabaseServer(connParam);
        if (noDigitalSystemEntityInvoke()) {
            return;
        }
        entityDatasourceMap.put(ThreadLocalUtil.getEntityCode(), datasource);
    }

    @Override
    public boolean checkConnected() {
        MysqlDigitalSystemChecker checker = (MysqlDigitalSystemChecker) DigitalSystemCheckerProvider.getDigitalSystemChecker(this.getDbType());
        return checker.checkConnect(this.getConnParam());
    }

    /*@KLServiceDefinition(code = "select", name = "select", description = "查询数据列表")
    @KLServiceResult(code = "result", name = "result", dataType = "DataSet")
    public DataSet select(@KLServiceParameter(code = "database", name = "database", dataType = "STRING", extraInfos = {"isRequired: true"}) String database,
                          @KLServiceParameter(code = "tableName", name = "tableName", dataType = "STRING", extraInfos = {"isRequired: true"}) String tableName,
                          @KLServiceParameter(code = "condition", name = "condition", dataType = "ARRAY", extraInfos = {"isRequired: false"},
                                  description = "[{\"column\": \"column1\"; \"value\": \"%value1%\"; \"type\": 1,\"condition\": \"like\"}]")
                          List<JSONObject> condition) throws Exception {

        if (!this.checkParams(database, tableName)) {
            throw new RuntimeException("Parameter database or tableName cannot be empty!");
        }

        return this.entityServiceMap.get(ThreadLocalUtil.getEntityCode()).select(database, tableName, this.jsonArrayToListMap(condition));
    }

    @KLServiceDefinition(code = "selectPage", name = "selectPage", description = "分页查询数据列表")
    @KLServiceResult(code = "result", name = "result", dataType = "DataSet")
    public DataSet selectPage(@KLServiceParameter(code = "database", name = "database", dataType = "STRING", extraInfos = {"isRequired: true"}) String database,
                              @KLServiceParameter(code = "tableName", name = "tableName", dataType = "STRING", extraInfos = {"isRequired: true"}) String tableName,
                              @KLServiceParameter(code = "currentPage", name = "currentPage", dataType = "LONG", extraInfos = {"isRequired: true"}) long currentPage,
                              @KLServiceParameter(code = "pageSize", name = "pageSize", dataType = "LONG", extraInfos = {"isRequired: true"}) long pageSize,
                              @KLServiceParameter(code = "condition", name = "condition", dataType = "JSON", extraInfos = {"isRequired: false"},
                                      description = "[{\"column\": \"column1\"; \"value\": \"%value1%\"; \"type\": 1,\"condition\": \"like\"}]")
                              List<JSONObject> condition) throws Exception {

        if (!this.checkParams(database, tableName)) {
            throw new RuntimeException("Parameter database or tableName cannot be empty!");
        }

        return this.entityServiceMap.get(ThreadLocalUtil.getEntityCode()).selectPage(database, tableName, currentPage, pageSize, this.jsonArrayToListMap(condition));
    }*/

    @KLServiceDefinition(code = "select", name = "查询", description = "查询数据列表")
    @KLServiceResult(code = "result", name = "result", dataType = "DataSet")
    public DataSet select(@KLServiceParameter(code = "database", name = "database", dataType = "STRING", extraInfos = {"isRequired: true"}) String database,
                          @KLServiceParameter(code = "tableName", name = "tableName", dataType = "STRING", extraInfos = {"isRequired: true"}) String tableName,
                          @KLServiceParameter(code = "columns", name = "columns", dataType = "STRING", extraInfos = {"isRequired: false"}) String columns,
                          @KLServiceParameter(code = "condition", name = "condition", dataType = "JSON", extraInfos = {"isRequired: false"},
                                  description = "[{\"column\": \"column1\"; \"value\": \"%value1%\"; \"type\": 1,\"condition\": \"like\"}]")
                          List<JSONObject> condition) throws Exception {

        if (!this.checkParams(database, tableName)) {
            throw new RuntimeException("Parameter database or tableName cannot be empty!");
        }

        init();
        if (columns == null) {
            if (noDigitalSystemEntityInvoke()) {
                return datasource.select(database, tableName, this.jsonArrayToListMap(condition));
            }
            return this.entityDatasourceMap.get(ThreadLocalUtil.getEntityCode()).select(database, tableName, this.jsonArrayToListMap(condition));
        }

        if (noDigitalSystemEntityInvoke()) {
            return datasource.selectSpecialColumn(database, tableName, columns, this.jsonArrayToListMap(condition));
        }
        return this.entityDatasourceMap.get(ThreadLocalUtil.getEntityCode()).selectSpecialColumn(database, tableName, columns, this.jsonArrayToListMap(condition));
    }

    @KLServiceDefinition(code = "selectPage", name = "分页查询", description = "分页查询数据列表")
    @KLServiceResult(code = "result", name = "result", dataType = "DataSet")
    public DataSet selectPage(@KLServiceParameter(code = "database", name = "database", dataType = "STRING", extraInfos = {"isRequired: true"}) String database,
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
        if (columns == null) {
            if (noDigitalSystemEntityInvoke()) {
                return datasource.selectPage(database, tableName, currentPage, pageSize, this.jsonArrayToListMap(condition));
            }
            return this.entityDatasourceMap.get(ThreadLocalUtil.getEntityCode()).selectPage(database, tableName, currentPage, pageSize, this.jsonArrayToListMap(condition));
        }

        if (noDigitalSystemEntityInvoke()) {
            return datasource.selectPageSpecialColumn(database, tableName, columns, currentPage, pageSize,
                    this.jsonArrayToListMap(condition));
        }
        return this.entityDatasourceMap.get(ThreadLocalUtil.getEntityCode()).selectPageSpecialColumn(database, tableName, columns, currentPage, pageSize,
                this.jsonArrayToListMap(condition));
    }

    @KLServiceDefinition(code = "selectBySql", name = "根据SQL查询", description = "查询数据列表 根据 sql")
    @KLServiceResult(code = "result", name = "result", dataType = "DataSet")
    public DataSet selectBySql(@KLServiceParameter(code = "database", name = "database", dataType = "STRING", extraInfos = {"isRequired: true"}) String database,
                               @KLServiceParameter(code = "sql", name = "sql", dataType = "STRING", extraInfos = {"isRequired: true"}) String sql) throws Exception {

        if (!this.checkParams(database, sql)) {
            throw new RuntimeException("Parameter database or sql cannot be empty!");
        }
        init();
        if (noDigitalSystemEntityInvoke()) {
            return datasource.selectBySql(database, sql);
        }
        return this.entityDatasourceMap.get(ThreadLocalUtil.getEntityCode()).selectBySql(database, sql);
    }

    @KLServiceDefinition(code = "selectPageBySql", name = "根据SQL分页查询", description = "分页查询数据列表 根据 sql")
    @KLServiceResult(code = "result", name = "result", dataType = "DataSet")
    public DataSet selectPageBySql(@KLServiceParameter(code = "database", name = "database", dataType = "STRING", extraInfos = {"isRequired: true"}) String database,
                                   @KLServiceParameter(code = "sql", name = "sql", dataType = "STRING", extraInfos = {"isRequired: true"}) String sql,
                                   @KLServiceParameter(code = "currentPage", name = "currentPage", dataType = "LONG", extraInfos = {"isRequired: true"}) long currentPage,
                                   @KLServiceParameter(code = "pageSize", name = "pageSize", dataType = "LONG", extraInfos = {"isRequired: true"}) long pageSize) throws Exception {

        if (!this.checkParams(database, sql)) {
            throw new RuntimeException("Parameter database or sql cannot be empty!");
        }
        init();
        if (noDigitalSystemEntityInvoke()) {
            return datasource.selectPageBySql(database, sql, currentPage, pageSize);
        }
        return this.entityDatasourceMap.get(ThreadLocalUtil.getEntityCode()).selectPageBySql(database, sql, currentPage, pageSize);
    }

    @Override
    public void init() {
        if (noDigitalSystemEntityInvoke()) {
            // 如果不是通过数字系统实体调用时，不需要这种方式初始化
            log.warn("不是数字系统实体调用服务，不需要通过这种方式初始化");
            return;
        }
        if (noUpdateDigitalSystemEntityConfig()) {
            return;
        }

        JSONObject jsonObject = JSONUtilities.readJSON(configInfoMap.get(ThreadLocalUtil.getEntityCode()));
        Map<String, Object> stringObjectMap = jsonObject.getJSONArray("authentication").getJSONObject(0).toMap();
        log.info("init database digital system, param: {}", stringObjectMap);

        DatabaseDigitalSystemConnParam digitalSystemConnParam = new DatabaseDigitalSystemConnParam();

        BeanUtil.copyProperties(stringObjectMap, digitalSystemConnParam);
        digitalSystemConnParam.setDriverClassName("com.mysql.cj.jdbc.Driver");
        digitalSystemConnParam.setValidationQuery("select 1");
        digitalSystemConnParam.setJdbcUrl(String.format("jdbc:mysql://%s:%s/%s", digitalSystemConnParam.getHost(), digitalSystemConnParam.getPort(), digitalSystemConnParam.getDatabase()));

        init(digitalSystemConnParam);
    }
}
