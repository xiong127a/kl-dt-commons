package com.zb.kl.kldtskeleton.resource.entity;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import com.zb.kl.kldtcommons.common.Constant;
import com.zb.kl.kldtmetadata.metadata.EventDefinition;
import com.zb.kl.kldtmetadata.metadata.FieldDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLResources;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceParameter;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceResult;
import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtmetadata.types.basictypes.BasicString;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.kldtmetadata.utils.DataSchemaDefinitionFactory;
import com.zb.kl.kldtmetadata.utils.DataSetInstanceFactory;
import com.zb.kl.kldtskeleton.entity.DtEvent;
import com.zb.kl.kldtskeleton.eventrouting.EventRouter;
import com.zb.kl.kldtskeleton.skeleton.ResourceModel;
import com.zb.kl.kldtskeleton.skeleton.option.DigitalTwinOption;
import com.zb.kl.kldtskeleton.utils.ThreadLocalUtil;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;

import java.util.List;
import java.util.Map;

/**
 * 消息推送服务
 * 引擎向网关主动推送数据用,网关接收到后再推送到客户端SSE连接中
 */
@Slf4j
@KLResources(code = "MessagePushService", description = "消息推送服务")
public class MessagePushService extends ResourceModel {

    /**
     * 同步推送数据
     * @param content 要推送的内容
     * @return
     * @throws Exception
     */
    @KLServiceDefinition(code = "sendMessageToClient", name = "同步推送数据")
    @KLServiceResult(code = "result", name = "结果true为发送成功", dataType = "Boolean")
    public Boolean sendMessageToClient(
            @KLServiceParameter(code = "content", name = "发送内容", description = "发送内容", dataType = "JSON", extraInfos = {"isRequired:true"}) JSONObject content) throws Exception {
        log.info("sendDataToGateway content={}", content);

        //同步回调网关返回数据
        String gatewayUrl = ThreadLocalUtil.getGatewayUrl();
        String sessionId = ThreadLocalUtil.getSessionId();
        content.put("sessionId", sessionId);

        log.info("调用网关,gatewayUrl={}", gatewayUrl);
        HttpUtil.post(gatewayUrl, content.toString());

        return true;
    }


    @KLServiceDefinition(code = "sendMessageToClientAsync", name = "异步推送数据")
    @KLServiceResult(code = "result", name = "结果true为发送成功", dataType = "Boolean")
    public Boolean sendMessageToClientAsync(
            @KLServiceParameter(code = "content", name = "发送内容", description = "发送内容", dataType = "JSON", extraInfos = {"isRequired:true"}) JSONObject content) throws Exception {
        log.info("sendDataToGateway content={}", content);

        //使用事件异步发送数据
        String eventCode = "gatewayCallBackEvent";

        String twinCode = ThreadLocalUtil.getTwinCode();
        String entityCode = ThreadLocalUtil.getEntityCode();

        DataSet dataSet = DataSetInstanceFactory.createDataSetFromDataSchema(DataSchemaDefinitionFactory.GATEWAY_CALLBACK_EVENT);
        KVCollection result=new KVCollection();
        result.put("twinCode", new BasicString(twinCode));
        result.put("entityCode", new BasicString(entityCode));
        dataSet.addRow(result);
        fireEvent(Constant.GATEWAY_CALLBACK_EVENT, dataSet);

        return true;
    }

    @KLServiceDefinition(code = "getCurrentRequestSessionId ", name = "获取当前请求的sessionId")
    @KLServiceResult(code = "result", name = "结果true为发送成功", dataType = "Boolean")
    public String getCurrentRequestSessionId(){
        return ThreadLocalUtil.getSessionId();
    }

    @KLServiceDefinition(code = "hasSessionIdInRequest ", name = "当前请求是否有sessionId")
    @KLServiceResult(code = "result", name = "结果true为发送成功", dataType = "Boolean")
    public Boolean hasSessionIdInRequest(){
        String sessionId = ThreadLocalUtil.getSessionId();
        return StrUtil.isNotEmpty(sessionId);
    }

    /**
     * 发送事件
     * @param eventCode
     * @param dataSet
     * @throws Exception
     */
    public void fireEvent(String eventCode, DataSet dataSet) throws Exception {
        EventDefinition eventDefinition = getEventDefinition(eventCode);

        List<FieldDefinition> fields = eventDefinition.getFields();

        DataSet eventData = DataSet.fromFieldDefinitions(eventDefinition.getFields(), dataSet);
        DtEvent dtEvent = DtEvent.builder()
                .abilityCode(ThreadLocalUtil.getAbilityCode())
                .triggerCode(getCode())
                .triggerEntityCode(ThreadLocalUtil.getEntityCode())
                .eventCode(eventDefinition.getCode())
                .sessionId(ThreadLocalUtil.getSessionId())
                .eventTime(DateTime.now())
                .eventData(eventData)
                .sourceEntityCode(ThreadLocalUtil.getEntityCode())
                .sourceType(getModelType())
                .build();
        String cacheKey = EventRouter.getInstance().getMatchTree().cacheKeyCreate(null, getCode(), eventCode);
        EventRouter.getInstance().sendEvent(cacheKey, dtEvent);
    }

    public EventDefinition getEventDefinition(String eventCode) {
        Map<String, EventDefinition> eventDefinitionMap = getEventDefinitions();
        if (eventDefinitionMap == null) {

            return null;
        }
        return eventDefinitionMap.get(eventCode);
    }

    public Map<String, EventDefinition> getEventDefinitions() {
        return option(DigitalTwinOption.EVENT_DEFINITION_MAP);
    }

}
