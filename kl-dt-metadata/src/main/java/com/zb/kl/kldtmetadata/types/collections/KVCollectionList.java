package com.zb.kl.kldtmetadata.types.collections;

import com.zb.kl.kldtmetadata.metadata.DataSchemaDefinition;
import com.zb.kl.kldtmetadata.types.basictypes.IBasicType;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;

public final class KVCollectionList extends ArrayList<KVCollection> {

    private int _currentRow = -1;

    public static KVCollectionList fromJSONTyped(JSONArray jsonArray, DataSchemaDefinition td) throws Exception {

        KVCollectionList rows = new KVCollectionList();

        int nRows = jsonArray.length();
        for (int rowNo = 0; rowNo < nRows; ++rowNo) {

            JSONObject jsonRow = jsonArray.getJSONObject(rowNo);
            KVCollection values = KVCollection.fromJSONTyped(jsonRow, td);
            rows.add(values);
        }

        return rows;
    }

    public int getLength() {
        return this.size();
    }

    public int getRowCount() {
        return this.size();
    }

    public KVCollection currentRow() {
        if (this._currentRow >= 0 && this._currentRow < this.size()) {
            return this.get(this._currentRow);
        }
        return null;
    }

    public KVCollection nextRow() {
        if (this._currentRow >= 0 && this._currentRow < this.size()) {
            if (this._currentRow + 1 < this.size()) {
                ++this._currentRow;
                return this.get(this._currentRow);
            }
            return null;
        }
        return null;
    }

    public KVCollection getRow(int index) {
        if (index < this.size()) {
            return this.get(index);
        }
        return null;
    }

    public KVCollection getLastRow() {
        if (this.size() > 0) {
            return this.get(this.size() - 1);
        }
        return null;
    }

    public IBasicType getRowValue(String name) {
        KVCollection values = this.getFirstRow();
        if (values != null) {
            return values.get(name);
        }
        return null;
    }

    public KVCollection getFirstRow() {
        if (this.size() > 0) {
            return this.get(0);
        }
        return null;
    }

    public void moveToFirst() {
        this._currentRow = this.size() > 0 ? 0 : -1;
    }

    public KVCollection find(KVCollection values) {
        for (KVCollection row : this) {
            if (!values.matches(row)) {
                continue;
            }
            return row;
        }
        return null;
    }

    public KVCollection find(KVCollection values, String[] columns) {
        for (KVCollection row : this) {
            boolean bMatched = true;
            for (String key : columns) {
                IBasicType myValue = row.getPrimitive(key);
                IBasicType otherValue = values.getPrimitive(key);
                if (myValue == null) {
                    if (otherValue == null) {
                        continue;
                    }
                    bMatched = false;
                    break;
                }
                if (otherValue == null) {
                    bMatched = false;
                    break;
                }
                if (myValue.compare(myValue, otherValue) == 0) {
                    continue;
                }
                bMatched = false;
                break;
            }
            if (!bMatched) {
                continue;
            }
            return row;
        }
        return null;
    }

    public int findIndex(KVCollection values) {
        int nRows = this.size();
        for (int nRow = 0; nRow < nRows; ++nRow) {
            KVCollection row = this.get(nRow);
            if (!values.matches(row)) {
                continue;
            }
            return nRow;
        }
        return -1;
    }

    public JSONArray toJSONTyped(DataSchemaDefinition dataSchemaDefinition) throws Exception {

        JSONArray rows = new JSONArray();
        for (KVCollection values : this) {

            JSONObject row = values.toJSONTyped(dataSchemaDefinition);
            rows.put(row);
        }

        return rows;
    }

    public JSONArray toJSONTypedFormat(DataSchemaDefinition dataSchemaDefinition) throws Exception {

        JSONArray rows = new JSONArray();
        for (KVCollection values : this) {

            JSONObject row = values.toJSONTypedFormat(dataSchemaDefinition);
            if (!row.isEmpty()) {
                rows.put(row);
            }
        }

        return rows;
    }

}

