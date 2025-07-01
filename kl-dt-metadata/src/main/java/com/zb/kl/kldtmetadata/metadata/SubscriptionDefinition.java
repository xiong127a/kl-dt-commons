package com.zb.kl.kldtmetadata.metadata;

import com.zb.kl.kldtmetadata.types.BaseObject;
import com.zb.kl.kldtmetadata.types.ISourceObject;
import com.zb.kl.kldtmetadata.types.ModelType;
import com.zb.kl.kldtmetadata.types.ProcessType;
import com.zb.kl.kldtmetadata.utils.EventIDUtils;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 订阅定义
 *
 * @author qianyue
 * @since 2024-04-15
 */
@Getter
@Setter
@Slf4j
@ToString
public class SubscriptionDefinition extends BaseObject implements ISourceObject {

    /**
     * 事件源code
     */
    private String eventCode;

    /**
     * 事件源名称
     */
    private String eventName;

    /**
     * 是否启用生效
     */
    private boolean enabled;

    /**
     * 是否异步执行，默认false
     */
    private boolean async;

    /**
     * 触发信息
     */
    private Trigger trigger;

    /**
     * 订阅信息
     */
    private Subscriber subscriber;

    /**
     * 回调
     */
    private Callback callback;

    /**
     * 来源类型
     */
    private String sourceType;

    /**
     * 来源code
     */
    private String sourceCode;

    /**
     * 能力中心id
     */
    private String abilityId;

    /**
     * 事件源实体id
     */
    private String sourceEntity;

    /**
     * 硬件源实例id
     */
    private String sourceEntityCode;

    /**
     * 事件源实体类型
     */
    private ModelType sourceModelType;

    /**
     * 属性告警或变化事件的属性名
     */
    private String sourceProperty;

    /**
     * 非属性告警或事件变化时，此字段为null
     */
    private String alertName;

    /**
     * 执行器类型
     */
    private ProcessType processType;

    /**
     * 处理器，执行器类型是JAVA时，调用此handler方法
     */
    private String handler;

    /**
     * 扩展信息
     */
    private Map<String, Object> extraInfos;

    private UUID uuid;

    public String generateEventUid(String sourceEntityCode) throws Exception {

        return EventIDUtils.generateEventUid(null, sourceModelType, sourceEntity, sourceEntityCode, eventName);
    }

    public String generateTopic() {
        if (null == trigger.triggerCode || null == eventCode) {
            log.error("Generate event topic lack triggerCode eventCode");

            return null;
        }

        return String.format("%s#%s", trigger.triggerCode, eventCode);
    }

    public ServiceImplementationDefinition buildServiceImplDefinition() {

        ServiceImplementationDefinition definition = new ServiceImplementationDefinition();
        definition.setCode(getCode());

        definition.setProcessType(callback.processType);
      /*Map<String, Object> map = new HashMap<>();
      map.put("code", service.getCode());
      definition.setExtraInfos(map);*/
        definition.setExtraInfos(getExtraInfos());

        return definition;
    }

    @Override
    public String getSourceType() {
        return sourceType;
    }

    @Override
    public void setSourceType(String sourceType) {
        this.sourceType = sourceType;
    }

    @Override
    public String getSourceCode() {
        return sourceCode;
    }

    @Override
    public void setSourceCode(String sourceCode) {
        this.sourceCode = sourceCode;
    }

    @Setter
    @Getter
    @ToString
    public static class Trigger {
        /**
         * 事件源孪生体/数据源编码
         */
        String triggerCode;

        /**
         * 事件源类型（孪生体、数字系统）
         */
        ModelType triggerType;

        /**
         * 事件源实体集类型（ALL、STATIC、RULE、SELF、RELATION）
         */
        String entitySetType;

        /**
         * 事件源实体集（trigger_entity_set_type=STATIC时使用）
         */
        List<String> entitySet = new ArrayList<>();

        /**
         * 实体集筛选规则code（trigger_entity_set_type=RULE时使用）
         */
        String entityRuleCode;

        /**
         * 实体集关系code（trigger_entity_set_type=RELATION时使用）
         */
        String entityRelationCode;

        /**
         * 根据事件类型定义，属性、服务、关系等的编码
         */
        String memberCode;
    }

    @Setter
    @Getter
    @ToString
    public static class Subscriber {
        /**
         * 订阅者实体集类型（ALL、STATIC、RULE）
         */
        String entitySetType;

        /**
         * 事件源实体集（subscriber_entity_set_type=STATIC时使用）
         */
        List<String> entitySet = new ArrayList<>();

        /**
         * 实体集筛选规则code（subscriber_entity_set_type=RULE时使用）
         */
        String entityRuleCode;
    }

    @Setter
    @Getter
    @ToString
    public static class Callback {
        /**
         * 回调处理器类型（JS、DIGITAL_THREAD、RULE）
         */
        String processType;

        /**
         * 回调处理器编码，JS类型时为源码
         */
        String processCode;
    }
}
