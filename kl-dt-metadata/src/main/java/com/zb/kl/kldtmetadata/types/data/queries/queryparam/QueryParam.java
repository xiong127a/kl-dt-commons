package com.zb.kl.kldtmetadata.types.data.queries.queryparam;

import com.zb.kl.kldtmetadata.types.data.filters.*;
import com.zb.kl.kldtmetadata.types.data.queries.Query;
import com.zb.kl.kldtmetadata.types.data.sorters.ISort;
import com.zb.kl.kldtmetadata.types.data.sorters.SortCollection;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONObject;
import org.mozilla.javascript.Scriptable;

import java.util.List;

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

    public static QueryParam createWhereQueryParam(final Scriptable thisObj, final Object[] args, RangeFilter.Type type) throws Exception {
        if (args.length != 2) {
            throw new Exception("Invalid Number of Arguments in addSeconds");
        }
        final String field = args[0].toString();
        final Object value = args[1];
        if (StringUtils.isBlank(field)) {
            throw new Exception("Invalid Arguments when create query param: filed name can't be null or empty.");
        }
        IFilter filter = new RangeFilter(field, type, value);
        return new QueryParam(filter);
    }

    public static QueryParam createWhereQueryThreeParam(final Scriptable thisObj, final Object[] args, final boolean inclusive) throws Exception {
        if (args.length != 3) {
            throw new Exception("Invalid Number of Arguments in addSeconds");
        }
        final String field = args[0].toString();
        final Object minValue = args[1];
        final Object maxValue = args[2];
        if (StringUtils.isBlank(field)) {
            throw new Exception("Invalid Arguments when create query param: filed name can't be null or empty.");
        }
        IFilter filter = new BetweenFilter(field, minValue, maxValue, inclusive);
        return new QueryParam(filter);
    }

    public static QueryParam createInQueryParam(final Scriptable thisObj, final Object[] args, boolean inclusive) throws Exception {
        if (args.length != 2) {
            throw new Exception("Invalid Number of Arguments in addSeconds");
        }
        final String field = args[0].toString();
        final List<?> values = (List<?>) args[1];
        if (StringUtils.isBlank(field)) {
            throw new Exception("Invalid Arguments when create query param: filed name can't be null or empty.");
        }
        if (null == values || values.isEmpty()) {
            throw new Exception("Invalid Arguments when create [IN] query param: value array can't be null or empty.");
        }
        IFilter filter = SetFilter.createSetFilter(field, values, inclusive);
        return new QueryParam(filter);
    }

    public static QueryParam createLikeQueryParam(final Scriptable thisObj, final Object[] args, boolean inclusive) throws Exception {
        if (args.length != 2) {
            throw new Exception("Invalid Number of Arguments in addSeconds");
        }
        final String field = args[0].toString();
        final String sqlLikePattern = args[1].toString();
        if (StringUtils.isBlank(field)) {
            throw new Exception("Invalid Arguments when create query param: filed name can't be null or empty.");
        }
        IFilter filter = new LikeFilter(field, sqlLikePattern, true, inclusive, true);
        return new QueryParam(filter);
    }

}
