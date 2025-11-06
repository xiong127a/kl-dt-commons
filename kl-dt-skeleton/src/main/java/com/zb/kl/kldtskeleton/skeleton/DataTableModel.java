package com.zb.kl.kldtskeleton.skeleton;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.util.StrUtil;
import com.zb.kl.kldtcommons.common.exceptions.StatusCode;
import com.zb.kl.kldtcommons.common.exceptions.StatusCodeException;
import com.zb.kl.kldtcommons.entity.dto.DataBaseTableInfo;
import com.zb.kl.kldtcommons.jdbckl.KLJdbc;
import com.zb.kl.kldtcommons.jdbckl.handler.ResultSetHandler;
import com.zb.kl.kldtcommons.utils.SnowflakeIdWorker;
import com.zb.kl.kldtmetadata.metadata.*;
import com.zb.kl.kldtmetadata.metadata.annotations.KLAspectModel;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceParameter;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceResult;
import com.zb.kl.kldtmetadata.types.*;
import com.zb.kl.kldtmetadata.types.basictypes.IBasicType;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.kldtmetadata.utils.EntityUtilities;
import com.zb.kl.kldtskeleton.entity.DynamicCreationTableInfo;
import com.zb.kl.kldtskeleton.entity.LocalStoreInfo;
import com.zb.kl.kldtskeleton.mapper.DynamicCreationTableInfoMapper;
import com.zb.kl.kldtskeleton.utils.QueryConverter;
import com.zb.kl.kldtskeleton.utils.SpringContextUtil;
import com.zb.kl.kldtskeleton.utils.ThreadLocalUtil;
import lombok.AccessLevel;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONArray;
import org.json.JSONObject;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Types;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @Author: wyt
 * @CreateTime: 2024-12-04  15:03
 * @Description: TODO
 */
@Slf4j
@Getter
@Setter(AccessLevel.PACKAGE)
@Accessors(chain = true)
@KLAspectModel(code = "DataTable", category = AspectType.DATA_TABLE)
public class DataTableModel extends BaseAspectModel {

    private static final String TABLE_SCHEMA = "PUBLIC";

    private DynamicCreationTableInfoMapper tableInfoMapper = SpringContextUtil.getBean(DynamicCreationTableInfoMapper.class);

    private final SnowflakeIdWorker idWorker = new SnowflakeIdWorker(1, 2);

    private static final String _KEY = "_KEY";

    private static final String _VAL = "_VAL";

    private static final List<String> default_columns = List.of("_KEY","_VAL","ID","ABILITY_CODE","TWIN_CODE","ENTITY_CODE","CREATE_TIME","UPDATE_TIME");

    public AspectDefinition getDataTableDefinition() {
        return (AspectDefinition) getBaseModelDef();
    }

    /**
     * 判断表是否存在
     * @param tableName 表名
     * @return  boolean
     */
    public boolean isTableExists(String tableName){
        String tableSql = "SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_SCHEMA = ? AND TABLE_NAME = ?";
        Map<String, Object> map = KLJdbc.queryForMap(KLJdbc.currentUse(), tableSql, TABLE_SCHEMA, tableName);
        return !map.isEmpty() && Integer.parseInt(map.get("COUNT(*)").toString()) > 0;
    }

    /**
     * 获取表列名
     * @param tableName 表名
     * @return  Map<String, DataBaseTableInfo>
     */
    public Map<String, DataBaseTableInfo> getTableColumns(String tableName){
        String tableSql = "SELECT COLUMN_NAME, COLUMN_TYPE FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = ? AND TABLE_NAME = ?";
        // 获取表列名
        List<Object[]> array = KLJdbc.query(KLJdbc.currentUse(), tableSql, ResultSetHandler.arrayListHandler(), TABLE_SCHEMA, tableName);
        // 获取表列名 obj -> string
        Map<String, DataBaseTableInfo> tableInfoMap = array.stream()
                .collect(Collectors.toMap(
                        column -> column[0].toString(),
                        column -> new DataBaseTableInfo(column[0].toString(), column[1].toString())
                ));
        for(String str : default_columns){
            tableInfoMap.remove(str);
        }
        return tableInfoMap;
    }

    @Override
    public void initializeEntity() {
        // 创建实体时初始化属性，在ignite中缓存数据；并在内存中构建对象
//        initializeProperties();
        initializeServiceHandlers();
        try{
            createTable();
        }catch (Exception e){
            log.error("create table  error ", e);
            System.exit(77);
        }
    }

