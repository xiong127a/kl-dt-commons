package com.zb.kl.kldtmetadata.types;

import com.zb.kl.kldtcommons.common.exceptions.StatusCode;
import com.zb.kl.kldtcommons.common.exceptions.StatusCodeException;
import com.zb.kl.kldtmetadata.types.basictypes.*;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONObject;

import java.io.Serializable;
import java.math.BigInteger;
import java.sql.Types;

public enum DataType implements Serializable {
    NOTHING(-1, "Nothing"),

    STRING(0, "String"),

    BOOLEAN(1, "Boolean"),
    CHAR(2, "Char"),
    BYTE(3, "Byte"),
    SHORT(4, "Short"),
    INT(5, "Int"),
    LONG(6, "Long"),
    FLOAT(7, "Float"),
    DOUBLE(8, "Double"),
    BIGINTEGER(9, "BigInteger"),
    TIMESTAMP(10, "Timestamp"),
    DATETIME(11, "DateTime"),
    JSON(12, "JSON"),
    ENUM(38, "Enum"),
    ENUM_ARRAY(39, "Enum_Array"),
    DATASET(13, "DataSet"),
    VARIANT(14, "Variant"),
    ASPECT(15, "Aspect"),
    DATASCHEMANAME(16, "DataSchemaName"),
    //    DATATYPENAME(17, "DataTypeName"),
    STRING_ARRAY(18, "String_Array"),
    BOOLEAN_ARRAY(19, "Boolean_Array"),
    CHAR_ARRAY(20, "Char_Array"),
    BYTE_ARRAY(21, "Byte_Array"),
    SHORT_ARRAY(22, "Short_Array"),
    INT_ARRAY(23, "Int_Array"),
    LONG_ARRAY(24, "Long_Array"),
    FLOAT_ARRAY(25, "Float_Array"),
    DOUBLE_ARRAY(26, "Double_Array"),
    BIGINTEGER_ARRAY(27, "BigInteger_Array"),
    TIMESTAMP_ARRAY(28, "Timestamp_Array"),
    JSON_ARRAY(29, "Json_Array"),
    ARRAY(30, "Array"),
    POINT(31, "Point"),
    LINESTRING(32, "LineString"),
    POLYGON(33, "Polygon"),
    GEOMETRY(40, "Geometry"),
    FILE(34, "File"),
    IMAGE(35, "Image"),
    AUDIO(36, "Audio"),
    VIDEO(37, "Video"),
    ;

    private static final String CONVERSION_EXCEPTION = "Unable To Convert From ";
    private final int _code;
    private final String _friendlyName;

    DataType(int code, String friendlyName) {
        this._code = code;
        this._friendlyName = friendlyName;
    }

    /**
     * 忽略大小写
     *
     * @param name
     * @return
     */
    public static DataType lookup(String name) {
        for (DataType dataType : values()) {
            if (name.equalsIgnoreCase(dataType.name())) {
                return dataType;
            }
        }

        return null;
//        throw new IllegalArgumentException(String.format("No enum constant %s", name));
    }

    public static DataType fromCode(byte code) {
        for (DataType type : DataType.values()) {
            if (type.code() != code) {
                continue;
            }
            return type;
        }
        return null;
    }

    public static DataType fromFriendlyName(String friendlyName) {
        for (DataType type : DataType.values()) {
            if (!type.friendlyName().equalsIgnoreCase(friendlyName)) {
                continue;
            }
            return type;
        }
        return null;
    }

    public static IBasicType convertToPrimitive(Object data, String coreTypeID) throws Exception {

        return DataType.convertToPrimitive(data, DataType.fromFriendlyName(coreTypeID));
    }

