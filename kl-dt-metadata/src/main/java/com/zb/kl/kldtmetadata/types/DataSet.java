package com.zb.kl.kldtmetadata.types;

import com.zb.kl.kldtmetadata.metadata.DataSchemaDefinition;
import com.zb.kl.kldtmetadata.metadata.FieldDefinition;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.kldtmetadata.types.collections.KVCollectionList;
import com.zb.kl.kldtmetadata.types.data.filters.AndFilterCollection;
import com.zb.kl.kldtmetadata.types.data.filters.IFilter;
import com.zb.kl.kldtmetadata.types.data.filters.RangeFilter;
import com.zb.kl.kldtmetadata.types.data.sorters.GenericSorter;
import com.zb.kl.kldtmetadata.types.data.sorters.ISort;
import com.zb.kl.kldtmetadata.types.data.sorters.SortCollection;
import com.zb.kl.kldtmetadata.utils.JSONUtilities;
import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Serializable;
import java.util.*;


public class DataSet implements Serializable, Cloneable {

    public static final String SCHEMA_ELEMENT_NAME = "schema";
    public static final String DATA_ELEMENT_NAME = "data";
    private static final Logger LOG = LoggerFactory.getLogger(DataSet.class);
    private static final String LOG_INFO = "Unable To Convert To KV Collection: ";

    private KVCollectionList data = new KVCollectionList();
    private DataSchemaDefinition schema = new DataSchemaDefinition();

    public DataSet() {
    }

    public DataSet(DataSchemaDefinition fields) {

        schema = fields;
    }

    public static DataSet fromFieldDefinitions(List<FieldDefinition> fields, DataSet dataSet) {
        DataSchemaDefinition schemaDefinition = new DataSchemaDefinition();
        schemaDefinition.setFields(fields);
        dataSet.setSchema(schemaDefinition);

        return dataSet;
    }

    public static DataSet fromJSON(JSONObject jsonObj) throws Exception {

        DataSet dataset = new DataSet();

        DataSchemaDefinition schema = null;
        JSONArray jsonSchema = jsonObj.getJSONArray(SCHEMA_ELEMENT_NAME);
        if (null != jsonSchema) {

            schema = DataSchemaDefinition.fromJSON(jsonSchema);
            dataset.setSchema(schema);
        }

        JSONArray jsonData = jsonObj.getJSONArray(DATA_ELEMENT_NAME);
        if (null != jsonData) {
            dataset.setData(KVCollectionList.fromJSONTyped(jsonData, schema));
        }

        return dataset;
    }

    public DataSchemaDefinition getSchema() {

        return schema;
    }

    public void setSchema(DataSchemaDefinition fields) {

        this.schema = fields;
    }

    public int getFieldCount() {

        return schema.getFields().size();
    }

    public KVCollectionList getData() {

        return data;
    }

    public void setData(KVCollectionList data) {

        this.data = data;
        this.moveToFirst();
    }

    public void setRow(int index, KVCollection row) {

        if (index < data.size() && index >= 0) {

            data.set(index, row);
        }
    }

    public boolean isEmpty() {

        return schema.getFields().isEmpty();
    }

    public int addField(FieldDefinition field) {

        schema.addFieldDefinition(field);

        return schema.getFields().size();
    }

    public int addRow(KVCollection row) {

        data.add(row);

        return data.size();
    }

    public void addField(JSONObject jsonObject) throws Exception {

        FieldDefinition field = new FieldDefinition();
        try {

            field = FieldDefinition.fromJSON(jsonObject);
        } catch (Exception e) {

            throw new Exception("Unable To Convert To Field Definition: " + e.getMessage());
        }

        schema.addFieldDefinition(field);
    }

    public void addRow(JSONObject jsonObject) throws Exception {

        KVCollection row = new KVCollection();
        try {

            row = KVCollection.fromJSONTyped(jsonObject, schema);
        } catch (Exception e) {

            throw new Exception(LOG_INFO + e.getMessage());
        }

        data.add(row);
    }

    public int addRowBeginning(KVCollection row) {

        data.add(0, row);

        return data.size();
    }

