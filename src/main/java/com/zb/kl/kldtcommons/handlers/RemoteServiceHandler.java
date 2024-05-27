package com.zb.kl.kldtcommons.handlers;

import cn.hutool.core.convert.Convert;
import cn.hutool.http.HttpUtil;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.Maps;
import com.zb.kl.kldtcommons.common.Response;
import com.zb.kl.kldtcommons.managers.RemoteDigitalTwin;
import com.zb.kl.kldtcommons.service.IServiceProvider;
import com.zb.kl.kldtcommons.types.DataSet;
import com.zb.kl.kldtcommons.types.basictypes.IBasicType;
import com.zb.kl.kldtcommons.types.collections.KVCollection;
import com.zb.kl.kldtcommons.utils.ThreadLocalUtil;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONArray;
import org.json.JSONObject;

import java.util.List;
import java.util.Map;

/**
 *  java服务处理器
 *
 * @author demo2
 * @since 2019-08-17
 */
@Slf4j
public class RemoteServiceHandler extends AbstractServiceHandler {
    private String serviceName;

    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final String CODE = "code";

    public RemoteServiceHandler() {
    }

    @Override
    protected void initializeHandler() {
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    @Override
    protected DataSet internalProcessService(IServiceProvider serviceProvider, KVCollection params) throws Exception {
        RemoteDigitalTwin remoteDigitalTwin = (RemoteDigitalTwin) serviceProvider;

        Map<String, Object> requestParams = Maps.newHashMap();

        for (Map.Entry<String, IBasicType> entry : params.entrySet()) {
            requestParams.put(entry.getKey(), entry.getValue().getValue());
        }

        requestParams.put("entityId", ThreadLocalUtil.getEntityId());
        requestParams.put("abilityId", ThreadLocalUtil.getAbilityCenterCode());

        String url = remoteDigitalTwin.getHostAddress() + ":7667/kunlun/dt/api/entity/" + remoteDigitalTwin.getName() + "/Services/" + serviceName;
        String content = objectMapper.writeValueAsString(requestParams);

        log.warn("Prepared remote invoke service, data url [{}] content [{}]", url, content);

        /*2. execute service*/
        String responseStr = HttpUtil.post(url, content);

        log.warn("Remote invoke completed ! response [{}]", responseStr);

        Map<String, Object> responseMap = objectMapper.readValue(responseStr, new TypeReference<>() {
        });

        DataSet serviceResult = new DataSet();
        if (Response.COMMON_SUCCESS == Convert.toInt(responseMap.get(CODE))) {

            Map<String, Object> data = (Map<String, Object>) responseMap.get("data");
            JSONObject jsonObject = new JSONObject();

            JSONArray schemaJSONArray = new JSONArray();
            List<Map<String, Object>> schemaMaps = (List<Map<String, Object>>) data.get("schema");
            for (Map<String, Object> schemaMap : schemaMaps) {
                schemaJSONArray.put(schemaMap);
            }
            jsonObject.put("schema", schemaJSONArray);

            JSONArray dataJSONArray = new JSONArray();
            List<Map<String, Object>> dataMaps = (List<Map<String, Object>>) data.get("data");
            for (Map<String, Object> dataMap : dataMaps) {
                dataJSONArray.put(dataMap);
            }
            jsonObject.put("data", dataJSONArray);

            serviceResult = DataSet.fromJSON(jsonObject);
        }

        return serviceResult;
    }
}
