package com.zb.kl.kldtskeleton.skeleton;

import com.alibaba.fastjson.JSONArray;
import com.google.common.base.Stopwatch;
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
import com.zb.kl.kldtmetadata.utils.EntityUtilities;
import com.zb.kl.kldtppp.entity.dto.TSDBLlmSaveDto;
import com.zb.kl.kldtppp.tsdb.TSDBPersistence;
import com.zb.kl.kldtskeleton.entity.LocalStoreInfo;
import com.zb.kl.kldtskeleton.llm.Conversation;
import com.zb.kl.kldtskeleton.llm.Message;
import com.zb.kl.kldtskeleton.llm.QAUnit;
import com.zb.kl.kldtskeleton.llm.SessionManager;
import com.zb.kl.kldtskeleton.utils.SpringContextUtil;
import com.zb.kl.kldtskeleton.utils.ThreadLocalUtil;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import reactor.core.publisher.Flux;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;

/**
 * @Author: wyt
 * @CreateTime: 2025-03-04  17:19
 * @Description: TODO
 */
@Slf4j
@Getter
@Setter(AccessLevel.PACKAGE)
@Accessors(chain = true)
@KLAspectModel(name = "chat", category = AspectType.LLM)
public class ChatModel extends LLMModel {

    private SessionManager sessionManager;
    private static final TSDBPersistence tsdbPersistence = SpringContextUtil.getBean(TSDBPersistence.class);
    private final ReentrantLock lock = new ReentrantLock();

    public void initialize(){
        this.initializeEntity();
        if(sessionManager == null){
            sessionManager = new SessionManager();
        }
    }

    public static ChatModel fromDocument(final AspectDefinition document) throws Exception {
        if (null == document) {
            throw new StatusCodeException(StatusCode.E_BAD_REQUEST, "Cannot create ChatModel due to Document is NULL");
        }
        // 验证定义的code是否符合规范
        EntityUtilities.validateEntityName(document.getCode());
        // 创建DataTableModel实例
        ChatModel chatModel = ChatModel.class.getDeclaredConstructor().newInstance();
        if(chatModel == null){
            throw new StatusCodeException(StatusCode.E_BAD_REQUEST, "Cannot create ChatModel due to AspectDefinition.getSkeleton is null");
        }
        chatModel.setBaseModelDef(document);
        chatModel.setModelBaseInfo(chatModel, document);
        return chatModel;
    }

    @Override
    protected Class<? extends BaseAspectModel> getModelSkeletonClass(BaseModelDefinition baseModelDefinition) {
        return ChatModel.class;
    }

    @KLServiceDefinition(code = "sendMessage", name = "发送消息", description = "对话")
    @KLServiceResult(code = "result", name = "返回结果", description = "返回结果", dataType = "String")
    public String sendMessage(@KLServiceParameter(code = "sessionId", name = "会话id", description = "会话id", dataType = "STRING", extraInfos = {"isRequired:true"}) String sessionId,
                                  @KLServiceParameter(code = "message", name = "提问消息", description = "消息提问", dataType = "STRING", extraInfos = {"isRequired:true"}) String message,
                                  @KLServiceParameter(code = "dataSourceId", name = "数据源id", description = "数据源id", dataType = "STRING", extraInfos = {"isRequired:true"}) String dataSourceId,
                                  @KLServiceParameter(code = "isAddHistory", name = "是否附带历史记录提问", description = "是否附带历史记录提问", dataType = "Boolean", extraInfos = {"isRequired:false"}) Boolean isAddHistory){
        LocalStoreInfo storeInfo = ThreadLocalUtil.getLocalStoreInfo();
        if(storeInfo == null){
            throw new StatusCodeException(StatusCode.E_BAD_REQUEST, "LLM sendMessage LocalStoreInfo is null");
        }

        Stopwatch s = Stopwatch.createStarted();
        // 获取对应的会话管理器
        Conversation conversation = getConversation(sessionId);
        log.info("创建会话记录，耗时：{}ms", s.elapsed(TimeUnit.MILLISECONDS));

        Message mes = new Message().setRole("user").setContent(message);
        message = getMessage(isAddHistory, conversation, mes);
        log.info("sendMessage sessionId={}, dataSourceId={}, message={}", sessionId, dataSourceId, message);
        // 调用大模型
        String response = sNoStreamLLM(message, dataSourceId);
        log.info("调用，耗时：{}ms", s.elapsed(TimeUnit.MILLISECONDS));
        if(response == null){
            return "大模型调用失败";
        }
        saveMessageToOpenTSDB(sessionId, mes, conversation, storeInfo, response);
        log.info("save to openTSDB，耗时：{}ms", s.elapsed(TimeUnit.MILLISECONDS));
        return response;
    }

    /**
     * 组装消息
     * @param isAddHistory 是否附带历史记录提问
     * @param conversation 对话管理
     * @param mes
     * @return
     */
    private String getMessage(Boolean isAddHistory, Conversation conversation, Message mes){
        JSONArray array = new JSONArray();
        // 添加历史记录
        if((isAddHistory == null || isAddHistory) && !conversation.getQaUnits().isEmpty()){
            array = conversation.qAUnitToJSON();
        }
        array.add(mes);
        return array.toJSONString();
    }