    public int addRowsFrom(DataSet table, Boolean clone) {

        for (KVCollection row : table.getData()) {

            if (clone) {

                data.add(row.clone());

                continue;
            }

            data.add(row);
        }
        return data.size();
    }

    public void removeRow(Integer row) throws Exception {

        internalRemoveRow(row);
    }

    private void internalRemoveRow(int row) throws Exception {

        data.remove(row);
    }

    public void removeAllRows() {

        data = new KVCollectionList();
    }

    public void removeField(String fieldCode) throws Exception {
        if (fieldCode == null || fieldCode.isEmpty()) {
            return;
        }
        // 移除表头数据
        Iterator<FieldDefinition> iterator = schema.getFields().iterator();
        while (iterator.hasNext()) {
            if (fieldCode.equals(iterator.next().getCode())) {
                iterator.remove();
                break;
            }
        }
        // 移除表头对应的值
        if (data.getLength() > 0) {
            for (KVCollection row : data) {
                row.remove(fieldCode);
            }
        }
    }

    public Integer rowCount() throws Exception {

        return getRowCount();
    }

    public Integer getRowCount() {

        return data.getRowCount();
    }

    public Integer getLength() {

        return getRowCount();
    }

    public Boolean hasField(String code) {

        return schema.hasField(code);
    }

    public FieldDefinition getField(String code) {

        return schema.getFieldDefinition(code);
    }

    public KVCollection getRow(int index) {

        return data.getRow(index);
    }

    public KVCollection getLastRow() {

        return data.getLastRow();
    }

    public KVCollection getFirstRow() {

        return data.getFirstRow();
    }

    public void moveToFirst() {

        data.moveToFirst();
    }

    public KVCollection find(JSONObject jsonObject) throws Exception {

        KVCollection values = new KVCollection();
        try {

            values = KVCollection.fromJSONTyped(jsonObject, schema);

            return find(values);
        } catch (Exception e) {

            throw new Exception(LOG_INFO + e.getMessage());
        }
    }

    public KVCollection find(KVCollection values) {

        return data.find(values);
    }

    public KVCollection find(KVCollection values, String[] columns) {

        return data.find(values, columns);
    }

    public void topN(int maxItems) {

        if (maxItems <= getRowCount()) {

            KVCollectionList truncatedEntries = new KVCollectionList();
            truncatedEntries.addAll(data.subList(0, maxItems));

            data = truncatedEntries;
        }
    }

    public DataSet clone() {

        DataSet table = cloneStructure();
        for (KVCollection row : data) {
            table.addRow(row.clone());
        }
        return table;
    }

    public DataSet cloneStructure() {

        DataSet table = new DataSet();
        table.setSchema(schema.clone());

        return table;
    }

    public DataSet topNToNewDataSet(int maxItems) {

        DataSet newTable = cloneStructure();
        if (maxItems > getRowCount()) {

            maxItems = getRowCount();
        }

        for (int i = 0; i < maxItems; ++i) {

            KVCollection row = data.get(i);

            newTable.addRow(row.clone());
        }

        return newTable;
    }

    public void reverse() {

        Collections.reverse(this.data);
    }

    public int hashCode() {

        int hash = 1295473;
        if (this.schema != null) {

            hash ^= Integer.rotateLeft(this.schema.hashCode(), 4);
        }

        if (this.data != null) {

            hash ^= Integer.rotateRight(this.data.hashCode(), 5);
        }
        return hash;
    }

    public DataSet filterRowsToNewTable(IFilter filters) {

        DataSet table = cloneStructure();

        filters.resolveFields(table.getSchema());
        for (KVCollection row : data) {

            if (!filters.evaluateFilter(row)) {

                continue;
            }

            table.addRow(row.clone());
        }

        return table;
    }

