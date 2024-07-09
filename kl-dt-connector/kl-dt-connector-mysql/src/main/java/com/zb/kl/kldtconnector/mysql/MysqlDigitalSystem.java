package com.zb.kl.kldtconnector.mysql;

import com.zb.kl.kldtskeleton.digital_system.checker.DigitalSystemCheckerProvider;
import com.zb.kl.kldtskeleton.digital_system.checker.MysqlDigitalSystemChecker;
import com.zb.kl.kldtskeleton.digital_system.definition.DigitalSystem;
import com.zb.kl.kldtskeleton.digital_system.digital_system.database.DatabaseDigitalSystemConnParam;
import com.zb.kl.kldtskeleton.digital_system.digital_system.database.DatabaseServer;
import com.zb.kl.kldtmetadata.metadata.annotations.KLDigitalSystem;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceParameter;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceResult;
import com.zb.kl.kldtmetadata.types.DataSet;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.json.JSONObject;

import java.util.List;

/**
 * Mysql数字系统
 *
 * @author qianyue ❤ qingyun
 * @since 2024-05-20
 */
@KLDigitalSystem(name = "MYSQL")
public class MysqlDigitalSystem extends DigitalSystem<DatabaseDigitalSystemConnParam> {

    private static final Log logger = LogFactory.getLog(MysqlDigitalSystem.class);

    private DatabaseServer databaseServer;

    @Override
    public void init(DatabaseDigitalSystemConnParam connParam) {

        this.setConnParam(connParam);

        connParam.init();

        this.databaseServer = new MysqlDatabaseServer(connParam);
    }

    @Override
    public boolean checkConnected() {
        MysqlDigitalSystemChecker checker = (MysqlDigitalSystemChecker) DigitalSystemCheckerProvider.getDigitalSystemChecker(this.getDbType());
        return checker.checkConnect(this.getConnParam());
    }

    @KLServiceDefinition(name = "select", description = "查询数据列表")
    @KLServiceResult(name = "result", dataType = "DataSet")
    public DataSet select(@KLServiceParameter(name = "database", dataType = "STRING", extraInfos = {"isRequired: true"}) String database,
                          @KLServiceParameter(name = "tableName", dataType = "STRING", extraInfos = {"isRequired: true"}) String tableName,
                          @KLServiceParameter(name = "condition", dataType = "ARRAY", extraInfos = {"isRequired: false"},
                                  description = "[{\"column\": \"column1\"; \"value\": \"%value1%\"; \"type\": 1,\"condition\": \"like\"}]")
                          List<JSONObject> condition) throws Exception {

        if (!this.checkParams(database, tableName)) {
            throw new RuntimeException("Parameter database or tableName cannot be empty!");
        }

        return this.databaseServer.select(database, tableName, this.jsonArrayToListMap(condition));
    }

    @KLServiceDefinition(name = "selectPage", description = "分页查询数据列表")
    @KLServiceResult(name = "result", dataType = "DataSet")
    public DataSet selectPage(@KLServiceParameter(name = "database", dataType = "STRING", extraInfos = {"isRequired: true"}) String database,
                              @KLServiceParameter(name = "tableName", dataType = "STRING", extraInfos = {"isRequired: true"}) String tableName,
                              @KLServiceParameter(name = "currentPage", dataType = "LONG", extraInfos = {"isRequired: true"}) long currentPage,
                              @KLServiceParameter(name = "pageSize", dataType = "LONG", extraInfos = {"isRequired: true"}) long pageSize,
                              @KLServiceParameter(name = "condition", dataType = "JSON", extraInfos = {"isRequired: false"},
                                      description = "[{\"column\": \"column1\"; \"value\": \"%value1%\"; \"type\": 1,\"condition\": \"like\"}]")
                              List<JSONObject> condition) throws Exception {

        if (!this.checkParams(database, tableName)) {
            throw new RuntimeException("Parameter database or tableName cannot be empty!");
        }

        return this.databaseServer.selectPage(database, tableName, currentPage, pageSize, this.jsonArrayToListMap(condition));
    }

