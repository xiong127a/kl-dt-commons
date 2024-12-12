package com.zb.kl.kldtcommons.jdbckl.handler;


import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * array List结果集转换器
 *
 * @author wyt
 */
public class ArrayListResultSetHandlerKL implements ResultSetHandler<List<Object[]>> {

  public static final ArrayListResultSetHandlerKL INSTANCE = new ArrayListResultSetHandlerKL();

  @Override
  public List<Object[]> handle(ResultSet rs) {
    List<Object[]> result = new ArrayList<>();
    try {
      while (rs.next()) {
        result.add(BasicRowHandlerKL.singleton().toArray(rs));
      }
    } catch (SQLException e) {
      throw new RuntimeException(e);
    }
    return result;
  }
}
