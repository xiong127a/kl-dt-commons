package com.zb.kl.kldtcommons.jdbckl.interceptor;

import lombok.extern.slf4j.Slf4j;

/**
 * logSql
 *
 * @author wyt
 */
@Slf4j
public class LogSqlJdbcInterceptorKL implements JdbcInterceptor {

  @Override
  public int order() {
    return Integer.MAX_VALUE;
  }

  @Override
  public void before(SqlCtxKL ctx) {
    if (log.isDebugEnabled()) {
      log.debug("execute sql: {} -> params: {}", ctx.getSql(), ctx.getParams());
    }
  }
}
