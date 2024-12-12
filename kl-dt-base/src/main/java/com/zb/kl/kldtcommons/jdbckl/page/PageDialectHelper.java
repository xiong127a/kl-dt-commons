package com.zb.kl.kldtcommons.jdbckl.page;

import com.zb.kl.kldtcommons.jdbckl.KLJdbc;
import lombok.experimental.UtilityClass;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;
import java.util.*;

/**
 * 分页方言辅助类
 *
 * @author wyt
 */
@UtilityClass
public class PageDialectHelper {

  private final Map<String, PageDialect> CACHE = new HashMap<>(4);
  private final List<PageDialect> DIALECTS = new ArrayList<>(4);

  public void clear() {
    CACHE.clear();
    DIALECTS.clear();
  }

  public PageDialect get() {
    return CACHE.getOrDefault(KLJdbc.currentUse(), UnknownPageDialectKL.DIALECT);
  }

  public PageDialect guess(String name, DataSource dataSource) {
    if (DIALECTS.isEmpty()) {
      for (PageDialect dialect : ServiceLoader.load(PageDialect.class)) {
        DIALECTS.add(dialect);
      }
    }
    PageDialect dialect = CACHE.get(name);
    if (dialect != null) {
      return dialect;
    }
    dialect = guess(dataSource);
    CACHE.put(name, dialect);
    return dialect;
  }

  public PageDialect guess(DataSource dataSource) {
    try (Connection connection = dataSource.getConnection()) {
      return guess(connection);
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
  }

  public PageDialect guess(Connection connection) {
    try {
      return guess(connection.getMetaData());
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
  }

  public PageDialect guess(DatabaseMetaData meta) {
    for (PageDialect dialect : DIALECTS) {
      try {
        if (dialect.supported(meta)) {
          return dialect;
        }
      } catch (SQLException e) {
        // ignore
      }
    }
    return UnknownPageDialectKL.DIALECT;
  }
}
