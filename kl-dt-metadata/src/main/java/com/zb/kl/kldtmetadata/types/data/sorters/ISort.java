package com.zb.kl.kldtmetadata.types.data.sorters;

import com.zb.kl.kldtmetadata.metadata.DataSchemaDefinition;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import org.json.JSONArray;
import org.json.JSONException;

import java.util.Comparator;

public interface ISort extends Comparator<KVCollection> {

    String getFieldName();

    void setFieldName(String var1);

    boolean isAscending();

    void setAscending(boolean var1);

    boolean isCaseSensitive();

    void resolveFields(DataSchemaDefinition var1);

    Object toJSON() throws JSONException;

    JSONArray toJSONArray() throws JSONException;
}

