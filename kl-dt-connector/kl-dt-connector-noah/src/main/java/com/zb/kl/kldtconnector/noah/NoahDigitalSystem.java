package com.zb.kl.kldtconnector.noah;

import cn.hutool.core.bean.BeanUtil;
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
import com.zb.kl.kldtmetadata.types.collections.KVCollectionList;
import com.zb.kl.kldtmetadata.utils.JSONUtilities;
import com.zb.kl.kldtskeleton.digital_system.checker.DigitalSystemCheckerProvider;
import com.zb.kl.kldtskeleton.digital_system.checker.NoahDigitalSystemChecker;
import com.zb.kl.kldtskeleton.digital_system.definition.AbstractDigitalSystemAdapterProvider;
import com.zb.kl.kldtskeleton.digital_system.definition.DigitalSystem;
import com.zb.kl.kldtskeleton.digital_system.definition.DigitalSystemAdapter;
import com.zb.kl.kldtskeleton.utils.ThreadLocalUtil;
import lombok.extern.slf4j.Slf4j;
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

@KLConfigurationTables(definitions = {
        @KLConfigurationTable(code = "authentication", name = "authentication", description = "认证信息", items = {
                @KLFieldDefinition(code = "url", name = "NOAH服务器地址", dataType = "STRING", ordinal = 0),
                @KLFieldDefinition(code = "systemKey", name = "NOAH连接认证key", dataType = "STRING", ordinal = 1),
                @KLFieldDefinition(code = "kafkaUrl", name = "kafka地址", dataType = "STRING", ordinal = 2),
        })
})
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
//@KLDigitalTwin(code = "NOAH")
@Slf4j
public class NoahDigitalSystem<E> extends AbstractDigitalSystemAdapterProvider<NoahDigitalSystemConnParam, E> {

    private static final ReadWriteLock LOCK = new ReentrantReadWriteLock();

    private static final String FLIGHT_PLAN_PAGE = "/ds-server/noah-ds-api/kldttest";

    protected final Map<Class<? extends DigitalSystemAdapter>, Class<? extends DigitalSystemAdapter>> adaptersClazzMap = new HashMap<>();
    protected final Map<Class<? extends DigitalSystemAdapter>, DigitalSystemAdapter> classToAdaptersMap = new HashMap<>();
    private final Map<String, DigitalSystemAdapter> adapters = new HashMap<>();

    @Override
    public void init(NoahDigitalSystemConnParam connParam) {

        this.setConnParam(connParam);

        connParam.init();

        this.adaptersClazzMap.put(FlightPlanAdapter.class, FlightPlanAdapterImpl.class);
        this.adaptersClazzMap.put(FlightPathAdapter.class, FlightPathAdapterImpl.class);
    }

    @Override
    public boolean checkConnected() {
        NoahDigitalSystemChecker checker = (NoahDigitalSystemChecker) DigitalSystemCheckerProvider.getDigitalSystemChecker(this.getDbType());
        return checker.checkConnect(this.getConnParam());
    }

    @Override
    public Map<String, DigitalSystemAdapter> listAllAdapter() {
        return this.adapters;
    }

    public DigitalSystemAdapter getDigitalSystemAdapter(Class<? extends DigitalSystemAdapter> clazz) {
        return classToAdaptersMap.get(clazz);
    }

    @Override
    public void addAdapter(String abilityId, String digitalTwinId, String propertyId, Class<? extends DigitalSystemAdapter> adapterClazz, DigitalSystemAdapter o) {
        String adapterImplKey = generateAdapterImplKey(abilityId, digitalTwinId, propertyId, adapterClazz);

        this.adapters.put(adapterImplKey, o);
        this.classToAdaptersMap.put(adapterClazz, o);
    }

    protected String generateAdapterImplKey(String abilityId, String digitalTwinId, String propertyId, Class<? extends DigitalSystemAdapter> adapterClazz) {
        return String.format("%s_%s_%s_%s", abilityId, digitalTwinId, propertyId, adapterClazz.getName());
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
            @KLServiceParameter(code = "params", name = "params", description = "JSON content. eg. {\"serviceId\":1,\"current\":1,\"size\":10}",
                    dataType = "JSON", extraInfos = {"isRequired:true"}) JSONObject params) {
        init();
        log.info("enter NoahDigitalSystem.pageServiceRecords() params = " + params.toString());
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

    @KLServiceDefinition(code = "listFlightPlanPage", name = "listFlightPlanPage", description = "Get flight planning information.")
    @KLServiceResult(code = "result", name = "result", description = "Resultant data", dataType = "DATASET")
    public DataSet listFlightPlanPage(
            @KLServiceParameter(code = "current", name = "current", description = "页数 current:1", dataType = "INT", extraInfos = {"isRequired:true"}) int current,
            @KLServiceParameter(code = "size", name = "size", description = "单页大小 size:1", dataType = "INT", extraInfos = {"isRequired:true"}) int size) {
        log.info("enter NoahDigitalSystem.listFlightPlanPage() current = " + current + ", size = " + size);

        init();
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

    @Override
    public void init() {
        if (noUpdateDigitalSystemEntityConfig()) {
            return;
        }
        JSONObject jsonObject = JSONUtilities.readJSON(configInfoMap.get(ThreadLocalUtil.getEntityCode()));

        NoahDigitalSystemConnParam digitalSystemConnParam = new NoahDigitalSystemConnParam();
        NoahCustomParams noahCustomParams = new NoahCustomParams();

        BeanUtil.copyProperties(jsonObject.getJSONArray("authentication").getJSONObject(0), noahCustomParams);

        init(digitalSystemConnParam);
    }
}
