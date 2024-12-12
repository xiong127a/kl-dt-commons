package com.zb.kl.kldtcommons.jdbc.handler;

import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * bean处理器
 *
 * @author wyt
 */
public class BeanResultSetHandler<T> implements ResultSetHandler<T> {

  private final Class<T> clazz;

  public BeanResultSetHandler(Class<T> clazz) {
    this.clazz = clazz;
  }

  @Override
  public T handle(ResultSet rs) {
    try {
      return rs.next() ? BasicRowHandler.singleton().toBean(rs, clazz) : null;
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
  }
}