    public DataSet filterToNewDataSet(JSONObject jsonObject) throws Exception {

        KVCollection values = new KVCollection();
        try {

            values = KVCollection.fromJSONTyped(jsonObject, schema);

            AndFilterCollection filter = new AndFilterCollection();
            for (FieldDefinition field : schema.getFields()) {

                if (values.getPrimitive(field.getName()) == null) {

                    continue;
                }

                filter.addFilter(new RangeFilter(field.getName(), RangeFilter.Type.EQ, values.getValue(field.getName())));
            }

            return filterRowsToNewTable(filter);
        } catch (Exception e) {

            throw new Exception(LOG_INFO + e.getMessage());
        }
    }

    public void filter(JSONObject jsonObject) throws Exception {

        KVCollection values = new KVCollection();
        try {

            values = KVCollection.fromJSONTyped(jsonObject, schema);

            filter(values);

        } catch (Exception e) {
            throw new Exception(LOG_INFO + e.getMessage());
        }
    }

    public void filter(KVCollection values) {

        AndFilterCollection filter = new AndFilterCollection();
        for (FieldDefinition field : schema.getFields()) {

            if (null == values.getPrimitive(field.getCode())) {

                continue;
            }

            filter.addFilter(new RangeFilter(field.getCode(), RangeFilter.Type.EQ, values.getValue(field.getCode())));
        }

        filterRows(filter);
    }

    public void filterRows(IFilter filters) {

        filters.resolveFields(schema);

        KVCollectionList newRows = new KVCollectionList();
        for (KVCollection row : data) {

            if (!filters.evaluateFilter(row)) {

                continue;
            }

            newRows.add(row);
        }

        data = newRows;
    }

    public int delete(KVCollection values) {

        AndFilterCollection filter = new AndFilterCollection();
        for (FieldDefinition field : schema.getFields()) {

            if (null == values.getPrimitive(field.getCode())) {
                continue;
            }

            filter.addFilter(new RangeFilter(field.getCode(), RangeFilter.Type.EQ, values.getValue(field.getCode())));
        }

        return delete(filter);
    }

    public int delete(IFilter filter) {

        ArrayList<KVCollection> rowsToDelete = new ArrayList<KVCollection>();
        filter.resolveFields(schema);

        for (KVCollection row : data) {

            if (!filter.evaluateFilter(row)) {

                continue;
            }

            rowsToDelete.add(row);
        }

        for (KVCollection rowToDelete : rowsToDelete) {

            data.remove(rowToDelete);
        }

        return rowsToDelete.size();
    }

    public Integer delete(JSONObject jsonObject) throws Exception {

        KVCollection values = new KVCollection();
        try {

            values = KVCollection.fromJSONTyped(jsonObject, schema);

            return delete(values);
        } catch (Exception e) {

            throw new Exception(LOG_INFO + e.getMessage());
        }
    }

    public void sort(JSONObject jsonObject) throws Exception {

        SortCollection sorts = new SortCollection();
        sorts.addSort(new GenericSorter(jsonObject.getString("code"), jsonObject.optBoolean("ascending", true)));

        sortRows(sorts);
    }

    public void sortRows(ISort sorters) {

        sorters.resolveFields(schema);
        Collections.sort(data, sorters);
    }

    public JSONObject toJSON() throws Exception {

        JSONObject json = JSONUtilities.createJSON();
        json.put(SCHEMA_ELEMENT_NAME, schema.toJSON());

        if (getRowCount() > 0) {

            JSONArray jsonData = data.toJSONTyped(schema);
            json.put(DATA_ELEMENT_NAME, jsonData);
        } else {

            json.put(DATA_ELEMENT_NAME, new Object[0]);
        }

        return json;
    }

    public Map<String, Object> toJSONFormatMap() throws Exception {
        JSONObject json = JSONUtilities.createJSON();
        json.put(SCHEMA_ELEMENT_NAME, schema.toJSON());

        if (getRowCount() > 0) {

            JSONArray jsonData = data.toJSONTypedFormat(schema);
            if (!jsonData.isEmpty()){
                json.put(DATA_ELEMENT_NAME, jsonData);
            }
        }
        return json.toMap();
    }

    @Override
    public String toString() {

        try {
            return JSONUtilities.writeJSON(toJSON());
        } catch (Exception e) {

            return "";
        }

    }
}

