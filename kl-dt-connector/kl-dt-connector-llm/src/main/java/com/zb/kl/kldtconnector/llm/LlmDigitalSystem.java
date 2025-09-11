package com.zb.kl.kldtconnector.llm;

import cn.hutool.core.bean.BeanUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.zb.kl.kldtcommons.enums.DbType;
import com.zb.kl.kldtmetadata.metadata.annotations.*;
import com.zb.kl.kldtmetadata.types.EventCategory;
import com.zb.kl.kldtmetadata.types.EventType;
import com.zb.kl.kldtmetadata.types.OriginType;
import com.zb.kl.kldtskeleton.digital_system.definition.DigitalSystem;
import com.zb.kl.kldtskeleton.llm.ILLMService;
import com.zb.kl.kldtskeleton.utils.ThreadLocalUtil;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Flux;

/**
 * Temperature：
 * 	Temperature作用于模型的输出层概率分布，通过调节softmax函数的温度系数来改变输出结果的随机性。
 * 	当温度值较高时（接近1），模型会倾向于选择概率较低的词汇或生成更创新的文本；
 * 	温度值较低（接近0）时，模型则更保守，优先选择高概率词汇以确保输出稳定性和准确性。
 *
 * <p>
 * Top-P：
 *  Top-P（又称核采样）设定一个累积概率阈值（范围0.0-1.0），模型从概率最高的候选词开始累加，当累积概率达到该阈值时停止，仅在剩余子集中随机选择下一个词。
 *  例如，Top-P=0.9时，模型会选择累积概率≥90%的词集，可能包含多个高概率词；Top-P=0.5时，仅保留累积概率≥50%的词集，但可能包含低概率但有创意的词
 * <p>
 */

@KLConfigurationTables(definitions = {
        @KLConfigurationTable(code = "authentication", name = "authentication", description = "认证信息", items = {
                @KLFieldDefinition(code = "model", name = "模型名称", dataType = "STRING", ordinal = 0),
                @KLFieldDefinition(code = "host", name = "ip主机名", dataType = "STRING", ordinal = 1),
                @KLFieldDefinition(code = "port", name = "端口", dataType = "INT", ordinal = 2),
                @KLFieldDefinition(code = "path", name = "路径", dataType = "STRING", ordinal = 3),
                @KLFieldDefinition(code = "secretKey", name = "密钥", dataType = "STRING", ordinal = 4)
        }),
        @KLConfigurationTable(code = "params", name = "params", description = "认证信息", items = {
                @KLFieldDefinition(code = "temperature", name = "温度", dataType = "STRING",
                        description = "直接调整生成概率分布的随机性，高温设置（如1.0）会增强随机性，低温设置（如0.0）则减少随机性。", ordinal = 0),
                @KLFieldDefinition(code = "topP", name = "核采样或累积概率阈值采样", dataType = "STRING",
                        description = "Top-P设定一个累积概率阈值（范围0.0-1.0），模型仅在候选词累积概率达到该阈值时进行随机抽词。例如，当Top-P设为0.9时，系统会选择累积概率≥90%的词集，并从中随机抽取下一个词。", ordinal = 1),
                @KLFieldDefinition(code = "maxTokens", name = "最大令牌数", dataType = "STRING",
                        description = "maxTokens：输出最大token限制为131072个token。", ordinal = 2),
        }),
})
@KLEventDefinitions(events = {
        @KLEventDefinition(code = "EVENT_LlmMessageReceivedEvent", name = "EVENT_LlmMessageReceivedEvent",
                category = EventCategory.EVENT, originType = OriginType.Builtin, eventType = EventType.SERVICE,
                fields = {
                        @KLFieldDefinition(code = "llmMessage", name = "llmMessage", dataType = "STRING", ordinal = 0)
                })
})
@KLDigitalSystem(code = "LLM")
@KLDigitalTwin(code = "LLM", name = "LLM数字系统", description = "LLM数字系统")
@Slf4j
public class LlmDigitalSystem extends DigitalSystem<LlmDigitalSystemConnParam, LlmServer> implements ILLMService {

    @Override
    public void init(LlmDigitalSystemConnParam connParam) {

        //设置LLM连接信息：//大模型连接信息：{\"model\":\"deepseek-r1-distill-qwen\",\"host\":\"192.168.20.67\",\"path\":\"v1\",\"port\":3000,\"secretKey\":\"Bearer sk-f11Yuhk0kymwzVBy15Ba991b77A343B684744c4d775e0d95\",\"temperature\":\"0.6\",\"topP\":\"0.95\",\"maxTokens\":\"8000\"}
        this.setConnParam(connParam);

        //将LLM连接信息转为实体数据
        connParam.init();

        //兼容旧版本
        datasource = new LlmServer(this.getId(), DbType.LLM.getName(), connParam.getLlmCustomParam());

        if (noDigitalSystemEntityInvoke()){
            return;
        }
        //创建LLM连接实例
        entityDatasourceMap.put(ThreadLocalUtil.getEntityCode(), datasource);
    }

    @Override
    public void destroyDatasource(String entityCode) {
        entityDatasourceMap.remove(entityCode);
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
        init();
        if (noDigitalSystemEntityInvoke()){
            return datasource.chatNoStream(content);
        }
        return entityDatasourceMap.get(ThreadLocalUtil.getEntityCode()).chatNoStream(content);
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
        init();
        if (noDigitalSystemEntityInvoke()){
            return datasource.chatNoStreamOrigin(content, tools);
        }
        return entityDatasourceMap.get(ThreadLocalUtil.getEntityCode()).chatNoStreamOrigin(content, tools);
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
        init();
        if (noDigitalSystemEntityInvoke()){
            return datasource.chatStream(content);
        }
        return entityDatasourceMap.get(ThreadLocalUtil.getEntityCode()).chatStream(content);
    }

    @Override
    public void init() {
        if (noDigitalSystemEntityInvoke()){
            // 如果不是通过数字系统实体调用时，不需要这种方式初始化
            log.warn("不是数字系统实体调用服务，不需要通过这种方式初始化");
            return;
        }
        if (noUpdateDigitalSystemEntityConfig()) {
            return;
        }

        // 数字系统实体方式，初始化数据源
        String configInfo = configInfoMap.get(ThreadLocalUtil.getEntityCode());
        JSONObject jsonObject = JSON.parseObject(configInfo);
        LlmDigitalSystemConnParam digitalSystemConnParam = new LlmDigitalSystemConnParam();
        LlmCustomParam llmCustomParam = new LlmCustomParam();
        digitalSystemConnParam.setLlmCustomParam(llmCustomParam);

        BeanUtil.copyProperties(jsonObject.getJSONArray("authentication").getJSONObject(0), llmCustomParam);
        BeanUtil.copyProperties(jsonObject.getJSONArray("params").getJSONObject(0), llmCustomParam);

        init(digitalSystemConnParam);
    }

    @Override
    public DigitalSystem getDigitalSystem() {
        return this;
    }

}