    /**
     * 获取对应的会话管理器
     * @param sessionId 会话id
     * @return
     */
    private Conversation getConversation(String sessionId){
        Conversation conversation = sessionManager.getSession(sessionId);
        if(conversation == null){
            lock.lock();
            try {
                // 再次检查 conversation 是否为 null，避免多个线程同时进入
                conversation = sessionManager.getSession(sessionId);
                if(conversation == null){
                    // 如果会话不存在，则从数据库中获取会话记录
                    List<Map<String, Object>> list = tsdbPersistence.getLlmChatHistory(sessionId);
                    if(list != null && !list.isEmpty()){
                        Object object = list.get(0).get("dps");
                        if(object != null){
                            // 填充会话记录
                            conversation = new Conversation().setSessionId(sessionId);
                            LinkedHashMap<String, Object> map = (LinkedHashMap<String, Object>) object;
                            for(Map.Entry<String, Object> entry : map.entrySet()){
                                String json = entry.getValue().toString();
                                QAUnit qa = new QAUnit();
                                qa.fromJson(json);
                                conversation.addQAUnit(qa);
                            }
                        }
                    }
                    // 此时会话记录还为空，说明数据库没有对应的记录，创建一个空的会话记录
                    if(conversation == null){
                        conversation = new Conversation().setSessionId(sessionId);
                    }
                    sessionManager.startSession(sessionId, conversation);
                }
            }finally {
                lock.unlock();
            }
        }
        return conversation;
    }

    /**
     * 保存对话记录到OpenTSDB
     * @param sessionId 会话id
     * @param mes 用户提问
     * @param conversation 对话记录
     * @param storeInfo 存储信息
     * @param content 回答内容
     */
    public void saveMessageToOpenTSDB(String sessionId, Message mes, Conversation conversation, LocalStoreInfo storeInfo, String content){
        // 创建对话记录
        QAUnit qaUnit = new QAUnit();
        // 用户提问
        qaUnit.setQuestion(mes);
        // 放入本地缓存
        conversation.addQAUnit(qaUnit);
        // openTSDB查询对象
        TSDBLlmSaveDto t = new TSDBLlmSaveDto();
        t.setSessionId(sessionId);
        t.setAbilityCode(storeInfo.getAbilityCode());
        qaUnit.setAnswer(new Message().setRole("assistant").setContent(content));
        t.setContent(qaUnit.toJson(sessionId));
        tsdbPersistence.saveLlmChatHistory(t);
    }

    @KLServiceDefinition(code = "sendMessageStream", name = "发送消息-流", description = "对话")
    @KLServiceResult(code = "result", name = "返回结果", description = "以流的形式返回", dataType = "Flux")
    public Flux<String> sendMessageStream(@KLServiceParameter(code = "sessionId", name = "会话id", description = "会话id", dataType = "STRING", extraInfos = {"isRequired:true"}) String sessionId,
                                          @KLServiceParameter(code = "message", name = "提问消息", description = "消息提问", dataType = "STRING", extraInfos = {"isRequired:true"}) String message,
                                          @KLServiceParameter(code = "dataSourceId", name = "数据源id", description = "数据源id", dataType = "STRING", extraInfos = {"isRequired:true"}) String dataSourceId,
                                          @KLServiceParameter(code = "isAddHistory", name = "是否附带历史记录提问", description = "是否附带历史记录提问", dataType = "Boolean", extraInfos = {"isRequired:false"}) Boolean isAddHistory){
        LocalStoreInfo storeInfo = ThreadLocalUtil.getLocalStoreInfo();
        if(storeInfo == null){
            return Flux.just("LLM sendMessageStream LocalStoreInfo is null");
        }

        Stopwatch s = Stopwatch.createStarted();
        // 获取对应的会话管理器
        Conversation conversation = getConversation(sessionId);
        log.info("创建会话记录，耗时：{}ms", s.elapsed(TimeUnit.MILLISECONDS));

        // 添加历史记录
        Message mes = new Message().setRole("user").setContent(message);
        message = getMessage(isAddHistory, conversation, mes);
        log.info("sendMessageStream sessionId={}, dataSourceId={}, message={}", sessionId, dataSourceId, message);
        // 调用大模型
        Flux<String> flux = sStreamLLM(message, dataSourceId);
        log.info("调用，耗时：{}ms", s.elapsed(TimeUnit.MILLISECONDS));
        // 使用 doOnNext 处理每个元素
        StringBuilder sb = new StringBuilder();
        // 在这里可以对每个元素进行处理
        flux = flux.doOnNext(sb::append);
        // 处理完成时的逻辑
        flux = flux.doOnComplete(() -> {
            String content = sb.toString();
            log.info("Flux 完成，收集到的数据: {}", content);
            saveMessageToOpenTSDB(sessionId, mes, conversation, storeInfo, content);
            log.info("save to openTSDB，耗时：{}ms", s.elapsed(TimeUnit.MILLISECONDS));
        });
        return flux;
    }

    @KLServiceDefinition(code = "conversationRecord", name = "获取对话记录", description = "获取大模型历史对话记录")
    @KLServiceResult(code = "result", name = "返回结果", description = "返回结果", dataType = "JSON")
    public JSONObject conversationRecord(@KLServiceParameter(code = "sessionId", name = "会话id", description = "会话id", dataType = "STRING", extraInfos = {"isRequired:true"}) String sessionId){
        Conversation conversation = getConversation(sessionId);
        return conversation.toJson();
    }

}
