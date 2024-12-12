package com.zb.kl.kldtcommons.jdbckl.interceptor;

import com.zb.kl.kldtcommons.jdbckl.KLJdbc;
import com.zb.kl.kldtcommons.jdbckl.handler.ResultSetHandler;
import com.zb.kl.kldtcommons.jdbckl.page.PageKL;
import com.zb.kl.kldtcommons.jdbckl.page.PageDialectHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * 分页组件
 *
 * @author wyt
 */
public class PageJdbcInterceptorKL implements JdbcInterceptor {

  public static final PageJdbcInterceptorKL PAGE_JDBC_INTERCEPTOR = new PageJdbcInterceptorKL();

  @Override
  public void before(SqlCtxKL ctx) {
    if (ctx.getParams() == null || ctx.getParams().isEmpty() || !(ctx.getParams().get(ctx.getParams().size() - 1) instanceof PageKL)) {
      return;
    }

    PageKL<?> page = (PageKL<?>) ctx.getParams().get(ctx.getParams().size() - 1);
    ctx.setPaged(page.isHasPaged());
    if (page.isHasPaged()) {
      return;
    }

    page.setHasPaged(true);
    if (page.isSearchCount()) {
      Integer count = KLJdbc.query(KLJdbc.getConnection(KLJdbc.currentUse()),
          String.format("select count(*) from (%s) tmp_ct", ctx.getSql()),
          ResultSetHandler.intHandler(), ctx.getParams(), false);
      page.setTotalNumber(count.longValue());
    }
    ctx.setSql(PageDialectHelper.get().page(page, ctx.getSql()));
  }

  @SuppressWarnings({"unchecked", "rawtypes"})
  @Override
  public void after(SqlCtxKL ctx, Object result) {
    if (ctx.isPaged() || ctx.getParams() == null || ctx.getParams().isEmpty() || !(ctx.getParams()
        .get(ctx.getParams().size() - 1) instanceof PageKL)) {
      return;
    }

    List<?> list;
    if (result != null) {
      list = (List<?>) result;
    } else {
      list = new ArrayList<>(0);
    }
    ((PageKL) ctx.getParams().get(ctx.getParams().size() - 1)).setItems(list);
  }
}
