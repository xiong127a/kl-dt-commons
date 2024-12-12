package com.zb.kl.kldtcommons.jdbckl.record;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * sql中where语句
 *
 * @author wyt
 */
@Data
@Accessors(chain = true)
public class Where {

  private String sql;
  private Object param;
}
