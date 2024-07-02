package com.zb.kl.kldtcommons.types.data.filters;


import com.zb.kl.kldtcommons.metadata.DataSchemaDefinition;
import com.zb.kl.kldtcommons.metadata.FieldDefinition;
import com.zb.kl.kldtcommons.types.DataType;
import com.zb.kl.kldtcommons.types.basictypes.IBasicType;
import com.zb.kl.kldtcommons.types.collections.KVCollection;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

public final class RangeFilter implements IFilter {

    private final Type _matchType;
    private final boolean _caseSensitive;
    private String _fieldName;
    private Object _matchItem;
    private Class<?> _matchItemClass;
    private EnumMap<DataType, Object> _conversionMap;
    private static final Map<Integer, Type> INT_TYPE_TO_ENUM_MAP = new HashMap<Integer, Type>(6);
    private static final Object CONVERSION_FAILED_OBJECT;


    public RangeFilter(String fieldName, Type matchType, Object value) {
        this(fieldName, matchType, value, false);
    }


    public RangeFilter(String fieldName, Type matchType, Object value, boolean caseSensitive) {
        this._matchType = matchType != null ? matchType : Type.EQ;
        this._caseSensitive = caseSensitive;
        this._fieldName = fieldName;
        this.setMatchValue(value);
    }


    public void setMatchValue(Object value) {
        this._matchItem = value;
        if (value != null) {
            this._matchItemClass = value.getClass();
        }
        this._conversionMap = null;
    }


    @Override
    public String getFieldName() {
        return this._fieldName;
    }


    public Type getMatchTypeEnum() {
        return this._matchType;
    }


    public Object getMatchValue() {
        return this._matchItem;
    }


    @Override
    public void setFieldName(String value) {
        this._fieldName = value;
    }


    public boolean isCaseSensitive() {
        return this._caseSensitive;
    }


    @Override
    public void resolveFields(DataSchemaDefinition metadata) {
        try {
            this.setMatchValue(RangeFilter.convertToPrimitive(metadata, this._fieldName, this._matchItem));
        } catch (Exception exception) {
            // empty catch block
        }
    }

    @Override
    public void setFilterExpression(final String expression) {
        // set filter expression.
    }

    @Override
    public String getFilterExpression() {

        return "";
    }

    private static Object convertToPrimitive(DataSchemaDefinition dataSchema, String fieldName, Object value) throws Exception {
        if (value == null) {
            return value;
        }
        if (dataSchema == null) {
            return value;
        }
        FieldDefinition field = dataSchema.getFieldDefinition(fieldName);
        if (field == null) {
            return value;
        }
        DataType type = DataType.lookup(field.getDataType());
        if (type == null) {
            return value;
        }
        if (type == DataType.INT || type == DataType.LONG) {
            long longValue;
            Class<?> valueClass = value.getClass();
            if (valueClass == Double.class) {
                double doubleValue = (Double) value;
                if (type == DataType.INT ? doubleValue != (double) ((int) doubleValue) : type == DataType.LONG && doubleValue != (double) ((long) doubleValue)) {
                    return value;
                }
            } else if (valueClass == Long.class && type == DataType.INT && (longValue = ((Long) value).longValue()) != (long) ((int) longValue)) {
                return value;
            }
        }
        return DataType.convertToPrimitive(value, type).getValue();
    }


