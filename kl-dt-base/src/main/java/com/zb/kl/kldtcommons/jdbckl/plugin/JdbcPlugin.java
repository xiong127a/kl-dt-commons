package com.zb.kl.kldtcommons.jdbckl.plugin;

import com.zb.kl.kldtcommons.jdbckl.DataSourceConf;
import com.zb.kl.kldtcommons.jdbckl.KLJdbc;
import com.zb.kl.kldtcommons.jdbckl.config.ConfigFactory;
import com.zb.kl.kldtcommons.jdbckl.config.DataSourceBuilder;
import com.zb.kl.kldtcommons.jdbckl.config.Singleton;
import com.zb.kl.kldtcommons.jdbckl.interceptor.JdbcInterceptor;
import com.zb.kl.kldtcommons.jdbckl.interceptor.LogSqlJdbcInterceptorKL;
import lombok.extern.slf4j.Slf4j;

import javax.sql.DataSource;

/**
 * jdbc操作
 *
 * @author wubo
 */
@Slf4j
public class JdbcPlugin implements Plugin {

  @Override
  public void start() {
    DataSourceConf primary = ConfigFactory.load(DataSourceConf.class);
    if (primary.isDisabled()) {
      log.info("Jdbc plugin is disabled");
      return;
    }
    if (primary.isLogSql()) {
      KLJdbc.addJdbcInterceptor(new LogSqlJdbcInterceptorKL());
    }

    lookupDataSource();

    Singleton.getList(JdbcInterceptor.class).forEach(KLJdbc::addJdbcInterceptor);
  }


  @Override
  public int order() {
    return Integer.MIN_VALUE + 600;
  }

  @Override
  public void stop() {
    KLJdbc.shutdown();
  }

  /**
   * 查找数据源
   */
  private void lookupDataSource() {
    loadFromConfig();
  }

  /**
   * 从配置文件中获取
   */
  private void loadFromConfig() {
    DataSourceConf primary = ConfigFactory.load(DataSourceConf.class);
    if (primary.getUrl() != null && primary.getUrl().length() > 0) {
      addDataSource(primary);
    }
    if (primary.getMulti() != null && primary.getMulti().length > 0) {
      for (String name : primary.getMulti()) {
        DataSourceConf conf = ConfigFactory
            .load(DataSourceConf.class, String.format(KLJdbc.TEMPLATE, name));
        addDataSource(conf, name);
      }
    }
  }

  private void addDataSource(DataSourceConf conf) {
    DataSource ds = DataSourceBuilder.build(conf.validate());
    KLJdbc.addPrimaryDataSource(ds);
    if (conf.getAlias() != null && conf.getAlias().length() > 0) {
      KLJdbc.addDataSource(conf.getAlias(), ds);
    }
  }

  private void addDataSource(DataSourceConf conf, String name) {
    DataSource ds = DataSourceBuilder.build(conf.validate(), name);
    KLJdbc.addDataSource(name, ds);
    if (conf.isPrimary()) {
      KLJdbc.addPrimaryDataSource(ds);
    }
    if (conf.getAlias() != null && conf.getAlias().length() > 0) {
      KLJdbc.addDataSource(conf.getAlias(), ds);
    }
  }


}
