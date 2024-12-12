package com.zb.kl.kldtcommons.jdbckl.handler;

import java.sql.ResultSet;
import java.util.Map;

/**
 * 数据行处理
 *
 * @author wyt
 */
public interface RowHandler {

  /**
   * 转换成数组
   *
   * @param rs 结果集
   * @return 数据
   */
  Object[] toArray(ResultSet rs);

  /**
   * 转换为map
   *
   * @param rs 结果集
   * @return map
   */
  Map<String, Object> toMap(ResultSet rs);

  /**
   * 转换为对象
   *
   * @param rs 结果集
   * @param type 对象类型
   * @param <T> 泛型
   * @return 对象
   */
  <T> T toBean(ResultSet rs, Class<T> type);
}
