package com.zb.kl.kldtcommons.jdbckl.page;

import java.sql.DatabaseMetaData;

/**
 * 未知方言
 *
 * @author wyt
 */
public class UnknownPageDialectKL implements PageDialect {

  static final UnknownPageDialectKL DIALECT = new UnknownPageDialectKL();

  @Override
  public String page(PageKL<?> page, String sql) {
    throw new UnsupportedOperationException();
  }

  @Override
  public boolean supported(DatabaseMetaData meta) {
    return false;
  }
}
