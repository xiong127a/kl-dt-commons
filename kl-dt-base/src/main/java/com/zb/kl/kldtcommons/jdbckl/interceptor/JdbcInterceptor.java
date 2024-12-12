package com.zb.kl.kldtcommons.jdbckl.interceptor;


import com.zb.kl.kldtcommons.jdbckl.Order;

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
  default void before(SqlCtxKL ctx) {
  }

  /**
   * 后置拦截
   *
   * @param ctx sql上下文
   * @param result 转换结果
   */
  default void after(SqlCtxKL ctx, Object result) {
  }

  /**
   * 异常拦截
   *
   * @param ctx sql上下文
   * @param e 异常
   */
  default void onException(SqlCtxKL ctx, Exception e) {
  }

  /**
   * finally拦截
   *
   * @param ctx sql上下文
   * @param result 转换结果
   */
  default void onFinally(SqlCtxKL ctx, Object result) {
  }
}
