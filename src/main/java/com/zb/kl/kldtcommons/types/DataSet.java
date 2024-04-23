package com.zb.kl.kldtcommons.types;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjUtil;
import com.zb.kl.kldtcommons.metadata.DataSchemaDefinition;
import com.zb.kl.kldtcommons.metadata.FieldDefinition;
import com.zb.kl.kldtcommons.resource.filters.IFilter;
import com.zb.kl.kldtcommons.types.basictypes.IBasicType;
import com.zb.kl.kldtcommons.types.collections.KVCollection;
import com.zb.kl.kldtcommons.types.collections.KVCollectionList;
import com.zb.kl.kldtcommons.common.utils.JSONUtilities;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.Collections;
import java.util.List;


public class DataSet implements Cloneable {

    private static final Logger LOG = LoggerFactory.getLogger(DataSet.class);

    public static final String SCHEMA_ELEMENT_NAME = "schema";
    public static final String DATA_ELEMENT_NAME = "data";

    private KVCollectionList data = new KVCollectionList();
    private DataSchemaDefinition schema = new DataSchemaDefinition();

    public DataSet() {
    }

    public DataSet(DataSchemaDefinition fields) {

        schema = fields;
    }

    public static DataSet fromFieldDefinitions(List<FieldDefinition> fields, DataSet dataSet) {
        DataSet result = new DataSet();

        DataSchemaDefinition schemaDefinition = new DataSchemaDefinition();
        schemaDefinition.setFields(fields);
        result.setDataSchema(schemaDefinition);

        KVCollection firstRow = dataSet.getFirstRow();
        if (CollUtil.isEmpty(firstRow)){
            return result;
        }

        KVCollectionList kvCollections = new KVCollectionList();
        KVCollection kv;
        for (FieldDefinition fieldDefinition : fields) {
            IBasicType iBasicType = firstRow.get(fieldDefinition.getName());

            if (ObjUtil.isNotEmpty(iBasicType)){
                kv = new KVCollection();
                kv.put(fieldDefinition.getName(),iBasicType);

                kvCollections.add(kv);
            }
        }

        result.setRows(kvCollections);

        return result;
    }

    public DataSchemaDefinition getDataSchema() {

        return schema;
    }

    public void setDataSchema(DataSchemaDefinition fields) {

        this.schema = fields;
    }

    public int getFieldCount() {

        return schema.getFields().size();
    }

    public KVCollectionList getRows() {

        return data;
    }

    public void setRows(KVCollectionList data) {

        this.data = data;
        this.moveToFirst();
    }

    public void setRow(int index, KVCollection row) {

        if (index < data.size() && index >= 0) {

            data.set(index, row);
        }
    }

    public boolean isEmpty() {

        return schema.getFields().size() == 0;
    }

    public int addField(FieldDefinition field) {

        schema.addFieldDefinition(field);

        return schema.getFields().size();
    }

    public int addRow(KVCollection row) {

        data.add(row);

        return data.size();
    }

    public int addRowBeginning(KVCollection row) {

        data.add(0, row);

        return data.size();
    }

    public int addRowsFrom(DataSet table, Boolean clone) {

        for (KVCollection row : table.getRows()) {

            if (clone.booleanValue()) {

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

    public void removeField(String field) throws Exception {

        schema.getFields().remove(field);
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

    public Boolean hasField(String name) {

        return schema.hasField(name);
    }

    public FieldDefinition getField(String name) {

        return schema.getFieldDefinition(name);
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
        table.setDataSchema(schema.clone());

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

        filters.resolveFields(table.getDataSchema());
        for (KVCollection row : data) {

            if (!filters.evaluateFilter(row)) {

                continue;
            }

            table.addRow(row.clone());
        }

        return table;
    }

    public static DataSet fromJSON(JSONObject jsonObj) throws Exception {


        DataSet dataset = new DataSet();

        DataSchemaDefinition schema = null;
        JSONArray jsonSchema = jsonObj.getJSONArray(SCHEMA_ELEMENT_NAME);
        if (null != jsonSchema) {

            schema = DataSchemaDefinition.fromJSON(jsonSchema);
            dataset.setDataSchema(schema);
        }

        JSONArray jsonData = jsonObj.getJSONArray(DATA_ELEMENT_NAME);
        if (null != jsonData) {
            dataset.setRows(KVCollectionList.fromJSONTyped(jsonData, schema));
        }

        return dataset;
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
}

