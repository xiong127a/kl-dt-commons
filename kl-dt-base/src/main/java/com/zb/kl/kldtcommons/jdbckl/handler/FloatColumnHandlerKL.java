package com.zb.kl.kldtcommons.jdbckl.handler;

import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * float列处理器
 *
 * @author wyt
 */
public class FloatColumnHandlerKL implements ColumnHandler {

  @Override
  public boolean supported(Class<?> type) {
    return type == float.class || type == Float.class;
  }

  @Override
  public Object fetch(ResultSet rs, int index) throws SQLException {
    return rs.getFloat(index);
  }
}
