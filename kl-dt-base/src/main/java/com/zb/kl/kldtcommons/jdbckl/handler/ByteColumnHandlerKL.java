package com.zb.kl.kldtcommons.jdbckl.handler;

import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * byte列处理器
 *
 * @author wyt
 */
public class ByteColumnHandlerKL implements ColumnHandler {

  @Override
  public boolean supported(Class<?> type) {
    return type == byte.class || type == Byte.class;
  }

  @Override
  public Object fetch(ResultSet rs, int index) throws SQLException {
    return rs.getByte(index);
  }
}
