package com.zb.kl.kldtconnector.mysql;

import com.zb.kl.kldtcommons.digital_system.checker.DigitalSystemCheckerProvider;
import com.zb.kl.kldtcommons.digital_system.checker.MysqlDigitalSystemChecker;
import com.zb.kl.kldtcommons.digital_system.definition.DigitalSystem;
import com.zb.kl.kldtcommons.metadata.annotations.KLDigitalSystem;
import com.zb.kl.kldtcommons.metadata.annotations.KLServiceDefinition;
import com.zb.kl.kldtcommons.metadata.annotations.KLServiceParameter;
import com.zb.kl.kldtcommons.metadata.annotations.KLServiceResult;
import com.zb.kl.kldtcommons.types.DataSet;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import java.util.List;
import java.util.Map;

/**
 * Mysql数字系统
 *
 * @author qianyue ❤ qingyun
 * @since 2024-05-20
 */
@KLDigitalSystem(name = "MYSQL")
public class MysqlDigitalSystem extends DigitalSystem<MysqlDigitalSystemConnParam> {

    private static final Log logger = LogFactory.getLog(MysqlDigitalSystem.class);

    private MysqlDatabaseServer mysqlDatabaseServer;

    @Override
    public void init(MysqlDigitalSystemConnParam connParam) {

        this.setConnParam(connParam);

        connParam.init();

        MysqlCustomParam mysqlCustomParam = connParam.getCustomParam();
        this.mysqlDatabaseServer = new MysqlDatabaseServer(mysqlCustomParam.getDatabase(), mysqlCustomParam.getJdbcUrl(),
                mysqlCustomParam.getUser(), mysqlCustomParam.getPassword(), mysqlCustomParam.getDriverClassName());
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
                         @KLServiceParameter(name = "condition", dataType = "JSON", extraInfos = {"isRequired: false"},
                                description = "[{\"column\": \"column1\"; \"value\": \"%value1%\"; \"type\": 1,\"condition\": \"like\"}]")
                              List<Map<String, Object>> condition) {

        if (!this.checkParams(database, tableName)) {
            logger.error("Parameter database or tableName cannot be empty!");
            return new DataSet();
        }

        try {
            return this.mysqlDatabaseServer.select(database, tableName, condition);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @KLServiceDefinition(name = "selectPage", description = "分页查询数据列表")
    @KLServiceResult(name = "result", dataType = "DataSet")
    public DataSet selectPage(@KLServiceParameter(name = "database", dataType = "STRING", extraInfos = {"isRequired: true"}) String database,
                              @KLServiceParameter(name = "tableName", dataType = "STRING", extraInfos = {"isRequired: true"}) String tableName,
                              @KLServiceParameter(name = "currentPage", dataType = "LONG", extraInfos = {"isRequired: true"}) long currentPage,
                              @KLServiceParameter(name = "pageSize", dataType = "LONG", extraInfos = {"isRequired: true"}) long pageSize,
                              @KLServiceParameter(name = "condition", dataType = "JSON", extraInfos = {"isRequired: false"},
                                      description = "[{\"column\": \"column1\"; \"value\": \"%value1%\"; \"type\": 1,\"condition\": \"like\"}]")
                                  List<Map<String, Object>> condition) {

        if (!this.checkParams(database, tableName)) {
            logger.error("Parameter database or tableName cannot be empty!");
            return new DataSet();
        }

        try {
            return this.mysqlDatabaseServer.selectPage(database, tableName, currentPage, pageSize, condition);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @KLServiceDefinition(name = "selectSpecialColumn", description = "查询数据列表 指定列")
    @KLServiceResult(name = "result", dataType = "DataSet")
    public DataSet selectSpecialColumn(@KLServiceParameter(name = "database", dataType = "STRING", extraInfos = {"isRequired: true"}) String database,
                                       @KLServiceParameter(name = "tableName", dataType = "STRING", extraInfos = {"isRequired: true"}) String tableName,
                                       @KLServiceParameter(name = "columns", dataType = "STRING", extraInfos = {"isRequired: true"}) String columns,
                                       @KLServiceParameter(name = "condition", dataType = "JSON", extraInfos = {"isRequired: false"},
                                               description = "[{\"column\": \"column1\"; \"value\": \"%value1%\"; \"type\": 1,\"condition\": \"like\"}]")
                                           List<Map<String, Object>> condition) {

        if (!this.checkParams(database, tableName, columns)) {
            logger.error("Parameter database or tableName or columns cannot be empty!");
            return new DataSet();
        }

        try {
            return this.mysqlDatabaseServer.selectSpecialColumn(database, tableName, columns, condition);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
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
                                               List<Map<String, Object>> condition) {

        if (!this.checkParams(database, tableName, columns)) {
            logger.error("Parameter database or tableName or columns cannot be empty!");
            return new DataSet();
        }

        try {
            return this.mysqlDatabaseServer.selectPageSpecialColumn(database, tableName, columns, currentPage, pageSize, condition);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @KLServiceDefinition(name = "selectBySql", description = "查询数据列表 根据 sql")
    @KLServiceResult(name = "result", dataType = "DataSet")
    public DataSet selectBySql(@KLServiceParameter(name = "database", dataType = "STRING", extraInfos = {"isRequired: true"}) String database,
                               @KLServiceParameter(name = "sql", dataType = "STRING", extraInfos = {"isRequired: true"}) String sql) {

        if (!this.checkParams(database, sql)) {
            logger.error("Parameter database or sql cannot be empty!");
            return new DataSet();
        }

        try {
            return this.mysqlDatabaseServer.selectBySql(database, sql);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @KLServiceDefinition(name = "selectPageBySql", description = "分页查询数据列表 根据 sql")
    @KLServiceResult(name = "result", dataType = "DataSet")
    public DataSet selectPageBySql(@KLServiceParameter(name = "database", dataType = "STRING", extraInfos = {"isRequired: true"}) String database,
                               @KLServiceParameter(name = "sql", dataType = "STRING", extraInfos = {"isRequired: true"}) String sql,
                               @KLServiceParameter(name = "currentPage", dataType = "LONG", extraInfos = {"isRequired: true"}) long currentPage,
                               @KLServiceParameter(name = "pageSize", dataType = "LONG", extraInfos = {"isRequired: true"}) long pageSize) {

        if (!this.checkParams(database, sql)) {
            logger.error("Parameter database or sql cannot be empty!");
            return new DataSet();
        }

        try {
            return this.mysqlDatabaseServer.selectPageBySql(database, sql, currentPage, pageSize);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
