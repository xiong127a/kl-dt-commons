package com.zb.kl.kldtcommons.jdbckl.handler;

import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * short 列处理器
 *
 * @author wyt
 */
public class ShortColumnHandlerKL implements ColumnHandler {

  @Override
  public boolean supported(Class<?> type) {
    return type == short.class || type == Short.class;
  }

  @Override
  public Object fetch(ResultSet rs, int index) throws SQLException {
    return rs.getShort(index);
  }
}
