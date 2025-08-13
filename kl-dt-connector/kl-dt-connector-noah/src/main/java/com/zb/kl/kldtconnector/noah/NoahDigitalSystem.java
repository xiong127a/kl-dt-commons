package com.zb.kl.kldtconnector.noah;

import cn.hutool.core.date.DateTime;
import com.alibaba.fastjson.JSON;
import com.zb.kl.kldtcommons.utils.HttpClient;
import com.zb.kl.kldtconnector.noah.adapter.FlightPathAdapter;
import com.zb.kl.kldtconnector.noah.adapter.FlightPlanAdapter;
import com.zb.kl.kldtconnector.noah.adapter.impl.BaseAdapter;
import com.zb.kl.kldtconnector.noah.adapter.impl.FlightPathAdapterImpl;
import com.zb.kl.kldtconnector.noah.adapter.impl.FlightPlanAdapterImpl;
import com.zb.kl.kldtmetadata.metadata.DataSchemaDefinition;
import com.zb.kl.kldtmetadata.metadata.FieldDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.*;
import com.zb.kl.kldtmetadata.types.*;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.kldtmetadata.types.collections.KVCollectionList;
import com.zb.kl.kldtskeleton.digital_system.checker.DigitalSystemCheckerProvider;
import com.zb.kl.kldtskeleton.digital_system.checker.NoahDigitalSystemChecker;
import com.zb.kl.kldtskeleton.digital_system.definition.AbstractDigitalSystemAdapterProvider;
import com.zb.kl.kldtskeleton.digital_system.definition.DigitalSystem;
import com.zb.kl.kldtskeleton.digital_system.definition.DigitalSystemAdapter;
import com.zb.kl.kldtskeleton.entity.DtEvent;
import com.zb.kl.kldtskeleton.eventrouting.EventRouter;
import com.zb.kl.kldtskeleton.utils.ThreadLocalUtil;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * @author: guo hao
 * @date: 2024/2/26 14:53
 * @description: noah digital system instance
 */
@KLEventDefinitions(events = {
        @KLEventDefinition(
                code = "FlightPathDataEvent",
                name = "FlightPathDataEvent",
                description = "Flight path data event",
                category = EventCategory.EVENT, originType = OriginType.UserDef, eventType = EventType.UNKNOWN,
                fields = {
                        @KLFieldDefinition(
                                code = "flightId",
                                name = "flightId",
                                description = "Flight id, entity Unique identifier",
                                dataType = "STRING",
                                ordinal = 0
                        ),
                        @KLFieldDefinition(
                                code = "longitude",
                                name = "longitude",
                                description = "longitude",
                                dataType = "DOUBLE",
                                ordinal = 1
                        ),
                        @KLFieldDefinition(
                                code = "latitude",
                                name = "latitude",
                                description = "latitude",
                                dataType = "DOUBLE",
                                ordinal = 2
                        ),
                        @KLFieldDefinition(
                                code = "height",
                                name = "height",
                                description = "height",
                                dataType = "DOUBLE",
                                ordinal = 3
                        )
                }
        ),
        @KLEventDefinition(
                code = "FlightPlanDataEvent",
                name = "FlightPlanDataEvent",
                description = "Flight plan data event.",
                category = EventCategory.EVENT, originType = OriginType.Builtin, eventType = EventType.UNKNOWN
        )
})
@KLDigitalSystem(code = "NOAH")
public class NoahDigitalSystem extends AbstractDigitalSystemAdapterProvider<NoahDigitalSystemConnParam> {

    private static final Log logger = LogFactory.getLog(NoahDigitalSystem.class);

    private static final ReadWriteLock LOCK = new ReentrantReadWriteLock();

    private static final String FLIGHT_PLAN_PAGE = "/ds-server/noah-ds-api/kldttest";

    @Override
    public void init(NoahDigitalSystemConnParam connParam) {

        this.setConnParam(connParam);

        connParam.init();

        this.adaptersClazzMap.put(FlightPlanAdapter.class, FlightPlanAdapterImpl.class);
        this.adaptersClazzMap.put(FlightPathAdapter.class, FlightPathAdapterImpl.class);
//        this.addAdapter(FlightPlanAdapter.class, new FlightPlanAdapterImpl(this.getConnParam()));
//        this.addAdapter(FlightPathAdapter.class, new FlightPathAdapterImpl(this.getConnParam()));
    }

    @Override
    public boolean checkConnected() {
        NoahDigitalSystemChecker checker = (NoahDigitalSystemChecker) DigitalSystemCheckerProvider.getDigitalSystemChecker(this.getDbType());
        return checker.checkConnect(this.getConnParam());
    }


    @Override
    public DigitalSystemAdapter getAdapterInstance(Class<? extends DigitalSystemAdapter> adapterClazz, String abilityId, String digitalTwinId, String propertyId, DigitalSystem digitalSystem) throws Exception {
        LOCK.readLock().lock();

        String adapterImplKey = generateAdapterImplKey(abilityId, digitalTwinId, propertyId, adapterClazz);
        DigitalSystemAdapter adapter = listAllAdapter().get(adapterImplKey);
        if (null == adapter) {
            LOCK.readLock().unlock();
            LOCK.writeLock().lock();
            try {
                adapter = listAllAdapter().get(adapterImplKey);
                if (null == adapter) {

                    Class<? extends DigitalSystemAdapter> implClazz = adaptersClazzMap.get(adapterClazz);
                    if (null != implClazz) {
                        adapter = implClazz.newInstance();
                        adapter.init(getConnParam(), abilityId, digitalTwinId, propertyId, digitalSystem);

                        addAdapter(abilityId, digitalTwinId, propertyId, adapterClazz, adapter);
                    }
                }

                LOCK.readLock().lock();
            } finally {
                LOCK.writeLock().unlock();
            }
        }

        try {
            if (null != adapter) {
                return adapter;
            }

            throw new RuntimeException("No adapter for clazz " + adapterClazz);
        } finally {
            LOCK.readLock().unlock();
        }
    }

