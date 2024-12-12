package com.zb.kl.kldtcommons.jdbckl.handler;


import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * BigDecimal 处理
 * <br>
 * 适用于sum count 返回单列的sql
 *
 * @author wyt
 */
public class BigDecimalResultHandlerKL implements ResultSetHandler<BigDecimal> {

  public static final BigDecimalResultHandlerKL INSTANCE = new BigDecimalResultHandlerKL();

  @Override
  public BigDecimal handle(ResultSet rs) {
    try {
      if (rs.next()) {
        Object value = rs.getObject(1);
        if (value != null) {
          return rs.getBigDecimal(1);
        }
      }
      return BigDecimal.ZERO;
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
  }
}
