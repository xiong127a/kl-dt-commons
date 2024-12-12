package com.zb.kl.kldtcommons.jdbckl.handler;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * beanList处理器
 *
 * @author wyt
 */
public class BeanListResultSetHandlerKL<T> implements ResultSetHandler<List<T>> {

  private final Class<T> clazz;

  public BeanListResultSetHandlerKL(Class<T> clazz) {
    this.clazz = clazz;
  }

  @Override
  public List<T> handle(ResultSet rs) {
    List<T> result = new ArrayList<>();
    try {
      while (rs.next()) {
        result.add(BasicRowHandlerKL.singleton().toBean(rs, clazz));
      }
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
    return result;
  }
}
