package com.zb.kl.kldtmetadata.types.constants;

import com.zb.kl.kldtmetadata.types.DataType;

import java.util.HashMap;

public final class ExtraInfos {
    public static final String ALERT_DATASET_DATA_VALUE = "value";
    public static final String ALERT_DATASET_DATA_LIMIT = "limit";
    public static final String ALERT_DATASET_DATA_LIMITINCLUSIVE = "limitInclusive";
    public static final String ALERT_DATASET_DATA_DISABLEDWHENFIELD = "disabledWhenField";
    public static final String ALERT_DATASET_DATA_COMPARETYPE = "compareType";
    public static final String ALERT_DATASET_DATA_COMPAREFIELD = "compareField";
    public static final String SERVICE_DATASET_DATA_CODE = "code";
    public static final String SERVICE_DATASET_DATA_NAME = "Script";
    public static final String EXTRA_INFO_PREFIX = "extra";
    public static final String EXTRA_INFO_DELIMITER = ".";
    public static final String EXTRA_INFO_DATASCHEMA = "dataSchema";
    public static final String EXTRA_INFO_LOCALDATASCHEMA = "localDataSchema";
    public static final String EXTRA_INFO_ISNULLABLE = "isNullable";
    public static final String EXTRA_INFO_ISUNIQUE = "isUnique";
    public static final String EXTRA_INFO_ISDELETED = "isDeleted";
    public static final String EXTRA_INFO_TOOLTIP = "tooltip";
    public static final String EXTRA_INFO_FRIENDLYNAME = "friendlyName";
    public static final String EXTRA_INFO_PATTERN = "pattern";
    public static final String EXTRA_INFO_MINIMUMVALUE = "minimumValue";
    public static final String EXTRA_INFO_MINIMUM = "minimum";
    public static final String EXTRA_INFO_MAXIMUMVALUE = "maximumValue";
    public static final String EXTRA_INFO_MAXIMUM = "maximum";
    public static final String EXTRA_INFO_MEANVALUE = "meanValue";
    public static final String EXTRA_INFO_STANDARDDEVIATIONVALUE = "standardDeviationValue";
    public static final String EXTRA_INFO_MAXINCLUSIVE = "maxInclude";
    public static final String EXTRA_INFO_MAXIMUMINCLUSIVE = "maximumInclusive";
    public static final String EXTRA_INFO_MININCLUSIVE = "minInclude";
    public static final String EXTRA_INFO_MINIMUMINCLUSIVE = "minimumInclusive";
    public static final String EXTRA_INFO_MAXLENGTH = "maxLength";
    public static final String EXTRA_INFO_DEFAULTVALUE = "defaultValue";
    public static final String EXTRA_INFO_SELECTOPTIONS = "selectOptions";
    public static final String EXTRA_INFO_ENUMOPTIONS = "enumOptions";
    public static final String EXTRA_INFO_UNITS = "units";
    public static final String EXTRA_INFO_CACHETIME = "cacheTime";
    public static final String EXTRA_INFO_THINGSCHEMA = "thingSchema";
    public static final String EXTRA_INFO_DTTEMPLATE = "baseTemplate";
    public static final String EXTRA_INFO_MASHUPTYPE = "mashupType";
    public static final String EXTRA_INFO_TAGTYPE = "tagType";
    public static final String EXTRA_INFO_ISPRIMARYKEY = "isPrimaryKey";
    public static final String EXTRA_INFO_ISREQUIRED = "isRequired";
    public static final String EXTRA_INFO_CONFTYPE = "confType";
    public static final String EXTRA_INFO_ISENTITYDATASCHEMA = "isEntityDataSchema";
    public static final String EXTRA_INFO_ISPRIVATE = "isPrivate";
    public static final String EXTRA_INFO_ISSTREAMENTRY = "isStreamEntry";
    public static final String EXTRA_INFO_ISDATATABLEENTRY = "isDataTableEntry";
    public static final String EXTRA_INFO_ISQUERYPARAMETER = "isQueryParameter";
    public static final String EXTRA_INFO_ISCONTENTCRAWLERENTRY = "isContentCrawlerEntry";
    public static final String EXTRA_INFO_ISASYNC = "isAsync";
    public static final String EXTRA_INFO_ISADMIN = "isAdmin";
    public static final String EXTRA_INFO_ISREMOTE = "isRemote";
    public static final String EXTRA_INFO_ISOVERRIDE = "isOverride";
    public static final String EXTRA_INFO_EXPRESSION = "expression";
    public static final String EXTRA_INFO_ISSYSTEMSHAPE = "isSystemShape";
    public static final String EXTRA_INFO_ISEDITABLE = "isEditable";
    public static final String EXTRA_INFO_ENABLED = "enabled";
    public static final String EXTRA_INFO_ISPERSISTENT = "isPersistent";
    public static final String EXTRA_INFO_ISBUILTIN = "isBuiltIn";
    public static final String EXTRA_INFO_ISREADONLY = "isReadOnly";

