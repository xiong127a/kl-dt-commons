package com.zb.kl.kldtcommons.jdbckl.page;

import java.sql.DatabaseMetaData;
import java.sql.SQLException;

/**
 * H2方言
 *
 * @author wyt
 */
public class H2PageDialectKL implements PageDialect {

  @Override
  public String page(PageKL<?> page, String sql) {
    return String.format("select * from (%s) tmp_pg limit %s offset %s", sql, page.getPageSize(),
        page.getOffset());
  }

  @Override
  public boolean supported(DatabaseMetaData meta) throws SQLException {
    String dbName = meta.getDatabaseProductName();
    switch (dbName) {
      case "H2":
      case "PostgreSQL":
      case "EnterpriseDB":
      case "HDB":
        return true;
      default:
    }
    return dbName.toLowerCase().contains("sqlite");
  }
}
