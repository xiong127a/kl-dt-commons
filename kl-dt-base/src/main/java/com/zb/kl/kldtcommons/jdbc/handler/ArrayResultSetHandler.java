package com.zb.kl.kldtcommons.jdbc.handler;


import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * 数组结果集处理器
 *
 * @author wyt
 */
public class ArrayResultSetHandler implements ResultSetHandler<Object[]> {

  public static final ArrayResultSetHandler INSTANCE = new ArrayResultSetHandler();
  private static final Object[] EMPTY = new Object[0];

  @Override
  public Object[] handle(ResultSet rs) {
    try {
      return rs.next() ? BasicRowHandler.singleton().toArray(rs) : EMPTY;
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
  }
}
