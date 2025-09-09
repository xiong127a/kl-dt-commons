package com.zb.kl.kldtskeleton.skeleton.agent;

import com.zb.kl.kldtmetadata.metadata.annotations.KLDigitalTwin;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceParameter;
import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtmetadata.types.DataType;
import com.zb.kl.kldtmetadata.types.basictypes.IBasicType;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.kldtskeleton.entity.AgentState;
import com.zb.kl.kldtskeleton.entity.AssociationEntity;
import com.zb.kl.kldtskeleton.managers.DigitalTwinManager;
import com.zb.kl.kldtskeleton.skeleton.DigitalTwin;
import lombok.AccessLevel;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @date 2025/9/3 10:13
 * @author chenghuikang
 * @version 1.0
 * @description 协同规划智能体
 **/

@Slf4j
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
@KLDigitalTwin(code = "CollaborativePlanningAgent", name = "协同规划智能体", description = "协同规划智能体")
public class CollaborativePlanningAgent extends ToolAgent {
    final String RELATION_A2A = "REF_Collaborative_A2A";

    @Override
    public DataSet addOrganizationEntity(String entityName, String entityCode, String twinCode, String twinName, String organizationId, String description, String abilityCode, Integer entityType, String relationCode, String relationName, String primaryEntityCode, String secondaryEntityCode, DataSet settingInfo, String userId, String userName) throws Exception {
        // todo 添加【协同A2A协议代理】【协同智能体】关系
        return super.addOrganizationEntity(entityName, entityCode, twinCode, twinName, organizationId, description, abilityCode, entityType, relationCode, relationName, primaryEntityCode, secondaryEntityCode, settingInfo, userId, userName);
    }

    @Override
    public Flux<String> executeTask(
            @KLServiceParameter(code = "task", name = "用户问题", description = "用户问题", dataType = "STRING", extraInfos = {"isRequired:true"}) String task,
            @KLServiceParameter(code = "userId", name = "用户id", description = "用户id", dataType = "STRING", extraInfos = {"isRequired:true"}) String userId,
            @KLServiceParameter(code = "sessionId", name = "会话id", description = "会话id", dataType = "STRING", extraInfos = {"isRequired:true"}) String sessionId,
            @KLServiceParameter(code = "withPlan", name = "是否使用规划功能", description = "是否使用规划功能：是-true，否-false", dataType = "BOOLEAN", extraInfos = {"isRequired:false"}) Boolean withPlan,
            @KLServiceParameter(code = "historicalQuantity", name = "请求大模型时，携带的会话历史记录数量", description = "请求大模型时，携带的会话历史记录数量（每次prompt提问属于一次历史记录）", dataType = "INT", extraInfos = {"isRequired:false"}) Integer historicalQuantity
    ) {
        log.info("执行任务:task={} userId={} sessionId={} withPlan={}", task, userId, sessionId, withPlan);

        // 创建一个 Sink，用于发布实时数据流
        Sinks.Many<String> eventSink = Sinks.many().multicast().onBackpressureBuffer();

        // 通过【协同A2A协议代理】关系找到相关智能体
        try {
            if (null != getAgentState() && !AgentState.IDLE.equals(getAgentState())) {
                eventSink.tryEmitNext("智能体状态非空闲，请稍后再试\\n");
                eventSink.tryEmitComplete();
                return eventSink.asFlux();
            }

            DataSet a2AProtocolProxyDataSet = getRelationEntityCode(RELATION_A2A, "A2AProtocolProxy", false, false);
            KVCollection firstRow = a2AProtocolProxyDataSet.getFirstRow();
            if (firstRow.isEmpty()) {
                log.error("没有找到【协同A2A协议代理】关系相关智能体");
                eventSink.tryEmitNext("没有找到【协同A2A协议代理】关系相关智能体\\n");
                eventSink.tryEmitComplete();
                return eventSink.asFlux();
            }

            DigitalTwin a2AProtocolProxy = DigitalTwinManager.getInstance().getEntity("A2AProtocolProxy");
            if (null == a2AProtocolProxy) {
                log.error("A2AProtocolProxy智能体未初始化成功，请在管理平台重新编辑并保存一下。");
                eventSink.tryEmitNext("A2AProtocolProxy智能体未初始化成功，请在管理平台重新编辑并保存一下。\\n");
                eventSink.tryEmitComplete();
                return eventSink.asFlux();
            }
            List<Map<String, Object>> list = new ArrayList<>();

            Object relationEntities = firstRow.getValue("relationEntities");
            IBasicType<AssociationEntity.RelatedEntity, List<AssociationEntity.RelatedEntity>> iBasicType = DataType.convertToPrimitive(relationEntities, DataType.ARRAY);
            Map<String, Object> map;
            for (AssociationEntity.RelatedEntity relatedEntity : iBasicType.getValue()) {
                // 获取相关智能体的agentCard信息
                Object agentCardObj = a2AProtocolProxy.executeService("agentCard", null);
                if (null == agentCardObj){
                    log.error("获取【{}】智能体的agentCard信息失败", relatedEntity.getRelationEntityCode());
                    continue;
                }
                map = new HashMap<>();
                map.put("entityCode", relatedEntity.getRelationEntityCode());
                map.put("agentCard", agentCardObj);
                list.add(map);
            }



        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        // 获取相关智能体的agentCard信息，将当前任务、相关智能体agentCard信息、相关智能体code发送给大模型，让大模型根据每个智能体的技能去拆分任务

        // 按照步骤分智能体去执行，【获取每步执行结果，将当前步骤任务及执行结果给大模型，让其判断是否执行成功，是否需要重新执行】

        // 分步骤执行及结果输出，最终结果返回
        return super.executeTask(task, userId, sessionId, withPlan, historicalQuantity);
    }
}
