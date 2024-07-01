package com.zb.kl.kldtcommons.common.utils;

import com.zb.kl.kldtcommons.metadata.DataSchemaDefinition;
import com.zb.kl.kldtcommons.metadata.FieldDefinition;
import com.zb.kl.kldtcommons.types.DataSet;
import com.zb.kl.kldtcommons.types.DataType;
import com.zb.kl.kldtcommons.types.basictypes.IBasicType;
import com.zb.kl.kldtcommons.types.collections.KVCollection;

public final class DataSetInstanceFactory {

    private DataSetInstanceFactory() {
    }

    public static DataSet createDataSetFromDataSchema(final String type) throws Exception {

        DataSchemaDefinition dsd = DataSchemaDefinitionFactory.getBuildInDataSchema(type);

        return createDataSetFromDataSchema(dsd);
    }

    public static DataSet createDataSetFromDataSchema(final DataSchemaDefinition t) throws Exception {
        DataSet dt;
        if (t == null) {
            throw new Exception("No Data Schema Provided");
        }
        dt = new DataSet();
        dt.setDataSchema(t.clone());
        return dt;
    }

//    public static DataSet convertDataSetUsingDataSchema(final DataSet t, final DataSchemaDefinition ds) throws Exception {
//        if (ds == null) {
//            return t;
//        }
//        if (ds.getFields().isEmpty()) {
//            return new DataSet();
//        }
//        if (t.getDataSchema().getFields().isEmpty()) {
//            t.setDataSchema(ds);
//        }
//        if (t.getDataSchema().getFields().size() != ds.getFields().size()) {
//            throw new Exception("Data Schema Does Not Match - Number of Fields Are Different");
//        }
//        boolean dataTypesMatch = true;
//        for (final FieldDefinition f1 : t.getDataSchema().getFields()) {
//            final FieldDefinition f2 = ds.getFieldDefinition(f1.getName());
//            if (f2 == null) {
//                throw new Exception("Field names do not match : Field [" + f1.getName() + "] Not Found in Data Schema");
//            }
//            if (!DataType.areCompatible(f2.getDataType(), f1.getDataType())) {
//                dataTypesMatch = false;
//                break;
//            }
//        }
//        final DataSet convertedTable = new DataSet();
//        convertedTable.setDataSchema(ds);
//        if (dataTypesMatch) {
//            convertedTable.setRows(t.getRows());
//            return convertedTable;
//        }
//        for (final KVCollection row : t.getRows()) {
//            final KVCollection newRow = new KVCollection();
//            for (final FieldDefinition fieldDefinition : ds.getFields()) {
//                try {
//                    newRow.put(fieldDefinition.getName(), DataType.convertToPrimitive(row.getPrimitive(fieldDefinition.getName()), fieldDefinition.getDataType()));
//                } catch (Exception ex) {
//                }
//
//                convertedTable.addRow(newRow);
//            }
//        }
//        return convertedTable;
//    }

    public static DataSet createDataSetFromFieldDefinition(final FieldDefinition field) throws Exception {
        DataSet dt = null;
        if (field == null) {
            throw new Exception("No Field Provided");
        }
        dt = new DataSet();
        dt.addField(field);
        return dt;
    }

    public static DataSet createDataSetFromValue(final IBasicType value) throws Exception {
        final DataSchemaDefinition t = new DataSchemaDefinition();
        t.addFieldDefinition(new FieldDefinition("value", value.getDataType().name()));
        final DataSet table = new DataSet();
        table.setDataSchema(t);
        final KVCollection values = new KVCollection();
        values.put("value", value);
        table.addRow(values);
        return table;
    }
}