    public void createTable(){
        AspectDefinition def = getDataTableDefinition();
        if(def == null){
            throw new RuntimeException("DataTableDefinition is null");
        }
        List<PropertyDefinition> properties = def.getProperties();
        if(properties == null || properties.isEmpty()){
            return;
        }
        if(getDigitalTwinPropertyName() == null || getDigitalTwinPropertyName().isEmpty()){
            throw new RuntimeException("DigitalTwinPropertyName is null");
        }
        // 表名 孪生体code+面code+属性code
        String tableName = getTableName();

        Map<String, PropertyDefinition> propertyMap = properties.stream().collect(Collectors.toMap(k -> k.getCode().toUpperCase(), Function.identity()));

        String tableSql = "SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_SCHEMA = ? AND TABLE_NAME = ?";
        Map<String, Object> map = KLJdbc.queryForMap(KLJdbc.currentUse(), tableSql, TABLE_SCHEMA, tableName);
        // 判断表是否存在，如果存在，判断列是否相同
        if(!map.isEmpty() && Integer.parseInt(map.get("COUNT(*)").toString()) > 0){

            // 获取表列名 obj -> string
            Map<String, DataBaseTableInfo> tableInfoMap = getTableColumns(tableName);
            // 属性定义集合
            Set<String> propertySet = propertyMap.keySet();
            // 表列名集合
            Set<String> columnSet = tableInfoMap.keySet();

            // 数据库有，但属性中没有 ---> 删除pp
            List<String> discard = new ArrayList<>(columnSet);
            discard.removeAll(propertySet);
            // 删除数据库多余列
            for(String columnName : discard){
                String dropColumnSql = "ALTER TABLE " + TABLE_SCHEMA + "." + tableName + " DROP COLUMN " + columnName;
                KLJdbc.update(dropColumnSql);
            }
            // 数据库中没有，但属性中有 ---> 添加
            // 从codeSet移除columnSet 交集 数据
            List<String> add = new ArrayList<>(propertySet);
            add.removeAll(columnSet);
            for(String columnName : add){
                if("CODE".equals(columnName) || "NAME".equals(columnName) || "DESCRIPTION".equals(columnName)){
                    continue;
                }
                String addColumnSql = "ALTER TABLE " + TABLE_SCHEMA + "." + tableName + " ADD COLUMN " + columnName; // " VARCHAR(255) DEFAULT '' NOT NULL
                PropertyDefinition proDef = propertyMap.get(columnName);
                DataType dataType = DataType.lookup(proDef.getDataType());
                if(dataType == null){
                    log.error("DataType is null, propertyName: {}", columnName);
                    continue;
                }
                String JdbcType = DataType.toJdbcTypeName(dataType);
                if(JdbcType == null){
                    log.error("JdbcType is null, propertyName: {}", columnName);
                    continue;
                }
                addColumnSql += " " + JdbcType;
                // 默认值
                IBasicType defaultValue = proDef.getDefaultValue() ;
                // 最大长度
                IBasicType maxLength = proDef.getMaxLength();
                addColumnSql = dataTypeToJdbcType(defaultValue, maxLength, JdbcType, addColumnSql);
                log.info("addColumnSql: {}", addColumnSql);
                KLJdbc.update(addColumnSql);
            }
            // 属性与表列名相同，但数据类型不同 ---> 修改
            for(String propertyCode : propertySet){
                if("CODE".equals(propertyCode) || "NAME".equals(propertyCode) || "DESCRIPTION".equals(propertyCode)){
                    continue;
                }
                // 属性定义
                PropertyDefinition proDef = propertyMap.get(propertyCode);
                // 表字段/长度
                DataBaseTableInfo dbTableInfo = tableInfoMap.get(propertyCode);
                if(dbTableInfo == null){
                    continue;
                }
                int dbType = DataType.getType(dbTableInfo.getColumnType());
                DataType dataType = DataType.lookup(proDef.getDataType());
                if(dataType == null){
                    log.error("DataType update：{} is null, propertyName: {}", proDef.getDataType(), propertyCode);
                    continue;
                }
                String jdbcType = DataType.toJdbcTypeName(dataType);
                if(jdbcType == null){
                    log.error("JdbcType update is null, propertyName: {}", propertyCode);
                    continue;
                }

                // 默认值
                IBasicType defaultValue = proDef.getDefaultValue() ;
                // 最大长度
                IBasicType maxLength = proDef.getMaxLength();
                int jdbcTypeI = DataType.toJdbcType(dataType);
                if(jdbcTypeI == dbType){
                    if(Types.VARCHAR != jdbcTypeI && Types.CHAR != jdbcTypeI && Types.NVARCHAR != jdbcTypeI && Types.NCHAR != jdbcTypeI && Types.BINARY != jdbcTypeI && Types.VARBINARY != jdbcTypeI){
                        continue;
                    }
                    // 获取数据库中的列长度
                    Integer dbColumnLength = dbTableInfo.getColumnLength();
                    // 获取定义中的列长度
                    Integer definedLength = (maxLength != null && maxLength.getValue() != null) ? (int) maxLength.getValue() : null;

                    // 如果类型相同且长度相同，或者类型相同且没有长度定义，则跳过
                    if ((dbColumnLength != null && dbColumnLength > 0) && (definedLength != null && definedLength > 0) && dbColumnLength.equals(definedLength)) {
                        continue;
                    }
                }
                // 添加新列
                String updateSql = "ALTER TABLE " + TABLE_SCHEMA + "." + tableName + " ADD COLUMN "+ proDef.getCode().toUpperCase() +"_copy "+dbTableInfo.getColumnType();
                KLJdbc.update(updateSql);
                // 把数据复制到新列  CAST(AGE AS BIGINT)
                updateSql = "UPDATE " + TABLE_SCHEMA + "." + tableName + " SET " + proDef.getCode().toUpperCase() + "_copy = " + proDef.getCode().toUpperCase();
                KLJdbc.update(updateSql);
                // 删除旧列
                updateSql = "ALTER TABLE " + TABLE_SCHEMA + "." + tableName + " DROP COLUMN " + proDef.getCode().toUpperCase();
                KLJdbc.update(updateSql);

                // 添加原来新列
                updateSql = "ALTER TABLE " + TABLE_SCHEMA + "." + tableName + " ADD COLUMN "+ proDef.getCode().toUpperCase()+" "+jdbcType;
                updateSql = dataTypeToJdbcType(defaultValue, maxLength, jdbcType, updateSql);
                KLJdbc.update(updateSql);

                // 把数据复制到新列
                updateSql = "UPDATE " + TABLE_SCHEMA + "." + tableName + " SET " + proDef.getCode().toUpperCase() + " = " + proDef.getCode().toUpperCase() + "_copy";
                KLJdbc.update(updateSql);
                // 删除copy列
                updateSql = "ALTER TABLE " + TABLE_SCHEMA + "." + tableName + " DROP COLUMN " + proDef.getCode().toUpperCase() + "_copy";
                KLJdbc.update(updateSql);
            }
            return;
        }
        StringBuilder sql = new StringBuilder("CREATE TABLE "+TABLE_SCHEMA+"."+tableName+"( \n");
        sql.append("ID VARCHAR(255) NOT NULL PRIMARY KEY, \n");
        sql.append("ABILITY_CODE VARCHAR(255) DEFAULT '' NOT NULL, \n");
        sql.append("TWIN_CODE VARCHAR(255) DEFAULT '' NOT NULL, \n");
        sql.append("ENTITY_CODE VARCHAR(255) DEFAULT '' NOT NULL, \n");
        for(PropertyDefinition property : properties){
            if("code".equals(property.getCode()) || "name".equals(property.getCode()) || "description".equals(property.getCode())){
                continue;
            }
            String dataType = property.getDataType();
            DataType dy = DataType.fromFriendlyName(dataType);
            if(dy == null){
                continue;
            }
            String jdbcType = DataType.toJdbcTypeName(dy);
            if("NULL".equals(jdbcType)){
                log.warn("DataType is not support, propertyName: {}", property.getName());
                continue;
            }
            // 默认值
            IBasicType defaultValue = property.getDefaultValue() ;
            // 最大长度
            IBasicType maxLength = property.getMaxLength();

            String defaultBlank = " , \n";
            sql.append(property.getCode()).append(" ").append(jdbcType).append(" ");
            Integer type = DataType.typeMapping.get(jdbcType.toUpperCase());
            // 长度
            String length = DataType.getSqlLength(maxLength, type);
            if(length != null){
                sql.append(length);
            }
            // 默认值
            if(defaultValue != null && defaultValue.getValue() != null){
                String defaultValueStr = DataType.getSqlDefaultValue(defaultValue.getValue(), type);
                if(defaultValueStr != null){
                    sql.append(" DEFAULT ").append(defaultValueStr).append(" ");
                }
            }
            sql.append(defaultBlank);
        }
        sql.append("CREATE_TIME TIMESTAMP,\nUPDATE_TIME TIMESTAMP \n");
//        sql.append("CONSTRAINT ID PRIMARY KEY (ID) \n");
        sql.append(");");
        log.info("Create table sql: {}", sql);
        KLJdbc.update(sql.toString());

        DateTime dateTime = DateTime.now();
        // 表名入库
        if(tableInfoMapper.selectCountByTableName(tableName) <= 0){
            DynamicCreationTableInfo tableInfo = DynamicCreationTableInfo.builder().id(String.valueOf(idWorker.nextId())).tableName(tableName).createTime(dateTime).updateTime(dateTime).build();
            tableInfoMapper.insert(tableInfo);
        }

    }

