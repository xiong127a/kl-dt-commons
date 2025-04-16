package com.zb.kl.kldtmetadata.types.data.queries.queryparam;

import com.zb.kl.kldtmetadata.types.data.filters.IFilter;
import com.zb.kl.kldtmetadata.types.data.queries.Query;
import com.zb.kl.kldtmetadata.types.data.sorters.ISort;
import com.zb.kl.kldtmetadata.types.data.sorters.SortCollection;
import org.json.JSONObject;

public class QueryParam extends QueryParamBase {

  public QueryParam() {
  }

  public QueryParam(IFilter filter) {

    this.filter = filter;
  }

  @Override
  public QueryParam addSorter(String field, Boolean isAscending) {

    super.addSorter(field, isAscending);

    return this;
  }

  public void fromJson(JSONObject jsonObject) throws Exception {
    Query query = new Query(jsonObject);
    query.parseQuery();

    this.filter = query.getFilters();

    ISort sorter = query.getSorters();
    if (sorter instanceof SortCollection) {
      this.sortCollection = (SortCollection) sorter;
    } else {
      this.sortCollection = new SortCollection();
    }
  }

  public JSONObject toJson() {
    Query query = new Query();

    if (this.filter != null) {
      query.setFilters(this.filter);
    }

    if (sortCollection != null && sortCollection.getSorterCount() > 0) {
      query.setSorters(sortCollection);
    }

    return query.toJSON();
  }
}
