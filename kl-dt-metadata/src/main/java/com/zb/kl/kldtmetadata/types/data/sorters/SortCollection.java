package com.zb.kl.kldtmetadata.types.data.sorters;

import com.zb.kl.kldtmetadata.metadata.DataSchemaDefinition;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import lombok.Getter;
import org.json.JSONArray;
import org.json.JSONException;

import java.util.ArrayList;

@Getter
public final class SortCollection implements ISort {
    private final ArrayList<ISort> sorters = new ArrayList<ISort>();

    public void addSort(ISort sort) {
        this.sorters.add(sort);
    }

    public void clearSorts() {
        this.sorters.clear();
    }

    public ArrayList<ISort> getSorters() {
        return this.sorters;
    }

    @Override
    public void resolveFields(DataSchemaDefinition fields) {
        for (ISort sort : this.sorters) {
            sort.resolveFields(fields);
        }
    }

    @Override
    public int compare(KVCollection row1, KVCollection row2) {
        for (ISort sort : this.sorters) {
            int result = sort.compare(row1, row2);
            if (result == 0) {
                continue;
            }
            return result;
        }
        return 0;
    }

    public int getSorterCount(){
        return sorters.size();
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
    public boolean isAscending() {
        return false;
    }

    @Override
    public void setAscending(boolean value) {
        // set ascending.
    }

    @Override
    public boolean isCaseSensitive() {
        return true;
    }

    public JSONArray toJSON() throws JSONException {
        JSONArray sorterJsonArray = new JSONArray();
        for (ISort sorter : this.sorters) {
            Object sorterJson = sorter.toJSON();
            if (sorterJson instanceof JSONArray childSorterJsons) {
                int nChildSorters = childSorterJsons.length();
                for (int ii = 0; ii < nChildSorters; ++ii) {
                    sorterJsonArray.put(childSorterJsons.get(ii));
                }
                continue;
            }
            sorterJsonArray.put(sorterJson);
        }
        return sorterJsonArray;
    }

    @Override
    public JSONArray toJSONArray() throws JSONException {
        return this.toJSON();
    }
}