    public String dataTypeToJdbcType(IBasicType defaultValue, IBasicType maxLength, String jdbcType, String updateSql){
        Integer type = DataType.typeMapping.get(jdbcType.toUpperCase());
        String length = DataType.getSqlLength(maxLength, type);
        if(length != null){
            updateSql += length;
        }
        // ============================= ALTER TABLE ADD COLUMN不支持默认值================================
//        if(defaultValue != null && defaultValue.getValue() != null){
//            String defaultValueStr = DataType.getSqlDefaultValue(defaultValue.getValue(), type);
//            if(defaultValueStr != null){
//                updateSql += " DEFAULT " + defaultValueStr + " ";
//            }
//        }
        return updateSql;
    }

    public String getTableName(){
        // 表名
        return this.getCode().toUpperCase();
    }


    @Override
    public void cleanupEntity() throws Exception {
        clearPropertyDef();
        clearServiceDef();
        clearServiceImplDef();
        clearPropertyCollection();
        clearServiceHandlerCollection();
        options.clear();
    }

    @Override
    public ModelType getModelType() {
        return ModelType.AspectModel;
    }

    public boolean hasProperty(String propertyName) {
        if (null == getPropertyDefinitions() || getPropertyDefinitions().isEmpty()) {
            return false;
        }
        return getPropertyDefinitions().containsKey(propertyName);
    }

