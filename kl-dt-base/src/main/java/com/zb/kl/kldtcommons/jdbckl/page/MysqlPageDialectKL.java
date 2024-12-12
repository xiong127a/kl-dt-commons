package com.zb.kl.kldtcommons.jdbckl.page;

import java.sql.DatabaseMetaData;
import java.sql.SQLException;

/**
 * @author wyt
 */
public class MysqlPageDialectKL implements PageDialect {

  @Override
  public String page(PageKL<?> page, String sql) {
    return String.format("select * from (%s) tmp_pg limit %s, %s", sql, page.getOffset(),
        page.getPageSize());
  }

  @Override
  public boolean supported(DatabaseMetaData meta) throws SQLException {
    switch (meta.getDatabaseProductName()) {
      case "MySQL":
      case "CUBRID":
        return true;
      default:
    }
    String driver = meta.getDriverName();
    if (driver == null) {
      return false;
    }
    return driver.startsWith("MariaDB");
  }
}
