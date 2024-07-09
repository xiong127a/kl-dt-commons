package com.zb.kl.kldtmetadata.types.data.filters;


import com.zb.kl.kldtmetadata.types.basictypes.IBasicType;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import org.json.JSONException;
import org.json.JSONObject;

public final class OrFilterCollection extends FilterCollection {


    @Override
    public boolean evaluateValue(IBasicType value) {

        for (final IFilter filter : this.getFilters()) {

            if (filter.evaluateValue(value)) {
                return true;
            }
        }
        return false;
    }


    @Override
    public boolean evaluateFilter(KVCollection row) {

        for (final IFilter filter : this.getFilters()) {

            if (filter.evaluateFilter(row)) {

                return true;
            }
        }
        return false;
    }


    @Override
    public JSONObject toJSON() throws JSONException {

        return super.toJSON().put("type", "OR");
    }
}
