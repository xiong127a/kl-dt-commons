package com.zb.kl.kldtcommons.jdbc.interceptor;

import com.zb.kl.kldtcommons.jdbc.Jdbc;
import com.zb.kl.kldtcommons.jdbc.handler.ResultSetHandler;
import com.zb.kl.kldtcommons.jdbc.page.Page;
import com.zb.kl.kldtcommons.jdbc.page.PageDialectHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * 分页组件
 *
 * @author wyt
 */
public class PageJdbcInterceptor implements JdbcInterceptor {

  public static final PageJdbcInterceptor PAGE_JDBC_INTERCEPTOR = new PageJdbcInterceptor();

  @Override
  public void before(SqlCtx ctx) {
    if (ctx.getParams() == null || ctx.getParams().isEmpty() || !(ctx.getParams().get(ctx.getParams().size() - 1) instanceof Page)) {
      return;
    }

    Page<?> page = (Page<?>) ctx.getParams().get(ctx.getParams().size() - 1);
    ctx.setPaged(page.isHasPaged());
    if (page.isHasPaged()) {
      return;
    }

    page.setHasPaged(true);
    if (page.isSearchCount()) {
      Integer count = Jdbc.query(Jdbc.getConnection(Jdbc.currentUse()),
          String.format("select count(*) from (%s) tmp_ct", ctx.getSql()),
          ResultSetHandler.intHandler(), ctx.getParams(), false);
      page.setTotalNumber(count.longValue());
    }
    ctx.setSql(PageDialectHelper.get().page(page, ctx.getSql()));
  }

  @SuppressWarnings({"unchecked", "rawtypes"})
  @Override
  public void after(SqlCtx ctx, Object result) {
    if (ctx.isPaged() || ctx.getParams() == null || ctx.getParams().isEmpty() || !(ctx.getParams()
        .get(ctx.getParams().size() - 1) instanceof Page)) {
      return;
    }

    List<?> list;
    if (result != null) {
      list = (List<?>) result;
    } else {
      list = new ArrayList<>(0);
    }
    ((Page) ctx.getParams().get(ctx.getParams().size() - 1)).setItems(list);
  }
}
