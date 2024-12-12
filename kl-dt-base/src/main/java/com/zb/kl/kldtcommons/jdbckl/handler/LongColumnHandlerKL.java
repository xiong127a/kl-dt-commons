package com.zb.kl.kldtcommons.jdbckl.handler;

import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * long列处理器
 *
 * @author wyt
 */
public class LongColumnHandlerKL implements ColumnHandler {

  @Override
  public boolean supported(Class<?> type) {
    return type == long.class || type == Long.class;
  }

  @Override
  public Object fetch(ResultSet rs, int index) throws SQLException {
    return rs.getLong(index);
  }
}
