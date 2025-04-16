package com.zb.kl.kldtmetadata.types.data.filters;

import com.zb.kl.kldtcommons.common.exceptions.StatusCode;
import com.zb.kl.kldtcommons.common.exceptions.StatusCodeException;
import com.zb.kl.kldtmetadata.metadata.DataSchemaDefinition;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONException;

public final class FilterFactory {
  public static final String FILTER_GT = "GT";
  public static final String FILTER_LT = "LT";
  public static final String FILTER_GE = "GE";
  public static final String FILTER_LE = "LE";
  public static final String FILTER_NE = "NE";
  public static final String FILTER_EQ = "EQ";
  public static final String FILTER_BETWEEN = "BETWEEN";
  public static final String FILTER_NOTBETWEEN = "NOTBETWEEN";
  public static final String FILTER_LIKE = "LIKE";
  public static final String FILTER_NOT_LIKE = "NOTLIKE";
  public static final String FILTER_IN = "IN";
  public static final String FILTER_NOT_IN = "NOTIN";
  public static final String FILTER_AND = "AND";
  public static final String FILTER_OR = "OR";
  public static final String FILTER_IS_NULL = "ISNULL";
  public static final String FILTER_IS_NOT_NULL = "ISNOTNULL";

  private FilterFactory() {
  }

  public static IFilter createFilter(DataSchemaDefinition dataSchema,
                                     String fieldName, String filterType, JSONObject jsonFilter) throws Exception {

    try {
      filterType = filterType.toUpperCase();
      switch (filterType) {
        case FILTER_LE:
        case FILTER_LT:
        case FILTER_EQ:
        case FILTER_GT:
        case FILTER_GE:
        case FILTER_NE:
          return new RangeFilter(fieldName, RangeFilter.Type.valueOf(filterType), jsonFilter.get("value"),
              jsonFilter.optBoolean("isCaseSensitive"));
        case FILTER_BETWEEN:
        case FILTER_NOTBETWEEN:
          return new BetweenFilter(fieldName, jsonFilter.opt("minValue"), jsonFilter.opt("maxValue"),
              "BETWEEN".equals(filterType));
        case FILTER_IN:
        case FILTER_NOT_IN:
          return new SetFilter(fieldName, jsonFilter.optJSONArray("values"),
              "IN".equals(filterType), jsonFilter.optBoolean("isCaseSensitive"));
        case FILTER_LIKE:
        case FILTER_NOT_LIKE:
          return new LikeFilter(fieldName, jsonFilter.get("value").toString(), true,
              "LIKE".equals(filterType), jsonFilter.optBoolean("isCaseSensitive"));
        case FILTER_IS_NULL:
          return new NullValueFilter(fieldName, true);
        case FILTER_IS_NOT_NULL:
          return new NullValueFilter(fieldName, false);
        default:
      }
    } catch (JSONException e) {

      throw new StatusCodeException(StatusCode.E_BAD_REQUEST, "Invalid filter define found: " + jsonFilter.toString() + " ->" + e.getMessage());
    }

    throw new StatusCodeException(StatusCode.E_BAD_REQUEST, "Invalid filter type found: " + filterType);
  }

  public static IFilter createFilter(JSONObject jsonFilter, DataSchemaDefinition dataSchema) throws Exception {
    FilterCollection filters;
    JSONArray jsonFilters;
    int nFilters, ii;
    String filterType = jsonFilter.getString("operator").toUpperCase();
    switch (filterType) {
      case FILTER_AND:
      case FILTER_OR:
        filters = FILTER_AND.equals(filterType) ? new AndFilterCollection() : new OrFilterCollection();
        jsonFilters = jsonFilter.optJSONArray("filters");
        if (jsonFilters == null) {
          throw new StatusCodeException(StatusCode.E_BAD_REQUEST, "No filters were defined for " + filterType);
        }

        nFilters = jsonFilters.length();
        for (ii = 0; ii < nFilters; ii++) {
          JSONObject jsonChildFilter = jsonFilters.getJSONObject(ii);
          filters.addFilter(createFilter(jsonChildFilter, dataSchema));
        }
        return filters;
      default:
    }
    return createFilter(dataSchema, jsonFilter.getString("field"), filterType, jsonFilter);
  }
}

