package com.zb.kl.kldtmetadata.metadata;

import com.zb.kl.kldtmetadata.types.BaseObject;
import com.zb.kl.kldtmetadata.types.ISourceObject;
import com.zb.kl.kldtmetadata.types.ModelType;
import com.zb.kl.kldtmetadata.types.ProcessType;
import com.zb.kl.kldtmetadata.utils.EventIDUtils;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 订阅定义
 *
 * @author qianyue
 * @since 2024-04-15
 */
public class SubscriptionDefinition extends BaseObject implements ISourceObject {

    /**
     * 事件源code
     */
    private String eventCode;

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
     * 事件源名称
     */
    private String eventName;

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

    public String getAbilityId() {
        return abilityId;
    }

    public void setAbilityId(String abilityId) {
        this.abilityId = abilityId;
    }

    public String generateEventUid(String sourceEntityCode) throws Exception {

        return EventIDUtils.generateEventUid(null, sourceModelType, sourceEntity, sourceEntityCode, eventName);
    }

    public String getSourceEntity() {
        return sourceEntity;
    }
    public String getSourceEntityCode() {
        return sourceEntityCode;
    }

    public void setSourceEntity(String sourceEntity) {
        this.sourceEntity = sourceEntity;
    }

    public ModelType getSourceModelType() {
        return sourceModelType;
    }

    public void setSourceModelType(ModelType sourceModelType) {
        this.sourceModelType = sourceModelType;
    }

    public String getSourceProperty() {
        return sourceProperty;
    }

    public void setSourceProperty(String sourceProperty) {
        this.sourceProperty = sourceProperty;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getEventName() {
        return eventName;
    }

    public void setEventName(String eventName) {
        this.eventName = eventName;
    }

    public String getAlertName() {
        return alertName;
    }

    public void setAlertName(String alertName) {
        this.alertName = alertName;
    }

    public ProcessType getProcessType() {
        return processType;
    }

    public void setProcessType(ProcessType processType) {
        this.processType = processType;
    }

    public Map<String, Object> getExtraInfos() {
        return extraInfos;
    }

    public void setExtraInfos(Map<String, Object> extraInfos) {
        this.extraInfos = extraInfos;
    }

    public String getHandler() {
        return handler;
    }

    public void setHandler(String handler) {
        this.handler = handler;
    }

    public ServiceImplementationDefinition buildServiceImplDefinition() {

        ServiceImplementationDefinition definition = new ServiceImplementationDefinition();
        definition.setName(getName());

        definition.setProcessType(getProcessType().name());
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
    static class Trigger {
        /**
         * 事件源孪生体/数据源编码
         */
        String triggerCode;

        /**
         * 事件源实体集类型（ALL、STATIC、RULE）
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
         * 根据事件类型定义，属性、服务、关系等的编码
         */
        String memberCode;
    }

    @Setter
    @Getter
    static class Subscriber {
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
    static class Callback {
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