    public static IBasicType convertToPrimitive(Object data, DataType coreTypeID) throws Exception {
        if (data == null) {
            return null;
        }
        if (data instanceof IBasicType) {
            if (((IBasicType) data).getDataType() == coreTypeID) {
                return (IBasicType) data;
            }
            if ((data = ((IBasicType) data).getValue()) instanceof IBasicType) {
                if (((IBasicType) data).getDataType() == coreTypeID) {
                    return (IBasicType) data;
                }
                data = ((IBasicType) data).getValue();
            }
        }
        try {
            switch (coreTypeID) {
                case BOOLEAN:
                    return BasicBoolean.convertFromObject(data);
                case BYTE:
                    return BasicByte.convertFromObject(data);
                case SHORT:
                    return BasicShort.convertFromObject(data);
                case INT:
                    return BasicInteger.convertFromObject(data);
                case LONG:
                    return BasicLong.convertFromObject(data);
                case FLOAT:
                    return BasicFloat.convertFromObject(data);
                case DOUBLE:
                    return BasicDouble.convertFromObject(data);
                case BIGINTEGER:
                    return BasicBiginteger.convertFromObject(data);
                case TIMESTAMP:
                    return BasicTimestamp.convertFromObject(data);
                case DATETIME:
                    return BasicDatetime.convertFromObject(data);
                case DATASET:
                    return BasicDataSet.convertFromObject(data);
                case JSON:
                    return BasicJSON.convertFromObject(data);
                case STRING_ARRAY:
                    return BasicArray.convertFromObject(data, STRING, String.class);
                case BOOLEAN_ARRAY:
                    return BasicArray.convertFromObject(data, BOOLEAN, Boolean.class);
                case CHAR_ARRAY:
                    return BasicArray.convertFromObject(data, CHAR, String.class);
                case BYTE_ARRAY:
                    return BasicArray.convertFromObject(data, BYTE, Byte.class);
                case SHORT_ARRAY:
                    return BasicArray.convertFromObject(data, SHORT, Short.class);
                case INT_ARRAY:
                    return BasicArray.convertFromObject(data, INT, Integer.class);
                case LONG_ARRAY:
                    return BasicArray.convertFromObject(data, LONG, Long.class);
                case FLOAT_ARRAY:
                    return BasicArray.convertFromObject(data, FLOAT, Float.class);
                case DOUBLE_ARRAY:
                    return BasicArray.convertFromObject(data, DOUBLE, Double.class);
                case BIGINTEGER_ARRAY:
                    return BasicArray.convertFromObject(data, BIGINTEGER, BigInteger.class);
                case TIMESTAMP_ARRAY:
                    return BasicArray.convertFromObject(data, TIMESTAMP, Long.class);
                case JSON_ARRAY:
                    return BasicArray.convertFromObject(data, JSON, JSONObject.class);
                case ENUM_ARRAY:
                    return BasicArray.convertFromObject(data, ENUM, String.class);
                case POINT:
                    return BasicPoint.convertFromObject(data);
                case LINESTRING:
                    return BasicLineString.convertFromObject(data);
                case POLYGON:
                    return BasicPolygon.convertFromObject(data);
                case GEOMETRY:
                    return BasicGeometry.convertFromObject(data);
                case FILE:
                case IMAGE:
                case AUDIO:
                case VIDEO:
                    return BasicJSON.convertFromObject(data);
                case ENUM:
                    return BasicEnum.convertFromObject(data);
                default:
                    return BasicString.convertFromObject(data);
            }
        } catch (Exception eParse) {
            DataType.generateConversionException(data, coreTypeID, eParse);
            return null;
        }
    }

    public static boolean isStringDataType(DataType dataType) {
        switch (dataType) {
            case BOOLEAN:
            case CHAR:
            case BYTE:
            case SHORT:
            case INT:
            case LONG:
            case FLOAT:
            case DOUBLE:
            case BIGINTEGER:
            case TIMESTAMP:
            case DATETIME:
            case DATASET:
            case VARIANT:
            case JSON:
            case STRING_ARRAY:
            case BOOLEAN_ARRAY:
            case CHAR_ARRAY:
            case BYTE_ARRAY:
            case SHORT_ARRAY:
            case INT_ARRAY:
            case LONG_ARRAY:
            case FLOAT_ARRAY:
            case DOUBLE_ARRAY:
            case BIGINTEGER_ARRAY:
            case TIMESTAMP_ARRAY:
            case JSON_ARRAY:
            case ENUM:
            case ENUM_ARRAY:
                return false;
            default:
                return true;
        }
    }

