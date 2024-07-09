package com.zb.kl.kldtskeleton.digital_system.checker;

import com.zb.kl.kldtskeleton.digital_system.definition.ConnectionParam;
import com.zb.kl.kldtskeleton.digital_system.enums.StringEnum;
import com.zb.kl.kldtcommons.enums.DbType;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.util.ObjectUtils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

/**
 * @author: guo hao
 * @date: 2024/5/24 16:25
 * @description: mysql digital system checker
 */
public class MysqlDigitalSystemChecker extends AbstractDigitalSystemChecker {

    private static final Log logger = LogFactory.getLog(MysqlDigitalSystemChecker.class);

    private static final String ADDRESS_SUFFIX = "jdbc:mysql://";

    private static final String DRIVER_CLASS_NAME = "com.mysql.cj.jdbc.Driver";

    private static final String VALIDATION_QUERY = "select 1";

    @Override
    public boolean checkOther(ConnectionParam entity) {
        return true;
    }

    @Override
    public Map<String, Object> generateConnectParam(ConnectionParam entity) {

        Map<String, Object> map = new HashMap<>();
        map.put(StringEnum.USER.getCode(), entity.getUsername());
        map.put(StringEnum.PASSWORD.getCode(), entity.getPassword());
        map.put(StringEnum.ADDRESS.getCode(), ADDRESS_SUFFIX + entity.getHost());
        map.put(StringEnum.DATABASE.getCode(), entity.getDatabase());
        map.put(StringEnum.JDBC_URL.getCode(), ADDRESS_SUFFIX + entity.getHost() + StringEnum.SIGN_8.getCode() + entity.getDatabase());
        map.put(StringEnum.DRIVER_CLASS_NAME.getCode(), DRIVER_CLASS_NAME);
        map.put(StringEnum.VALIDATION_QUERY.getCode(), VALIDATION_QUERY);

        return map;
    }

    @Override
    public DbType getDigitalSystemType() {
        return DbType.MYSQL;
    }

    @Override
    public DigitalSystemChecker createChecker() {
        return new MysqlDigitalSystemChecker();
    }

    @Override
    public boolean checkConnect(ConnectionParam entity) {

        Map<String, Object> map = this.generateConnectParam(entity);

        Object jdbcUrl, user, password;
        if (ObjectUtils.isEmpty(jdbcUrl = map.get(StringEnum.JDBC_URL.getCode()))
                || ObjectUtils.isEmpty(user = map.get(StringEnum.USER.getCode()))
                || ObjectUtils.isEmpty(password = map.get(StringEnum.PASSWORD.getCode()))) {
            return false;
        }

        Connection connection = null;
        try {
            connection = DriverManager.getConnection(jdbcUrl.toString(), user.toString(), password.toString());
            return true;
        } catch (Exception e) {
            logger.error("Failed to check connection for mysql!", e);
            return false;
        } finally {
            if (connection != null) {
                try {
                    connection.close();
                } catch (SQLException e) {
                    logger.error("Failed to close connection for mysql!", e);
                }
            }
        }
    }
}
