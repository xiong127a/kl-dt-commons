package com.zb.kl.kldtcommons.jdbc.page;

import java.sql.DatabaseMetaData;
import java.sql.SQLException;

/**
 * apache derby 方言
 *
 * @author wyt
 */
public class DerbyPageDialect implements PageDialect {

  @Override
  public String page(Page<?> page, String sql) {
    return String.format("select * from (%s) tmp_pg offset %s rows fetch next %s rows only", sql,
        page.getOffset(), page.getPageSize());
  }

  @Override
  public boolean supported(DatabaseMetaData meta) throws SQLException {
    return "Apache Derby".equalsIgnoreCase(meta.getDatabaseProductName());
  }
}
