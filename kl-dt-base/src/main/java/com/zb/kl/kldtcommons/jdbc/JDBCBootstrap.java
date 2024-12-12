package com.zb.kl.kldtcommons.jdbc;

import com.zb.kl.kldtcommons.jdbc.config.DataSourceBuilder;
import com.zb.kl.kldtcommons.jdbc.interceptor.LogSqlJdbcInterceptor;
import com.zb.kl.kldtcommons.jdbc.util.ShutdownHooks;
import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;

import javax.sql.DataSource;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * @Author: wyt
 * @CreateTime: 2024-12-09  10:27
 * @Description: TODO
 */
@Slf4j
@UtilityClass
public class JDBCBootstrap {
    private final AtomicBoolean STATE = new AtomicBoolean(false);
    private final Runnable SHUTDOWN_HOOK = JDBCBootstrap::doClose;

    /**
     * 启动Bootstrap
     */
    public void start(DataSourceConf conf) {
        if (STATE.compareAndSet(false, true)) {
            log.info("starting JDBCBootstrap");
            if (conf.isLogSql()) {
                Jdbc.addJdbcInterceptor(new LogSqlJdbcInterceptor());
            }
            if (conf.getUrl() != null && conf.getUrl().length() > 0) {
                addDataSource(conf);
            }
            ShutdownHooks.add(SHUTDOWN_HOOK);
            log.info("bootstrap has started ! have fun");
        }
    }

    private void addDataSource(DataSourceConf conf) {
        DataSource ds = DataSourceBuilder.build(conf.validate());
        Jdbc.addPrimaryDataSource(ds);
        if (conf.getAlias() != null && conf.getAlias().length() > 0) {
            Jdbc.addDataSource(conf.getAlias(), ds);
        }
    }

    /**
     * 关闭Bootstrap
     */
    public synchronized void close() {
        doClose();
        ShutdownHooks.remove(SHUTDOWN_HOOK);
    }

    /**
     * 关闭Bootstrap
     */
    private void doClose() {
        log.info("closing bootstrap ...");
        STATE.set(false);
        synchronized (STATE) {
            STATE.notifyAll();
        }
        log.info("bootstrap closed ! bye bye");
    }
}
