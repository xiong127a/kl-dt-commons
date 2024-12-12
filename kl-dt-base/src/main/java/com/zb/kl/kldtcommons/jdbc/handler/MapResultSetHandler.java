package com.zb.kl.kldtcommons.jdbc.handler;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;

/**
 * map处理器
 *
 * @author wyt
 */
public class MapResultSetHandler implements ResultSetHandler<Map<String, Object>> {

  public static final MapResultSetHandler INSTANCE = new MapResultSetHandler();

  @Override
  public Map<String, Object> handle(ResultSet rs) {
    try {
      return rs.next() ? BasicRowHandler.singleton().toMap(rs) : null;
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
  }
}