    @Override
    protected boolean isInnerProperty(String name) {
        return false;
    }

    /**
     * 从DataTableDefinition定义创建一个DataTableModel实例
     * 此方法将一个文档定义转换为数据表模型，用于在应用程序中表示和操作数据表结构
     *
     * @param definition 数据表定义，不能为空如果为null，则抛出异常
     * @return 返回一个根据定义创建的DataTableModel实例
     * @throws Exception 如果定义为null或定义的骨架结构为null，则抛出异常
     */
    public static DataTableModel fromDocument(AspectDefinition definition) throws Exception {
        if (null == definition) {
            throw new StatusCodeException(StatusCode.E_BAD_REQUEST, "Cannot create DataTableModel due to Document is NULL");
        }
        // 验证定义的code是否符合规范
        EntityUtilities.validateEntityName(definition.getCode());
        // 创建DataTableModel实例
        DataTableModel dtModel = createDataTableModelInstance(definition);
        if(dtModel == null){
            throw new StatusCodeException(StatusCode.E_BAD_REQUEST, "Cannot create DataTableModel due to DataTableDefinition.getSkeleton is null");
        }
        dtModel.setBaseModelDef(definition);
        dtModel.setModelBaseInfo(dtModel, definition);
        return dtModel;
    }

    /**
     * 通过数据表定义获取骨架类，然后实例化该骨架类
     *
     * @param document 数据表定义
     * @return 返回创建的数据表模型实例，如果无法创建则返回null
     * @throws Exception 如果实例化过程中发生错误则抛出异常
     */
    private static DataTableModel createDataTableModelInstance(AspectDefinition document) throws Exception {
        Class<? extends BaseAspectModel> skeleton = getSkeletonClass(document);
        if (null == skeleton) {
            return null;
        }
        return (DataTableModel) skeleton.getDeclaredConstructor().newInstance();
    }

    /**
     * 获取骨架类的Class对象
     * 该方法根据数据表定义中的特定信息，动态确定并返回一个继承自BaseAspectModel的类的Class对象
     * 主要用于反射或其他需要动态类加载的场景
     *
     * @param document DataTableDefinition对象，包含数据表的定义信息，用于确定返回哪个骨架类
     * @return Class<? extends BaseAspectModel> 返回继承自BaseAspectModel的类的Class对象
     * @throws ClassNotFoundException 如果根据给定的条件找不到对应的类，则抛出ClassNotFoundException
     */
    private static Class<? extends BaseAspectModel> getSkeletonClass(AspectDefinition document) throws ClassNotFoundException {
        if (null == document) {
            return null;
        }

        if (null == document.getSkeleton()) {
            return Class.forName(DataTableModel.class.getName()).asSubclass(BaseAspectModel.class);
        }

        return Class.forName(document.getSkeleton(), true, DataTableModel.class.getClassLoader()).asSubclass(BaseAspectModel.class);
    }

    @Override
    protected Class<? extends BaseAspectModel> getModelSkeletonClass(BaseModelDefinition baseModelDefinition) throws ClassNotFoundException {
        return getSkeletonClass((AspectDefinition) baseModelDefinition);
    }

    /**
     * 组装数据
     * @param dateTime
     * @param storeInfo
     * @return
     */
    public List<Object> setDataValue(DateTime dateTime, LocalStoreInfo storeInfo){
        List<Object> value = new ArrayList<>();
        value.add(idWorker.nextId()+"");
        value.add(storeInfo.getAbilityCode());
        value.add(storeInfo.getTwinCode());
        value.add(storeInfo.getEntityCode());
        value.add(dateTime);
        value.add(dateTime);
        return value;
    }

    /**
     * 组装添加sql
     * @param columns
     * @param valueSize
     */
    public void addSql(StringBuilder columns, int valueSize){
        columns.deleteCharAt(columns.length() - 1);
        columns.append(" ) VALUES ( ");
        // 占位符
        columns.append("?,".repeat(valueSize));
        columns.deleteCharAt(columns.length() - 1);
        columns.append(" )");
    }

