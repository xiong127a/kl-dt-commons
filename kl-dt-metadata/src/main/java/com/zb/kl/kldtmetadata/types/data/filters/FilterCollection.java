package com.zb.kl.kldtmetadata.types.data.filters;


import com.zb.kl.kldtmetadata.metadata.DataSchemaDefinition;
import com.zb.kl.kldtmetadata.types.basictypes.IBasicType;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class FilterCollection implements IFilter {

    private final ArrayList<IFilter> filters = new ArrayList();


    public List<IFilter> getFilters() {
        return this.filters;
    }


    public IFilter getFilter(int i) {
        return this.filters.get(i);
    }


    public void addFilter(IFilter filter) {
        this.filters.add(filter);
    }


    public void clearFilters() {
        this.filters.clear();
    }


    public int getFilterCount() {
        return this.filters.size();
    }


    @Override
    public String getFieldName() {
        return null;
    }


    @Override
    public void setFieldName(String value) {
        // set field name.
    }

    @Override
    public boolean evaluateValue(IBasicType value) {
        for (IFilter filter : this.filters) {
            if (filter.evaluateValue(value)) {
                continue;
            }
            return false;
        }
        return true;
    }

    @Override
    public boolean evaluateFilter(KVCollection row) {
        for (IFilter filter : this.filters) {
            if (filter.evaluateFilter(row)) {
                continue;
            }
            return false;
        }
        return true;
    }

    /**
     * @deprecated deprecated.
     */
    @Deprecated

    @Override
    public String getFilterExpression() {
        return "";
    }

    /**
     * @deprecated deprecated.
     */
    @Deprecated
    @Override
    public void setFilterExpression(String expression) {
        // set filter expression.
    }

    @Override
    public void resolveFields(DataSchemaDefinition fields) {
        for (IFilter filter : this.filters) {
            filter.resolveFields(fields);
        }
    }


    @Override
    public JSONObject toJSON() throws JSONException {
        JSONArray filterJsons = new JSONArray();
        for (IFilter filter : this.filters) {
            filterJsons.put(filter.toJSON());
        }
        return new JSONObject().put("filters", filterJsons);
    }
}