    // Log policy was divided into 2 configurations for history reason
    public static final String EXTRA_INFO_ISLOGGED = "isLogged";  // log or not
    public static final String EXTRA_INFO_LOGPOLICY = "logPolicy"; // always or value

    public static final String EXTRA_INFO_DATACHANGETYPE = "dataChangeType";
    public static final String EXTRA_INFO_DATACHANGETHRESHOLD = "dataChangeThreshold";
    public static final String EXTRA_INFO_ISFOLDED = "isFolded";
    public static final String EXTRA_INFO_TAGADDRESS = "tagAddress";
    public static final String EXTRA_INFO_INDUSTRIALDATATYPE = "industrialDataType";
    public static final String EXTRA_INFO_SCANRATE = "scanRate";
    public static final String EXTRA_INFO_STARTTYPE = "startType";
    public static final String EXTRA_INFO_ISSYSTEMOBJECT = "isSystemObject";
    public static final String EXTRA_INFO_ISEDITABLESYSTEMOBJECT = "isEditableSystemObject";
    public static final String EXTRA_INFO_ISEDITABLEEXTENSIONOBJECT = "isEditableExtensionObject";
    public static final String EXTRA_INFO_ISTHEMEOBJECT = "isThemeObject";
    public static final String EXTRA_INFO_ISEXTENSION = "isExtension";
    public static final String EXTRA_INFO_ISEXTERNAL = "isExternal";
    public static final String EXTRA_INFO_ISEXTERNALMCP = "isExternalMcp";
    public static final String EXTRA_INFO_ISCREATABLE = "isCreatable";
    public static final String EXTRA_INFO_ISRESPONSIVE = "isResponsive";
    public static final String EXTRA_INFO_SOURCENAME = "sourceName";
    public static final String EXTRA_INFO_DERIVEDPROPS = "derivedProperties";
    public static final String EXTRA_INFO_COLLECTIONMETHOD = "dataCollectionMethod";
    public static final String EXTRA_INFO_COLLECTIONVALUE = "dataCollectionValue";
    public static final String EXTRA_INFO_TRANSFORM = "transform";
    public static final String EXTRA_INFO_EXECUTIONINTERVAL = "executionInterval";
    public static final String EXTRA_INFO_THRESHOLD_TYPE = "thresholdType";
    public static final String EXTRA_INFO_THRESHOLD_CONSECUTIVE = "consecutivePoints";
    public static final String EXTRA_INFO_THRESHOLD_VALUE = "thresholdValue";
    public static final String EXTRA_INFO_THRESHOLD_INCLUDE = "thresholdValueInclude";
    public static final String EXTRA_INFO_THRESHOLD_MIN = "thresholdMinValue";
    public static final String EXTRA_INFO_THRESHOLD_MAX = "thresholdMaxValue";
    public static final String EXTRA_INFO_THRESHOLD_MIN_INCLUDE = "thresholdMinValueInclude";
    public static final String EXTRA_INFO_THRESHOLD_MAX_INCLUDE = "thresholdMaxValueInclude";
    public static final String EXTRA_INFO_AUDITCATEGORYKEY = "auditCategoryKey";
    public static final String EXTRA_INFO_AUDITMESSAGEKEY = "auditMessageKey";
    public static final String STARTTYPE_READ_EDGE_VALUE = "readEdgeValue";
    public static final String EXTRA_TYPE_ENUM = "enumValue";
    public static final String EXTRA_TYPE_ENUM_ARRAY = "enumArrayValue";
    public static final String STARTTYPE_USE_DEFAULT_VALUE = "useDefaultValue";
    public static HashMap<String, DataType> ALL_EXTRA_INFOS = new HashMap<>();
    public static HashMap<String, DataType> FIELD_DEFINITION_EXTRA_INFOS = new HashMap<>();
    public static HashMap<String, DataType> PARAMETER_DEFINITION_EXTRA_INFOS = new HashMap<>();
    public static HashMap<String, DataType> PROPERTY_DEFINITION_EXTRA_INFOS = new HashMap<>();
    public static HashMap<String, DataType> SERVICE_DEFINITION_EXTRA_INFOS = new HashMap<>();
    public static HashMap<String, DataType> SUBSCRIPTION_EXTRA_INFOS = new HashMap<>();
    public static HashMap<String, DataType> EVENT_DEFINITION_EXTRA_INFOS = new HashMap<>();
    public static HashMap<String, DataType> REMOTE_PROPERTY_BINDING_EXTRA_INFOS = new HashMap<>();
    public static HashMap<String, DataType> ROOT_ENTITY_EXTRA_INFOS = new HashMap<>();
    public static HashMap<DataType, HashMap<String, DataType>> EXTRA_INFOS_BY_DATATYPE = new HashMap<>();

