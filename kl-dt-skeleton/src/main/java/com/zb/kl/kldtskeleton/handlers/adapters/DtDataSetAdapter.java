package com.zb.kl.kldtskeleton.handlers.adapters;


import com.zb.kl.kldtmetadata.metadata.FieldDefinition;
import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtmetadata.types.DataType;
import com.zb.kl.kldtmetadata.types.basictypes.BasicDataSet;
import com.zb.kl.kldtmetadata.types.basictypes.BasicJSON;
import com.zb.kl.kldtmetadata.types.basictypes.IBasicType;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.kldtmetadata.utils.JSONUtilities;
import com.zb.kl.kldtskeleton.handlers.DSLConverter;
import com.zb.kl.kldtskeleton.handlers.ValueConverter;
import org.json.JSONArray;
import org.json.JSONObject;
import org.mozilla.javascript.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;
import java.util.HashSet;

public final class DtDataSetAdapter extends NativeJavaObject {

    private static final HashSet<String> BUILTIN_FUNCTIONS;
    private static final Logger LOG = LoggerFactory.getLogger(DtDataSetAdapter.class);

    static {

        BUILTIN_FUNCTIONS = new HashSet<String>(Arrays.asList("addField", "addRow", "removeField", "removeRow", "removeAllRows", "rowCount", "sort", "filter", "find", "delete", "reverse", "toJSON"));
    }

    DtDataSetAdapter(Scriptable scope, Object javaObject, Class staticType) {

        super(scope, javaObject, staticType);
    }

    public DataSet getDataSet() {

        return (DataSet) javaObject;
    }

    @Override
    public boolean has(int index, Scriptable start) {

        return index >= 0 && index < getDataSet().getData().size();
    }

    @Override
    public boolean has(String code, Scriptable start) {

        return super.has(code, start) || null != getDataSet().getField(code);
    }

    @Override
    public void delete(int index) {

        try {

            getDataSet().getData().remove(index);
        } catch (RuntimeException e) {

            throw Context.throwAsScriptRuntimeEx(e);
        }
    }

    @Override
    public Object get(int index, Scriptable start) {

        Context cx = Context.getCurrentContext();

        try {

            return cx.getWrapFactory().wrap(cx, this, getDataSet().getData().get(index), null);
        } catch (RuntimeException e) {

            throw Context.throwAsScriptRuntimeEx(e);
        }
    }

    @Override
    public Object get(String code, Scriptable start) {

        if (DtDataSetAdapter.BUILTIN_FUNCTIONS.contains(code)) {

            return new BaseFunction(getDataSet(), code);
        }

        if (LOG.isDebugEnabled()) {

            LOG.debug("Getting field [{}] from dataset.", code);
        }

        if (null == getDataSet().getField(code)) {

            if (LOG.isDebugEnabled()) {

                LOG.debug("Field [{}] was not found in dataset schema, will found in dataset owner.", code);
            }

            return super.get(code, start);
        }

        if (getDataSet().getRowCount() <= 0) {

            if (LOG.isDebugEnabled()) {

                LOG.debug("In get, field [{}] was found, but the DataSet had no rows.", code);
            }

            return null;
        }

        try {

            if (LOG.isDebugEnabled()) {
                LOG.debug("In get, field [{}] was found with a value of [{}].", code,
                        getDataSet().getData().get(0).getStringValue(code));
            }

            Context cx = Context.getCurrentContext();

            return cx.getWrapFactory().wrap(cx, this, getDataSet().getData().get(0).getValue(code), null);
        } catch (RuntimeException e) {

            throw Context.throwAsScriptRuntimeEx(e);
        }
    }

