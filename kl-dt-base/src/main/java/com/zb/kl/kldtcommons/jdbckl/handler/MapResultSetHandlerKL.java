package com.zb.kl.kldtcommons.jdbckl.handler;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;

/**
 * map处理器
 *
 * @author wyt
 */
public class MapResultSetHandlerKL implements ResultSetHandler<Map<String, Object>> {

  public static final MapResultSetHandlerKL INSTANCE = new MapResultSetHandlerKL();

  @Override
  public Map<String, Object> handle(ResultSet rs) {
    try {
      return rs.next() ? BasicRowHandlerKL.singleton().toMap(rs) : null;
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
  }
}
