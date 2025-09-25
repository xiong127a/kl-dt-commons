package com.zb.kl.kldtmetadata.types;

import com.zb.kl.kldtcommons.common.exceptions.StatusCode;
import com.zb.kl.kldtcommons.common.exceptions.StatusCodeException;
import com.zb.kl.kldtmetadata.types.basictypes.*;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONObject;

import java.io.Serializable;
import java.math.BigInteger;
import java.sql.Types;
import java.util.HashMap;
import java.util.Map;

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
    STREAM(38, "Stream"),
    MONO(39, "Mono"),
    APIRESPONSE(40, "APIResponse"),
    LIST_TOOLS_RESULT(41, "ListToolsResult"),
    CALL_TOOL_RESULT(42, "CallToolResult"),
    MAP(42, "Map");


    public static final Map<String, Integer> typeMapping = new HashMap<>();


    private static final String CONVERSION_EXCEPTION = "Unable To Convert From ";
    private final int _code;
    private final String _friendlyName;

    DataType(int code, String friendlyName) {
        this._code = code;
        this._friendlyName = friendlyName;
    }

    static {
        // 添加常见的数据库列类型与 java.sql.Types 常量的映射关系
        typeMapping.put("VARCHAR", Types.VARCHAR);
        typeMapping.put("CHAR", Types.CHAR);
        typeMapping.put("INTEGER", Types.INTEGER);
        typeMapping.put("INT", Types.INTEGER); // 处理常见的别名
        typeMapping.put("BIGINT", Types.BIGINT);
        typeMapping.put("SMALLINT", Types.SMALLINT);
        typeMapping.put("TINYINT", Types.TINYINT);
        typeMapping.put("FLOAT", Types.FLOAT);
        typeMapping.put("REAL", Types.REAL);
        typeMapping.put("DOUBLE", Types.DOUBLE);
        typeMapping.put("DECIMAL", Types.DECIMAL);
        typeMapping.put("NUMERIC", Types.NUMERIC);
        typeMapping.put("BOOLEAN", Types.BOOLEAN);
        typeMapping.put("BOOL", Types.BOOLEAN);
        typeMapping.put("BIT", Types.BIT);
        typeMapping.put("DATE", Types.DATE);
        typeMapping.put("TIME", Types.TIME);
        typeMapping.put("TIMESTAMP", Types.TIMESTAMP);
        typeMapping.put("BLOB", Types.BLOB);
        typeMapping.put("CLOB", Types.CLOB);
        typeMapping.put("ARRAY", Types.ARRAY);
        typeMapping.put("STRUCT", Types.STRUCT);
        typeMapping.put("REF", Types.REF);
        typeMapping.put("DATALINK", Types.DATALINK);
        typeMapping.put("DISTINCT", Types.DISTINCT);
        typeMapping.put("JAVA_OBJECT", Types.JAVA_OBJECT);
        typeMapping.put("LONGVARBINARY", Types.LONGVARBINARY);
        typeMapping.put("LONGVARCHAR", Types.LONGVARCHAR);
        typeMapping.put("NULL", Types.NULL);
        typeMapping.put("OTHER", Types.OTHER);
        typeMapping.put("ROWID", Types.ROWID);
        typeMapping.put("SQLXML", Types.SQLXML);
        typeMapping.put("NCHAR", Types.NCHAR);
        typeMapping.put("NVARCHAR", Types.NVARCHAR);
        typeMapping.put("LONGNVARCHAR", Types.LONGNVARCHAR);
        typeMapping.put("NCLOB", Types.NCLOB);
        typeMapping.put("REF_CURSOR", Types.REF_CURSOR);
        typeMapping.put("TIME_WITH_TIMEZONE", Types.TIME_WITH_TIMEZONE);
        typeMapping.put("TIMESTAMP_WITH_TIMEZONE", Types.TIMESTAMP_WITH_TIMEZONE);
    }

    /**
     * 根据数据库列类型名称获取对应的 java.sql.Types 常量
     * @param typeName 数据库列类型名称（例如 "VARCHAR"）
     * @return 对应的 java.sql.Types 常量，如果没有找到则返回 Types.OTHER
     */
    public static int getType(String typeName) {
        if (typeName == null) {
            return Types.OTHER;
        }
        // VARCHAR(100)
        int index = typeName.indexOf('(');
        String jdbcType = index != -1 ? typeName.substring(0, index) : typeName;
        // VARCHAR
        Integer type = typeMapping.get(jdbcType.toUpperCase());
        if (type == null) {
            throw new RuntimeException("Unable To Convert From " + typeName);
        }
        return type;
    }

    public static String getStrType(String typeName){
        if (typeName == null) {
            return null;
        }
        // VARCHAR(100)
        int index = typeName.indexOf('(');
        return index != -1 ? typeName.substring(0, index) : typeName;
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

//        return null;
        throw new IllegalArgumentException(String.format("未找到数据类型(DataType): %s; 请检查内置定义!", name));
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
                case STREAM:
                    return BasicFlux.convertFromObject(data);
                case MONO:
                    return BasicMono.convertFromObject(data);
                case APIRESPONSE:
                    return BasicAPIResponse.convertFromObject(data);
                case LIST_TOOLS_RESULT:
                    return BasicListToosResult.convertFromObject(data);
                case CALL_TOOL_RESULT:
                    return BasicCallToosResult.convertFromObject(data);
                case MAP:
                    return BasicMap.convertFromObject(data);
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

        return switch (dtType) {
            case BOOLEAN -> Types.BOOLEAN;
            case CHAR -> Types.CHAR;
            case BYTE -> Types.TINYINT;
            case SHORT -> Types.SMALLINT;
            case INT -> Types.INTEGER;
            case LONG, BIGINTEGER -> Types.BIGINT;
            case FLOAT -> Types.FLOAT;
            case DOUBLE -> Types.DOUBLE;
            case TIMESTAMP -> Types.TIMESTAMP;
            case DATETIME -> Types.DATE;
            //return Types.TIMESTAMP;
            case BYTE_ARRAY -> Types.BINARY;
            case JSON, STRING, DATASCHEMANAME -> Types.VARCHAR;
            case STRING_ARRAY, BOOLEAN_ARRAY, CHAR_ARRAY, SHORT_ARRAY, INT_ARRAY, LONG_ARRAY, FLOAT_ARRAY, DOUBLE_ARRAY, BIGINTEGER_ARRAY, TIMESTAMP_ARRAY, JSON_ARRAY, ARRAY ->
                    Types.ARRAY;
//            case DATASET:
//            case OBJECT:
//                return Types.JAVA_OBJECT;
            case NOTHING -> Types.NULL;
            default -> Types.VARCHAR;
        };
    }

    /**
     * 将自定义的数据类型转换为对应的JDBC类型名称
     * @return type name from java.sql.Types
     */
    public static String toJdbcTypeName(DataType dtType) {

        return switch (dtType) {
            case BOOLEAN -> "BOOLEAN";
            case CHAR -> "CHAR";
            case BYTE -> "TINYINT";
            case SHORT -> "SMALLINT";
            case INT -> "INTEGER";
            case LONG, BIGINTEGER -> "BIGINT";
            case FLOAT -> "FLOAT";
            case DOUBLE -> "DOUBLE";
            case TIMESTAMP -> "TIMESTAMP";
            case DATETIME -> "DATE";
            //return Types.TIMESTAMP;
            case FILE, IMAGE, AUDIO, VIDEO, JSON, STRING, DATASCHEMANAME -> "VARCHAR";
            case STRING_ARRAY, BOOLEAN_ARRAY, CHAR_ARRAY, BYTE_ARRAY, SHORT_ARRAY, INT_ARRAY, LONG_ARRAY, FLOAT_ARRAY, DOUBLE_ARRAY, BIGINTEGER_ARRAY, TIMESTAMP_ARRAY, JSON_ARRAY, ARRAY ->
                    "ARRAY";
//            case DATASET:
//            case OBJECT:
//                return "JAVA_OBJECT";
            case NOTHING -> null;
            default -> "VARCHAR";
        };
    }

    /**
     * 将JDBC类型转换为对应的数据类型
     *
     * @param jdbcTypeCode type from java.sql.Types
     *
     */
    public static String getJdbcTypeName(int jdbcTypeCode) {

        return switch (jdbcTypeCode) {
            case Types.ARRAY -> "ARRAY";
            case Types.BIGINT -> "BIGINT";
            case Types.BOOLEAN -> "BOOLEAN";
            case Types.CHAR -> "CHAR";
            case Types.DATE -> "DATE";
            case Types.DOUBLE -> "DOUBLE";
            case Types.FLOAT -> "FLOAT";
            case Types.INTEGER -> "INTEGER";
            case Types.SMALLINT -> "SMALLINT";
            case Types.TIME -> "TIME";
            case Types.TIME_WITH_TIMEZONE -> "TIME_WITH_TIMEZONE";
            case Types.TIMESTAMP -> "TIMESTAMP";
            case Types.TIMESTAMP_WITH_TIMEZONE -> "TIMESTAMP_WITH_TIMEZONE";
            case Types.TINYINT -> "TINYINT";
            case Types.VARCHAR -> "VARCHAR";
            case Types.NULL -> "NULL";
            case Types.BINARY -> "BINARY";
            case Types.BIT -> "BIT";
            case Types.BLOB -> "BLOB";
            case Types.CLOB -> "CLOB";
            case Types.DATALINK -> "DATALINK";
            case Types.DECIMAL -> "DECIMAL";
            case Types.DISTINCT -> "DISTINCT";
            case Types.JAVA_OBJECT -> "JAVA_OBJECT";
            case Types.LONGNVARCHAR -> "LONGNVARCHAR";
            case Types.LONGVARBINARY -> "LONGVARBINARY";
            case Types.LONGVARCHAR -> "LONGVARCHAR";
            case Types.NCHAR -> "NCHAR";
            case Types.NCLOB -> "NCLOB";
            case Types.NUMERIC -> "NUMERIC";
            case Types.NVARCHAR -> "NVARCHAR";
            case Types.OTHER -> "OTHER";
            case Types.REAL -> "REAL";
            case Types.REF -> "REF";
            case Types.REF_CURSOR -> "REF_CURSOR";
            case Types.ROWID -> "ROWID";
            case Types.SQLXML -> "SQLXML";
            case Types.STRUCT -> "STRUCT";
            case Types.VARBINARY -> "VARBINARY";
            default -> throw new RuntimeException("Unknow jdbc type code:" + jdbcTypeCode);
        };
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

    /**
     * 根据传入的值和JDBC类型生成SQL语句中的默认值
     * @param value 传入的值
     * @param jdbcType JDBC类型
     * @return SQL语句中的默认值，如果值为null，则返回null
     */
    public static String getSqlDefaultValue(Object value, int jdbcType) {
        if (value == null) {
            return null;
        }
        // 根据JDBC类型处理值
        return switch (jdbcType) {
            case Types.BOOLEAN, Types.BIT -> Boolean.parseBoolean(value.toString()) ? "TRUE" : "FALSE";
            case Types.CHAR, Types.VARCHAR, Types.NCHAR, Types.NVARCHAR, Types.LONGNVARCHAR ->
                    "'" + value.toString().replace("'", "''") + "'";
            case Types.INTEGER, Types.SMALLINT, Types.TINYINT -> Integer.parseInt(value.toString()) + "";
            case Types.BIGINT -> Long.parseLong(value.toString()) + "";
            case Types.FLOAT, Types.REAL -> Float.parseFloat(value.toString()) + "";
            case Types.DOUBLE -> Double.parseDouble(value.toString()) + "";
            case Types.DATE, Types.TIME, Types.TIME_WITH_TIMEZONE, Types.TIMESTAMP, Types.TIMESTAMP_WITH_TIMEZONE ->
                    "'" + value.toString() + "'";
            default -> null;
        };
    }

    /**
     * 根据字段类型和长度生成SQL片段
     *
     * @param maxLength 字段的最大长度
     * @param jdbcType  JDBC类型
     * @return 包含长度信息的SQL片段
     */
    public static String getSqlLength(IBasicType maxLength, int jdbcType) {
        return switch (jdbcType) {
            case Types.VARCHAR, Types.CHAR, Types.NVARCHAR, Types.NCHAR, Types.BINARY, Types.VARBINARY -> {
                int defaultLength = 255;
                if(maxLength != null && maxLength.getValue() != null){
                    int maxLengthInt = (int) maxLength.getValue();
                    if(maxLengthInt > 0){
                        defaultLength = maxLengthInt;
                    }
                }
                yield "(" + defaultLength + ")";
            }
            default ->
                // 其他类型不需要长度信息
                    null;
        };
    }

    /**
     * 获取Nebula数据库中对应的数据类型
     * @return Nebula中的数据类型字符串
     */
    public static String toNebulaDataType(String dataTypeName) {
        DataType dataType = DataType.lookup(dataTypeName);
        if (dataType == null) {
            return "string"; // 默认使用string
        }
        return switch (dataType) {
            case STRING, STRING_ARRAY, JSON, JSON_ARRAY, DATASCHEMANAME -> "string";
            case BOOLEAN, BOOLEAN_ARRAY -> "bool";
            case CHAR, CHAR_ARRAY, BYTE, BYTE_ARRAY -> "string"; // Nebula中没有char/byte类型，使用string
            case SHORT, SHORT_ARRAY, INT, INT_ARRAY, LONG, LONG_ARRAY, BIGINTEGER, BIGINTEGER_ARRAY -> "int64";
            case FLOAT, FLOAT_ARRAY -> "float";
            case DOUBLE, DOUBLE_ARRAY -> "double";
            case TIMESTAMP, TIMESTAMP_ARRAY, DATETIME -> "datetime";
            //case POINT, LINESTRING, POLYGON, GEOMETRY -> "geography";
            case NOTHING -> "string"; // 默认使用string
            default -> "string";
        };
    }

}