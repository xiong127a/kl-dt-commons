package com.zb.kl.kldtcommons.jdbckl.page;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * page row
 *
 * @author wyt
 */
@Data
public class PageKL<T> implements Serializable {

  private static final long serialVersionUID = -3277571898871978041L;

  private final int pageIndex;
  private final int pageSize;

  private boolean searchCount = true;
  private Long totalNumber;
  private List<T> items;

  private boolean hasPaged;

  int getOffset() {
    return (pageIndex - 1) * pageSize;
  }
}
