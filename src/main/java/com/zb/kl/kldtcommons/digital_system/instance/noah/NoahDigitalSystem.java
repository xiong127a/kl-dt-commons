package com.zb.kl.kldtcommons.digital_system.instance.noah;

import cn.hutool.core.date.DateTime;
import com.zb.kl.kldtcommons.common.utils.DataSchemaDefinitionFactory;
import com.zb.kl.kldtcommons.common.utils.HttpClient;
import com.zb.kl.kldtcommons.digital_system.checker.DigitalSystemCheckerProvider;
import com.zb.kl.kldtcommons.digital_system.checker.NoahDigitalSystemChecker;
import com.zb.kl.kldtcommons.digital_system.definition.AbstractDigitalSystemAdapterProvider;
import com.zb.kl.kldtcommons.digital_system.definition.DigitalSystem;
import com.zb.kl.kldtcommons.digital_system.definition.DigitalSystemAdapter;
import com.zb.kl.kldtcommons.digital_system.instance.noah.adapter.impl.BaseAdapter;
import com.zb.kl.kldtcommons.entity.DtEvent;
import com.zb.kl.kldtcommons.entity.EventRouter;
import com.zb.kl.kldtcommons.entity.PublisherReference;
import com.zb.kl.kldtcommons.metadata.DataSchemaDefinition;
import com.zb.kl.kldtcommons.metadata.EventDefinition;
import com.zb.kl.kldtcommons.metadata.FieldDefinition;
import com.zb.kl.kldtcommons.metadata.annotations.*;
import com.zb.kl.kldtcommons.digital_system.instance.noah.adapter.FlightPathAdapter;
import com.zb.kl.kldtcommons.digital_system.instance.noah.adapter.FlightPlanAdapter;
import com.zb.kl.kldtcommons.digital_system.instance.noah.adapter.impl.FlightPathAdapterImpl;
import com.zb.kl.kldtcommons.digital_system.instance.noah.adapter.impl.FlightPlanAdapterImpl;
import com.zb.kl.kldtcommons.types.DataSet;
import com.zb.kl.kldtcommons.types.DataType;
import com.zb.kl.kldtcommons.types.collections.KVCollection;
import com.zb.kl.kldtcommons.types.collections.KVCollectionList;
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
                name = "FlightPathDataEvent",
                description = "Flight path data event",
                fields = {
                        @KLFieldDefinition(
                                name = "flightId",
                                description = "Flight id, entity Unique identifier",
                                dataType = "STRING",
                                ordinal = 0
                        ),
                        @KLFieldDefinition(
                                name = "longitude",
                                description = "longitude",
                                dataType = "DOUBLE",
                                ordinal = 1
                        ),
                        @KLFieldDefinition(
                                name = "latitude",
                                description = "latitude",
                                dataType = "DOUBLE",
                                ordinal = 2
                        ),
                        @KLFieldDefinition(
                                name = "height",
                                description = "height",
                                dataType = "DOUBLE",
                                ordinal = 3
                        )
                }
        ),
        @KLEventDefinition(
                name = "FlightPlanDataEvent",
                description = "Flight plan data event."
        )
})
@KLDigitalSystem(name = "NOAH")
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

        /*for (Map.Entry<Class<? extends DigitalSystemAdapter>, DigitalSystemAdapter> entry : listAllAdapter().entrySet()) {
            if (entry.getKey().isAssignableFrom(adapterClazz)) {
                return entry.getValue();
            }
        }*/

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

    @KLServiceDefinition(name = "pageServiceRecords", description = "Paging for records.")
    @KLServiceResult(name = "result", description = "Resultant data", dataType = "DATASET")
    public DataSet pageServiceRecords(
            @KLServiceParameter(name = "params", description = "JSON content. eg. {\"serviceId\":1,\"current\":1,\"size\":10}", dataType = "JSON", extraInfos = {"isRequired:true"}) JSONObject params) {
        logger.info("enter NoahDigitalSystem.pageServiceRecords() params = " +params.toString());
        DigitalSystemAdapter adapter = this.getDigitalSystemAdapter(FlightPlanAdapter.class);
        NoahDigitalSystemConnParam connParam = getConnParam();
        HttpClient httpclient = ((BaseAdapter)adapter).initHttpClient(connParam);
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

    @KLServiceDefinition(name = "getServiceRequest", description = "Gets the service request parameter format.")
    @KLServiceResult(name = "result", description = "Resultant data", dataType = "DATASET")
    public DataSet getServiceRequest(
            @KLServiceParameter(name = "serviceId", description = "Service id.", dataType = "INT", extraInfos = {"isRequired:true"}) int serviceId) {
        return null;
    }

    @KLServiceDefinition(name = "getServiceResponse", description = "Gets the service response metadata.")
    @KLServiceResult(name = "result", description = "Resultant data", dataType = "DATASET")
    public DataSet getServiceResponse(
            @KLServiceParameter(name = "serviceId", description = "Service id.", dataType = "INT", extraInfos = {"isRequired:true"}) int serviceId) {
        return null;
    }

    @KLServiceDefinition(name = "listFlightPlanPage", description = "Get flight planning information.")
    @KLServiceResult(name = "result", description = "Resultant data", dataType = "DATASET")
    public DataSet listFlightPlanPage(
            @KLServiceParameter(name = "current", description = "页数 current:1", dataType = "INT", extraInfos = {"isRequired:true"}) int current,
            @KLServiceParameter(name = "size", description = "单页大小 size:1", dataType = "INT", extraInfos = {"isRequired:true"}) int size) {
        logger.info("enter NoahDigitalSystem.listFlightPlanPage() current = " + current + ", size = " + size);

        DigitalSystemAdapter adapter = this.getDigitalSystemAdapter(FlightPlanAdapter.class);
        NoahDigitalSystemConnParam connParam = getConnParam();
        HttpClient httpclient = ((BaseAdapter)adapter).initHttpClient(connParam);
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
                dataSet.setRows(KVCollectionList.fromJSONTyped(jsonArray, dataSet.getDataSchema()));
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
}
