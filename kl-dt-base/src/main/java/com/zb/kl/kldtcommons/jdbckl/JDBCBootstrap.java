package com.zb.kl.kldtcommons.jdbckl;

import com.zb.kl.kldtcommons.jdbckl.config.DataSourceBuilder;
import com.zb.kl.kldtcommons.jdbckl.config.Singleton;
import com.zb.kl.kldtcommons.jdbckl.interceptor.LogSqlJdbcInterceptorKL;
import com.zb.kl.kldtcommons.jdbckl.plugin.Plugin;
import com.zb.kl.kldtcommons.jdbckl.util.ServiceLoaderUtils;
import com.zb.kl.kldtcommons.jdbckl.util.ShutdownHooks;
import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;

import javax.sql.DataSource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * @Author: wyt
 * @CreateTime: 2024-12-09  10:27
 * @Description: TODO
 */
@Slf4j
@UtilityClass
public class JDBCBootstrap {

    private final List<Plugin> PLUGINS = new ArrayList<>(8);
    private final AtomicBoolean STATE = new AtomicBoolean(false);
    private final Runnable SHUTDOWN_HOOK = JDBCBootstrap::doClose;

    /**
     * 启动Bootstrap
     */
    public void start(DataSourceConf conf) {
        if (STATE.compareAndSet(false, true)) {
            log.info("starting JDBCBootstrap");
            if (conf.isLogSql()) {
                KLJdbc.addJdbcInterceptor(new LogSqlJdbcInterceptorKL());
            }
            if (conf.getUrl() != null && conf.getUrl().length() > 0) {
                addDataSource(conf);
            }
//            addSystemPlugin();
//            initPlugins();
            ShutdownHooks.add(SHUTDOWN_HOOK);
            log.info("bootstrap has started ! have fun");
        }
    }

    /**
     * 初始化插件
     */
    private void initPlugins() {
        PLUGINS.addAll(Singleton.getList(Plugin.class));
        Collections.sort(PLUGINS);
        for (Plugin plugin : PLUGINS) {
            log.info("start plugin: [{}]", plugin);
            plugin.start();
        }
    }

    /**
     * 添加系统插件类
     */
    private void addSystemPlugin() {
        PLUGINS.addAll(ServiceLoaderUtils.loadServices(Plugin.class));
    }

    private void addDataSource(DataSourceConf conf) {
        DataSource ds = DataSourceBuilder.build(conf.validate());
        KLJdbc.addPrimaryDataSource(ds);
        if (conf.getAlias() != null && conf.getAlias().length() > 0) {
            KLJdbc.addDataSource(conf.getAlias(), ds);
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
