package com.zb.kl.kldtcommons.jdbckl.page;

import java.sql.DatabaseMetaData;
import java.sql.SQLException;

/**
 * 分页方言
 *
 * @author wyt
 */
public interface PageDialect {

  /**
   * 构造分页sql
   *
   * @param page 分页参数
   * @param sql 原始sql
   * @return 分页sql
   */
  String page(PageKL<?> page, String sql);

  /**
   * 当前方言是否支持
   *
   * @param meta 数据库信息
   * @return is support
   * @throws SQLException sql异常
   */
  boolean supported(DatabaseMetaData meta) throws SQLException;
}
