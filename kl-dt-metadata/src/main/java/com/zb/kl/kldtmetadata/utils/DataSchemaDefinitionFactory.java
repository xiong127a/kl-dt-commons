package com.zb.kl.kldtmetadata.utils;


import com.zb.kl.kldtcommons.common.Constant;
import com.zb.kl.kldtmetadata.metadata.DataSchemaDefinition;
import com.zb.kl.kldtmetadata.metadata.FieldDefinition;
import com.zb.kl.kldtmetadata.types.DataType;
import org.apache.commons.lang3.StringUtils;

import java.util.HashMap;
import java.util.Map;

public final class DataSchemaDefinitionFactory {

    public static final String SHAPE_PROPERTY_ALERT_EVENT = "PropertyAlertEvent";
    public static final String SHAPE_PROPERTY_ALERT_DEFINITION = "AlertDefinition";

    public static final String SHAPE_PROPERTY_VALUE_CHANGE_EVENT = "PropertyValueChangeEvent";
//  public static final String SHAPE_ANY_PROPERTY_VALUE_CHANGE_EVENT = "AnyPropertyValueChangeEvent";

    public static final String SHAPE_ENTITY_LIST = "EntityList";
    public static final String SHAPE_PROPERTY_DEFINITION = "PropertyDefinition";
    public static final String SHAPE_SERVICE_DEFINITION = "ServiceDefinition";

    public static final String SHAPE_ALERT_ACTIVE_STATUS = "AlertActiveStatus";

    public static final String CHECK_SCRIPT_RESULT = "GenericResult";
    public static final String CHECK_SCRIPT_WITH_ROW_COL_RESULT = "ScriptServiceResult";

    public static final String SCRIPT_LOGGER_RECORDS = "LogRecords";

    public static final String SHAPE_MODEL_LIST = "ModelList";

    private static final String PROPERTY_NAME = "propertyName";
    private static final String DESCRIPTION = "description";
    private static final String STATUS = "status";

    public static final String PROPERTY_CHANGE_EVENT = "PropertyChangeEvent";
    public static final String TWIN_ONLINE_AND_OFFLINE_EVENT = "twinOnlineAndOfflineEvent";
    public static final String TWIN_ENTITY_RELATION_EVENT = "twinEntityRelationEvent";
    public static final String TWIN_ENTITY_RELATION_INFO = "twinEntityRelationInfo";
    public static final String TWIN_ENTITY_SERVICE_EVENT = "twinEntityServiceEvent";
    public static final String TWIN_ENTITY_LIFE_CYCLE_EVENT = "twinEntityLifeCycleEvent";

    public static final String TWIN_ENTITY_ADD_OR_REMOVE_EVENT = "twinEntityAddOrRemoveEvent";

    // 文档库事件
    public static final String FILE_REPOSITORY_PUT_EVENT = "EVENT_file_repository_put_event";
    public static final String FILE_REPOSITORY_REMOVE_EVENT = "EVENT_file_repository_remove_event";

    public static final String ABILITY_ENTITY = "abilityEntity";
    //引擎异步向网关发送数据时,使用事件
    public static final String GATEWAY_CALLBACK_EVENT = "gatewayCallBackEvent";

    private static final Map<String, DataSchemaDefinition> DATA_SCHEMA_DEFINITION_MAP = new HashMap<>();

