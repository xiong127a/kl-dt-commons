package com.zb.kl.kldtcommons.jdbckl.handler;

import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * bean处理器
 *
 * @author wyt
 */
public class BeanResultSetHandlerKL<T> implements ResultSetHandler<T> {

  private final Class<T> clazz;

  public BeanResultSetHandlerKL(Class<T> clazz) {
    this.clazz = clazz;
  }

  @Override
  public T handle(ResultSet rs) {
    try {
      return rs.next() ? BasicRowHandlerKL.singleton().toBean(rs, clazz) : null;
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
  }
}
