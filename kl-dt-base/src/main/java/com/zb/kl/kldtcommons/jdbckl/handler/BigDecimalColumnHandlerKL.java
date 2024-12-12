package com.zb.kl.kldtcommons.jdbckl.handler;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * BigDecimal列转换器
 *
 * @author wyt
 */
public class BigDecimalColumnHandlerKL implements ColumnHandler {

  @Override
  public boolean supported(Class<?> type) {
    return type == BigDecimal.class;
  }

  @Override
  public Object fetch(ResultSet rs, int index) throws SQLException {
    return rs.getBigDecimal(index);
  }
}
