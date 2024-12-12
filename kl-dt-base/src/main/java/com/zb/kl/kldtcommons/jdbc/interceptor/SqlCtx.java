package com.zb.kl.kldtcommons.jdbc.interceptor;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * sql context
 * @author wyt
 */
@Data
@Accessors(chain = true)
public class SqlCtx {

  private String sql;
  private List<Object> params;
  private boolean paged;
}