    @Override
    public boolean evaluateValue(IBasicType iPrimitive) {
        Object matchObject;
//    while (iPrimitive instanceof BasicVariant) {
//      iPrimitive = ((BasicVariant) iPrimitive).getValue();
//    }
        if (iPrimitive == null) {
            return false;
        }
        Object value = iPrimitive.getValue();
        if (value == null) {
            return false;
        }
        Class<?> valueClass = value.getClass();
        if (valueClass == this._matchItemClass) {
            matchObject = this._matchItem;
        } else {
            if (valueClass == Integer.class || valueClass == Long.class) {
                if (this._matchItemClass == Double.class) {
                    return this._matchType.evaluate(Double.compare(((Number) value).doubleValue(), (Double) this._matchItem));
                }
                if (this._matchItemClass == Long.class) {
                    return this._matchType.evaluate(Long.compare(((Number) value).longValue(), (Long) this._matchItem));
                }
            }
            DataType dataType = iPrimitive.getDataType();
            EnumMap<DataType, Object> tmpConversionMap = this._conversionMap;
            if (tmpConversionMap != null) {
                matchObject = tmpConversionMap.get(dataType);
            } else {
                this._conversionMap = new EnumMap<DataType, Object>(DataType.class);
                matchObject = null;
            }
            if (matchObject == null) {
                try {
                    matchObject = DataType.convertToPrimitive(this._matchItem, dataType).getValue();
                } catch (Exception e) {
                    RangeFilter.putInConversionMap(this._conversionMap, dataType, CONVERSION_FAILED_OBJECT);
                    return false;
                }
                RangeFilter.putInConversionMap(this._conversionMap, dataType, matchObject);
            } else if (matchObject == CONVERSION_FAILED_OBJECT) {
                return false;
            }
        }
        return this._matchType.evaluate(iPrimitive, value, valueClass, matchObject, this._caseSensitive);
    }

    private static void putInConversionMap(EnumMap<DataType, Object> conversionMap, DataType dataType, Object object) {
        EnumMap<DataType, Object> enumMap = conversionMap;
        synchronized (enumMap) {
            conversionMap.put(dataType, object);
        }
    }


    @Override
    public boolean evaluateFilter(KVCollection row) {
        return this.evaluateValue(row.getPrimitive(this._fieldName));
    }


    @Override
    public JSONObject toJSON() throws JSONException {
        return new JSONObject().put("type", this._matchType.toString()).put("fieldName", this._fieldName).put("value", this._matchItem).putOpt("isCaseSensitive", (this._caseSensitive ? Boolean.valueOf(true) : null));
    }

    static {
        for (Type type : Type.values()) {
            INT_TYPE_TO_ENUM_MAP.put(type.getTypeInt(), type);
        }
        CONVERSION_FAILED_OBJECT = new Object();
    }

    public enum Type {
        LT {
            @Override
            int getTypeInt() {
                return 1;
            }

            @Override
            boolean evaluate(int compareToResult) {
                return compareToResult < 0;
            }
        },
        LE {
            @Override
            int getTypeInt() {
                return 2;
            }

            @Override
            boolean evaluate(int compareToResult) {
                return compareToResult <= 0;
            }
        },
        EQ {
            @Override
            int getTypeInt() {
                return 0;
            }

            @Override
            boolean evaluate(int compareToResult) {
                return compareToResult == 0;
            }

            @Override
            boolean evaluateStrings(String string1, String string2, boolean caseSensitive) {
                return caseSensitive ? string1.equals(string2) : string1.equalsIgnoreCase(string2);
            }
        },
        GE {
            @Override
            int getTypeInt() {
                return -2;
            }

            @Override
            boolean evaluate(int compareToResult) {
                return compareToResult >= 0;
            }
        },
        GT {
            @Override
            int getTypeInt() {
                return -1;
            }

            @Override
            boolean evaluate(int compareToResult) {
                return compareToResult > 0;
            }
        },
        NE {
            @Override
            int getTypeInt() {
                return -3;
            }

            @Override
            boolean evaluate(int compareToResult) {
                return compareToResult != 0;
            }

            @Override
            boolean evaluateStrings(String string1, String string2, boolean caseSensitive) {
                return !(!caseSensitive ? string1.equalsIgnoreCase(string2) : string1.equals(string2));
            }
        };


        Type() {
        }

        final boolean evaluate(IBasicType iPrimitive, Object value, Class<?> valueClass, Object matchObject, boolean caseSensitive) {
            return valueClass == String.class ? this.evaluateStrings((String) value, (String) matchObject, caseSensitive) : this.evaluate(iPrimitive.compareTo(matchObject));
        }

        abstract boolean evaluate(int var1);

        boolean evaluateStrings(String string1, String string2, boolean caseSensitive) {
            return this.evaluate(caseSensitive ? string1.compareTo(string2) : string1.compareToIgnoreCase(string2));
        }

        abstract int getTypeInt();

    }

}

