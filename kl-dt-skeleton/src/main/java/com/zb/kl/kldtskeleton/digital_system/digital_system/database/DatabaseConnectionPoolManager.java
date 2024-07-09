package com.zb.kl.kldtskeleton.digital_system.digital_system.database;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import java.sql.Connection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author: guo hao
 * @date: 2024/5/22 11:17
 * @description: database connection pool manager
 */
public class DatabaseConnectionPoolManager {

    private static final Log logger = LogFactory.getLog(DatabaseConnectionPoolManager.class);

    private static final Map<String, HikariDataSource> CONNECTION_POOL = new ConcurrentHashMap<>();

    private static volatile DatabaseConnectionPoolManager INSTANCE;

    private DatabaseConnectionPoolManager() {
    }

    public static DatabaseConnectionPoolManager getInstance() {
        if (INSTANCE == null) {
            synchronized (DatabaseConnectionPoolManager.class) {
                if (INSTANCE == null) {
                    INSTANCE = new DatabaseConnectionPoolManager();
                }
            }
        }

        return INSTANCE;
    }

    /**
     * obtain connection
     * @param database
     * @return
     * @throws Exception
     */
    public Connection getConnection(String database) throws Exception {
        HikariDataSource dataSource;
        if ((dataSource = CONNECTION_POOL.get(database)) == null) {
            throw new Exception("The database of " + database + " does not exist!");
        }

        return dataSource.getConnection();
    }

    /**
     * init connection pool
     * @param database
     * @param jdbcUrl
     * @param username
     * @param password
     * @param driverClassName
     */
    public void initConnectionPool(String database, String jdbcUrl, String username, String password, String driverClassName) {
        if (CONNECTION_POOL.get(database) == null) {
            synchronized (this) {
                if (CONNECTION_POOL.get(database) == null) {
                    HikariConfig hikariConfig = new HikariConfig();
                    hikariConfig.setJdbcUrl(jdbcUrl);
                    hikariConfig.setUsername(username);
                    hikariConfig.setPassword(password);
                    hikariConfig.setDriverClassName(driverClassName);
                    HikariDataSource dataSource = new HikariDataSource(hikariConfig);
                    CONNECTION_POOL.put(database, dataSource);
                }
            }
        }
    }
}
