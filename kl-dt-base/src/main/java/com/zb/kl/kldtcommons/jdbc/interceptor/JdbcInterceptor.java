package com.zb.kl.kldtcommons.jdbc.interceptor;


import com.zb.kl.kldtcommons.jdbc.Order;

/**
 * jdbc拦截
 *
 * @author wyt
 */
public interface JdbcInterceptor extends Order {

  /**
   * 前置拦截
   *
   * @param ctx sql上下文
   */
  default void before(SqlCtx ctx) {
  }

  /**
   * 后置拦截
   *
   * @param ctx sql上下文
   * @param result 转换结果
   */
  default void after(SqlCtx ctx, Object result) {
  }

  /**
   * 异常拦截
   *
   * @param ctx sql上下文
   * @param e 异常
   */
  default void onException(SqlCtx ctx, Exception e) {
  }

  /**
   * finally拦截
   *
   * @param ctx sql上下文
   * @param result 转换结果
   */
  default void onFinally(SqlCtx ctx, Object result) {
  }
}
