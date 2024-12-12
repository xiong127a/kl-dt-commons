package com.zb.kl.kldtcommons.jdbc.page;

import java.sql.DatabaseMetaData;

/**
 * 未知方言
 *
 * @author wyt
 */
public class UnknownPageDialect implements PageDialect {

  static final UnknownPageDialect DIALECT = new UnknownPageDialect();

  @Override
  public String page(Page<?> page, String sql) {
    throw new UnsupportedOperationException();
  }

  @Override
  public boolean supported(DatabaseMetaData meta) {
    return false;
  }
}
