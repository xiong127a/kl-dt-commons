package com.zb.kl.kldtconnector.mysql;

import cn.hutool.core.date.DateTime;
import com.alibaba.fastjson.JSON;
import com.zb.kl.kldtmetadata.metadata.annotations.KLDigitalSystem;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceParameter;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceResult;
import com.zb.kl.kldtmetadata.types.CategoryType;
import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.kldtskeleton.digital_system.checker.DigitalSystemCheckerProvider;
import com.zb.kl.kldtskeleton.digital_system.checker.MysqlDigitalSystemChecker;
import com.zb.kl.kldtskeleton.digital_system.definition.DigitalSystem;
import com.zb.kl.kldtskeleton.digital_system.digital_system.database.DatabaseDigitalSystemConnParam;
import com.zb.kl.kldtskeleton.digital_system.digital_system.database.DatabaseServer;
import com.zb.kl.kldtskeleton.entity.DtEvent;
import com.zb.kl.kldtskeleton.eventrouting.EventRouter;
import com.zb.kl.kldtskeleton.utils.ThreadLocalUtil;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.json.JSONObject;

import java.util.List;

/**
 * Mysql数字系统
 *
 * @author qianyue ❤ qingyun
 * @since 2024-05-20
 */
@KLDigitalSystem(code = "MYSQL")
public class MysqlDigitalSystem extends DigitalSystem<DatabaseDigitalSystemConnParam> {

    private static final Log logger = LogFactory.getLog(MysqlDigitalSystem.class);

    private DatabaseServer databaseServer;

    @Override
    public void init(DatabaseDigitalSystemConnParam connParam) {

        this.setConnParam(connParam);

        connParam.init();

        this.databaseServer = new MysqlDatabaseServer(connParam);
    }

    @Override
    public boolean checkConnected() {
        MysqlDigitalSystemChecker checker = (MysqlDigitalSystemChecker) DigitalSystemCheckerProvider.getDigitalSystemChecker(this.getDbType());
        return checker.checkConnect(this.getConnParam());
    }

    @KLServiceDefinition(code = "select", name = "select", description = "查询数据列表")
    @KLServiceResult(code = "result", name = "result", dataType = "DataSet")
    public DataSet select(@KLServiceParameter(code = "database", name = "database", dataType = "STRING", extraInfos = {"isRequired: true"}) String database,
                          @KLServiceParameter(code = "tableName", name = "tableName", dataType = "STRING", extraInfos = {"isRequired: true"}) String tableName,
                          @KLServiceParameter(code = "condition", name = "condition", dataType = "ARRAY", extraInfos = {"isRequired: false"},
                                  description = "[{\"column\": \"column1\"; \"value\": \"%value1%\"; \"type\": 1,\"condition\": \"like\"}]")
                          List<JSONObject> condition) throws Exception {

        if (!this.checkParams(database, tableName)) {
            throw new RuntimeException("Parameter database or tableName cannot be empty!");
        }

        return this.databaseServer.select(database, tableName, this.jsonArrayToListMap(condition));
    }

    @KLServiceDefinition(code = "selectPage", name = "selectPage", description = "分页查询数据列表")
    @KLServiceResult(code = "result", name = "result", dataType = "DataSet")
    public DataSet selectPage(@KLServiceParameter(code = "database", name = "database", dataType = "STRING", extraInfos = {"isRequired: true"}) String database,
                              @KLServiceParameter(code = "tableName", name = "tableName", dataType = "STRING", extraInfos = {"isRequired: true"}) String tableName,
                              @KLServiceParameter(code = "currentPage", name = "currentPage", dataType = "LONG", extraInfos = {"isRequired: true"}) long currentPage,
                              @KLServiceParameter(code = "pageSize", name = "pageSize", dataType = "LONG", extraInfos = {"isRequired: true"}) long pageSize,
                              @KLServiceParameter(code = "condition", name = "condition", dataType = "JSON", extraInfos = {"isRequired: false"},
                                      description = "[{\"column\": \"column1\"; \"value\": \"%value1%\"; \"type\": 1,\"condition\": \"like\"}]")
                              List<JSONObject> condition) throws Exception {

        if (!this.checkParams(database, tableName)) {
            throw new RuntimeException("Parameter database or tableName cannot be empty!");
        }

        return this.databaseServer.selectPage(database, tableName, currentPage, pageSize, this.jsonArrayToListMap(condition));
    }

    @KLServiceDefinition(code = "selectSpecialColumn", name = "selectSpecialColumn", description = "查询数据列表 指定列")
    @KLServiceResult(code = "result", name = "result", dataType = "DataSet")
    public DataSet selectSpecialColumn(@KLServiceParameter(code = "database", name = "database", dataType = "STRING", extraInfos = {"isRequired: true"}) String database,
                                       @KLServiceParameter(code = "tableName", name = "tableName", dataType = "STRING", extraInfos = {"isRequired: true"}) String tableName,
                                       @KLServiceParameter(code = "columns", name = "columns", dataType = "STRING", extraInfos = {"isRequired: true"}) String columns,
                                       @KLServiceParameter(code = "condition", name = "condition", dataType = "JSON", extraInfos = {"isRequired: false"},
                                               description = "[{\"column\": \"column1\"; \"value\": \"%value1%\"; \"type\": 1,\"condition\": \"like\"}]")
                                       List<JSONObject> condition) throws Exception {

        if (!this.checkParams(database, tableName, columns)) {
            throw new RuntimeException("Parameter database or tableName or columns cannot be empty!");
        }

        return this.databaseServer.selectSpecialColumn(database, tableName, columns, this.jsonArrayToListMap(condition));
    }

