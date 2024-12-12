package com.zb.kl.kldtcommons.jdbckl.interceptor;

import com.zb.kl.kldtcommons.jdbckl.record.OrderBy;
import com.zb.kl.kldtcommons.jdbckl.util.Strings;
import lombok.extern.slf4j.Slf4j;

/**
 * order 排序插件
 *
 * @author wyt
 */
@Slf4j
public class OrderJdbcInterceptorKL implements JdbcInterceptor {

  public static final OrderJdbcInterceptorKL ORDER_JDBC_INTERCEPTOR = new OrderJdbcInterceptorKL();

  @Override
  public int order() {
    return PageJdbcInterceptorKL.PAGE_JDBC_INTERCEPTOR.order() - 10;
  }

  @Override
  public void before(SqlCtxKL ctx) {
    OrderBy orderBy = OrderBy.get();
    if (orderBy == null) {
      return;
    }
    if (log.isDebugEnabled()) {
      log.debug("start order by: {}", orderBy);
    }
    StringBuilder sb = new StringBuilder(ctx.getSql());
    sb.append(" order by ");
    for (int index = 0, len = orderBy.getOrders().size(); index < len; index++) {
      OrderBy.Order order = orderBy.getOrders().get(index);
      sb.append(String.join(Strings.COMMA, order.getColumns()));
      if (order.isDesc()) {
        sb.append(" desc");
      } else {
        sb.append(" asc");
      }
      if (index != len - 1) {
        sb.append(Strings.COMMA);
      }
    }
    ctx.setSql(sb.toString());
  }

  @Override
  public void after(SqlCtxKL ctx, Object result) {
    OrderBy.clear();
  }
}