    /**
     * 获取孪生体属性
     * @return
     */
    public Map<String, PropertyDefinition> getProperties(){
        AspectDefinition def = getDataTableDefinition();
        if(def == null){
            throw new RuntimeException("DataTableDefinition is null");
        }
        List<PropertyDefinition> properties = def.getProperties();
        if(properties == null || properties.isEmpty()){
            throw new RuntimeException("DataTableDefinition properties is null");
        }
        return properties.stream().collect(Collectors.toMap(k -> k.getCode().toUpperCase(), Function.identity()));
    }

    /**
     * obj转IBasicType
     * @param propertyMap
     * @param code
     * @param value
     * @return
     * @throws Exception
     */
    public IBasicType getPropertyValue(Map<String, PropertyDefinition> propertyMap, String code, Object value) throws Exception {
        // 属性定义
        PropertyDefinition aspectPropDef = propertyMap.get(code.toUpperCase());
        if (null == aspectPropDef) {

            return null;
        }
        DataType dataType = DataType.lookup(aspectPropDef.getDataType());
        if(dataType == null){
            return null;
        }
        if(dataType.equals(DataType.FILE) || dataType.equals(DataType.IMAGE) || dataType.equals(DataType.AUDIO) || dataType.equals(DataType.VIDEO)){
            dataType = DataType.STRING;
        }
        return DataType.convertToPrimitive(value, dataType);
    }

    /**
     * 添加数据
     * @param list
     * @throws Exception
     */
    public Boolean addOrUpdateData(List<JSONObject> list) throws Exception{
        LocalStoreInfo storeInfo = ThreadLocalUtil.getLocalStoreInfo();
        if(storeInfo == null){
            throw new StatusCodeException(StatusCode.E_BAD_REQUEST, "addOrUpdateData LocalStoreInfo is null");
        }
        Map<String, PropertyDefinition> propertyMap = getProperties();
        if(propertyMap == null){
            return false;
        }
        // 表名 孪生体code+面code+属性code
        String tableName = getTableName();
        DateTime dateTime = new DateTime();
        StringBuilder columns = new StringBuilder();
        try {
            for(int size = list.size(), i = 0; i < size; i++){
                JSONObject jsonObject = list.get(i);

                String idKey = null;
                String idValue = null;
                if(jsonObject.has("idKey") && !jsonObject.isNull("idKey")){
                    idKey = jsonObject.getString("idKey");
                }
                if(jsonObject.has("idValue") && !jsonObject.isNull("idValue")){
                    idValue = jsonObject.getString("idValue");
                }
                // 列表值
                List<Object> values = new ArrayList<>();
                if(idKey != null && !idKey.isEmpty()){
                    if(idValue == null || idValue.isEmpty()){
                        throw new StatusCodeException(StatusCode.E_BAD_REQUEST, "idValue is null");
                    }
                    columns.append("UPDATE ").append(TABLE_SCHEMA).append(".").append(tableName).append(" SET ");
                }else{
                    columns.append("INSERT INTO ").append(TABLE_SCHEMA).append(".").append(tableName).append(" (ID, ABILITY_CODE, TWIN_CODE, ENTITY_CODE, CREATE_TIME, UPDATE_Time, ");
                    values = setDataValue(dateTime, storeInfo);
                }
                Iterator<String> propValues = jsonObject.keys();
                while(propValues.hasNext()){
                    String code = propValues.next();
                    if("idKey".equals(code) || "idValue".equals(code)){
                        continue;
                    }
                    IBasicType value = getPropertyValue(propertyMap, code, jsonObject.get(code));
                    if(value == null){
                        continue;
                    }
                    columns.append(code);
                    if(idKey != null && !idKey.isEmpty()){
                        columns.append(" = ?,");
                    }else {
                        // 字段列名
                        columns.append(",");
                    }
                    values.add(value.getValue());
                }
                if(idKey != null && !idKey.isEmpty()){
                    columns.append(" UPDATE_Time = ? WHERE "+idKey+" = ? ");
                    values.add(dateTime);
                    values.add(idValue);
                }else {
                    addSql(columns, values.size());
                }
                log.info("addData: {}", columns);
                // 添加数据
                KLJdbc.update(columns.toString(), values);
                columns.delete(0, columns.length());
            }
        }catch (Exception e){
            throw new StatusCodeException(StatusCode.E_BAD_REQUEST, "addData error: " + e);
        }
        return true;
    }

