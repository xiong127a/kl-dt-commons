package com.zb.kl.kldtmetadata.types.data.sorters;

import com.zb.kl.kldtmetadata.metadata.DataSchemaDefinition;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public final class SortParser {
    private SortParser() {
    }

    public static SortCollection parseSorts(JSONArray jsonSorts, DataSchemaDefinition dataSchema) throws JSONException {
        if (jsonSorts == null) {
            return null;
        }

        SortCollection sorts = new SortCollection();

        int nSorts = jsonSorts.length();

        for (int rowNo = 0; rowNo < nSorts; rowNo++) {
            JSONObject jsonSort = jsonSorts.getJSONObject(rowNo);
            String fieldName = jsonSort.getString("field");
            boolean isAscending = jsonSort.optBoolean("ascending", true);
            boolean isCaseSensitive = jsonSort.optBoolean("isCaseSensitive", true);
            sorts.addSort(new GenericSorter(fieldName, isAscending, isCaseSensitive));
        }

        return sorts;
    }
}

