package com.zb.kl.kldtcommons.jdbckl.handler;

import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * 列处理器
 *
 * @author wyt
 */
public interface ColumnHandler {

  /**
   * 是否支持该类型处理
   *
   * @param type type
   * @return true is supported
   */
  boolean supported(Class<?> type);

  /**
   * 获取转换数据
   *
   * @param rs 结果集
   * @param index 下标
   * @return 数据
   * @throws SQLException sql异常
   */
  Object fetch(ResultSet rs, int index) throws SQLException;
}
