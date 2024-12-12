package com.zb.kl.kldtcommons.jdbckl.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import com.zb.kl.kldtcommons.jdbckl.DataSourceConf;
import com.zb.kl.kldtcommons.jdbckl.util.ClassUtils;

import javax.sql.DataSource;

/**
 * Hikari数据源构造
 *
 * @author wyt
 */
public class HikariBuilder {

  private static final boolean ENABLED = ClassUtils.isPresent("com.zaxxer.hikari.HikariDataSource");

  HikariBuilder() {
  }

  /**
   * 是否可用
   *
   * @param conf 配置
   * @return true为可用
   */
  public static boolean isEnabled(DataSourceConf conf) {
    return ENABLED && (conf.getType() == null || conf.getType().length() == 0 || DataSourceConf.TYPE.HIKARI.name()
        .equalsIgnoreCase(conf.getType()));
  }

  /**
   * 构造DataSource
   *
   * @param conf 数据源配置
   * @return DataSource
   */
  public static DataSource build(DataSourceConf conf) {
    HikariConfig config = new HikariConfig();
    marge(conf, config);
    return new HikariDataSource(config);
  }

  /**
   * 构造DataSource
   *
   * @param conf 数据源配置
   * @param name 数据源名称
   * @return DataSource
   */
  public static DataSource build(DataSourceConf conf, String name) {
    HikariConfig config = new HikariConfig();
    marge(conf, config);
    return new HikariDataSource(config);
  }

  private static void marge(DataSourceConf conf, HikariConfig config) {
    config.setUsername(conf.getUsername());
    config.setPassword(conf.getPassword());
    config.setDriverClassName(conf.getDriverClassName());
    config.setJdbcUrl(conf.getUrl());
  }
}
