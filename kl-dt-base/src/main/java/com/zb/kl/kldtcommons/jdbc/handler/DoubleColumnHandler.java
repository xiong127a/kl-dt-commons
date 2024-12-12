package com.zb.kl.kldtcommons.jdbc.handler;

import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * double列处理器
 *
 * @author wyt
 */
public class DoubleColumnHandler implements ColumnHandler {

  @Override
  public boolean supported(Class<?> type) {
    return type == Double.class || type == double.class;
  }

  @Override
  public Object fetch(ResultSet rs, int index) throws SQLException {
    return rs.getDouble(index);
  }
}
