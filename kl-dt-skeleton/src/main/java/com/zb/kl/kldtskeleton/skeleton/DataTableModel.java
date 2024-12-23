package com.zb.kl.kldtskeleton.skeleton;

import com.zb.kl.kldtcommons.common.exceptions.StatusCode;
import com.zb.kl.kldtcommons.common.exceptions.StatusCodeException;
import com.zb.kl.kldtcommons.entity.dto.DataBaseTableInfo;
import com.zb.kl.kldtcommons.jdbckl.KLJdbc;
import com.zb.kl.kldtcommons.jdbckl.handler.ResultSetHandler;
import com.zb.kl.kldtmetadata.metadata.*;
import com.zb.kl.kldtmetadata.metadata.annotations.KLAspectModel;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceParameter;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceResult;
import com.zb.kl.kldtmetadata.types.BaseObject;
import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtmetadata.types.DataType;
import com.zb.kl.kldtmetadata.types.ModelType;
import com.zb.kl.kldtmetadata.types.basictypes.IBasicType;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.kldtmetadata.utils.EntityUtilities;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;

import java.lang.reflect.Array;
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
@KLAspectModel(name = "DataTableModel")
public class DataTableModel extends BaseAspectModel {

    private static final String TABLE_SCHEMA = "BUILDER";

    private static final List<String> default_columns = List.of("_KEY","_VAL","ID","ABILITY_CODE","TWIN_CODE","CREATE_TIME","UPDATE_TIME");

    public DataTableDefinition getDataTableDefinition() {
        return (DataTableDefinition) getBaseModelDef();
    }

    @Override
    public void initializeEntity() {
        initializeProperties();
        initializeServiceHandlers();
        createTable();
    }

    public void createTable(){
        DataTableDefinition def = getDataTableDefinition();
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

        Map<String, PropertyDefinition> propertyMap = properties.stream().collect(Collectors.toMap(BaseObject::getCode, Function.identity()));

        String tableSql = "SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_SCHEMA = ? AND TABLE_NAME = ?";
        Map<String, Object> map = KLJdbc.queryForMap(KLJdbc.currentUse(), tableSql, TABLE_SCHEMA, tableName);
        // 判断表是否存在，如果存在，判断列是否相同
        if(!map.isEmpty() && Integer.parseInt(map.get("COUNT(*)").toString()) > 0){
            // 如果表已存在，判断列是否相同
            tableSql = "SELECT COLUMN_NAME, COLUMN_TYPE FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = ? AND TABLE_NAME = ?";
            // 获取表列名
            List<Object[]> array = KLJdbc.query(KLJdbc.currentUse(), tableSql, ResultSetHandler.arrayListHandler(), TABLE_SCHEMA, tableName);
            // 获取表列名 obj -> string
            Map<String, DataBaseTableInfo> tableInfoMap = array.stream()
                    .collect(Collectors.toMap(
                            column -> column[0].toString(),
                            column -> new DataBaseTableInfo(column[0].toString(), column[1].toString())
                    ));
            tableInfoMap.remove("_KEY");tableInfoMap.remove("_VAL");
            // 属性定义集合
            Set<String> propertySet = propertyMap.keySet();
            // 表列名集合
            Set<String> columnSet = tableInfoMap.keySet();

            // 数据库有，但属性中没有 ---> 删除
            List<String> discard = new ArrayList<>(columnSet);
            discard.removeAll(propertySet);
            // 删除数据库多余列
            for(String columnName : discard){
                String dropColumnSql = "ALTER TABLE " + tableName + " DROP COLUMN " + columnName;
                KLJdbc.update(dropColumnSql);
            }
            // 数据库中没有，但属性中有 ---> 添加
            // 从codeSet移除columnSet 交集 数据
            List<String> add = new ArrayList<>(propertySet);
            add.removeAll(columnSet);
            for(String columnName : add){
                String addColumnSql = "ALTER TABLE " + tableName + " ADD COLUMN " + columnName; // " VARCHAR(255) DEFAULT '' NOT NULL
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
                String length = "";
                if("VARCHAR".equals(JdbcType)){
                    length = "(255)";
                }
                addColumnSql += " " + JdbcType + " "+ length;
                KLJdbc.update(addColumnSql);
            }
            // 属性与表列名相同，但数据类型不同 ---> 修改
            for(String propertyCode : propertySet){
                PropertyDefinition proDef = propertyMap.get(propertyCode);
                DataBaseTableInfo dbTableInfo = tableInfoMap.get(propertyCode);
                if(dbTableInfo == null){
                    continue;
                }
                int dbType = DataType.getType(dbTableInfo.getColumnType());
                DataType dataType = DataType.lookup(proDef.getDataType());
                if(dataType == null){
                    log.error("DataType：{} is null, propertyName: {}", proDef.getDataType(), propertyCode);
                    continue;
                }
                if(DataType.toJdbcType(dataType) == dbType){
                    continue;
                }
                // 添加新列
                String updateSql = "ALTER TABLE " + tableName + " ADD COLUMN "+ proDef.getCode() +"_copy "+DataType.toJdbcTypeName(dataType);
                String JdbcType = DataType.toJdbcTypeName(dataType);
                if(JdbcType == null){
                    log.error("JdbcType is null, propertyName: {}", propertyCode);
                    continue;
                }
                String length = "";
                if("VARCHAR".equals(JdbcType)){
                    length = "(255)";
                }
                updateSql += length;
                KLJdbc.update(updateSql);
                // 把数据复制到新列  CAST(AGE AS BIGINT)
                updateSql = "UPDATE " + tableName + " SET " + proDef.getCode() + "_copy = " + proDef.getCode();
                KLJdbc.update(updateSql);
                // 删除旧列
                updateSql = "ALTER TABLE " + tableName + " DROP COLUMN " + proDef.getCode();
                KLJdbc.update(updateSql);

                // 添加原来新列
                updateSql = "ALTER TABLE " + tableName + " ADD COLUMN "+ proDef.getCode() +" "+DataType.toJdbcTypeName(dataType) + length;
                KLJdbc.update(updateSql);
                // 把数据复制到新列
                updateSql = "UPDATE " + tableName + " SET " + proDef.getCode() + " = " + proDef.getCode() + "_copy";
                KLJdbc.update(updateSql);
                // 删除copy列
                updateSql = "ALTER TABLE " + tableName + " DROP COLUMN " + proDef.getCode() + "_copy";
                KLJdbc.update(updateSql);
            }
            return;
        }
        StringBuilder sql = new StringBuilder("create table " + tableName + "( ");
        sql.append("ID VARCHAR(255) DEFAULT '' NOT NULL, ");
        sql.append("ABILITY_CODE VARCHAR(255) DEFAULT '' NOT NULL, ");
        sql.append("TWIN_CODE VARCHAR(255) DEFAULT '' NOT NULL, ");
        for(PropertyDefinition property : properties){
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
            sql.append(property.getCode()).append(" ").append(DataType.toJdbcTypeName(dy)).append(" ");
            String defaultBlank = " , ";
            if("VARCHAR".equals(jdbcType)){
                sql.append("(").append(255).append(") DEFAULT '' ");
            }
            sql.append(defaultBlank);
        }
        sql.append("CREATE_TIME TIMESTAMP, UPDATE_TIME TIMESTAMP, ");
        sql.append("CONSTRAINT ID PRIMARY KEY (ID) ");
        sql.append(")");
        log.info("Create table sql: {}", sql);
        KLJdbc.update(sql.toString());
    }