    @KLServiceDefinition(code = "selectPageSpecialColumn", name = "selectPageSpecialColumn", description = "分页查询数据列表 指定列")
    @KLServiceResult(code = "result", name = "result", dataType = "DataSet")
    public DataSet selectPageSpecialColumn(@KLServiceParameter(code = "database", name = "database", dataType = "STRING", extraInfos = {"isRequired: true"}) String database,
                                           @KLServiceParameter(code = "tableName", name = "tableName", dataType = "STRING", extraInfos = {"isRequired: true"}) String tableName,
                                           @KLServiceParameter(code = "columns", name = "columns", dataType = "STRING", extraInfos = {"isRequired: true"}) String columns,
                                           @KLServiceParameter(code = "currentPage", name = "currentPage", dataType = "LONG", extraInfos = {"isRequired: true"}) long currentPage,
                                           @KLServiceParameter(code = "pageSize", name = "pageSize", dataType = "LONG", extraInfos = {"isRequired: true"}) long pageSize,
                                           @KLServiceParameter(code = "condition", name = "condition", dataType = "JSON", extraInfos = {"isRequired: false"},
                                                   description = "[{\"column\": \"column1\"; \"value\": \"%value1%\"; \"type\": 1,\"condition\": \"like\"}]")
                                           List<JSONObject> condition) throws Exception {

        if (!this.checkParams(database, tableName, columns)) {
            throw new RuntimeException("Parameter database or tableName or columns cannot be empty!");
        }

        return this.databaseServer.selectPageSpecialColumn(database, tableName, columns, currentPage, pageSize,
                this.jsonArrayToListMap(condition));
    }

    @KLServiceDefinition(code = "selectBySql", name = "selectBySql", description = "查询数据列表 根据 sql")
    @KLServiceResult(code = "result", name = "result", dataType = "DataSet")
    public DataSet selectBySql(@KLServiceParameter(code = "database", name = "database", dataType = "STRING", extraInfos = {"isRequired: true"}) String database,
                               @KLServiceParameter(code = "sql", name = "sql", dataType = "STRING", extraInfos = {"isRequired: true"}) String sql) throws Exception {

        if (!this.checkParams(database, sql)) {
            throw new RuntimeException("Parameter database or sql cannot be empty!");
        }

        return this.databaseServer.selectBySql(database, sql);
    }

    @KLServiceDefinition(code = "selectPageBySql", name = "selectPageBySql", description = "分页查询数据列表 根据 sql")
    @KLServiceResult(code = "result", name = "result", dataType = "DataSet")
    public DataSet selectPageBySql(@KLServiceParameter(code = "database", name = "database", dataType = "STRING", extraInfos = {"isRequired: true"}) String database,
                                   @KLServiceParameter(code = "sql", name = "sql", dataType = "STRING", extraInfos = {"isRequired: true"}) String sql,
                                   @KLServiceParameter(code = "currentPage", name = "currentPage", dataType = "LONG", extraInfos = {"isRequired: true"}) long currentPage,
                                   @KLServiceParameter(code = "pageSize", name = "pageSize", dataType = "LONG", extraInfos = {"isRequired: true"}) long pageSize) throws Exception {

        if (!this.checkParams(database, sql)) {
            throw new RuntimeException("Parameter database or sql cannot be empty!");
        }

        return this.databaseServer.selectPageBySql(database, sql, currentPage, pageSize);
    }

    /**
     * 发送事件(不带事件code)
     *
     * @param dataSet
     * @throws Exception
     */
    @KLServiceDefinition(code = "fireEventNoEventCode", name = "发送事件(不带事件code)", description = "发送事件(不带事件code)", category = CategoryType.EVENT)
    @KLServiceResult(code = "result", name = "结果", description = "结果", dataType = "NOTHING")
    @Override
    public void fireEventNoEventCode(
            @KLServiceParameter(code = "dataSet", name = "事件数据", description = "事件数据", dataType = "DATASET", extraInfos = {"isRequired:true"}) DataSet dataSet
    ) throws Exception {
        String entityCode = null;
        KVCollection firstRow = dataSet.getFirstRow();
        if (!firstRow.isEmpty() && firstRow.containsKey("entityCode")) {
            //兼容实体生命周期事件，entityCode不能从线程中获取
            entityCode = firstRow.getStringValue("entityCode");
        }

        DtEvent dtEvent = DtEvent.builder()
                .abilityCode(ThreadLocalUtil.getAbilityCode())
                .triggerCode(getCode())
                .triggerEntityCode(entityCode != null ? entityCode : ThreadLocalUtil.getEntityCode())
                .eventCode(null)
                .sessionId(ThreadLocalUtil.getSessionId())
                .eventTime(DateTime.now())
                .eventData(dataSet)
                .sourceEntityCode(entityCode != null ? entityCode : ThreadLocalUtil.getEntityCode())
                .sourceType(getModelType())
                .build();
        String cacheKey = EventRouter.getInstance().getMatchTree().cacheKeyCreate(null, getCode(), null);
        EventRouter.getInstance().sendEvent(cacheKey, dtEvent);
    }
}
