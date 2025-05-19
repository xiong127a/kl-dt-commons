package type;

import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedJdbcTypes;
import org.apache.ibatis.type.MappedTypes;
import org.apache.ibatis.type.TypeHandler;

import java.sql.*;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

/**
 * .
 *
 * @author qianyue
 * @since 2024-07-30
 */
@MappedTypes({LocalDateTime.class, Date.class})
@MappedJdbcTypes({JdbcType.TIME, JdbcType.TIMESTAMP})
public class MyLocalDateTimeTypeHandler implements TypeHandler<LocalDateTime> {
    @Override
    public void setParameter(PreparedStatement preparedStatement, int i, LocalDateTime localDateTime, JdbcType jdbcType) throws SQLException {
        if (localDateTime == null) {
            preparedStatement.setTimestamp(i, null);
        } else {
            long epochMilli = localDateTime.toInstant(ZoneOffset.of("+8")).toEpochMilli();
            Timestamp date = new Timestamp(epochMilli);
            preparedStatement.setTimestamp(i, date);
        }
    }

    @Override
    public LocalDateTime getResult(ResultSet resultSet, String columnName) throws SQLException {
        Timestamp timestamp = resultSet.getTimestamp(columnName);
        if (timestamp == null) {
            return null;
        } else {
            final Instant instant = timestamp.toInstant();
            return instant.atZone(ZoneOffset.of("+8")).toLocalDateTime();
        }
    }

    @Override
    public LocalDateTime getResult(ResultSet resultSet, int columnIndex) throws SQLException {
        Date date = resultSet.getDate(columnIndex);
        if (date == null) {
            return null;
        } else {
            final Instant instant = date.toInstant();
            return instant.atZone(ZoneOffset.of("+8")).toLocalDateTime();
        }
    }

    @Override
    public LocalDateTime getResult(CallableStatement callableStatement, int columnIndex) throws SQLException {
        Date date = callableStatement.getDate(columnIndex);
        if (date == null) {
            return null;
        } else {
            final Instant instant = date.toInstant();
            return instant.atZone(ZoneOffset.of("+8")).toLocalDateTime();
        }
    }
}
