package com.zb.kl.kldtskeleton.skeleton;

import com.alibaba.fastjson.JSONArray;
import com.zb.kl.kldtcommons.common.exceptions.StatusCode;
import com.zb.kl.kldtcommons.common.exceptions.StatusCodeException;
import com.zb.kl.kldtcommons.utils.response.Response;
import com.zb.kl.kldtmetadata.metadata.AspectDefinition;
import com.zb.kl.kldtmetadata.metadata.BaseModelDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLAspectModel;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceParameter;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceResult;
import com.zb.kl.kldtmetadata.types.AspectType;
import com.zb.kl.kldtmetadata.types.ModelType;
import com.zb.kl.kldtmetadata.utils.EntityUtilities;
import com.zb.kl.kldtskeleton.digital_system.definition.DigitalSystem;
import com.zb.kl.kldtskeleton.llm.ILLMService;
import com.zb.kl.kldtskeleton.llm.Message;
import com.zb.kl.kldtskeleton.managers.DigitalSystemManager;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import reactor.core.publisher.Flux;

import java.util.Objects;

/**
 * @Author: wyt
 * @CreateTime: 2025-03-04  17:19
 * @Description: TODO
 */
@Slf4j
@Getter
@Setter(AccessLevel.PACKAGE)
@Accessors(chain = true)
@KLAspectModel(name = "llm", category = AspectType.LLM)
public class LLMModel extends AspectModel {

    public static LLMModel fromDocument(final AspectDefinition document) throws Exception {
        if (null == document) {
            throw new StatusCodeException(StatusCode.E_BAD_REQUEST, "Cannot create ChatModel due to Document is NULL");
        }
        // 验证定义的code是否符合规范
        EntityUtilities.validateEntityName(document.getCode());
        // 创建DataTableModel实例
        LLMModel llmModel = LLMModel.class.getDeclaredConstructor().newInstance();
        if(llmModel == null){
            throw new StatusCodeException(StatusCode.E_BAD_REQUEST, "Cannot create ChatModel due to AspectDefinition.getSkeleton is null");
        }
        llmModel.setBaseModelDef(document);
        llmModel.setModelBaseInfo(llmModel, document);
        return llmModel;
    }

    @Override
    protected Class<? extends BaseAspectModel> getModelSkeletonClass(BaseModelDefinition baseModelDefinition) {
        return LLMModel.class;
    }


    @Override
    public ModelType getModelType() {
        return ModelType.LLM;
    }


    /**
     * 获取数字孪生系统
     * @param digitalSystemID
     * @return
     */
    public DigitalSystem<?> getDigitalSystem(String digitalSystemID) {
        return DigitalSystemManager.getInstance().getEntity(digitalSystemID);
    }

    /**
     * 获取LLM服务接口
     * @param digitalSystemID
     * @return
     */
    public ILLMService getLlmService(String digitalSystemID) {
        DigitalSystem<?> digitalSystem = getDigitalSystem(digitalSystemID);
        if(digitalSystem == null){
            log.error("VLLMModel Unknown digital system, digitalSystemId:" + digitalSystemID);
            return null;
        }
        return digitalSystem.getLlmService();
    }


    public Response<Object> sNoStreamLLM(String message, String dataSourceId){
        ILLMService illmService = getLlmService(dataSourceId);
        if(illmService == null){
            log.error("VLLMModel-chatNoStream Unknown ILLMService, digitalSystemId:" + dataSourceId);
            return null;
        }
        return illmService.chatNoStream(message);
    }

    @KLServiceDefinition(code = "noStreamLLM", name = "非流式", description = "对话")
    @KLServiceResult(code = "result", name = "返回结果", description = "Map<列名, 值>", dataType = "JSON")
    public JSONObject noStreamLLM(
            @KLServiceParameter(code = "message", name = "提问消息", description = "消息提问", dataType = "STRING", extraInfos = {"isRequired:true"}) String message,
            @KLServiceParameter(code = "dataSourceId", name = "数据源id", description = "数据源id", dataType = "STRING", extraInfos = {"isRequired:true"}) String dataSourceId){
        if(message == null || message.isEmpty()){
            return new JSONObject(new Response<>(300, "提问消息不能为空"));
        }
        if(dataSourceId == null || dataSourceId.isEmpty()){
            return new JSONObject(new Response<>(300, "数据源id不能为空"));
        }
        message = packageMessage(message);
        log.info("noStreamLLM , dataSourceId={}, message={}", dataSourceId, message);
        Response<Object> response = sNoStreamLLM(message, dataSourceId);
        return new JSONObject(Objects.requireNonNullElseGet(response, () -> new Response<>(300, "大模型请求失败")));
    }

    public String packageMessage(String message){
        Message mes = new Message().setRole("user").setContent(message);
        JSONArray messages = new JSONArray();
        messages.add(mes);
        message = messages.toJSONString();
        return message;
    }

    public Flux<String> sStreamLLM(String message, String dataSourceId){
        ILLMService illmService = getLlmService(dataSourceId);
        if(illmService == null){
            log.error("VLLMModel-chatStream Unknown ILLMService, digitalSystemId:" + dataSourceId);
            return null;
        }
        return illmService.chatStream(message);
    }

    @KLServiceDefinition(code = "streamLLM", name = "流式", description = "对话")
    @KLServiceResult(code = "result", name = "返回结果", description = "以流的形式返回", dataType = "Flux")
    public Flux<String> streamLLM(
            @KLServiceParameter(code = "message", name = "提问消息", description = "消息提问", dataType = "STRING", extraInfos = {"isRequired:true"}) String message,
            @KLServiceParameter(code = "dataSourceId", name = "数据源id", description = "数据源id", dataType = "STRING", extraInfos = {"isRequired:true"}) String dataSourceId){
        if(message == null || message.isEmpty()){
            throw new RuntimeException("提问消息不能为空！！！！！");
        }
        if(dataSourceId == null || dataSourceId.isEmpty()){
            throw new RuntimeException("数据源id不能为空！！！！！");
        }
        message = packageMessage(message);
        log.info("streamLLM , dataSourceId={}, message={}", dataSourceId, message);
        Flux<String> flux = sStreamLLM(message, dataSourceId);
        // 使用 doOnNext 处理每个元素
        StringBuilder stringBuilder = new StringBuilder();
        // 在这里可以对每个元素进行处理
        flux = flux.doOnNext(stringBuilder::append);
        // 处理完成时的逻辑
        flux = flux.doOnComplete(() -> {
            log.info("Flux 完成，收集到的数据: {}", stringBuilder.toString());
        });
        return flux;
    }

}
