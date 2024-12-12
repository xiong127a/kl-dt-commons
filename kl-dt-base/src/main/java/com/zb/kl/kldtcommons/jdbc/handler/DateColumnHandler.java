package com.zb.kl.kldtcommons.jdbc.handler;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Date;

/**
 * Date列转换器
 *
 * @author wyt
 */
public class DateColumnHandler implements ColumnHandler {

  @Override
  public boolean supported(Class<?> type) {
    return type == Date.class || type == Timestamp.class;
  }

  @Override
  public Object fetch(ResultSet rs, int index) throws SQLException {
    return rs.getTimestamp(index);
  }
}