    public String getTableName(){
        // 表名 孪生体code+面code+属性code
        return this.getDigitalTwin().getCode() + "_" + getDigitalTwinPropertyName()+"_"+this.getCode();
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
        return ModelType.DataTableModel;
    }

    @Override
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
    public static DataTableModel fromDocument(DataTableDefinition definition) throws Exception {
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
    private static DataTableModel createDataTableModelInstance(DataTableDefinition document) throws Exception {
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
    private static Class<? extends BaseAspectModel> getSkeletonClass(DataTableDefinition document) throws ClassNotFoundException {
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
        return getSkeletonClass((DataTableDefinition) baseModelDefinition);
    }


    @KLServiceDefinition(code = "dataAdd", name = "添加数据", description = "模型数据添加")
    @KLServiceResult(code = "result", name = "返回结果", description = "true: 成功，false: 失败", dataType = "BOOLEAN")
    public Boolean GetStringPropertyValue(
            @KLServiceParameter(code = "abilityCode", name = "能力code", description = "能力中心code", dataType = "STRING", extraInfos = {"isRequired:true"}) String abilityCode,
            @KLServiceParameter(code = "twinCode", name = "孪生体code", description = "孪生体code", dataType = "STRING", extraInfos = {"isRequired:true"}) String twinCode,
            @KLServiceParameter(code = "dataJson", name = "数据", description = "需要添加的数据", dataType = "STRING", extraInfos = {"isRequired:true"}) String dataJson
            ) throws Exception {
        DataSet dataSet = DataSet.fromJSON(new JSONObject(dataJson));
        if(dataSet.getData().getLength() <= 0){
            throw new StatusCodeException(StatusCode.E_BAD_REQUEST, "DataSet is empty");
        }
        String tableName = getTableName();
        StringBuilder sb = new StringBuilder();
        for(KVCollection row : dataSet.getData()){
            List<Object> value = new ArrayList<>(row.size());
            sb.append("INSERT INTO ").append(tableName).append(" ( ");
            // 列名
            for(Map.Entry<String, IBasicType> entry : row.entrySet()){
                sb.append(entry.getKey()).append(",");
                value.add(entry.getValue().getValue());
            }
            sb.deleteCharAt(sb.length() - 1);
            sb.append(" ) VALUES ( ");
            // 占位符
            sb.append("?,".repeat(value.size()));
            sb.deleteCharAt(sb.length() - 1);
            sb.append(" )");
            // 添加数据
            KLJdbc.update(sb.toString(), value);
        }
        return true;
    }

}
