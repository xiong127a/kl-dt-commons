package com.zb.kl.kldtcommons.jdbckl.handler;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * MapList 处理器
 *
 * @author wyt
 */
public class MapListResultSetHandlerKL implements ResultSetHandler<List<Map<String, Object>>> {

  public static final MapListResultSetHandlerKL INSTANCE = new MapListResultSetHandlerKL();

  @Override
  public List<Map<String, Object>> handle(ResultSet rs) {
    List<Map<String, Object>> result = new ArrayList<>();
    try {
      while (rs.next()) {
        result.add(BasicRowHandlerKL.singleton().toMap(rs));
      }
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
    return result;
  }
}
