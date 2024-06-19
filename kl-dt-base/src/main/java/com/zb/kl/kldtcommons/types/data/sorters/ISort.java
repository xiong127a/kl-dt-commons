package com.zb.kl.kldtcommons.types.data.sorters;

import com.zb.kl.kldtcommons.metadata.DataSchemaDefinition;
import com.zb.kl.kldtcommons.types.collections.KVCollection;

import java.util.Comparator;
import org.json.JSONArray;
import org.json.JSONException;

public interface ISort extends Comparator<KVCollection> {

  String getFieldName();

  void setFieldName(String var1);

  boolean isAscending();

  boolean isCaseSensitive();

  void setAscending(boolean var1);

  void resolveFields(DataSchemaDefinition var1);

  Object toJSON() throws JSONException;

  JSONArray toJSONArray() throws JSONException;
}

