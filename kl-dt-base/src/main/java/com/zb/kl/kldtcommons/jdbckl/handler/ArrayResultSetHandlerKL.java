package com.zb.kl.kldtcommons.jdbckl.handler;


import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * 数组结果集处理器
 *
 * @author wyt
 */
public class ArrayResultSetHandlerKL implements ResultSetHandler<Object[]> {

  public static final ArrayResultSetHandlerKL INSTANCE = new ArrayResultSetHandlerKL();
  private static final Object[] EMPTY = new Object[0];

  @Override
  public Object[] handle(ResultSet rs) {
    try {
      return rs.next() ? BasicRowHandlerKL.singleton().toArray(rs) : EMPTY;
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
  }
}
