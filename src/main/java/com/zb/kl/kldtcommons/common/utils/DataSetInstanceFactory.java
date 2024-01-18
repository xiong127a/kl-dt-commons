package com.zb.kl.kldtcommons.common.utils;

import com.zb.kl.kldtcommons.metadata.DataSchemaDocument;
import com.zb.kl.kldtcommons.metadata.FieldDocument;
import com.zb.kl.kldtcommons.types.DataSet;
import com.zb.kl.kldtcommons.types.DataType;
import com.zb.kl.kldtcommons.types.basictypes.IBasicType;
import com.zb.kl.kldtcommons.types.collections.KVCollection;

public final class DataSetInstanceFactory {

  private DataSetInstanceFactory() {
  }

  public static DataSet createDataSetFromDataSchema(final DataSchemaDocument t) throws Exception {
    DataSet dt;
    if (t == null) {
      throw new Exception("No Data Schema Provided");
    }
    dt = new DataSet();
    dt.setDataSchema(t.clone());
    return dt;
  }

  public static DataSet convertDataSetUsingDataSchema(final DataSet t, final DataSchemaDocument ds) throws Exception {
    if (ds == null) {
      return t;
    }
    if (ds.getFields().isEmpty()) {
      return new DataSet();
    }
    if (t.getDataSchema().getFields().isEmpty()) {
      t.setDataSchema(ds);
    }
    if (t.getDataSchema().getFields().size() != ds.getFields().size()) {
      throw new Exception("Data Schema Does Not Match - Number of Fields Are Different");
    }
    boolean dataTypesMatch = true;
    for (final FieldDocument f1 : t.getDataSchema().getFields()) {
      final FieldDocument f2 = ds.getFieldDefinition(f1.getName());
      if (f2 == null) {
        throw new Exception("Field names do not match : Field [" + f1.getName() + "] Not Found in Data Schema");
      }
      if (!DataType.areCompatible(f2.getDataType(), f1.getDataType())) {
        dataTypesMatch = false;
        break;
      }
    }
    final DataSet convertedTable = new DataSet();
    convertedTable.setDataSchema(ds);
    if (dataTypesMatch) {
      convertedTable.setRows(t.getRows());
      return convertedTable;
    }
    for (final KVCollection row : t.getRows()) {
      final KVCollection newRow = new KVCollection();
      for (final FieldDocument fieldDefinition : ds.getFields()) {
        try {
          newRow.put(fieldDefinition.getName(), DataType.convertToPrimitive(row.getPrimitive(fieldDefinition.getName()), fieldDefinition.getDataType()));
        } catch (Exception ex) { }

        convertedTable.addRow(newRow);
      }
    }
    return convertedTable;
  }

  public static DataSet createDataSetFromFieldDocument(final FieldDocument field) throws Exception {
    DataSet dt = null;
    if (field == null) {
      throw new Exception("No Field Provided");
    }
    dt = new DataSet();
    dt.addField(field);
    return dt;
  }

  public static DataSet createDataSetFromValue(final IBasicType value) throws Exception {
    final DataSchemaDocument t = new DataSchemaDocument();
    t.addFieldDefinition(new FieldDocument("value", value.getDataType().name()));
    final DataSet table = new DataSet();
    table.setDataSchema(t);
    final KVCollection values = new KVCollection();
    values.put("value", value);
    table.addRow(values);
    return table;
  }
}
