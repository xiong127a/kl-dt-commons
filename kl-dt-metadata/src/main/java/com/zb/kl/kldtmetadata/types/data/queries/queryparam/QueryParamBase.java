package com.zb.kl.kldtmetadata.types.data.queries.queryparam;


import com.alibaba.fastjson.JSON;
import com.zb.kl.kldtmetadata.types.data.filters.IFilter;
import com.zb.kl.kldtmetadata.types.data.sorters.GenericSorter;
import com.zb.kl.kldtmetadata.types.data.sorters.SortCollection;

public abstract class QueryParamBase{

  protected SortCollection sortCollection;
  protected IFilter filter;

  public QueryParamBase() {

    this.sortCollection = new SortCollection();
  }

  protected SortCollection getSortCollection() {

    return this.sortCollection;
  }

  public IFilter getFilter() {

    return this.filter;
  }

  protected void setSort(SortCollection sortCollection) {

    this.sortCollection = sortCollection;
  }

  public QueryParamBase addSorter(String field, Boolean isAscending) {

    this.sortCollection.addSort(new GenericSorter(field, isAscending));

    return this;
  }

  @Override
  public String toString() {
    return JSON.toJSONString(this);
  }
}