    @KLServiceDefinition(code = "pageServiceRecords", name = "pageServiceRecords", description = "Paging for records.")
    @KLServiceResult(code = "result", name = "result", description = "Resultant data", dataType = "DATASET")
    public DataSet pageServiceRecords(
            @KLServiceParameter(code = "params", name = "params", description = "JSON content. eg. {\"serviceId\":1,\"current\":1,\"size\":10}", dataType = "JSON", extraInfos = {"isRequired:true"}) JSONObject params) {
        logger.info("enter NoahDigitalSystem.pageServiceRecords() params = " + params.toString());
        DigitalSystemAdapter adapter = this.getDigitalSystemAdapter(FlightPlanAdapter.class);
        NoahDigitalSystemConnParam connParam = getConnParam();
        HttpClient httpclient = ((BaseAdapter) adapter).initHttpClient(connParam);
        String url = connParam.getCustomParams().getUrl() + FLIGHT_PLAN_PAGE;
        Map<String, Object> param = new HashMap<>();
        param.put("current", params.getInt("current"));
        param.put("size", params.getInt("size"));
        String resultStr = httpclient.postJSON(url, param);
        JSONObject resultObj = new JSONObject(resultStr);
        int code = resultObj.getInt("code");
        DataSet dataSet = new DataSet(convertToDataSchema());
        if (code == 200) {
            JSONArray dataArr = resultObj.getJSONArray("data");
            return convertToDataSet(dataSet, dataArr);
        }
        return dataSet;
    }

    @KLServiceDefinition(code = "getServiceRequest", name = "getServiceRequest", description = "Gets the service request parameter format.")
    @KLServiceResult(code = "result", name = "result", description = "Resultant data", dataType = "DATASET")
    public DataSet getServiceRequest(
            @KLServiceParameter(code = "serviceId", name = "serviceId", description = "Service id.", dataType = "INT", extraInfos = {"isRequired:true"}) int serviceId) {
        return null;
    }

    @KLServiceDefinition(code = "getServiceResponse", name = "getServiceResponse", description = "Gets the service response metadata.")
    @KLServiceResult(code = "result", name = "result", description = "Resultant data", dataType = "DATASET")
    public DataSet getServiceResponse(
            @KLServiceParameter(code = "serviceId", name = "serviceId", description = "Service id.", dataType = "INT", extraInfos = {"isRequired:true"}) int serviceId) {
        return null;
    }

    @KLServiceDefinition(code = "listFlightPlanPage", name = "listFlightPlanPage", description = "Get flight planning information.")
    @KLServiceResult(code = "result", name = "result", description = "Resultant data", dataType = "DATASET")
    public DataSet listFlightPlanPage(
            @KLServiceParameter(code = "current", name = "current", description = "页数 current:1", dataType = "INT", extraInfos = {"isRequired:true"}) int current,
            @KLServiceParameter(code = "size", name = "size", description = "单页大小 size:1", dataType = "INT", extraInfos = {"isRequired:true"}) int size) {
        logger.info("enter NoahDigitalSystem.listFlightPlanPage() current = " + current + ", size = " + size);

        DigitalSystemAdapter adapter = this.getDigitalSystemAdapter(FlightPlanAdapter.class);
        NoahDigitalSystemConnParam connParam = getConnParam();
        HttpClient httpclient = ((BaseAdapter) adapter).initHttpClient(connParam);
        String url = connParam.getCustomParams().getUrl() + FLIGHT_PLAN_PAGE;
        Map<String, Object> param = new HashMap<>();
        param.put("current", current);
        param.put("size", size);
        String resultStr = httpclient.postJSON(url, param);
        JSONObject resultObj = new JSONObject(resultStr);
        int code = resultObj.getInt("code");
        DataSet dataSet = new DataSet(convertToDataSchema());
        if (code == 200) {
            JSONArray dataArr = resultObj.getJSONArray("data");
            return convertToDataSet(dataSet, dataArr);
        }
        return dataSet;
    }

    private DataSet convertToDataSet(DataSet dataSet, JSONArray jsonArray) {
        if (jsonArray != null && jsonArray.length() > 0) {
            try {
                dataSet.setData(KVCollectionList.fromJSONTyped(jsonArray, dataSet.getSchema()));
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return dataSet;
    }

    private DataSchemaDefinition convertToDataSchema() {
        DataSchemaDefinition dataSchemaDefinition = new DataSchemaDefinition();
        dataSchemaDefinition.addFieldDefinition(new FieldDefinition("meta_id", DataType.INT));
        dataSchemaDefinition.addFieldDefinition(new FieldDefinition("content_id", DataType.INT));
        dataSchemaDefinition.addFieldDefinition(new FieldDefinition("assets_type_id", DataType.INT));
        dataSchemaDefinition.addFieldDefinition(new FieldDefinition("data_state", DataType.INT));
        dataSchemaDefinition.addFieldDefinition(new FieldDefinition("assets_source_type", DataType.INT));
        dataSchemaDefinition.addFieldDefinition(new FieldDefinition("name", DataType.STRING));
        dataSchemaDefinition.addFieldDefinition(new FieldDefinition("code", DataType.STRING));
        return dataSchemaDefinition;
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
