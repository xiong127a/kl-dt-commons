package com.zb.kl.kldtskeleton.digital_system.digital_system.database;

import com.zb.kl.kldtmetadata.metadata.FieldDefinition;
import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtmetadata.types.DataType;
import com.zb.kl.kldtmetadata.types.basictypes.*;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.kldtskeleton.digital_system.enums.JdbcType;
import com.zb.kl.kldtskeleton.digital_system.enums.StringEnum;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;

import java.sql.*;
import java.util.List;
import java.util.Map;

/**
 * @author: guo hao
 * @date: 2024/5/22 14:43
 * @description: abstract database server
 */
public abstract class AbstractDatabaseServer implements DatabaseServer {

    private static final Log logger = LogFactory.getLog(AbstractDatabaseServer.class);
    protected final DatabaseDigitalSystemConnParam customParam;
    private final DatabaseConnectionPoolManager connectionPoolManager;

    public AbstractDatabaseServer(DatabaseDigitalSystemConnParam customParam) {
        this.customParam = customParam;
        this.connectionPoolManager = DatabaseConnectionPoolManager.getInstance();
        this.connectionPoolManager.initConnectionPool(customParam.getDatabase(), this.buildJdbcUrl(), customParam.getUser(),
                customParam.getPassword(), customParam.getDriverClassName());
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

    /**
     * build jdbc url
     * @return
     */
    protected abstract String buildJdbcUrl();

    /**
     * build sql
     * @param tableName
     * @param columns
     * @param conditions
     * @return
     */
    protected abstract String buildSql(String tableName, String columns, List<Map<String, Object>> conditions);

    /**
     * obtain database connection
     * @param database
     * @return
     * @throws Exception
     */
    public Connection getConnection(String database) throws Exception {
        return this.connectionPoolManager.getConnection(database);
    }

    /**
     * obtain connection pool manager
     * @return
     */
    public DatabaseConnectionPoolManager getConnectionPoolManager() {
        return connectionPoolManager;
    }

    /**
     * check params
     * @param params
     * @return
     */
    public boolean checkParams(Object... params) {
        if (ObjectUtils.isEmpty(params)) {
            return false;
        }

        for (Object param : params) {
            if (!ObjectUtils.isEmpty(param)) {
                continue;
            }

            return false;
        }

        return true;
    }

    /**
     * select count
     * @param database
     * @param sql
     * @return
     * @throws Exception
     */
    public long selectCount(String database, String sql) throws Exception {

        StringBuilder stringBuilder = new StringBuilder(sql);

        int length = StringEnum.SELECT.getName().length();
        int start = stringBuilder.indexOf(StringEnum.SELECT.getName());
        int end = stringBuilder.indexOf(StringEnum.FROM.getName());
        sql = stringBuilder.delete(start + length, end)
                .insert(start + length, StringEnum.COUNT.getCode()).toString();

        try (Connection connection = this.getConnection(database);
             PreparedStatement statement = connection.prepareStatement(sql)) {

            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                return resultSet.getLong(1);
            }

            return 0;
        }
    }

    /**
     * build limit sql
     * @param sql
     * @param currentPage
     * @param pageSize
     * @return
     */
    public String buildLimitSql(String sql, long currentPage, long pageSize) {
        long start;
        if (currentPage == 1) {
            start = 0;
        } else {
            start = (currentPage - 1) * pageSize;
        }

        if (sql.contains(StringEnum.SIGN_20.getCode())) {
            sql = sql.replace(StringEnum.SIGN_20.getCode(),
                    StringEnum.LIMIT.getCode() + start + StringEnum.SIGN_2.getCode() + pageSize);
        }

        return sql;
    }

    /**
     * calculate totalPage
     * @param count
     * @param pageSize
     * @return
     */
    public long totalPage(long count, long pageSize) {
        long totalPage;
        if (pageSize > 0) {
            if ((count % pageSize) > 0) {
                totalPage = count / pageSize + 1;
            } else {
                totalPage = count / pageSize;
            }
        } else {
            totalPage = 1;
        }

        return totalPage;
    }

    /**
     * data type convert
     * boolean byte char short int flot double long
     * @param resultSet
     * @return
     * @throws Exception
     */
    public DataSet convert(ResultSet resultSet) throws Exception {

        DataSet dataSet = new DataSet();

        String jdbcType;
        DataType dataType;
        FieldDefinition definition;
        ResultSetMetaData metaData = resultSet.getMetaData();
        int columnCount = metaData.getColumnCount();
        String[] columnNames = new String[columnCount];
        String[] jdbcTypes = new String[columnCount];
        for (int i = 0; i < columnCount; i++) {
            definition = new FieldDefinition();
            String columnName = metaData.getColumnName(i + 1);
            definition.setName(columnName);
            definition.setCode(columnName);

            jdbcType = metaData.getColumnTypeName(i + 1);

            dataType = this.getDataTypeByJdbcType(jdbcType);
            if (dataType == null) {
                continue;
            }

            definition.setDataType(dataType.name());
            dataSet.addField(definition);

            columnNames[i] = definition.getName();
            jdbcTypes[i] = jdbcType;
        }

        KVCollection row;
        while (resultSet.next()) {

            row = new KVCollection();

            for (int i = 0; i < columnCount; i++) {
                if (!StringUtils.hasText(jdbcType = jdbcTypes[i])) {
                    continue;
                }

                this.convertType(resultSet, row, jdbcType, columnNames, i);
            }

            dataSet.addRow(row);
        }

        return dataSet;
    }

