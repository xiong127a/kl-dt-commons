package com.zb.kl.kldtmetadata.types.data.queries.queryparam;

import com.zb.kl.kldtmetadata.types.data.filters.*;
import com.zb.kl.kldtmetadata.types.data.queries.Query;
import com.zb.kl.kldtmetadata.types.data.sorters.ISort;
import com.zb.kl.kldtmetadata.types.data.sorters.SortCollection;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Arrays;

public abstract class QueryParamList extends QueryParamBase {

    public QueryParamList() {
    }

    protected FilterCollection getFilterCollection() {
        return (FilterCollection) this.filter;
    }

    protected void setFilterCollection(FilterCollection filterCollection) {
        this.filter = filterCollection;
    }

    public QueryParamList addEqualFilter(String field, Object value) {
        IFilter filter = new RangeFilter(field, RangeFilter.Type.EQ, value);
        getFilterCollection().addFilter(filter);

        return this;
    }

    public QueryParamList addNotEqualFilter(String field, Object value) {
        IFilter filter = new RangeFilter(field, RangeFilter.Type.NE, value);
        getFilterCollection().addFilter(filter);

        return this;
    }

    public QueryParamList addGreaterThenFilter(String field, Object value) {
        IFilter filter = new RangeFilter(field, RangeFilter.Type.GT, value);
        getFilterCollection().addFilter(filter);

        return this;
    }

    public QueryParamList addLessThenFilter(String field, Object value) {
        IFilter filter = new RangeFilter(field, RangeFilter.Type.LT, value);
        getFilterCollection().addFilter(filter);

        return this;
    }

    public QueryParamList addGreaterEqualFilter(String field, Object value) {
        IFilter filter = new RangeFilter(field, RangeFilter.Type.GE, value);
        getFilterCollection().addFilter(filter);

        return this;
    }

    public QueryParamList addLessEqualFilter(String field, Object value) {
        IFilter filter = new RangeFilter(field, RangeFilter.Type.LE, value);
        getFilterCollection().addFilter(filter);

        return this;
    }

    public QueryParamList addBetweenFilter(String field, Object minValue, Object maxValue) {
        IFilter filter = new BetweenFilter(field, minValue, maxValue, true);
        getFilterCollection().addFilter(filter);

        return this;
    }

    public QueryParamList addNotBetweenFilter(String field, Object minValue, Object maxValue) {
        IFilter filter = new BetweenFilter(field, minValue, maxValue, false);
        getFilterCollection().addFilter(filter);

        return this;
    }

    public QueryParamList addInFilter(String field, Object... value) {

        if (null == value || value.length == 0) {
            return this;
        }

        IFilter filter = SetFilter.createSetFilter(field, Arrays.asList(value), true);
        if (null == filter) {

            return this;
        }

        getFilterCollection().addFilter(filter);

        return this;
    }

    public QueryParamList addNotInFilter(String field, Object... value) {

        if (null == value || value.length <= 0) {

            return this;
        }

        IFilter filter = SetFilter.createSetFilter(field, Arrays.asList(value), false);
        if (null == filter) {

            return this;
        }

        getFilterCollection().addFilter(filter);

        return this;
    }

    public QueryParamList addLikeFilter(String field, String sqlLikePattern) {
        IFilter filter = new LikeFilter(field, sqlLikePattern, true, true, true);
        getFilterCollection().addFilter(filter);

        return this;
    }

    public QueryParamList addNotLikeFilter(String field, String sqlLikePattern) {
        IFilter filter = new LikeFilter(field, sqlLikePattern, true, false, true);
        getFilterCollection().addFilter(filter);

        return this;
    }

    public QueryParamList addQueryParam(QueryParamBase subQueryParam) {

        if (subQueryParam == null) {

            return this;
        }
        // add query parameter as sub filter
        if (subQueryParam instanceof QueryParamList collectionQueryParam) {
            FilterCollection filterCollection = collectionQueryParam.getFilterCollection();
            if (filterCollection != null && filterCollection.getFilterCount() > 0) {
                getFilterCollection().addFilter(filterCollection);
            }
        } else {
            IFilter filter = subQueryParam.getFilter();
            if (filter != null) {
                getFilterCollection().addFilter(filter);
            }
        }

        // merge sorters
        if (subQueryParam.sortCollection != null && subQueryParam.sortCollection.getSorterCount() > 0) {
            if (this.sortCollection != null) {

                this.sortCollection.getSorters().addAll(subQueryParam.sortCollection.getSorters());
            }
        }

        return this;
    }

    public QueryParamList addSorter(ISort sort) {
        if (sort == null) {
            return this;
        }
        if (sort instanceof SortCollection sortCollection) {
            ArrayList<ISort> sorters = sortCollection.getSorters();
            if (!sorters.isEmpty()) {
                sorters.forEach(this.sortCollection::addSort);
            }
        } else {
            this.sortCollection.addSort(sort);
        }
        return this;
    }

    @Override
    public QueryParamList addSorter(String field, Boolean isAscending) {

        super.addSorter(field, isAscending);

        return this;
    }

    public JSONObject toJson() {
        Query query = new Query();

        FilterCollection filterCollection = getFilterCollection();
        if (filterCollection != null && filterCollection.getFilterCount() > 0) {
            query.setFilters(filterCollection);
        }

        if (sortCollection != null && sortCollection.getSorterCount() > 0) {
            query.setSorters(sortCollection);
        }

        return query.toJSON();
    }

    public JSONObject toJsonNew (){
        return getFilterCollection().toJSON();
    }
}
