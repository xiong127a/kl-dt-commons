package com.zb.kl.kldtmetadata.types.data.filters;


import com.zb.kl.kldtmetadata.metadata.DataSchemaDefinition;
import com.zb.kl.kldtmetadata.types.basictypes.IBasicType;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import org.json.JSONException;
import org.json.JSONObject;

public interface IFilter {


    String getFieldName();


    void setFieldName(String var1);


    boolean evaluateFilter(KVCollection var1);


    boolean evaluateValue(IBasicType var1);

    /**
     * @deprecated deprecated.
     */
    @Deprecated
    String getFilterExpression();

    /**
     * @deprecated deprecated.
     */
    @Deprecated
    void setFilterExpression(String var1);


    void resolveFields(DataSchemaDefinition var1);


    JSONObject toJSON() throws JSONException;
}

