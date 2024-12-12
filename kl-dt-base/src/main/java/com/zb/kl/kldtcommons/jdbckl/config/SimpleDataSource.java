package com.zb.kl.kldtcommons.jdbckl.config;

import com.zb.kl.kldtcommons.jdbckl.DataSourceConf;

import javax.sql.DataSource;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.logging.Logger;

/**
 * 简单的数据源实现
 * @author wyt
 */
public class SimpleDataSource implements DataSource {

  private final DataSourceConf conf;

  public SimpleDataSource(DataSourceConf conf) {
    this.conf = conf;
  }

  @Override
  public Connection getConnection() throws SQLException {
    return DriverManager.getConnection(conf.getUrl(), conf.getUsername(), conf.getPassword());
  }

  @Override
  public Connection getConnection(String username, String password) throws SQLException {
    return DriverManager.getConnection(conf.getUrl(), username, password);
  }

  @Override
  public <T> T unwrap(Class<T> clazz) {
    throw new UnsupportedOperationException(getClass().getName() + " is not a wrapper.");
  }

  @Override
  public boolean isWrapperFor(Class<?> clazz) {
    return false;
  }

  @Override
  public PrintWriter getLogWriter() {
    return DriverManager.getLogWriter();
  }

  @Override
  public void setLogWriter(PrintWriter out) {
    DriverManager.setLogWriter(out);
  }

  @Override
  public int getLoginTimeout() {
    return DriverManager.getLoginTimeout();
  }

  @Override
  public void setLoginTimeout(int seconds) {
    DriverManager.setLoginTimeout(seconds);
  }

  @Override
  public Logger getParentLogger() {
    return Logger.getLogger(Logger.GLOBAL_LOGGER_NAME);
  }
}