    @KLServiceDefinition(code = "dataAdd", name = "添加数据", description = "模型数据添加")
    @KLServiceResult(code = "result", name = "返回结果", description = "true: 成功，false: 失败", dataType = "BOOLEAN")
    public Boolean dataAdd(
            @KLServiceParameter(code = "dataJson", name = "数据", description = "需要添加的数据", dataType = "DATASET", extraInfos = {"isRequired:true"}) DataSet dataJson
            ) throws Exception {
        LocalStoreInfo storeInfo = ThreadLocalUtil.getLocalStoreInfo();
        if(storeInfo == null){
            throw new StatusCodeException(StatusCode.E_BAD_REQUEST, "dataAdd LocalStoreInfo is null");
        }
        Map<String, PropertyDefinition> propertyMap = getProperties();
        String tableName = getTableName();
        StringBuilder columns = new StringBuilder();
        DateTime dateTime = new DateTime();
        for(KVCollection row : dataJson.getData()){
            List<Object> values = setDataValue(dateTime, storeInfo);
            columns.append("INSERT INTO ").append(TABLE_SCHEMA).append(".").append(tableName).append(" (ID, ABILITY_CODE, TWIN_CODE, ENTITY_CODE, CREATE_TIME, UPDATE_Time, ");
            // 列名
            for(Map.Entry<String, IBasicType> entry : row.entrySet()){
                String code = entry.getKey().toUpperCase();
                if(propertyMap.get(code) == null){
                    continue;
                }
                columns.append(code).append(",");
                values.add(entry.getValue().getValue());
            }
            addSql(columns, values.size());
            log.info("dataAdd: {}", columns);
            // 添加数据
            KLJdbc.update(columns.toString(), values);
            columns.delete(0, columns.length());
        }
        return true;
    }

    public boolean dataTableDelete(String field, String value) throws Exception {
        LocalStoreInfo storeInfo = ThreadLocalUtil.getLocalStoreInfo();
        if(storeInfo == null){
            throw new StatusCodeException(StatusCode.E_BAD_REQUEST, "dataTableDelete LocalStoreInfo is null");
        }
        // 表名
        String tableName = getTableName();
        // 构建查询语句
        String sql = "delete from " + TABLE_SCHEMA + "." +  tableName + " where "+field+" = ?";
        return KLJdbc.update(KLJdbc.currentUse(), sql, value) > 0;
    }

    @KLServiceDefinition(code = "dataDelete", name = "数据删除", description = "数据删除")
    @KLServiceResult(code = "result", name = "返回结果", description = "true: 成功，false: 失败", dataType = "BOOLEAN")
    public boolean dataDelete(
            @KLServiceParameter(code = "whereData", name = "查询条件", description = "查询条件", dataType = "JSON", extraInfos = {"isRequired:true"}) JSONObject whereData
    ) throws Exception {
        LocalStoreInfo storeInfo = ThreadLocalUtil.getLocalStoreInfo();
        if(storeInfo == null){
            throw new StatusCodeException(StatusCode.E_BAD_REQUEST, "dataDelete LocalStoreInfo is null");
        }
        // 表名
        String tableName = getTableName();
        // 构建查询语句
        String sql = "delete from " + TABLE_SCHEMA + "." + tableName + " where ABILITY_CODE = ? and TWIN_CODE = ? and ENTITY_CODE = ? ";
        String whereStr = QueryConverter.convertToSqlWhereClause(whereData.toString(), false);
        if(StrUtil.isNotEmpty(whereStr)){
            sql += " and "+ whereStr;
        }
        log.info("dataQuery sql: {}", sql);
        // 构建查询参数
        List<Object> value = new ArrayList<>();
        value.add(storeInfo.getAbilityCode());
        value.add(storeInfo.getTwinCode());
        value.add(storeInfo.getEntityCode());
        List<Object> whereValue = QueryConverter.convertToSqlWhereValue(whereData.toString());
        if(whereValue != null && !whereValue.isEmpty()){
            value.addAll(whereValue);
        }
        String resultStr = value.stream().map(Object::toString).collect(Collectors.joining(", "));
        log.info("dataQuery value: {}", resultStr);
        return KLJdbc.update(sql, value) > 0;
    }

    /**
     * var params = {
     * 	whereData: {
     *         "filters": [
     *             {
     *                 "fieldName": "attr_name",
     *                 "type": "EQ",
     *                 "value": "小资"
     *             },
     *             {
     *                 "fieldName": "attr_age",
     *                 "type": "EQ",
     *                 "value": 20
     *             }
     *         ],
     *         "type": "AND"
     *     },
     * 	updateData: {
     *         "attr_age": 18
     *     }
     * };
     *
     */
    @KLServiceDefinition(code = "dataUpdate", name = "数据更新", description = "数据更新")
    @KLServiceResult(code = "result", name = "返回结果", description = "true: 成功，false: 失败", dataType = "BOOLEAN")
    public boolean dataUpdate(
            @KLServiceParameter(code = "whereData", name = "查询条件", description = "查询条件", dataType = "JSON", extraInfos = {"isRequired:true"}) JSONObject whereData,
            @KLServiceParameter(code = "updateData", name = "更新数据", description = "更新数据", dataType = "JSON", extraInfos = {"isRequired:true"}) JSONObject updateData
    ) throws Exception{
        LocalStoreInfo storeInfo = ThreadLocalUtil.getLocalStoreInfo();
        if(storeInfo == null){
            throw new StatusCodeException(StatusCode.E_BAD_REQUEST, "dataUpdate LocalStoreInfo is null");
        }

        String tableName = getTableName();
        List<Object> value = new ArrayList<>();
        // 更新数据
        StringBuilder updateSql = new StringBuilder("update " + TABLE_SCHEMA + "." + tableName + " set ");
        for(String entry : updateData.keySet()){
            updateSql.append(entry).append(" = ?,");
            value.add(updateData.get(entry));
        }
        updateSql.deleteCharAt(updateSql.length() - 1);
        // 更新条件
        value.add(storeInfo.getAbilityCode());
        value.add(storeInfo.getTwinCode());
        value.add(storeInfo.getEntityCode());
        updateSql.append(" where ABILITY_CODE = ? and TWIN_CODE = ? and ENTITY_CODE = ? ");
        String whereStr = QueryConverter.convertToSqlWhereClause(whereData.toString(), false);
        if(StrUtil.isNotEmpty(whereStr)){
            updateSql.append(" and ").append(whereStr);
        }
        List<Object> whereValue = QueryConverter.convertToSqlWhereValue(whereData.toString());
        if(whereValue != null && !whereValue.isEmpty()){
            value.addAll(whereValue);
        }
        log.info("dataUpdate sql: {}", updateSql);
        return KLJdbc.update(updateSql.toString(), value) > 0;
    }

