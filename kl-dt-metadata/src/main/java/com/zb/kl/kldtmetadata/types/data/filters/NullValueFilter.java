package com.zb.kl.kldtmetadata.types.data.filters;

import com.zb.kl.kldtmetadata.metadata.DataSchemaDefinition;
import com.zb.kl.kldtmetadata.types.basictypes.BasicString;
import com.zb.kl.kldtmetadata.types.basictypes.IBasicType;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import org.apache.commons.lang3.StringUtils;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * @author wangxy
 * @since 2022-05-25
 */
public final class NullValueFilter implements IFilter {

    private String field;
    private final boolean inclusive;


    public NullValueFilter(String field, boolean inclusive) {

        this.field = field;
        this.inclusive = inclusive;
    }


    @Override
    public String getFieldName() {
        return this.field;
    }

    @Override
    public void setFieldName(String var1) {
        this.field = var1;
    }

    @Override
    public boolean evaluateFilter(KVCollection row) {
        return evaluateValue(row.getPrimitive(field));
    }

    @Override
    public boolean evaluateValue(IBasicType value) {
        boolean isNull = false;
        if (null == value) {

            isNull = true;
        } else if (null == value.getValue()) {

            isNull = true;
        } else if (value instanceof BasicString) {

            isNull = StringUtils.isEmpty(value.getStringValue());
        }

        return inclusive ? isNull : !isNull;
    }

    @Override
    public String getFilterExpression() {
        return null;
    }

    @Override
    public void setFilterExpression(String var1) {

    }

    @Override
    public void resolveFields(DataSchemaDefinition var1) {

    }

    @Override
    public JSONObject toJSON() throws JSONException {

        return new JSONObject().put("operator", (this.inclusive ? "IS NULL" : "IS NOT NULL"))
                .put("field", this.field);
    }
}