    static {
        for (DataType dataType : DataType.values()) {
            EXTRA_INFOS_BY_DATATYPE.put(dataType, new HashMap<>());
        }
        ALL_EXTRA_INFOS.put(EXTRA_INFO_DATASCHEMA, DataType.DATASCHEMANAME);
        ALL_EXTRA_INFOS.put(EXTRA_INFO_LOCALDATASCHEMA, DataType.STRING);
//    ALL_EXTRA_INFOS.put(EXTRA_INFO_THINGSCHEMA, DataType.THINGSCHEMANAME);
//    ALL_EXTRA_INFOS.put(EXTRA_INFO_DTTEMPLATE, DataType.DTTEMPLATENAME);
        ALL_EXTRA_INFOS.put(EXTRA_INFO_MASHUPTYPE, DataType.STRING);
        ALL_EXTRA_INFOS.put(EXTRA_INFO_TAGTYPE, DataType.STRING);
        ALL_EXTRA_INFOS.put(EXTRA_INFO_MINIMUMVALUE, DataType.DOUBLE);
        ALL_EXTRA_INFOS.put(EXTRA_INFO_MAXIMUMVALUE, DataType.DOUBLE);
        ALL_EXTRA_INFOS.put(EXTRA_INFO_MEANVALUE, DataType.DOUBLE);
        ALL_EXTRA_INFOS.put(EXTRA_INFO_STANDARDDEVIATIONVALUE, DataType.DOUBLE);
        ALL_EXTRA_INFOS.put(EXTRA_INFO_MAXINCLUSIVE, DataType.BOOLEAN);
        ALL_EXTRA_INFOS.put(EXTRA_INFO_MININCLUSIVE, DataType.BOOLEAN);
        ALL_EXTRA_INFOS.put(EXTRA_INFO_MAXLENGTH, DataType.INT);
        ALL_EXTRA_INFOS.put(EXTRA_INFO_DEFAULTVALUE, DataType.STRING);
        ALL_EXTRA_INFOS.put(EXTRA_INFO_CONFTYPE, DataType.STRING);
        ALL_EXTRA_INFOS.put(EXTRA_INFO_UNITS, DataType.STRING);
        ALL_EXTRA_INFOS.put(EXTRA_INFO_CACHETIME, DataType.DOUBLE);
        ALL_EXTRA_INFOS.put(EXTRA_INFO_PATTERN, DataType.STRING);
        ALL_EXTRA_INFOS.put(EXTRA_INFO_SELECTOPTIONS, DataType.STRING);
        ALL_EXTRA_INFOS.put(EXTRA_INFO_ENUMOPTIONS, DataType.STRING);
        ALL_EXTRA_INFOS.put(EXTRA_INFO_EXPRESSION, DataType.STRING);
        ALL_EXTRA_INFOS.put(EXTRA_INFO_DATACHANGETYPE, DataType.STRING);
        ALL_EXTRA_INFOS.put(EXTRA_INFO_DATACHANGETHRESHOLD, DataType.DOUBLE);
        ALL_EXTRA_INFOS.put(EXTRA_INFO_ISPRIMARYKEY, DataType.BOOLEAN);
        ALL_EXTRA_INFOS.put(EXTRA_INFO_ISPERSISTENT, DataType.BOOLEAN);
        ALL_EXTRA_INFOS.put(EXTRA_INFO_ISLOGGED, DataType.BOOLEAN);
        ALL_EXTRA_INFOS.put(EXTRA_INFO_ISBUILTIN, DataType.BOOLEAN);
        ALL_EXTRA_INFOS.put(EXTRA_INFO_ISREADONLY, DataType.BOOLEAN);
        ALL_EXTRA_INFOS.put(EXTRA_INFO_ISREQUIRED, DataType.BOOLEAN);
        ALL_EXTRA_INFOS.put(EXTRA_INFO_ISPRIVATE, DataType.BOOLEAN);
        ALL_EXTRA_INFOS.put(EXTRA_INFO_ISSYSTEMOBJECT, DataType.BOOLEAN);
        ALL_EXTRA_INFOS.put(EXTRA_INFO_ISEDITABLESYSTEMOBJECT, DataType.BOOLEAN);
        ALL_EXTRA_INFOS.put(EXTRA_INFO_ISEDITABLEEXTENSIONOBJECT, DataType.BOOLEAN);
        ALL_EXTRA_INFOS.put(EXTRA_INFO_ISTHEMEOBJECT, DataType.BOOLEAN);
        ALL_EXTRA_INFOS.put(EXTRA_INFO_ISEXTENSION, DataType.BOOLEAN);
        ALL_EXTRA_INFOS.put(EXTRA_INFO_ISEXTERNAL, DataType.BOOLEAN);
        ALL_EXTRA_INFOS.put(EXTRA_INFO_ISEXTERNALMCP, DataType.BOOLEAN);
        ALL_EXTRA_INFOS.put(EXTRA_INFO_ISENTITYDATASCHEMA, DataType.BOOLEAN);
        ALL_EXTRA_INFOS.put(EXTRA_INFO_ISSTREAMENTRY, DataType.BOOLEAN);
        ALL_EXTRA_INFOS.put(EXTRA_INFO_ISDATATABLEENTRY, DataType.BOOLEAN);
        ALL_EXTRA_INFOS.put(EXTRA_INFO_ISQUERYPARAMETER, DataType.BOOLEAN);
        ALL_EXTRA_INFOS.put(EXTRA_INFO_ISCONTENTCRAWLERENTRY, DataType.BOOLEAN);
        ALL_EXTRA_INFOS.put(EXTRA_INFO_ISEDITABLE, DataType.BOOLEAN);
        ALL_EXTRA_INFOS.put(EXTRA_INFO_ISNULLABLE, DataType.BOOLEAN);
        ALL_EXTRA_INFOS.put(EXTRA_INFO_ISUNIQUE, DataType.BOOLEAN);
        ALL_EXTRA_INFOS.put(EXTRA_INFO_ISDELETED, DataType.BOOLEAN);
        ALL_EXTRA_INFOS.put(EXTRA_INFO_ISSYSTEMSHAPE, DataType.BOOLEAN);
        ALL_EXTRA_INFOS.put(EXTRA_INFO_ISASYNC, DataType.BOOLEAN);
        ALL_EXTRA_INFOS.put(EXTRA_INFO_ISADMIN, DataType.BOOLEAN);
        ALL_EXTRA_INFOS.put(EXTRA_INFO_ISREMOTE, DataType.BOOLEAN);
        ALL_EXTRA_INFOS.put(EXTRA_INFO_ISFOLDED, DataType.BOOLEAN);
        ALL_EXTRA_INFOS.put(EXTRA_INFO_TOOLTIP, DataType.STRING);
        ALL_EXTRA_INFOS.put(EXTRA_INFO_FRIENDLYNAME, DataType.STRING);
        ALL_EXTRA_INFOS.put(EXTRA_INFO_ISCREATABLE, DataType.BOOLEAN);
        ALL_EXTRA_INFOS.put(EXTRA_INFO_AUDITCATEGORYKEY, DataType.STRING);
        ALL_EXTRA_INFOS.put(EXTRA_INFO_AUDITMESSAGEKEY, DataType.STRING);
        ALL_EXTRA_INFOS.put(EXTRA_INFO_TAGADDRESS, DataType.STRING);
        ALL_EXTRA_INFOS.put(EXTRA_INFO_INDUSTRIALDATATYPE, DataType.STRING);
        ALL_EXTRA_INFOS.put(EXTRA_INFO_SCANRATE, DataType.INT);
        ALL_EXTRA_INFOS.put(EXTRA_INFO_ENABLED, DataType.BOOLEAN);
        ALL_EXTRA_INFOS.put(EXTRA_INFO_ISRESPONSIVE, DataType.BOOLEAN);
        ALL_EXTRA_INFOS.put(EXTRA_INFO_STARTTYPE, DataType.STRING);
        ALL_EXTRA_INFOS.put(EXTRA_TYPE_ENUM, DataType.ENUM);
        ALL_EXTRA_INFOS.put(EXTRA_TYPE_ENUM_ARRAY, DataType.ENUM_ARRAY);

        EXTRA_INFOS_BY_DATATYPE.get(DataType.DATASET).put(EXTRA_INFO_DATASCHEMA, DataType.DATASCHEMANAME);
        EXTRA_INFOS_BY_DATATYPE.get(DataType.DATASET).put(EXTRA_INFO_LOCALDATASCHEMA, DataType.STRING);
        EXTRA_INFOS_BY_DATATYPE.get(DataType.DATASET).put(EXTRA_INFO_ISENTITYDATASCHEMA, DataType.BOOLEAN);
        EXTRA_INFOS_BY_DATATYPE.get(DataType.DATASET).put(EXTRA_INFO_ISSTREAMENTRY, DataType.BOOLEAN);
        EXTRA_INFOS_BY_DATATYPE.get(DataType.DATASET).put(EXTRA_INFO_ISDATATABLEENTRY, DataType.BOOLEAN);
        EXTRA_INFOS_BY_DATATYPE.get(DataType.DATASET).put(EXTRA_INFO_ISQUERYPARAMETER, DataType.BOOLEAN);
        EXTRA_INFOS_BY_DATATYPE.get(DataType.DATASET).put(EXTRA_INFO_ISCONTENTCRAWLERENTRY, DataType.BOOLEAN);
//    EXTRA_INFOS_BY_DATATYPE.get(DataType.THINGNAME).put(EXTRA_INFO_THINGSCHEMA, DataType.THINGSCHEMANAME);
//    EXTRA_INFOS_BY_DATATYPE.get(DataType.THINGNAME).put(EXTRA_INFO_DTTEMPLATE, DataType.DTTEMPLATENAME);
        EXTRA_INFOS_BY_DATATYPE.get(DataType.DOUBLE).put(EXTRA_INFO_MINIMUMVALUE, DataType.DOUBLE);
        EXTRA_INFOS_BY_DATATYPE.get(DataType.DOUBLE).put(EXTRA_INFO_MAXIMUMVALUE, DataType.DOUBLE);
        EXTRA_INFOS_BY_DATATYPE.get(DataType.DOUBLE).put(EXTRA_INFO_MAXINCLUSIVE, DataType.BOOLEAN);
        EXTRA_INFOS_BY_DATATYPE.get(DataType.DOUBLE).put(EXTRA_INFO_MININCLUSIVE, DataType.BOOLEAN);
        EXTRA_INFOS_BY_DATATYPE.get(DataType.DOUBLE).put(EXTRA_INFO_DEFAULTVALUE, DataType.STRING);
        EXTRA_INFOS_BY_DATATYPE.get(DataType.DOUBLE).put(EXTRA_INFO_UNITS, DataType.STRING);
        EXTRA_INFOS_BY_DATATYPE.get(DataType.DOUBLE).put(EXTRA_INFO_MEANVALUE, DataType.DOUBLE);
        EXTRA_INFOS_BY_DATATYPE.get(DataType.DOUBLE).put(EXTRA_INFO_STANDARDDEVIATIONVALUE, DataType.DOUBLE);
        EXTRA_INFOS_BY_DATATYPE.get(DataType.INT).put(EXTRA_INFO_MINIMUMVALUE, DataType.INT);
        EXTRA_INFOS_BY_DATATYPE.get(DataType.INT).put(EXTRA_INFO_MAXIMUMVALUE, DataType.INT);
        EXTRA_INFOS_BY_DATATYPE.get(DataType.INT).put(EXTRA_INFO_MAXINCLUSIVE, DataType.BOOLEAN);
        EXTRA_INFOS_BY_DATATYPE.get(DataType.INT).put(EXTRA_INFO_MININCLUSIVE, DataType.BOOLEAN);
        EXTRA_INFOS_BY_DATATYPE.get(DataType.INT).put(EXTRA_INFO_DEFAULTVALUE, DataType.STRING);
        EXTRA_INFOS_BY_DATATYPE.get(DataType.INT).put(EXTRA_INFO_UNITS, DataType.STRING);
        EXTRA_INFOS_BY_DATATYPE.get(DataType.INT).put(EXTRA_INFO_MEANVALUE, DataType.DOUBLE);
        EXTRA_INFOS_BY_DATATYPE.get(DataType.INT).put(EXTRA_INFO_STANDARDDEVIATIONVALUE, DataType.DOUBLE);
        EXTRA_INFOS_BY_DATATYPE.get(DataType.LONG).put(EXTRA_INFO_MINIMUMVALUE, DataType.LONG);
        EXTRA_INFOS_BY_DATATYPE.get(DataType.LONG).put(EXTRA_INFO_MAXIMUMVALUE, DataType.LONG);
        EXTRA_INFOS_BY_DATATYPE.get(DataType.LONG).put(EXTRA_INFO_MAXINCLUSIVE, DataType.BOOLEAN);
        EXTRA_INFOS_BY_DATATYPE.get(DataType.LONG).put(EXTRA_INFO_MININCLUSIVE, DataType.BOOLEAN);
        EXTRA_INFOS_BY_DATATYPE.get(DataType.LONG).put(EXTRA_INFO_DEFAULTVALUE, DataType.STRING);
        EXTRA_INFOS_BY_DATATYPE.get(DataType.LONG).put(EXTRA_INFO_UNITS, DataType.STRING);
        EXTRA_INFOS_BY_DATATYPE.get(DataType.LONG).put(EXTRA_INFO_MEANVALUE, DataType.DOUBLE);
        EXTRA_INFOS_BY_DATATYPE.get(DataType.LONG).put(EXTRA_INFO_STANDARDDEVIATIONVALUE, DataType.DOUBLE);
        EXTRA_INFOS_BY_DATATYPE.get(DataType.STRING).put(EXTRA_INFO_PATTERN, DataType.STRING);
        EXTRA_INFOS_BY_DATATYPE.get(DataType.STRING).put(EXTRA_INFO_SELECTOPTIONS, DataType.STRING);
        EXTRA_INFOS_BY_DATATYPE.get(DataType.STRING).put(EXTRA_INFO_STARTTYPE, DataType.STRING);
        EXTRA_INFOS_BY_DATATYPE.get(DataType.STRING).put(EXTRA_INFO_MAXLENGTH, DataType.INT);

        FIELD_DEFINITION_EXTRA_INFOS.put(EXTRA_INFO_ISPRIMARYKEY, DataType.BOOLEAN);
        FIELD_DEFINITION_EXTRA_INFOS.put(EXTRA_INFO_ISNULLABLE, DataType.BOOLEAN);
        FIELD_DEFINITION_EXTRA_INFOS.put(EXTRA_INFO_ISDELETED, DataType.BOOLEAN);
        FIELD_DEFINITION_EXTRA_INFOS.put(EXTRA_INFO_TOOLTIP, DataType.STRING);
        FIELD_DEFINITION_EXTRA_INFOS.put(EXTRA_INFO_FRIENDLYNAME, DataType.STRING);

        PARAMETER_DEFINITION_EXTRA_INFOS.put(EXTRA_INFO_ISREQUIRED, DataType.BOOLEAN);
        PROPERTY_DEFINITION_EXTRA_INFOS.put(EXTRA_INFO_DATACHANGETYPE, DataType.STRING);
        PROPERTY_DEFINITION_EXTRA_INFOS.put(EXTRA_INFO_DATACHANGETHRESHOLD, DataType.DOUBLE);
        PROPERTY_DEFINITION_EXTRA_INFOS.put(EXTRA_INFO_CACHETIME, DataType.DOUBLE);
        PROPERTY_DEFINITION_EXTRA_INFOS.put(EXTRA_INFO_ISPERSISTENT, DataType.BOOLEAN);
        PROPERTY_DEFINITION_EXTRA_INFOS.put(EXTRA_INFO_ISLOGGED, DataType.BOOLEAN);
        PROPERTY_DEFINITION_EXTRA_INFOS.put(EXTRA_INFO_ISBUILTIN, DataType.BOOLEAN);
        PROPERTY_DEFINITION_EXTRA_INFOS.put(EXTRA_INFO_ISREADONLY, DataType.BOOLEAN);
        PROPERTY_DEFINITION_EXTRA_INFOS.put(EXTRA_INFO_ISEDITABLE, DataType.BOOLEAN);
        PROPERTY_DEFINITION_EXTRA_INFOS.put(EXTRA_INFO_ISNULLABLE, DataType.BOOLEAN);
        PROPERTY_DEFINITION_EXTRA_INFOS.put(EXTRA_INFO_ISUNIQUE, DataType.BOOLEAN);

        ROOT_ENTITY_EXTRA_INFOS.put(EXTRA_INFO_ISSYSTEMOBJECT, DataType.BOOLEAN);
        ROOT_ENTITY_EXTRA_INFOS.put(EXTRA_INFO_ISEDITABLESYSTEMOBJECT, DataType.BOOLEAN);
        ROOT_ENTITY_EXTRA_INFOS.put(EXTRA_INFO_ISEDITABLEEXTENSIONOBJECT, DataType.BOOLEAN);
        ROOT_ENTITY_EXTRA_INFOS.put(EXTRA_INFO_ISTHEMEOBJECT, DataType.BOOLEAN);
        ROOT_ENTITY_EXTRA_INFOS.put(EXTRA_INFO_ISEXTENSION, DataType.BOOLEAN);
        ROOT_ENTITY_EXTRA_INFOS.put(EXTRA_INFO_ISSYSTEMSHAPE, DataType.BOOLEAN);

        SERVICE_DEFINITION_EXTRA_INFOS.put(EXTRA_INFO_ISEDITABLE, DataType.BOOLEAN);
        SERVICE_DEFINITION_EXTRA_INFOS.put(EXTRA_INFO_ISASYNC, DataType.BOOLEAN);
        SERVICE_DEFINITION_EXTRA_INFOS.put(EXTRA_INFO_ISADMIN, DataType.BOOLEAN);
        SERVICE_DEFINITION_EXTRA_INFOS.put(EXTRA_INFO_ISREMOTE, DataType.BOOLEAN);
        SERVICE_DEFINITION_EXTRA_INFOS.put(EXTRA_INFO_ISOVERRIDE, DataType.BOOLEAN);

        SUBSCRIPTION_EXTRA_INFOS.put(EXTRA_INFO_ISASYNC, DataType.BOOLEAN);

        EVENT_DEFINITION_EXTRA_INFOS.put(EXTRA_INFO_ISEDITABLE, DataType.BOOLEAN);
        EVENT_DEFINITION_EXTRA_INFOS.put(EXTRA_INFO_AUDITCATEGORYKEY, DataType.STRING);
        EVENT_DEFINITION_EXTRA_INFOS.put(EXTRA_INFO_AUDITMESSAGEKEY, DataType.STRING);

        REMOTE_PROPERTY_BINDING_EXTRA_INFOS.put(EXTRA_INFO_TAGADDRESS, DataType.STRING);
        REMOTE_PROPERTY_BINDING_EXTRA_INFOS.put(EXTRA_INFO_INDUSTRIALDATATYPE, DataType.STRING);
        REMOTE_PROPERTY_BINDING_EXTRA_INFOS.put(EXTRA_INFO_SCANRATE, DataType.INT);
        REMOTE_PROPERTY_BINDING_EXTRA_INFOS.put(EXTRA_INFO_STARTTYPE, DataType.STRING);
        REMOTE_PROPERTY_BINDING_EXTRA_INFOS.put(EXTRA_TYPE_ENUM, DataType.ENUM);
        REMOTE_PROPERTY_BINDING_EXTRA_INFOS.put(EXTRA_TYPE_ENUM_ARRAY, DataType.ENUM_ARRAY);
    }

    private ExtraInfos() {
    }

    public static String[] splitQualifiedName(String name) {
        return name.split("\\.");
    }

    public static DataType getExtraInfoType(String name) {
        DataType type = ALL_EXTRA_INFOS.get(name);
        if (type == null) {
            type = DataType.STRING;
        }
        return type;
    }

    public static boolean isTypeSpecific(String name) {
        if (name.equals(EXTRA_INFO_DEFAULTVALUE)) {
            return true;
        }
        if (name.equals(EXTRA_INFO_MINIMUMVALUE)) {
            return true;
        }
        if (name.equals(EXTRA_INFO_MAXIMUMVALUE)) {
            return true;
        }
        if (name.equals(EXTRA_INFO_MEANVALUE)) {
            return true;
        }
        return name.equals(EXTRA_INFO_STANDARDDEVIATIONVALUE);
    }

    public static String createQualifiedName(String objectName, String extraInfoName) {
        return objectName + EXTRA_INFO_DELIMITER + extraInfoName;
    }

    public static String createQualifiedName(String entityName, String objectName, String extraInfoName) {
        return entityName +
                EXTRA_INFO_DELIMITER +
                objectName +
                EXTRA_INFO_DELIMITER +
                extraInfoName;
    }


}

