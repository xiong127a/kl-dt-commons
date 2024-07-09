package com.zb.kl.kldtmetadata.types.data.filters;


import com.zb.kl.kldtmetadata.metadata.DataSchemaDefinition;
import com.zb.kl.kldtmetadata.types.basictypes.IBasicType;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import org.json.JSONException;
import org.json.JSONObject;

public final class BetweenFilter implements IFilter {

    private final FilterCollection combinedFilter;
    private String _fieldName;


    public BetweenFilter(final String fieldName, final Object from, final Object to, final boolean inclusive) {
        this._fieldName = fieldName;
        if (inclusive) {
            this.combinedFilter = new AndFilterCollection();
            if (from != null) {
                this.combinedFilter.addFilter(new RangeFilter(fieldName, RangeFilter.Type.GE, from));
            }
            if (to != null) {
                this.combinedFilter.addFilter(new RangeFilter(fieldName, RangeFilter.Type.LE, to));
            }
        } else {
            this.combinedFilter = new OrFilterCollection();
            if (from != null) {
                this.combinedFilter.addFilter(new RangeFilter(fieldName, RangeFilter.Type.LT, from));
            }
            if (to != null) {
                this.combinedFilter.addFilter(new RangeFilter(fieldName, RangeFilter.Type.GT, to));
            }
        }
    }


    @Override
    public String getFieldName() {
        return this._fieldName;
    }


    @Override
    public void setFieldName(final String value) {
        this._fieldName = value;
        for (final IFilter filter : this.combinedFilter.getFilters()) {
            filter.setFieldName(value);
        }
    }

    @Override
    public String getFilterExpression() {

        return "";
    }

    @Override
    public void setFilterExpression(final String expression) {
        // set filter expression.
    }

    public FilterCollection getCombinedFilter() {
        return this.combinedFilter;
    }


    @Override
    public void resolveFields(final DataSchemaDefinition metadata) {
        this.combinedFilter.resolveFields(metadata);
    }


    @Override
    public boolean evaluateValue(final IBasicType value) {
        return this.combinedFilter.evaluateValue(value);
    }


    @Override
    public boolean evaluateFilter(final KVCollection row) {
        return this.combinedFilter.evaluateFilter(row);
    }


    @Override
    public JSONObject toJSON() throws JSONException {
        return this.combinedFilter.toJSON();
    }
}