    @KLServiceDefinition(name = "selectSpecialColumn", description = "查询数据列表 指定列")
    @KLServiceResult(name = "result", dataType = "DataSet")
    public DataSet selectSpecialColumn(@KLServiceParameter(name = "database", dataType = "STRING", extraInfos = {"isRequired: true"}) String database,
                                       @KLServiceParameter(name = "tableName", dataType = "STRING", extraInfos = {"isRequired: true"}) String tableName,
                                       @KLServiceParameter(name = "columns", dataType = "STRING", extraInfos = {"isRequired: true"}) String columns,
                                       @KLServiceParameter(name = "condition", dataType = "JSON", extraInfos = {"isRequired: false"},
                                               description = "[{\"column\": \"column1\"; \"value\": \"%value1%\"; \"type\": 1,\"condition\": \"like\"}]")
                                       List<JSONObject> condition) throws Exception {

        if (!this.checkParams(database, tableName, columns)) {
            throw new RuntimeException("Parameter database or tableName or columns cannot be empty!");
        }

        return this.databaseServer.selectSpecialColumn(database, tableName, columns, this.jsonArrayToListMap(condition));
    }

    @KLServiceDefinition(name = "selectPageSpecialColumn", description = "分页查询数据列表 指定列")
    @KLServiceResult(name = "result", dataType = "DataSet")
    public DataSet selectPageSpecialColumn(@KLServiceParameter(name = "database", dataType = "STRING", extraInfos = {"isRequired: true"}) String database,
                                           @KLServiceParameter(name = "tableName", dataType = "STRING", extraInfos = {"isRequired: true"}) String tableName,
                                           @KLServiceParameter(name = "columns", dataType = "STRING", extraInfos = {"isRequired: true"}) String columns,
                                           @KLServiceParameter(name = "currentPage", dataType = "LONG", extraInfos = {"isRequired: true"}) long currentPage,
                                           @KLServiceParameter(name = "pageSize", dataType = "LONG", extraInfos = {"isRequired: true"}) long pageSize,
                                           @KLServiceParameter(name = "condition", dataType = "JSON", extraInfos = {"isRequired: false"},
                                                   description = "[{\"column\": \"column1\"; \"value\": \"%value1%\"; \"type\": 1,\"condition\": \"like\"}]")
                                           List<JSONObject> condition) throws Exception {

        if (!this.checkParams(database, tableName, columns)) {
            throw new RuntimeException("Parameter database or tableName or columns cannot be empty!");
        }

        return this.databaseServer.selectPageSpecialColumn(database, tableName, columns, currentPage, pageSize,
                this.jsonArrayToListMap(condition));
    }

    @KLServiceDefinition(name = "selectBySql", description = "查询数据列表 根据 sql")
    @KLServiceResult(name = "result", dataType = "DataSet")
    public DataSet selectBySql(@KLServiceParameter(name = "database", dataType = "STRING", extraInfos = {"isRequired: true"}) String database,
                               @KLServiceParameter(name = "sql", dataType = "STRING", extraInfos = {"isRequired: true"}) String sql) throws Exception {

        if (!this.checkParams(database, sql)) {
            throw new RuntimeException("Parameter database or sql cannot be empty!");
        }

        return this.databaseServer.selectBySql(database, sql);
    }

    @KLServiceDefinition(name = "selectPageBySql", description = "分页查询数据列表 根据 sql")
    @KLServiceResult(name = "result", dataType = "DataSet")
    public DataSet selectPageBySql(@KLServiceParameter(name = "database", dataType = "STRING", extraInfos = {"isRequired: true"}) String database,
                                   @KLServiceParameter(name = "sql", dataType = "STRING", extraInfos = {"isRequired: true"}) String sql,
                                   @KLServiceParameter(name = "currentPage", dataType = "LONG", extraInfos = {"isRequired: true"}) long currentPage,
                                   @KLServiceParameter(name = "pageSize", dataType = "LONG", extraInfos = {"isRequired: true"}) long pageSize) throws Exception {

        if (!this.checkParams(database, sql)) {
            throw new RuntimeException("Parameter database or sql cannot be empty!");
        }

        return this.databaseServer.selectPageBySql(database, sql, currentPage, pageSize);
    }
}
