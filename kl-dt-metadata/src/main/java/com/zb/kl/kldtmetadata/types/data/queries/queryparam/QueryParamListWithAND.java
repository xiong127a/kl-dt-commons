package com.zb.kl.kldtmetadata.types.data.queries.queryparam;

import com.zb.kl.kldtmetadata.types.data.filters.AndFilterCollection;
import com.zb.kl.kldtmetadata.types.data.filters.IFilter;
import com.zb.kl.kldtmetadata.types.data.queries.Query;
import com.zb.kl.kldtmetadata.types.data.sorters.ISort;
import com.zb.kl.kldtmetadata.types.data.sorters.SortCollection;
import org.json.JSONObject;

public class QueryParamListWithAND extends QueryParamList {

    public QueryParamListWithAND() {

        this.filter = new AndFilterCollection();
    }

    public void fromJson(JSONObject jsonObject) throws Exception {

        Query query = new Query(jsonObject);
        query.parseQuery();

        IFilter filter = query.getFilters();
        if (filter instanceof AndFilterCollection) {

            this.filter = filter;
        } else {

            this.filter = new AndFilterCollection();
        }

        ISort sorter = query.getSorters();
        if (sorter instanceof SortCollection) {
            this.sortCollection = (SortCollection) sorter;
        } else {

            this.sortCollection = new SortCollection();
        }
    }

}
