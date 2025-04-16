package com.zb.kl.kldtmetadata.types.data.filters;

import com.zb.kl.kldtmetadata.metadata.DataSchemaDefinition;
import org.json.JSONObject;

public final class FilterParser {
  private FilterParser() {
  }

  public static IFilter parseFilters(String expression, DataSchemaDefinition fields) {
    return new AndFilterCollection();
  }

  public static IFilter parseFilters(JSONObject jsonFilters, DataSchemaDefinition fields) throws Exception {
    if (jsonFilters == null) {
      return null;
    }

    return FilterFactory.createFilter(jsonFilters, fields);
  }
}
