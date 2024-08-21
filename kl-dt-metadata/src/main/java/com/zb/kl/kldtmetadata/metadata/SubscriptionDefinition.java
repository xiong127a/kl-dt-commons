package com.zb.kl.kldtmetadata.metadata;

import com.zb.kl.kldtmetadata.types.BaseObject;
import com.zb.kl.kldtmetadata.types.ModelType;
import com.zb.kl.kldtmetadata.types.ProcessType;
import com.zb.kl.kldtmetadata.utils.EventIDUtils;

import java.util.Map;

/**
 * 订阅定义
 *
 * @author qianyue
 * @since 2024-04-15
 */
public class SubscriptionDefinition extends BaseObject {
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
    private ModelType sourceType;

    /**
     * 属性告警或变化事件的属性名
     */
    private String sourceProperty;

    /**
     * 是否启用生效
     */
    private boolean enabled;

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

        return EventIDUtils.generateEventUid(null, sourceType, sourceEntity, sourceEntityCode, eventName);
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

    public ModelType getSourceType() {
        return sourceType;
    }

    public void setSourceType(ModelType sourceType) {
        this.sourceType = sourceType;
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
}
