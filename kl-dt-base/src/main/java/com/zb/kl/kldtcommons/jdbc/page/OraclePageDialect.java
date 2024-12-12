package com.zb.kl.kldtcommons.jdbc.page;

import java.sql.DatabaseMetaData;
import java.sql.SQLException;

/**
 * oracle 方言
 *
 * @author wyt
 */
public class OraclePageDialect implements PageDialect {

  @Override
  public String page(Page<?> page, String sql) {
    return String.format(
        "select * from (select row_.*, rownum rownum_ from (%s) row_ where rownum <= %s) where rownum_ > %s",
        sql, page.getPageSize() * page.getPageIndex(), page.getOffset());
  }

  @Override
  public boolean supported(DatabaseMetaData meta) throws SQLException {
    return "Oracle".equalsIgnoreCase(meta.getDatabaseProductName());
  }
}