    public JSONObject dataQuery(Integer pageNumber, Integer pageSize, JSONObject whereData) throws StatusCodeException {
        return dataQueryList(pageNumber, pageSize, whereData, null);
    }

    /**
     * 数据查询
     * @param pageNumber
     * @param pageSize
     * @param whereData
     * @return
     * @throws StatusCodeException
     */
    public JSONObject dataQueryList(Integer pageNumber, Integer pageSize, JSONObject whereData, String fields) throws StatusCodeException {
        DataTable dataTable = pDataQuery(pageNumber, pageSize, fields, whereData);
        if(dataTable == null || dataTable.getTotal() == 0){
            return null;
        }
        long totalPage = BigDecimal.valueOf(dataTable.getTotal()).divide(BigDecimal.valueOf(pageSize), RoundingMode.UP).longValue();
        JSONArray jsonArray = new JSONArray();
        for (Map<String, Object> dataMap : dataTable.getResult()) {
            JSONObject jsonObject = new JSONObject(dataMap);
            jsonArray.put(jsonObject);
        }
        JSONObject result = new JSONObject();
        result.put("pageNumber", pageNumber);
        result.put("pageSize", pageSize);
        result.put("totalPage", totalPage);
        result.put("total", dataTable.getTotal());
        result.put("result", jsonArray);
        result.put("digitalTwinPropertyName", getDigitalTwinPropertyName());
        result.put("digitalTwinPropertyId", getDigitalTwinPropertyId());
        result.put("code", getCode());
        return result;
    }

    @Data
    public static class DataTable{
        private int total = 0;
        private List<Map<String, Object>> result;
    }

    /**
     *      {
     *         "filters": [
     *             {
     *                 "fieldName": "attr_name",
     *                 "type": "EQ",
     *                 "value": "小小"
     *             },
     *             {
     *                 "fieldName": "attr_age",
     *                 "type": "EQ",
     *                 "value": 27
     *             }
     *         ],
     *         "type": "AND"
     *     }
     */
    public DataTable pDataQuery(Integer pageNumber, Integer pageSize, String fields, JSONObject whereData) throws StatusCodeException {
        LocalStoreInfo storeInfo = ThreadLocalUtil.getLocalStoreInfo();
        if(storeInfo == null){
            throw new StatusCodeException(StatusCode.E_BAD_REQUEST, "pDataQuery LocalStoreInfo is null");
        }
        if(pageSize == null){
            pageSize = 20;
        }

        if(pageNumber == null){
            pageNumber = 0;
        }else if(pageNumber > 0){
            pageNumber = (pageNumber - 1) * pageSize;
        }

        // 表名
        String tableName = getTableName();
        // 查询列名
        String field = " * ";
        if(fields != null && !fields.isEmpty()){
            field = fields;
        }
        // 构建查询语句
        String whereStr = null;
        List<Object> whereValue = null;
        String sql = "select "+field+" from " + TABLE_SCHEMA + "." +  tableName + " where ABILITY_CODE = ? and TWIN_CODE = ? and ENTITY_CODE = ? ";
        if(whereData != null){
            whereStr = QueryConverter.convertToSqlWhereClause(whereData.toString(), false);
            if(StrUtil.isNotEmpty(whereStr)){
                sql += " and "+ whereStr;
            }
            whereValue = QueryConverter.convertToSqlWhereValue(whereData.toString());
        }
        sql += " order by CREATE_TIME desc limit ? , ? ";
        log.info("dataQuery sql: {}", sql);
        // 构建查询参数
        List<Object> values = new ArrayList<>();
        values.add(storeInfo.getAbilityCode());
        values.add(storeInfo.getTwinCode());
        values.add(storeInfo.getEntityCode());
        if(whereValue != null && !whereValue.isEmpty()){
            values.addAll(whereValue);
        }
        values.add(pageNumber);values.add(pageSize);

        String resultStr = values.stream().map(Object::toString).collect(Collectors.joining(", "));
        log.info("dataQuery value: {}", resultStr);

        List<Map<String, Object>> result = KLJdbc.query(sql, ResultSetHandler.mapListHandler(), values);
        if(result.isEmpty()){
            return null;
        }

        DataTable dataTable = new DataTable();
        dataTable.setResult(result);

        String countSql = "select count(*) as count from " + TABLE_SCHEMA + "." + tableName + " where ABILITY_CODE = ? and TWIN_CODE = ? and ENTITY_CODE = ? ";
        if(StrUtil.isNotEmpty(whereStr)){
            countSql += " and "+ whereStr;
        }
        log.info("dataQuery countSql: {}", countSql);
        // 查询总数，需要删除分页参数
        values.remove(values.size() - 1);values.remove(values.size() - 1);

        resultStr = values.stream().map(Object::toString).collect(Collectors.joining(", "));
        log.info("dataQuery countValue: {}", resultStr);
        Map<String, Object> countMap = KLJdbc.queryForMap(KLJdbc.currentUse(), countSql, values);
        if(!countMap.isEmpty() && Integer.parseInt(countMap.get("COUNT").toString()) > 0) {
            dataTable.setTotal(Integer.parseInt(countMap.get("COUNT").toString()));
        }
        return dataTable;
    }

