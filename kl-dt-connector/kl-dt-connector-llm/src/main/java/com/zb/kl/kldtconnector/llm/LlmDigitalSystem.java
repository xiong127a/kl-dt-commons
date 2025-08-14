package com.zb.kl.kldtconnector.llm;

import cn.hutool.core.date.DateTime;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.zb.kl.kldtmetadata.metadata.annotations.*;
import com.zb.kl.kldtmetadata.types.*;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.kldtskeleton.digital_system.definition.DigitalSystem;
import com.zb.kl.kldtskeleton.entity.DtEvent;
import com.zb.kl.kldtskeleton.eventrouting.EventRouter;
import com.zb.kl.kldtskeleton.llm.ILLMService;
import com.zb.kl.kldtskeleton.utils.ThreadLocalUtil;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import reactor.core.publisher.Flux;

/**
 * @description: LLM digital system
 */
@KLEventDefinitions(events = {
        @KLEventDefinition(code = "EVENT_LlmMessageReceivedEvent", name = "EVENT_LlmMessageReceivedEvent",
                category = EventCategory.EVENT, originType = OriginType.Builtin, eventType = EventType.SERVICE,
                fields = {
                        @KLFieldDefinition(code = "llmMessage", name = "llmMessage", dataType = "STRING", ordinal = 0)
                })
})
@KLDigitalSystem(code = "LLM")
public class LlmDigitalSystem extends DigitalSystem<LlmDigitalSystemConnParam> implements ILLMService {

    private static final Log logger = LogFactory.getLog(LlmDigitalSystem.class);

    private LlmServer llmServer;

    @Override
    public void init(LlmDigitalSystemConnParam connParam) {

        //设置LLM连接信息：//大模型连接信息：{\"model\":\"deepseek-r1-distill-qwen\",\"host\":\"192.168.20.67\",\"path\":\"v1\",\"port\":3000,\"secretKey\":\"Bearer sk-f11Yuhk0kymwzVBy15Ba991b77A343B684744c4d775e0d95\",\"temperature\":\"0.6\",\"topP\":\"0.95\",\"maxTokens\":\"8000\"}
        this.setConnParam(connParam);

        //将LLM连接信息转为实体数据
        connParam.init();

        //创建LLM连接实例
        llmServer = new LlmServer(this.getId(), this.getDbType().getName(), connParam.getLlmCustomParam());

    }

    @Override
    public boolean checkConnected() {
        return true;
    }

    /**
     *
     * 非流式
     * @param content 用户提问，格式：[{"role":"user","content":"写一个斐波那契数列"}]
     * @return {"code":100000,"data":"<think>\n你好。","message":"大模型调用成功"}
     */
    @KLServiceDefinition(code = "chatNoStream", name = "chatNoStream", description = "非流式交互")
    @KLServiceResult(code = "result", name = "result", dataType = "STRING", description = "LLM返回结果")
    public String chatNoStream(@KLServiceParameter(code = "content", name = "content", dataType = "STRING", extraInfos = {"isRequired: true"}) String content) {
        if (!this.checkParams(content)) {
            throw new RuntimeException("Parameter content cannot be empty!,e.g. :你好，介绍下你自己 ");
        }

        return llmServer.chatNoStream(content);
    }

    /**
     * @param content，格式：用户提问，格式：[{"role":"user","content":"写一个斐波那契数列"}]
     * @return
     */
    @KLServiceDefinition(code = "chatNoStreamOrigin", name = "chatNoStreamOrigin", description = "非流式交互返回完整数据")
    @KLServiceResult(code = "result", name = "result", dataType = "JSON", description = "LLM返回结果")
    public JSONObject chatNoStreamOrigin(@KLServiceParameter(code = "content", name = "content", dataType = "STRING", extraInfos = {"isRequired: true"}) String content,
                                         @KLServiceParameter(code = "tools", name = "tools", dataType = "STRING", extraInfos = {"isRequired: false"}) String tools) {
        if (!this.checkParams(content)) {
            throw new RuntimeException("Parameter content cannot be empty!,e.g. :你好，介绍下你自己 ");
        }
        return llmServer.chatNoStreamOrigin(content, tools);
    }

    /**
     *
     * 流式
     * @param content
     * @return
     *   data: {"id":"18638","object":"chat.completion.chunk","created":1740713578,"model":"deepseek-r1-distill-qwen","choices":[{"index":0,"delta":{"role":"assistant","content":"很高兴"},"logprobs":null,"finish_reason":null}],"usage":null}
     *   data: {"id":"18638","object":"chat.completion.chunk","created":1740713578,"model":"deepseek-r1-distill-qwen","choices":[{"index":0,"delta":{"role":"assistant","content":"见到"},"logprobs":null,"finish_reason":null}],"usage":null}
     * @throws Exception
     */
    @KLServiceDefinition(code = "chatStream", name = "chatStream", description = "流式交互")
    @KLServiceResult(code = "result", name = "result", dataType = "STREAM", description = "LLM返回结果")
    public Flux<String> chatStream(@KLServiceParameter(code = "content", name = "content", dataType = "STRING", extraInfos = {"isRequired: true"}) String content) {
        return llmServer.chatStream(content);
    }

    @Override
    public DigitalSystem getDigitalSystem() {
        return this;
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
