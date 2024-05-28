package com.zb.kl.kldtcommons.digital_system.digital_system.database;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.kldtcommons.digital_system.enums.IntegerEnum;
import com.zb.kl.kldtcommons.digital_system.enums.JdbcType;
import com.zb.kl.kldtcommons.digital_system.enums.StringEnum;
import com.zb.kl.kldtcommons.metadata.FieldDefinition;
import com.zb.kl.kldtcommons.types.DataSet;
import com.zb.kl.kldtcommons.types.DataType;
import com.zb.kl.kldtcommons.types.basictypes.*;
import com.zb.kl.kldtcommons.types.collections.KVCollection;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.util.CollectionUtils;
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
public abstract class AbstractDatabaseServer implements TableServer, SelectServer {

    private static final Log logger = LogFactory.getLog(AbstractDatabaseServer.class);

    private final DatabaseConnectionPoolManager connectionPoolManager;

    private final ObjectMapper objectMapper;

    public AbstractDatabaseServer(String database, String jdbcUrl, String username, String password, String driverClassName) {
        this.connectionPoolManager = DatabaseConnectionPoolManager.getInstance();
        this.connectionPoolManager.initConnectionPool(database, jdbcUrl, username, password, driverClassName);
        this.objectMapper = new ObjectMapper();
    }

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
     * build sql
     * @param tableName
     * @param columns
     * @param conditions
     * @return
     */
    public String buildSql(String tableName, String columns, List<Map<String, Object>> conditions) {
        StringBuilder sql = new StringBuilder(StringEnum.SELECT.getCode());
        sql.append(columns)
                .append(StringEnum.FROM.getCode())
                .append(tableName)
                .append(StringEnum.WHERE.getCode())
                .append(StringEnum.DEFAULT_CONDITION.getCode());

        Object column, value, type, condition;
        for (Map<String, Object> map : conditions) {
            if (CollectionUtils.isEmpty(map)) {
                continue;
            }

            if (ObjectUtils.isEmpty(column = map.get(StringEnum.CONDITION_COLUMN.getCode()))
                    || ObjectUtils.isEmpty(type = map.get(StringEnum.CONDITION_TYPE.getCode()))) {
                continue;
            }

            if (IntegerEnum.CONDITION_TYPE_1.getCode() == type
                    && !ObjectUtils.isEmpty(value = map.get(StringEnum.CONDITION_VALUE.getCode()))
                    && !ObjectUtils.isEmpty(condition = map.get(StringEnum.CONDITION_CONDITION.getCode()))) {
                sql.append(StringEnum.AND.getCode())
                        .append(column)
                        .append(StringEnum.SIGN_7.getCode())
                        .append(condition)
                        .append(StringEnum.SIGN_3.getCode())
                        .append(value)
                        .append(StringEnum.SIGN_4.getCode());
            }

            if (IntegerEnum.CONDITION_TYPE_2.getCode() == type
                    && !ObjectUtils.isEmpty(value = map.get(StringEnum.CONDITION_VALUE.getCode()))
                    && !ObjectUtils.isEmpty(condition = map.get(StringEnum.CONDITION_CONDITION.getCode()))) {

                StringBuilder tempCondition = new StringBuilder();

                String[] values = value.toString().split(StringEnum.SIGN_2.getName());
                for (String s : values) {
                    if (!StringUtils.hasText(s)) {
                        continue;
                    }

                    tempCondition.append(StringEnum.SIGN_3.getCode())
                            .append(s)
                            .append(StringEnum.SIGN_4.getCode())
                            .append(StringEnum.SIGN_2.getCode());
                }

                if (tempCondition.length() > 0) {
                    sql.append(StringEnum.AND.getCode())
                            .append(column)
                            .append(condition)
                            .append(StringEnum.SIGN_5.getCode())
                            .append(tempCondition)
                            .append(StringEnum.SIGN_6);
                }
            }

            if (IntegerEnum.CONDITION_TYPE_3.getCode() == type
                    && !ObjectUtils.isEmpty(value = map.get(StringEnum.CONDITION_VALUE.getCode()))) {

                String[] values = value.toString().split(StringEnum.SIGN_2.getName());
                if (values.length != 2) {
                    continue;
                }

                if (!StringUtils.hasText(values[0]) || !StringUtils.hasText(values[1])) {
                    continue;
                }

                sql.append(StringEnum.AND.getCode())
                        .append(column)
                        .append(StringEnum.BETWEEN.getCode())
                        .append(StringEnum.SIGN_3.getCode())
                        .append(values[0])
                        .append(StringEnum.SIGN_4.getCode())
                        .append(StringEnum.AND.getCode())
                        .append(StringEnum.SIGN_3.getCode())
                        .append(values[1])
                        .append(StringEnum.SIGN_4.getCode());
            }

            if (IntegerEnum.CONDITION_TYPE_4.getCode() == type
                    && !ObjectUtils.isEmpty(condition = map.get(StringEnum.CONDITION_CONDITION.getCode()))) {
                sql.append(StringEnum.AND.getCode())
                        .append(column)
                        .append(condition);
            }
        }

        return sql.toString();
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
            definition.setName(metaData.getColumnName(i + 1));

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
                if (resultSet.wasNull() || !StringUtils.hasText(jdbcType = jdbcTypes[i])) {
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
            case JdbcType.CHAR, JdbcType.VARCHAR, JdbcType.LONGNVARCHAR, JdbcType.TEXT, JdbcType.LONGTEXT -> DataType.STRING;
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
                boolean booleanValue = resultSet.getBoolean(i + 1);
                row.put(columnNames[i], new BasicBoolean(booleanValue));
            }
            case JdbcType.TINYINT, JdbcType.SMALLINT, JdbcType.MEDIUMINT, JdbcType.INT -> {
                int intValue = resultSet.getInt(i + 1);
                row.put(columnNames[i], new BasicInteger(intValue));
            }
            case JdbcType.BIGINT -> {
                long longValue = resultSet.getLong(i + 1);
                row.put(columnNames[i], new BasicLong(longValue));
            }
            case JdbcType.FLOAT -> {
                float floatValue = resultSet.getFloat(i + 1);
                row.put(columnNames[i], new BasicFloat(floatValue));
            }
            case JdbcType.DOUBLE -> {
                double doubleValue = resultSet.getDouble(i + 1);
                row.put(columnNames[i], new BasicDouble(doubleValue));
            }
            case JdbcType.CHAR, JdbcType.VARCHAR, JdbcType.LONGNVARCHAR, JdbcType.TEXT -> {
                String stringValue = resultSet.getString(i + 1);
                row.put(columnNames[i], new BasicString(stringValue));
            }
            case JdbcType.DATETIME -> {
                Date dateValue = resultSet.getDate(i + 1);
                row.put(columnNames[i], new BasicDatetime(dateValue.getTime()));
            }
            case JdbcType.TIMESTAMP -> {
                Timestamp timestampValue = resultSet.getTimestamp(i + 1);
                row.put(columnNames[i], new BasicTimestamp(timestampValue.getTime()));
            }
            case JdbcType.BLOB, JdbcType.BINARY, JdbcType.VARBINARY, JdbcType.LONGVARBINARY -> {
                byte[] bytesValue = resultSet.getBytes(i + 1);
                // IBasicType 暂无 byte array 实现
            }
            default -> {}
        }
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