    static {
        DataSchemaDefinition ds;

        // initialize SHAPE_ALERT_EVENT
        ds = new DataSchemaDefinition();
//    ds.addFieldDefinition(new FieldDefinition("alertType", DataType.STRING));
//  ds.addFieldDefinition(new FieldDefinition("ackBy", DataType.STRING));
//  ds.addFieldDefinition(new FieldDefinition("ack", DataType.BOOLEAN));
        ds.addFieldDefinition(new FieldDefinition("alertName", DataType.STRING));
        ds.addFieldDefinition(new FieldDefinition(PROPERTY_NAME, DataType.STRING));
        ds.addFieldDefinition(new FieldDefinition("propertyValue", DataType.STRING));
//  ds.addFieldDefinition(new FieldDefinition("sourceProperty", DataType.STRING));
//    ds.addFieldDefinition(new FieldDefinition("description", DataType.STRING));
//  ds.addFieldDefinition(new FieldDefinition("message", DataType.STRING));
        ds.addFieldDefinition(new FieldDefinition("priority", DataType.INT));
        ds.setName(SHAPE_PROPERTY_ALERT_EVENT);
        DATA_SCHEMA_DEFINITION_MAP.put(SHAPE_PROPERTY_ALERT_EVENT, ds);

        // initialize SHAPE_ALERT_DEFINITION
        ds = new DataSchemaDefinition();
        ds.addFieldDefinition(new FieldDefinition("name", DataType.STRING));
        ds.addFieldDefinition(new FieldDefinition(DESCRIPTION, DataType.STRING));
        ds.addFieldDefinition(new FieldDefinition("alertAttributes", DataType.DATASET));
        ds.addFieldDefinition(new FieldDefinition("alertType", DataType.STRING));
        ds.addFieldDefinition(new FieldDefinition("priority", DataType.INT));
        ds.addFieldDefinition(new FieldDefinition("enabled", DataType.BOOLEAN));
        ds.setName(SHAPE_PROPERTY_ALERT_DEFINITION);
        DATA_SCHEMA_DEFINITION_MAP.put(SHAPE_PROPERTY_ALERT_DEFINITION, ds);

        // initialize SHAPE_PROPERTY_VALUE_CHANGE_EVENT
        ds = new DataSchemaDefinition();
        ds.addFieldDefinition(new FieldDefinition(PROPERTY_NAME, DataType.STRING));
        ds.addFieldDefinition(new FieldDefinition("newPropertyValue", DataType.STRING));
        ds.addFieldDefinition(new FieldDefinition("oldPropertyValue", DataType.STRING));
        ds.setName(SHAPE_PROPERTY_VALUE_CHANGE_EVENT);
        DATA_SCHEMA_DEFINITION_MAP.put(SHAPE_PROPERTY_VALUE_CHANGE_EVENT, ds);

        // initialize SHAPE_ANY_PROPERTY_VALUE_CHANGE_EVENT
//    ds = new DataSchemaDefinition();
//    ds.addFieldDefinition(new FieldDefinition("propertyName", DataType.STRING));
//    ds.addFieldDefinition(new FieldDefinition("newPropertyValue", DataType.STRING));
//    ds.addFieldDefinition(new FieldDefinition("oldPropertyValue", DataType.STRING));
//    DATA_SCHEMA_DEFINITION_MAP.put(SHAPE_ANY_PROPERTY_VALUE_CHANGE_EVENT, ds);

        // initialize SHAPE_ENTITY_LIST
        ds = new DataSchemaDefinition();
        ds.addFieldDefinition(new FieldDefinition("name", DataType.STRING));
        ds.addFieldDefinition(new FieldDefinition(DESCRIPTION, DataType.STRING));
        ds.addFieldDefinition(new FieldDefinition("baseTemplate", DataType.STRING));
        ds.setName(SHAPE_ENTITY_LIST);
        DATA_SCHEMA_DEFINITION_MAP.put(SHAPE_ENTITY_LIST, ds);

        // initialize SHAPE_PROPERTY_DEFINITION
        ds = new DataSchemaDefinition();
        ds.addFieldDefinition(new FieldDefinition("name", DataType.STRING));
        ds.addFieldDefinition(new FieldDefinition(DESCRIPTION, DataType.STRING));
        ds.addFieldDefinition(new FieldDefinition("dataType", DataType.STRING));
        ds.addFieldDefinition(new FieldDefinition("isReadOnly", DataType.BOOLEAN));
        ds.addFieldDefinition(new FieldDefinition("isPersistent", DataType.BOOLEAN));
        ds.addFieldDefinition(new FieldDefinition("isLogged", DataType.BOOLEAN));
        ds.setName(SHAPE_PROPERTY_DEFINITION);
        DATA_SCHEMA_DEFINITION_MAP.put(SHAPE_PROPERTY_DEFINITION, ds);

        // initialize SHAPE_SERVICE_DEFINITION
        ds = new DataSchemaDefinition();
        ds.addFieldDefinition(new FieldDefinition("name", DataType.STRING));
        ds.addFieldDefinition(new FieldDefinition(DESCRIPTION, DataType.STRING));
        ds.addFieldDefinition(new FieldDefinition("parameterDefinitions", DataType.DATASET));
        ds.addFieldDefinition(new FieldDefinition("resultType", DataType.DATASET));
        ds.setName(SHAPE_SERVICE_DEFINITION);
        DATA_SCHEMA_DEFINITION_MAP.put(SHAPE_SERVICE_DEFINITION, ds);

        // initialize SHAPE_ALERT_ACTIVE_STATUS
        ds = new DataSchemaDefinition();
        ds.addFieldDefinition(new FieldDefinition(PROPERTY_NAME, DataType.STRING));
        ds.addFieldDefinition(new FieldDefinition("propertyValue", DataType.STRING));
        ds.addFieldDefinition(new FieldDefinition("alertName", DataType.STRING));
        ds.addFieldDefinition(new FieldDefinition("isActive", DataType.BOOLEAN));
        ds.setName(SHAPE_ALERT_ACTIVE_STATUS);
        DATA_SCHEMA_DEFINITION_MAP.put(SHAPE_ALERT_ACTIVE_STATUS, ds);

        // initialize CHECK_SCRIPT_RESULT
        ds = new DataSchemaDefinition();
        ds.addFieldDefinition(new FieldDefinition(STATUS, "Status indicator (true = successful)", DataType.BOOLEAN));
        ds.addFieldDefinition(new FieldDefinition("message", "Error or informational message", DataType.STRING));
        ds.setName(CHECK_SCRIPT_RESULT);
        DATA_SCHEMA_DEFINITION_MAP.put(CHECK_SCRIPT_RESULT, ds);

        // CHECK_SCRIPT_WITH_ROW_COL_RESULT
        ds = new DataSchemaDefinition();
        ds.addFieldDefinition(new FieldDefinition(STATUS, "Status indicator (true = successful)", DataType.BOOLEAN));
        ds.addFieldDefinition(new FieldDefinition("message", "Error or informational message", DataType.STRING));
        ds.addFieldDefinition(new FieldDefinition("lineNumber", "The line number of the error/warning; ignored if status is TRUE", DataType.INT));
        ds.addFieldDefinition(new FieldDefinition("columnNumber", "The column number of the error/warning; ignored if status is TRUE", DataType.INT));
        ds.setName(CHECK_SCRIPT_WITH_ROW_COL_RESULT);
        DATA_SCHEMA_DEFINITION_MAP.put(CHECK_SCRIPT_WITH_ROW_COL_RESULT, ds);

        // SCRIPT_LOGGER_RECORDS
        ds = new DataSchemaDefinition();
        ds.addFieldDefinition(new FieldDefinition("timestamp", "Time of the record.", DataType.TIMESTAMP));
        ds.addFieldDefinition(new FieldDefinition("thread", "Thread that generated the record.", DataType.STRING));
        ds.addFieldDefinition(new FieldDefinition("clazz", "Class that generated the record.", DataType.STRING));
        ds.addFieldDefinition(new FieldDefinition("level", "Logger level of the record.", DataType.STRING));
        ds.addFieldDefinition(new FieldDefinition("content", "Logged message content of the record.", DataType.STRING));
        ds.setName(SCRIPT_LOGGER_RECORDS);
        DATA_SCHEMA_DEFINITION_MAP.put(SCRIPT_LOGGER_RECORDS, ds);

        // initialize SHAPE_MODEL_LIST
        ds = new DataSchemaDefinition();
        ds.addFieldDefinition(new FieldDefinition("modelName", DataType.STRING));
        ds.addFieldDefinition(new FieldDefinition("modelVersion", DataType.STRING));
        ds.addFieldDefinition(new FieldDefinition(DESCRIPTION, DataType.STRING));
        ds.addFieldDefinition(new FieldDefinition("input", DataType.JSON_ARRAY));
        ds.addFieldDefinition(new FieldDefinition("output", DataType.JSON));
        ds.addFieldDefinition(new FieldDefinition("url", DataType.STRING));
        ds.addFieldDefinition(new FieldDefinition(STATUS, DataType.STRING));
        ds.setName(SHAPE_MODEL_LIST);
        DATA_SCHEMA_DEFINITION_MAP.put(SHAPE_MODEL_LIST, ds);


        // initialize CHECK_SCRIPT_RESULT
        ds = new DataSchemaDefinition();
        ds.addFieldDefinition(new FieldDefinition("propertyCode", "孪生体属性编码", DataType.STRING));
        ds.addFieldDefinition(new FieldDefinition("oldValue", "变化前的属性值", DataType.VARIANT));
        ds.addFieldDefinition(new FieldDefinition("newValue", "变化后的属性值", DataType.VARIANT));
        ds.setName(PROPERTY_CHANGE_EVENT);
        DATA_SCHEMA_DEFINITION_MAP.put(PROPERTY_CHANGE_EVENT, ds);

        ds = new DataSchemaDefinition();
        ds.addFieldDefinition(new FieldDefinition("status", "上下线事件状态 OFFLINE:下线，ONLINE:上线", DataType.STRING));
        ds.addFieldDefinition(new FieldDefinition("triggerTime", "触发时间", DataType.TIMESTAMP));
        ds.setName(TWIN_ONLINE_AND_OFFLINE_EVENT);
        DATA_SCHEMA_DEFINITION_MAP.put(TWIN_ONLINE_AND_OFFLINE_EVENT, ds);

        ds = new DataSchemaDefinition();
        ds.addFieldDefinition(new FieldDefinition("relationCode", "关系编码", DataType.STRING));
        ds.addFieldDefinition(new FieldDefinition("oldRelation", "老孪生体实体关系信息", DataType.DATASET));
        ds.addFieldDefinition(new FieldDefinition("newRelation", "新孪生体实体关系信息", DataType.DATASET));
        ds.addFieldDefinition(new FieldDefinition("relationProperty", "老关系属性", DataType.DATASET));
        ds.setName(TWIN_ENTITY_RELATION_EVENT);
        DATA_SCHEMA_DEFINITION_MAP.put(TWIN_ENTITY_RELATION_EVENT, ds);

        ds = new DataSchemaDefinition();
        ds.addFieldDefinition(new FieldDefinition("relationCode", "关系编码", DataType.STRING));
        ds.addFieldDefinition(new FieldDefinition("relationTwinCode", "关联孪生体编码", DataType.STRING));
        ds.addFieldDefinition(new FieldDefinition("relationEntityCode", "关联实体编码", DataType.STRING_ARRAY));
        ds.setName(TWIN_ENTITY_RELATION_INFO);
        DATA_SCHEMA_DEFINITION_MAP.put(TWIN_ENTITY_RELATION_INFO, ds);

        ds = new DataSchemaDefinition();
        ds.addFieldDefinition(new FieldDefinition("twinCode", "孪生体Code", DataType.STRING));
        ds.addFieldDefinition(new FieldDefinition("serviceCode", "服务编码", DataType.STRING));
        ds.addFieldDefinition(new FieldDefinition("params", "参数", DataType.DATASET));
        ds.addFieldDefinition(new FieldDefinition("result", "结果", DataType.DATASET));
        ds.setName(TWIN_ENTITY_SERVICE_EVENT);
        DATA_SCHEMA_DEFINITION_MAP.put(TWIN_ENTITY_SERVICE_EVENT, ds);

        ds = new DataSchemaDefinition();
        ds.addFieldDefinition(new FieldDefinition("twinCode", "孪生体Code", DataType.STRING));
        ds.addFieldDefinition(new FieldDefinition("entityCode", "实体code", DataType.STRING));
        ds.addFieldDefinition(new FieldDefinition("status", "状态", DataType.STRING));
        ds.setName(TWIN_ENTITY_LIFE_CYCLE_EVENT);
        DATA_SCHEMA_DEFINITION_MAP.put(TWIN_ENTITY_LIFE_CYCLE_EVENT, ds);

        ds = new DataSchemaDefinition();
        ds.addFieldDefinition(new FieldDefinition("entityId", "实体id", DataType.STRING));
        ds.addFieldDefinition(new FieldDefinition("entityCode", "实体code", DataType.STRING));
        ds.addFieldDefinition(new FieldDefinition("entityName", "实体名称", DataType.STRING));
        ds.addFieldDefinition(new FieldDefinition("twinId", "孪生体id", DataType.STRING));
        ds.addFieldDefinition(new FieldDefinition("twinCode", "孪生体code", DataType.STRING));
        ds.addFieldDefinition(new FieldDefinition("twinName", "孪生体名称", DataType.STRING));
        ds.addFieldDefinition(new FieldDefinition("aliasList", "别名集合", DataType.STRING_ARRAY));
        ds.setName(ABILITY_ENTITY);
        DATA_SCHEMA_DEFINITION_MAP.put(ABILITY_ENTITY, ds);

        //网关和引擎通过事件交互的schema定义
        ds = new DataSchemaDefinition();
        ds.addFieldDefinition(new FieldDefinition("entityCode", "实体code", DataType.STRING));
        ds.addFieldDefinition(new FieldDefinition("twinCode", "孪生体code", DataType.STRING));
        ds.addFieldDefinition(new FieldDefinition("content", "发送的内容", DataType.JSON));
        ds.setName(GATEWAY_CALLBACK_EVENT);
        DATA_SCHEMA_DEFINITION_MAP.put(GATEWAY_CALLBACK_EVENT, ds);

        // 知识库相关事件定义
        ds = new DataSchemaDefinition();
        ds.addFieldDefinition(new FieldDefinition("fileCode", "文档编码", DataType.STRING));
        ds.addFieldDefinition(new FieldDefinition("isSuccess", "入库是否成功", DataType.BOOLEAN));
        ds.addFieldDefinition(new FieldDefinition("startTime", "入库开始时间", DataType.TIMESTAMP));
        ds.addFieldDefinition(new FieldDefinition("endTime", "入库结束时间", DataType.TIMESTAMP));
        ds.addFieldDefinition(new FieldDefinition("resultsDescription", "resultsDescription", DataType.STRING));
        ds.setName(Constant.KNOWLEDGEBASE_GAIN_COMPLETED_EVENT);
        DATA_SCHEMA_DEFINITION_MAP.put(Constant.KNOWLEDGEBASE_GAIN_COMPLETED_EVENT, ds);

        ds = new DataSchemaDefinition();
        ds.addFieldDefinition(new FieldDefinition("itemCode", "条目编码", DataType.STRING));
        ds.addFieldDefinition(new FieldDefinition("timestamp", "新增时间", DataType.TIMESTAMP));
        ds.setName(Constant.KNOWLEDGEBASE_ITEM_CREATE_EVENT);
        DATA_SCHEMA_DEFINITION_MAP.put(Constant.KNOWLEDGEBASE_ITEM_CREATE_EVENT, ds);

        ds = new DataSchemaDefinition();
        ds.addFieldDefinition(new FieldDefinition("itemCode", "条目编码", DataType.STRING));
        ds.addFieldDefinition(new FieldDefinition("timestamp", "删除时间", DataType.TIMESTAMP));
        ds.setName(Constant.KNOWLEDGEBASE_ITEM_DELETE_EVENT);
        DATA_SCHEMA_DEFINITION_MAP.put(Constant.KNOWLEDGEBASE_ITEM_DELETE_EVENT, ds);

        ds = new DataSchemaDefinition();
        ds.addFieldDefinition(new FieldDefinition("itemCode", "条目编码", DataType.STRING));
        ds.addFieldDefinition(new FieldDefinition("timestamp", "更新时间", DataType.TIMESTAMP));
        ds.setName(Constant.KNOWLEDGEBASE_ITEM_UPDATE_EVENT);
        DATA_SCHEMA_DEFINITION_MAP.put(Constant.KNOWLEDGEBASE_ITEM_UPDATE_EVENT, ds);

        // 文档库
        ds = new DataSchemaDefinition();
        ds.addFieldDefinition(new FieldDefinition("success", "是否成功", DataType.BOOLEAN));
        ds.addFieldDefinition(new FieldDefinition("filename", "文件名", DataType.STRING));
        ds.addFieldDefinition(new FieldDefinition("timestamp", "操作时间", DataType.TIMESTAMP));
        ds.setName(FILE_REPOSITORY_PUT_EVENT);
        DATA_SCHEMA_DEFINITION_MAP.put(FILE_REPOSITORY_PUT_EVENT, ds);

        ds = new DataSchemaDefinition();
        ds.addFieldDefinition(new FieldDefinition("success", "是否成功", DataType.BOOLEAN));
        ds.addFieldDefinition(new FieldDefinition("filename", "文件名", DataType.STRING));
        ds.addFieldDefinition(new FieldDefinition("timestamp", "操作时间", DataType.TIMESTAMP));
        ds.setName(FILE_REPOSITORY_REMOVE_EVENT);
        DATA_SCHEMA_DEFINITION_MAP.put(FILE_REPOSITORY_REMOVE_EVENT, ds);
    }

    private DataSchemaDefinitionFactory() {
    }

    public static DataSchemaDefinition getBuildInDataSchema(String dataSchemaName) throws Exception {
        if (StringUtils.isEmpty(dataSchemaName)) {
            return null;
        }

        if (!DATA_SCHEMA_DEFINITION_MAP.containsKey(dataSchemaName)) {
            throw new Exception("Data schema " + dataSchemaName + " is not support.");
        }

        return DATA_SCHEMA_DEFINITION_MAP.get(dataSchemaName);
    }

    public static Map<String, DataSchemaDefinition> getBuildInDataSchemas() {
        return DATA_SCHEMA_DEFINITION_MAP;
    }
}