    @Override
    public void put(String code, Scriptable start, Object value) {

        if (LOG.isDebugEnabled()) {

            DtDataSetAdapter.LOG.debug("Putting field [{}] with a value of [{}].", code, value.toString());
        }

        FieldDefinition fieldDefinition = getDataSet().getField(code);
        if (null == fieldDefinition) {

            throw Context.throwAsScriptRuntimeEx(new Exception("Invalid Field Name: " + code));
        }


        DataType dataType = DataType.fromFriendlyName(fieldDefinition.getDataType());
        if (LOG.isDebugEnabled()) {
            LOG.debug("In put, field [{}] was of type [{}].", code, dataType.name());
        }

        if (getDataSet().getRowCount() <= 0) {

            if (LOG.isDebugEnabled()) {
                LOG.debug("In put of [{}], the table had no rows, so a row is being added.", code);
            }

            KVCollection values = new KVCollection();
            getDataSet().addRow(values);
        }

        try {

            if (value instanceof DataSet table) {

                if (LOG.isDebugEnabled()) {
                    LOG.debug("In put of [{}], the value being assigned was an DataSet", code);
                }

                if (DataType.DATASET != dataType) {
                    throw new Exception("Unable To Assign DataSet To Field " + code);
                }

                getDataSet().getRow(0).put(fieldDefinition.getCode(), new BasicDataSet(table));

                return;
            }

            if (DataType.JSON == dataType) {

                if (value instanceof NativeObject) {

                    if (LOG.isDebugEnabled()) {
                        LOG.debug("In put of [{}], the value being assigned was a NativeObject", code);
                    }

                    JSONObject jsonObject = ValueConverter.nativeObjectToJSON((NativeObject) value, start);
                    if (LOG.isDebugEnabled()) {
                        LOG.debug("In put of [{}], the value being assigned was converted to [{}]",
                                code, JSONUtilities.writeJSON(jsonObject));
                    }

                    getDataSet().getRow(0).put(fieldDefinition.getCode(), new BasicJSON(jsonObject));

                    return;
                }

                if (value instanceof NativeArray) {

                    if (LOG.isDebugEnabled()) {
                        LOG.debug("In put of [{}], the value being assigned was a NativeArray.", code);
                    }

                    JSONArray jsonArray = ValueConverter.nativeArrayToJSON((NativeArray) value, start);
                    if (LOG.isDebugEnabled()) {
                        DtDataSetAdapter.LOG.debug("In put of [{}], the value being assigned was converted to [{}]",
                                code, jsonArray.toString(4));
                    }

                    getDataSet().getRow(0).put(fieldDefinition.getCode(), new BasicJSON(JSONUtilities.wrapJSONArray(jsonArray)));

                    return;
                }

                Object rawValue = Context.jsToJava(value, ScriptRuntime.ObjectClass);
                if (LOG.isDebugEnabled()) {
                    LOG.debug("In put of [{}], the value being assigned was a generic Object.", code);
                }

                rawValue = DSLConverter.convert(rawValue, start);
                BasicJSON convertedValue = (BasicJSON) DataType.convertToPrimitive(rawValue, dataType);
                if (LOG.isDebugEnabled()) {
                    LOG.debug("In put of [{}], the value being assigned was converted to [{}].",
                            code, JSONUtilities.writeJSON(convertedValue.getValue()));
                }
                getDataSet().getRow(0).put(fieldDefinition.getCode(), convertedValue);

                return;
            }

            if (LOG.isDebugEnabled()) {
                LOG.debug("In put, trying to fromRelationshipTypes the value of [{}].", code);
            }

            Object rawValue = Context.jsToJava(value, ScriptRuntime.ObjectClass);
            rawValue = DSLConverter.convert(rawValue, start);
            IBasicType convertedValue2 = DataType.convertToPrimitive(rawValue, dataType);

            if (LOG.isDebugEnabled()) {
                LOG.debug("In put, the value is being assigned from an DataSet to an DataSet");
            }

            getDataSet().getRow(0).put(fieldDefinition.getCode(), convertedValue2);

        } catch (Exception e) {

            throw Context.throwAsScriptRuntimeEx(e);
        }
    }

    @Override
    public void put(int index, Scriptable start, Object value) {

        if (LOG.isDebugEnabled()) {

            LOG.debug("Putting row [{}] to table with a value of [{}]", index, value.toString());
        }

        try {

            getDataSet().getData().set(index, (KVCollection) Context.jsToJava(value, ScriptRuntime.ObjectClass));
        } catch (RuntimeException e) {

            Context.throwAsScriptRuntimeEx(e);
        }
    }

    public String getClassName() {

        return "DataSet";
    }

    public Object[] getIds() {

        return new Object[0];
    }

    public String toString() {

        return javaObject.toString();
    }

}