    public static IBasicType getDefault(DataType coreTypeID) {
        switch (coreTypeID) {
            case BOOLEAN:
                return new BasicBoolean(false);
            case CHAR:
                return new BasicChar("");
            case BYTE:
                return new BasicByte((short) 0);
            case SHORT:
                return new BasicShort(0);
            case INT:
                return new BasicInteger(0);
            case LONG:
                return new BasicLong(0L);
            case DOUBLE:
                return new BasicDouble(0.0);
            case JSON:
                return new BasicJSON();
            case DATASET:
                return new BasicDataSet();
            default:
                return new BasicString();
        }
    }

    public static boolean areCompatible(String t1, String t2) {

        return DataType.areCompatible(DataType.fromFriendlyName(t1), DataType.fromFriendlyName(t2));
    }

    public static boolean areCompatible(DataType t1, DataType t2) {
        if (t1 == t2) {
            return true;
        }
        return DataType.isStringDataType(t1) && DataType.isStringDataType(t2);
    }

    public static void generateConversionException(Object data, DataType dataType) throws Exception {
        String sbMessage = CONVERSION_EXCEPTION + data.getClass().getName() +
                " to " +
                dataType.name();
        throw new Exception(sbMessage);
    }

    public static void generateConversionException(Object data, DataType dataType, Exception ex) throws Exception {
        String sbMessage = CONVERSION_EXCEPTION + data.getClass().getName() +
                " to " +
                dataType.name();
        throw new StatusCodeException(StatusCode.E_DATA_CONVERT, sbMessage, ex);
    }

    public int code() {
        return this._code;
    }

    public String friendlyName() {
        return this._friendlyName;
    }



    /**
     * DataType数据类型转换为对应的JDBC类型
     * @return type to java.sql.Types
     */
    public static int toJdbcType(DataType dtType) {

        switch (dtType) {
            case BOOLEAN:
                return Types.BOOLEAN;
            case CHAR:
                return Types.CHAR;
            case BYTE:
                return Types.TINYINT;
            case SHORT:
                return Types.SMALLINT;
            case INT:
                return Types.INTEGER;
            case LONG:
            case BIGINTEGER:
                return Types.BIGINT;
            case FLOAT:
                return Types.FLOAT;
            case DOUBLE:
                return Types.DOUBLE;
            case TIMESTAMP:
                return Types.TIMESTAMP;
            case DATETIME:
                return Types.DATE;
            //return Types.TIMESTAMP;
            case BYTE_ARRAY:
                return Types.BINARY;
            case JSON:
            case STRING:
            case DATASCHEMANAME:
                return Types.VARCHAR;
            case STRING_ARRAY:
            case BOOLEAN_ARRAY:
            case CHAR_ARRAY:
            case SHORT_ARRAY:
            case INT_ARRAY:
            case LONG_ARRAY:
            case FLOAT_ARRAY:
            case DOUBLE_ARRAY:
            case BIGINTEGER_ARRAY:
            case TIMESTAMP_ARRAY:
            case JSON_ARRAY:
            case ARRAY:
                return Types.ARRAY;
//            case DATASET:
//            case OBJECT:
//                return Types.JAVA_OBJECT;
            case NOTHING:
                return Types.NULL;
            default:
                return Types.VARCHAR;
        }
    }

