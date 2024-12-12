package com.zb.kl.kldtcommons.jdbc.handler;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.util.List;
import java.util.Map;

/**
 * 结果集处理
 *
 * @author wyt
 */
public interface ResultSetHandler<T> {

  /**
   * map处理
   *
   * @return MapResultSetHandler
   */
  static ResultSetHandler<Map<String, Object>> mapHandler() {
    return MapResultSetHandler.INSTANCE;
  }

  /**
   * mapList处理
   *
   * @return MapListResultSetHandler
   */
  static ResultSetHandler<List<Map<String, Object>>> mapListHandler() {
    return MapListResultSetHandler.INSTANCE;
  }

  /**
   * array处理
   *
   * @return ArrayResultSetHandler
   */
  static ResultSetHandler<Object[]> arrayHandler() {
    return ArrayResultSetHandler.INSTANCE;
  }

  /**
   * array List处理
   *
   * @return ArrayListResultSetHandler
   */
  static ResultSetHandler<List<Object[]>> arrayListHandler() {
    return ArrayListResultSetHandler.INSTANCE;
  }

  /**
   * bean处理
   *
   * @param clazz 类型
   * @param <T> 泛型
   * @return BeanResultSetHandler
   */
  static <T> ResultSetHandler<T> beanHandler(Class<T> clazz) {
    return new BeanResultSetHandler<>(clazz);
  }

  /**
   * beanList处理
   *
   * @param clazz 类型
   * @param <T> 泛型
   * @return BeanListResultSetHandler
   */
  static <T> ResultSetHandler<List<T>> beanListHandler(Class<T> clazz) {
    return new BeanListResultSetHandler<>(clazz);
  }

  /**
   * int 处理
   *
   * @return IntResultHandler
   */
  static ResultSetHandler<Integer> intHandler() {
    return IntResultHandler.INSTANCE;
  }

  /**
   * BigDecimal 处理
   *
   * @return BigDecimalResultHandler
   */
  static ResultSetHandler<BigDecimal> bigDecimalHandler() {
    return BigDecimalResultHandler.INSTANCE;
  }


  /**
   * 处理结果集
   *
   * @param rs 结果集
   * @return bean
   */
  T handle(ResultSet rs);
}
