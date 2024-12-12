package com.zb.kl.kldtcommons.jdbc.handler;

import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * string 处理
 *
 * @author wyt
 */
public class StringResultHandler implements ResultSetHandler<String> {

  @Override
  public String handle(ResultSet rs) {
    try {
      if (rs.next()) {
        Object value = rs.getObject(1);
        if (value != null) {
          return rs.getString(1);
        }
      }
      return null;
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
  }
}