    @KLServiceDefinition(code = "dataQuery", name = "数据查询", description = "数据查询")
    @KLServiceResult(code = "result", name = "返回结果", description = "List<Map<列名, 值>>", dataType = "JSON")
    public JSONObject dataQuery(
            @KLServiceParameter(code = "pageNumber", name = "页数", description = "table page number，default 1.", dataType = "INT", extraInfos = {"defaultValue:0", "isRequired:true"}) Integer pageNumber,
            @KLServiceParameter(code = "pageSize", name = "当前多少页", description = "pagination size，default 500. max size is 10000.", dataType = "INT", extraInfos = {"defaultValue:500", "isRequired:true"}) Integer pageSize,
            @KLServiceParameter(code = "columns", name = "查询列名", description = "select columns ; All columns default null", dataType = "STRING") String fields,
            @KLServiceParameter(code = "whereData", name = "查询条件", description = "查询条件", dataType = "JSON", extraInfos = {"isRequired:true"}) JSONObject whereData
    ) throws Exception {
        return dataQueryList(pageNumber, pageSize, whereData, fields);
    }

    public JSONObject dataDetails(String id) throws Exception {
        LocalStoreInfo storeInfo = ThreadLocalUtil.getLocalStoreInfo();
        if(storeInfo == null){
            throw new StatusCodeException(StatusCode.E_BAD_REQUEST, "dataDetails LocalStoreInfo is null");
        }
        // 表名
        String tableName = getTableName();
        // 构建查询语句
        String sql = "select * from " + TABLE_SCHEMA + "." + tableName + " where id = ?";
        List<Map<String, Object>> result = KLJdbc.query(sql, ResultSetHandler.mapListHandler(), id);
        if(result.isEmpty()){
            return null;
        }
        return new JSONObject(result.get(0));
    }

    public JSONObject dataDetails(String field, String value) throws Exception {
        LocalStoreInfo storeInfo = ThreadLocalUtil.getLocalStoreInfo();
        if(storeInfo == null){
            throw new StatusCodeException(StatusCode.E_BAD_REQUEST, "dataDetails LocalStoreInfo is null");
        }
        // 表名
        String tableName = getTableName();
        // 构建查询语句
        String sql = "select * from " + TABLE_SCHEMA + "." + tableName + " where "+field+" = ?";
        List<Map<String, Object>> result = KLJdbc.query(sql, ResultSetHandler.mapListHandler(), value);
        if(result.isEmpty()){
            return null;
        }
        return new JSONObject(result.get(0));
    }

    public void deleteTable(){
        // 表名
        String tableName = getTableName();
        // 删除表数据
        String deleteSql = "DELETE FROM " + TABLE_SCHEMA + "." + tableName;
        KLJdbc.update(deleteSql);

        // 删除表结构
        String dropSql = "DROP TABLE IF EXISTS " + TABLE_SCHEMA + "." + tableName;
        KLJdbc.update(dropSql);

        tableInfoMapper.deleteByTableName(tableName);
    }

    public void deleteTableByEntityCode(String abilityCode, String twinCode, String entityCode){
        // 表名
        String tableName = getTableName();
        // 删除表数据
        String deleteSql = "DELETE FROM " + TABLE_SCHEMA + "." + tableName + " where ABILITY_CODE = ? and TWIN_CODE = ? and ENTITY_CODE = ? ";
        KLJdbc.update(KLJdbc.currentUse(), deleteSql, Arrays.asList(abilityCode, twinCode, entityCode));
    }
}
