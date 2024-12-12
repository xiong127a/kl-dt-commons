package com.zb.kl.kldtcommons.jdbckl.interceptor;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * sql context
 * @author wyt
 */
@Data
@Accessors(chain = true)
public class SqlCtxKL {

  private String sql;
  private List<Object> params;
  private boolean paged;
}
