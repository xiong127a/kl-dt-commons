package com.zb.kl.kldtcommons.types;

import com.zb.kl.kldtcommons.metadata.DataSchemaDefinition;
import com.zb.kl.kldtcommons.metadata.FieldDefinition;
import com.zb.kl.kldtcommons.resource.filters.IFilter;
import com.zb.kl.kldtcommons.types.collections.KVCollection;
import com.zb.kl.kldtcommons.types.collections.KVCollectionList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.json.JSONObject;

import java.util.Collections;


public class DataSet implements Cloneable {
    private String entityId;

    private static final Logger LOG = LoggerFactory.getLogger(DataSet.class);

    public static final String ROWS_ELEMENT_NAME = "rows";

    private KVCollectionList rows = new KVCollectionList();
    private DataSchemaDefinition dataSchema = new DataSchemaDefinition();

    public DataSet() {
    }

    public DataSet(DataSchemaDefinition fields) {

        dataSchema = fields;
    }

    public DataSchemaDefinition getDataSchema() {

        return dataSchema;
    }

    public void setDataSchema(DataSchemaDefinition fields) {

        this.dataSchema = fields;
    }

    public String getEntityId() {
        return entityId;
    }

    public void setEntityId(String entityId) {
        this.entityId = entityId;
    }

    public int getFieldCount() {

        return dataSchema.getFields().size();
    }

    public KVCollectionList getRows() {

        return rows;
    }

    public void setRows(KVCollectionList rows) {

        this.rows = rows;
        this.moveToFirst();
    }

    public void setRow(int index, KVCollection row) {

        if (index < rows.size() && index >= 0) {

            rows.set(index, row);
        }
    }

    public boolean isEmpty() {

        return dataSchema.getFields().size() == 0;
    }

    public int addField(FieldDefinition field) {

        dataSchema.addFieldDefinition(field);

        return dataSchema.getFields().size();
    }

    public int addRow(KVCollection row) {

        rows.add(row);

        return rows.size();
    }

    public int addRowBeginning(KVCollection row) {

        rows.add(0, row);

        return rows.size();
    }

    public int addRowsFrom(DataSet table, Boolean clone) {

        for (KVCollection row : table.getRows()) {

            if (clone.booleanValue()) {

                rows.add(row.clone());

                continue;
            }

            rows.add(row);
        }
        return rows.size();
    }

    public void removeRow(Integer row) throws Exception {

        internalRemoveRow(row);
    }

    private void internalRemoveRow(int row) throws Exception {

        rows.remove(row);
    }

    public void removeAllRows() {

        rows = new KVCollectionList();
    }

    public void removeField(String field) throws Exception {

        dataSchema.getFields().remove(field);
    }

    public Integer rowCount() throws Exception {

        return getRowCount();
    }

    public Integer getRowCount() {

        return rows.getRowCount();
    }

    public Integer getLength() {

        return getRowCount();
    }

    public Boolean hasField(String name) {

        return dataSchema.hasField(name);
    }

    public FieldDefinition getField(String name) {

        return dataSchema.getFieldDefinition(name);
    }

    public KVCollection getRow(int index) {

        return rows.getRow(index);
    }

    public KVCollection getLastRow() {

        return rows.getLastRow();
    }

    public KVCollection getFirstRow() {

        return rows.getFirstRow();
    }

    public void moveToFirst() {

        rows.moveToFirst();
    }

    public KVCollection find(KVCollection values) {

        return rows.find(values);
    }

    public KVCollection find(KVCollection values, String[] columns) {

        return rows.find(values, columns);
    }

    public void topN(int maxItems) {

        if (maxItems <= getRowCount()) {

            KVCollectionList truncatedEntries = new KVCollectionList();
            truncatedEntries.addAll(rows.subList(0, maxItems));

            rows = truncatedEntries;
        }
    }

    public DataSet clone() {

        DataSet table = cloneStructure();
        for (KVCollection row : rows) {
            table.addRow(row.clone());
        }
        return table;
    }

    public DataSet cloneStructure() {

        DataSet table = new DataSet();
        table.setDataSchema(dataSchema.clone());

        return table;
    }


    public DataSet topNToNewDataSet(int maxItems) {

        DataSet newTable = cloneStructure();
        if (maxItems > getRowCount()) {

            maxItems = getRowCount();
        }

        for (int i = 0; i < maxItems; ++i) {

            KVCollection row = rows.get(i);

            newTable.addRow(row.clone());
        }

        return newTable;
    }

    public void reverse() {

        Collections.reverse(this.rows);
    }

    public int hashCode() {

        int hash = 1295473;
        if (this.dataSchema != null) {

            hash ^= Integer.rotateLeft(this.dataSchema.hashCode(), 4);
        }

        if (this.rows != null) {

            hash ^= Integer.rotateRight(this.rows.hashCode(), 5);
        }
        return hash;
    }

    public DataSet filterRowsToNewTable(IFilter filters) {

        DataSet table = cloneStructure();

        filters.resolveFields(table.getDataSchema());
        for (KVCollection row : rows) {

            if (!filters.evaluateFilter(row)) {

                continue;
            }

            table.addRow(row.clone());
        }

        return table;
    }

    public static DataSet fromJSON(JSONObject jsonObj) throws Exception {


      //TODO:
      throw new UnsupportedOperationException();
    }

    public JSONObject toJSON() throws Exception {

      //TODO:
      throw new UnsupportedOperationException();
    }

}