    /**
     * 将自定义的数据类型转换为对应的JDBC类型名称
     * @return type name from java.sql.Types
     */
    public static String toJdbcTypeName(DataType dtType) {

        switch (dtType) {
            case BOOLEAN:
                return "BOOLEAN";
            case CHAR:
                return "CHAR";
            case BYTE:
                return "TINYINT";
            case SHORT:
                return "SMALLINT";
            case INT:
                return "INTEGER";
            case LONG:
            case BIGINTEGER:
                return "BIGINT";
            case FLOAT:
                return "FLOAT";
            case DOUBLE:
                return "DOUBLE";
            case TIMESTAMP:
                return "TIMESTAMP";
            case DATETIME:
                return "DATE";
            //return Types.TIMESTAMP;
            case JSON:
            case STRING:
            case DATASCHEMANAME:
                return "VARCHAR";
            case STRING_ARRAY:
            case BOOLEAN_ARRAY:
            case CHAR_ARRAY:
            case BYTE_ARRAY:
            case SHORT_ARRAY:
            case INT_ARRAY:
            case LONG_ARRAY:
            case FLOAT_ARRAY:
            case DOUBLE_ARRAY:
            case BIGINTEGER_ARRAY:
            case TIMESTAMP_ARRAY:
            case JSON_ARRAY:
            case ARRAY:
                return "ARRAY";
//            case DATASET:
//            case OBJECT:
//                return "JAVA_OBJECT";
            case NOTHING:
                return "NULL";
            default:
                return "VARCHAR";
        }
    }

    /**
     * 将JDBC类型转换为对应的数据类型
     *
     * @param jdbcTypeCode type from java.sql.Types
     *
     */
    public static String getJdbcTypeName(int jdbcTypeCode) {

        switch (jdbcTypeCode) {
            case Types.ARRAY:
                return "ARRAY";
            case Types.BIGINT:
                return "BIGINT";
            case Types.BOOLEAN:
                return "BOOLEAN";
            case Types.CHAR:
                return "CHAR";
            case Types.DATE:
                return "DATE";
            case Types.DOUBLE:
                return "DOUBLE";
            case Types.FLOAT:
                return "FLOAT";
            case Types.INTEGER:
                return "INTEGER";
            case Types.SMALLINT:
                return "SMALLINT";
            case Types.TIME:
                return "TIME";
            case Types.TIME_WITH_TIMEZONE:
                return "TIME_WITH_TIMEZONE";
            case Types.TIMESTAMP:
                return "TIMESTAMP";
            case Types.TIMESTAMP_WITH_TIMEZONE:
                return "TIMESTAMP_WITH_TIMEZONE";
            case Types.TINYINT:
                return "TINYINT";
            case Types.VARCHAR:
                return "VARCHAR";
            case Types.NULL:
                return "NULL";
            case Types.BINARY:
                return "BINARY";
            case Types.BIT:
                return "BIT";
            case Types.BLOB:
                return "BLOB";
            case Types.CLOB:
                return "CLOB";
            case Types.DATALINK:
                return "DATALINK";
            case Types.DECIMAL:
                return "DECIMAL";
            case Types.DISTINCT:
                return "DISTINCT";
            case Types.JAVA_OBJECT:
                return "JAVA_OBJECT";
            case Types.LONGNVARCHAR:
                return "LONGNVARCHAR";
            case Types.LONGVARBINARY:
                return "LONGVARBINARY";
            case Types.LONGVARCHAR:
                return "LONGVARCHAR";
            case Types.NCHAR:
                return "NCHAR";
            case Types.NCLOB:
                return "NCLOB";
            case Types.NUMERIC:
                return "NUMERIC";
            case Types.NVARCHAR:
                return "NVARCHAR";
            case Types.OTHER:
                return "OTHER";
            case Types.REAL:
                return "REAL";
            case Types.REF:
                return "REF";
            case Types.REF_CURSOR:
                return "REF_CURSOR";
            case Types.ROWID:
                return "ROWID";
            case Types.SQLXML:
                return "SQLXML";
            case Types.STRUCT:
                return "STRUCT";
            case Types.VARBINARY:
                return "VARBINARY";
            default:
                throw new RuntimeException("Unknow jdbc type code:" + jdbcTypeCode);
        }
    }