    /**
     * obtain DataType by jdbc type
     * @param jdbcType
     * @return
     */
    public DataType getDataTypeByJdbcType(String jdbcType) {
        return switch (jdbcType) {
            case JdbcType.BIT, JdbcType.BOOLEAN -> DataType.BOOLEAN;
            case JdbcType.TINYINT, JdbcType.SMALLINT, JdbcType.MEDIUMINT, JdbcType.INT -> DataType.INT;
            case JdbcType.BIGINT -> DataType.LONG;
            case JdbcType.FLOAT -> DataType.FLOAT;
            case JdbcType.DOUBLE -> DataType.DOUBLE;
            case JdbcType.CHAR, JdbcType.VARCHAR, JdbcType.LONGNVARCHAR, JdbcType.TEXT, JdbcType.LONGTEXT ->
                    DataType.STRING;
            case JdbcType.DATETIME -> DataType.DATETIME;
            case JdbcType.TIMESTAMP -> DataType.TIMESTAMP;
            case JdbcType.BLOB, JdbcType.BINARY, JdbcType.VARBINARY, JdbcType.LONGVARBINARY -> DataType.BYTE_ARRAY;
            default -> null;
        };
    }

    /**
     * convert type
     * @param resultSet
     * @param row
     * @param jdbcType
     * @param columnNames
     * @param i
     * @throws Exception
     */
    private void convertType(ResultSet resultSet, KVCollection row, String jdbcType, String[] columnNames, int i) throws Exception {
        switch (jdbcType) {
            case JdbcType.BIT, JdbcType.BOOLEAN -> {
                if (verify(resultSet, i)) return;
                boolean booleanValue = resultSet.getBoolean(i + 1);
                row.put(columnNames[i], new BasicBoolean(booleanValue));
            }
            case JdbcType.TINYINT, JdbcType.SMALLINT, JdbcType.MEDIUMINT, JdbcType.INT -> {
                if (verify(resultSet, i)) return;
                int intValue = resultSet.getInt(i + 1);
                row.put(columnNames[i], new BasicInteger(intValue));
            }
            case JdbcType.BIGINT -> {
                if (verify(resultSet, i)) return;
                long longValue = resultSet.getLong(i + 1);
                row.put(columnNames[i], new BasicLong(longValue));
            }
            case JdbcType.FLOAT -> {
                if (verify(resultSet, i)) return;
                float floatValue = resultSet.getFloat(i + 1);
                row.put(columnNames[i], new BasicFloat(floatValue));
            }
            case JdbcType.DOUBLE -> {
                if (verify(resultSet, i)) return;
                double doubleValue = resultSet.getDouble(i + 1);
                row.put(columnNames[i], new BasicDouble(doubleValue));
            }
            case JdbcType.CHAR, JdbcType.VARCHAR, JdbcType.LONGNVARCHAR, JdbcType.TEXT -> {
                if (verify(resultSet, i)) return;
                String stringValue = resultSet.getString(i + 1);
                row.put(columnNames[i], new BasicString(stringValue));
            }
            case JdbcType.DATETIME -> {
                if (verify(resultSet, i)) return;
                Date dateValue = resultSet.getDate(i + 1);
                row.put(columnNames[i], new BasicDatetime(dateValue.getTime()));
            }
            case JdbcType.TIMESTAMP -> {
                if (verify(resultSet, i)) return;
                Timestamp timestampValue = resultSet.getTimestamp(i + 1);
                row.put(columnNames[i], new BasicTimestamp(timestampValue.getTime()));
            }
            case JdbcType.BLOB, JdbcType.BINARY, JdbcType.VARBINARY, JdbcType.LONGVARBINARY -> {
                if (verify(resultSet, i)) return;
                byte[] bytesValue = resultSet.getBytes(i + 1);
                // IBasicType 暂无 byte array 实现
            }
            default -> {
            }
        }
    }

    private static boolean verify(ResultSet resultSet, int i) throws SQLException {
        Object object = resultSet.getObject(i + 1);
        return null == object;
    }

    /**
     * build result
     * @param currentPage
     * @param pageSize
     * @param total
     * @param totalPage
     * @param dataSet
     * @return
     */
    public DataSet buildResult(long currentPage, long pageSize, long total, long totalPage, DataSet dataSet) {

        DataSet result = new DataSet();

        result.addField(new FieldDefinition(StringEnum.CURRENT_PAGE.getCode(), DataType.LONG.name()));
        result.addField(new FieldDefinition(StringEnum.PAGE_SIZE.getCode(), DataType.LONG.name()));
        result.addField(new FieldDefinition(StringEnum.TOTAL.getCode(), DataType.LONG.name()));
        result.addField(new FieldDefinition(StringEnum.TOTAL_PAGE.getCode(), DataType.LONG.name()));
        result.addField(new FieldDefinition(StringEnum.DATA_LIST.getCode(), DataType.DATASET.name()));

        result.addRow(this.putValue(StringEnum.CURRENT_PAGE.getCode(), currentPage, DataType.LONG));
        result.addRow(this.putValue(StringEnum.PAGE_SIZE.getCode(), pageSize, DataType.LONG));
        result.addRow(this.putValue(StringEnum.TOTAL.getCode(), total, DataType.LONG));
        result.addRow(this.putValue(StringEnum.TOTAL_PAGE.getCode(), totalPage, DataType.LONG));
        result.addRow(this.putValue(StringEnum.DATA_LIST.getCode(), dataSet, DataType.DATASET));

        return result;
    }

    /**
     * put value
     * @param key
     * @param data
     * @param dataType
     * @return
     */
    public KVCollection putValue(String key, Object data, DataType dataType) {
        KVCollection row = new KVCollection();

        IBasicType value = null;
        try {
            value = DataType.convertToPrimitive(data, dataType);
        } catch (Exception e) {
            logger.error("Failed to convert the dataType = " + dataType.name());
        }

        row.put(key, value);

        return row;
    }
}
