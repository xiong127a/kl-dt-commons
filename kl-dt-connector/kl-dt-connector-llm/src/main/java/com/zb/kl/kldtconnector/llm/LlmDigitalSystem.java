package com.zb.kl.kldtconnector.llm;

import com.alibaba.fastjson.JSONObject;
import com.zb.kl.kldtcommons.utils.response.Response;
import com.zb.kl.kldtmetadata.metadata.annotations.*;
import com.zb.kl.kldtmetadata.types.*;
import com.zb.kl.kldtskeleton.digital_system.definition.DigitalSystem;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import reactor.core.publisher.Flux;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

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
@KLDigitalSystem(name = "LLM")
public class LlmDigitalSystem extends DigitalSystem<LlmDigitalSystemConnParam> {

    private static final Log logger = LogFactory.getLog(LlmDigitalSystem.class);

    private final Executor executor = Executors.newSingleThreadExecutor();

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
     * 大模型会话-非流式
     * @param sessionid 会话ID
     * @param content 用户提问
     * @return {"code":100000,"data":"<think>\n你好。","message":"大模型调用成功"}
     * @throws Exception
     */
    @KLServiceDefinition(code = "chatNoStream", name = "chatNoStream", description = "大模型会话-非流式")
    public Response chatNoStream(@KLServiceParameter(code = "sessionid", name = "sessionid", dataType = "STRING", extraInfos = {"isRequired: true"}) String sessionid,
                                @KLServiceParameter(code = "content", name = "content", dataType = "STRING", extraInfos = {"isRequired: true"}) String content) throws Exception {
        if (!this.checkParams(content)) {
            throw new RuntimeException("Parameter content cannot be empty!,e.g. :你好，介绍下你自己 ");
        }

        return llmServer.chatNoStream(sessionid, content);
    }

    /**
     *
     * 大模型会话-流式
     * @param content
     * @return
     *   data: {"id":"18638","object":"chat.completion.chunk","created":1740713578,"model":"deepseek-r1-distill-qwen","choices":[{"index":0,"delta":{"role":"assistant","content":"很高兴"},"logprobs":null,"finish_reason":null}],"usage":null}
     *   data: {"id":"18638","object":"chat.completion.chunk","created":1740713578,"model":"deepseek-r1-distill-qwen","choices":[{"index":0,"delta":{"role":"assistant","content":"见到"},"logprobs":null,"finish_reason":null}],"usage":null}
     * @throws Exception
     */
    @KLServiceDefinition(code = "chatStream", name = "chatStream", description = "大模型会话-流式")
    public Flux<String> chatStream(String content) {
        return llmServer.chatStream(content);
    }

    @KLServiceDefinition(code = "llmNoStream", name = "llmNoStream", description = "LLM-非流式")
    public JSONObject llmNoStream(@KLServiceParameter(code = "content", name = "content", dataType = "STRING", extraInfos = {"isRequired: true"}) String content) throws Exception {
        if (!this.checkParams(content)) {
            throw new RuntimeException("Parameter content cannot be empty!,e.g. :你写一个2000字的关于vLLM的文章 ");
        }

        return llmServer.llmNoStream(content);
    }

}
