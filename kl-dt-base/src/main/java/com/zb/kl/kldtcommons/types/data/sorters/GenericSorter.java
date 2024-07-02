package com.zb.kl.kldtcommons.types.data.sorters;

import com.zb.kl.kldtcommons.metadata.DataSchemaDefinition;
import com.zb.kl.kldtcommons.metadata.DataSchemaDefinition;
import com.zb.kl.kldtcommons.types.DataType;
import com.zb.kl.kldtcommons.types.collections.KVCollection;
import com.zb.kl.kldtcommons.types.basictypes.IBasicType;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public final class GenericSorter implements ISort {
    public static final boolean ASCENDING = true;
    public static final boolean DESCENDING = false;
    private final boolean _isCaseSensitive;
    private String _fieldName;
    private boolean _isAscending;

    public GenericSorter(String fieldName, boolean isAscending) {
        this(fieldName, isAscending, true);
    }

    public GenericSorter(String fieldName, boolean isAscending, boolean isCaseSensitive) {
        this._fieldName = fieldName;
        this._isAscending = isAscending;
        this._isCaseSensitive = isCaseSensitive;
    }

    public GenericSorter() {
        this(null, true, true);
    }

    @Override
    public String getFieldName() {
        return this._fieldName;
    }

    @Override
    public void setFieldName(String value) {
        this._fieldName = value;
    }

    @Override
    public boolean isAscending() {
        return this._isAscending;
    }

    @Override
    public void setAscending(boolean value) {
        this._isAscending = value;
    }

    @Override
    public void resolveFields(DataSchemaDefinition metadata) {
        // resolve fields.
    }

    @Override
    public int compare(KVCollection row1, KVCollection row2) {
        int compareResult;
        Object value2;
        IBasicType prim1 = row1.getPrimitive(this._fieldName);
        IBasicType prim2 = row2.getPrimitive(this._fieldName);

        Object value1 = prim1 != null ? prim1.getValue() : null;
        Object object = value2 = prim2 != null ? prim2.getValue() : null;
        if (value1 == null) {
            return value2 == null ? 0 : (this._isAscending ? -1 : 1);
        }
        if (value2 == null) {
            return this._isAscending ? 1 : -1;
        }
        if (GenericSorter.useStringComparisonForType(prim1.getDataType())) {
            compareResult = GenericSorter.compareNonNullStrings(prim1.getStringValue(), prim2.getStringValue(), this._isCaseSensitive);
        } else {
            try {
                compareResult = prim1.compareTo(prim2.getValue());
            } catch (Exception e) {
                Class<?> class2;
                Class<?> class1 = value1.getClass();
                compareResult = Number.class.isAssignableFrom(class1) && Number.class.isAssignableFrom(class2 = value2.getClass()) ? (class1 == Double.class || class2 == Double.class ? GenericSorter.compareAsDoubles((Number) value1, (Number) value2) : GenericSorter.compareAsLongs((Number) value1, (Number) value2)) : GenericSorter.compareNonNullStrings(prim1.getStringValue(), prim2.getStringValue(), this._isCaseSensitive);
            }
        }
        return this._isAscending ? compareResult : -compareResult;
    }

    private static boolean useStringComparisonForType(DataType dataType) {
        switch (dataType) {
//      case GUID:
            case JSON:
//      case PASSWORD:
            case STRING:
//      case XML:
                return true;
            default:
                return false;
        }
    }

    private static int compareNonNullStrings(String string1, String string2, boolean isCaseSensitive) {
        return isCaseSensitive ? string1.compareTo(string2) : string1.compareToIgnoreCase(string2);
    }

    private static int compareAsDoubles(Number number1, Number number2) {
        return Double.compare(number1.doubleValue(), number2.doubleValue());
    }

    private static int compareAsLongs(Number number1, Number number2) {
        return Long.compare(number1.longValue(), number2.longValue());
    }

    @Override
    public boolean isCaseSensitive() {
        return this._isCaseSensitive;
    }

    public JSONObject toJSON() throws JSONException {
        return new JSONObject().put("fieldName", this._fieldName).putOpt("isAscending", (this._isAscending ? null : Boolean.valueOf(false))).putOpt("isCaseSensitive", (this._isCaseSensitive ? null : Boolean.valueOf(false)));
    }

    @Override
    public JSONArray toJSONArray() throws JSONException {
        return new JSONArray().put(this.toJSON());
    }

}

