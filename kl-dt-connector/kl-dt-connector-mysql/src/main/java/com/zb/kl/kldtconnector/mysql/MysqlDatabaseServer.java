package com.zb.kl.kldtconnector.mysql;

import com.zb.kl.kldtcommons.digital_system.digital_system.database.AbstractDatabaseServer;
import com.zb.kl.kldtcommons.digital_system.digital_system.database.DatabaseCustomParam;
import com.zb.kl.kldtcommons.digital_system.enums.StringEnum;
import com.zb.kl.kldtcommons.types.DataSet;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;
import java.util.Map;

/**
 * @author: guo hao
 * @date: 2024/5/22 15:48
 * @description: mysql database server
 */
public class MysqlDatabaseServer extends AbstractDatabaseServer {

    private static final Log logger = LogFactory.getLog(MysqlDatabaseServer.class);

    public MysqlDatabaseServer(DatabaseCustomParam customParam) {
        super(customParam.getDatabase(), customParam.getJdbcUrl(), customParam.getUser(), customParam.getPassword(),
                customParam.getDriverClassName());
    }

    @Override
    public DataSet select(String database, String tableName, List<Map<String, Object>> condition) throws Exception {
        if (!this.checkParams(database, tableName)) {
            throw new Exception("Parameter database or tableName cannot be empty!");
        }

        return this.selectSpecialColumn(database, tableName, StringEnum.SIGN_0.getCode(), condition);
    }

    @Override
    public DataSet selectPage(String database, String tableName, long currentPage, long pageSize, List<Map<String, Object>> condition) throws Exception {
        if (!this.checkParams(database, tableName)) {
            throw new Exception("Parameter database or tableName cannot be empty!");
        }

        return this.selectPageSpecialColumn(database, tableName, StringEnum.SIGN_0.getCode(), currentPage, pageSize, condition);
    }

    @Override
    public DataSet selectSpecialColumn(String database, String tableName, String columns, List<Map<String, Object>> condition) throws Exception {
        if (!this.checkParams(database, tableName, columns)) {
            throw new Exception("Parameter database or tableName or columns cannot be empty!");
        }

        String sql = this.buildSql(tableName, columns, condition);

        return this.selectBySql(database, sql);
    }

    @Override
    public DataSet selectPageSpecialColumn(String database, String tableName, String columns, long currentPage, long pageSize,
                                           List<Map<String, Object>> condition) throws Exception {
        if (!this.checkParams(database, tableName, columns)) {
            throw new Exception("Parameter database or tableName or columns cannot be empty!");
        }

        String sql = this.buildSql(tableName, columns, condition);

        return this.selectPageBySql(database, sql, currentPage, pageSize);
    }

    @Override
    public DataSet selectBySql(String database, String sql) throws Exception {
        if (!this.checkParams(database, sql)) {
            throw new Exception("Parameter database or sql cannot be empty!");
        }

        logger.info("sql = " + sql);

        try (Connection connection = this.getConnection(database);
             PreparedStatement statement = connection.prepareStatement(sql)) {

            ResultSet resultSet = statement.executeQuery();

            return this.convert(resultSet);
        }
    }

    @Override
    public DataSet selectPageBySql(String database, String sql, long currentPage, long pageSize) throws Exception {
        if (!this.checkParams(database, sql)) {
            throw new Exception("Parameter database or sql cannot be empty!");
        }

        long count = this.selectCount(database, sql);

        if (currentPage >= 0 && pageSize >= 0) {
            sql = this.buildLimitSql(sql, currentPage, pageSize);
        }

        logger.info("sql = " + sql);

        try (Connection connection = this.getConnection(database);
             PreparedStatement statement = connection.prepareStatement(sql)) {

            ResultSet resultSet = statement.executeQuery();

            return this.buildResult(currentPage, pageSize, count, this.totalPage(count, pageSize), this.convert(resultSet));
        }
    }

    @Override
    public DataSet getTableDDL(String database, String tableName) throws Exception {
        return null;
    }

    @Override
    public void createTable(String database, String ddl) throws Exception {

    }

    @Override
    public void deleteTable(String database, String tableName) throws Exception {

    }

    @Override
    public void updateTable(String database, String ddl) throws Exception {

    }
}
