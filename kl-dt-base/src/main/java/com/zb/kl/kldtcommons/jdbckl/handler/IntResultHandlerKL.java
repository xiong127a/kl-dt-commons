package com.zb.kl.kldtcommons.jdbckl.handler;

import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * int 处理
 * <br>
 * 适用于sum count 返回单列整数值的sql
 *
 * @author wyt
 */
public class IntResultHandlerKL implements ResultSetHandler<Integer> {

  public static final IntResultHandlerKL INSTANCE = new IntResultHandlerKL();

  @Override
  public Integer handle(ResultSet rs) {
    try {
      if (rs.next()) {
        Object value = rs.getObject(1);
        if (value != null) {
          return rs.getInt(1);
        }
      }
      return 0;
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
  }
}