    /**
     *  将JDBC类型转换为DataType数据类型
     * @param jdbcType type from java.sql.Types
     *
     */
    public static DataType fromJdbcType(int jdbcType, String jdbcTypeName) {

        switch (jdbcType) {
            case Types.ARRAY:
                return ARRAY;
            case Types.BIGINT:
                return LONG;
            case Types.BOOLEAN:
                return BOOLEAN;
            case Types.CHAR:
                return CHAR;
            case Types.DATE:
                return DATETIME;
            case Types.DOUBLE:
                return DOUBLE;
            case Types.FLOAT:
            case Types.REAL:
                return FLOAT;
            case Types.INTEGER:
                return INT;
            case Types.SMALLINT:
                return SHORT;
            case Types.TIME:
            case Types.TIME_WITH_TIMEZONE:
            case Types.TIMESTAMP:
            case Types.TIMESTAMP_WITH_TIMEZONE:
                return TIMESTAMP;
            case Types.TINYINT:
                //return BYTE; /*DT BasicByte allow range (0, 255) */
                return SHORT;
            case Types.VARCHAR:
                return STRING;
            case Types.NULL:
                return NOTHING;
            case Types.BINARY:
            case Types.BLOB:
            case Types.LONGVARBINARY:
            case Types.VARBINARY:
                return BYTE_ARRAY;
            case Types.BIT:
                if (StringUtils.equalsIgnoreCase("bool", jdbcTypeName)
                        || StringUtils.equalsIgnoreCase("boolean", jdbcTypeName))
                {
                    return BOOLEAN;
                }
            case Types.CLOB:
            case Types.DATALINK:
            case Types.DECIMAL:
            case Types.DISTINCT:
            case Types.JAVA_OBJECT:
            case Types.LONGNVARCHAR:
            case Types.LONGVARCHAR:
            case Types.NCHAR:
            case Types.NCLOB:
            case Types.NUMERIC:
            case Types.NVARCHAR:
            case Types.OTHER:
            case Types.REF:
            case Types.REF_CURSOR:
            case Types.ROWID:
            case Types.SQLXML:
            case Types.STRUCT:
            default:
                return STRING;
        }
    }

    /**
     *
     *
     * @param jdbcBaseType type from java.sql.Types
     *
     */
    public static DataType getArrayTypeFromJdbcBaseType(int jdbcBaseType, String jdbcBaseTypeName) {

        switch (jdbcBaseType) {

            case Types.BIGINT:
                return LONG_ARRAY;
            case Types.BOOLEAN:
                return BOOLEAN_ARRAY;
            case Types.CHAR:
                return CHAR_ARRAY;
            case Types.DOUBLE:
                return DOUBLE_ARRAY;
            case Types.FLOAT:
            case Types.REAL:
                return FLOAT_ARRAY;
            case Types.INTEGER:
                return INT_ARRAY;
            case Types.SMALLINT:
                return SHORT_ARRAY;
            case Types.TIME:
            case Types.TIME_WITH_TIMEZONE:
            case Types.TIMESTAMP:
            case Types.TIMESTAMP_WITH_TIMEZONE:
                return TIMESTAMP_ARRAY;
            case Types.TINYINT:
                return BYTE_ARRAY;
            case Types.VARCHAR:
                return STRING_ARRAY;
            case Types.BIT:
                if (StringUtils.equalsIgnoreCase("bool", jdbcBaseTypeName)
                        || StringUtils.equalsIgnoreCase("boolean", jdbcBaseTypeName))
                {
                    return BOOLEAN_ARRAY;
                }
            case Types.DATE:
            case Types.NULL:
            case Types.BINARY:
            case Types.BLOB:
            case Types.LONGVARBINARY:
            case Types.VARBINARY:
            case Types.ARRAY:
            case Types.CLOB:
            case Types.DATALINK:
            case Types.DECIMAL:
            case Types.DISTINCT:
            case Types.JAVA_OBJECT:
            case Types.LONGNVARCHAR:
            case Types.LONGVARCHAR:
            case Types.NCHAR:
            case Types.NCLOB:
            case Types.NUMERIC:
            case Types.NVARCHAR:
            case Types.OTHER:
            case Types.REF:
            case Types.REF_CURSOR:
            case Types.ROWID:
            case Types.SQLXML:
            case Types.STRUCT:
            default:
                return ARRAY;
        }
    }

}

