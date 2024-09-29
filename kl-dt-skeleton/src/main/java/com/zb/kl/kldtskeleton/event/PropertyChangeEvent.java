package com.zb.kl.kldtskeleton.event;


import cn.hutool.core.collection.CollUtil;
import com.zb.kl.kldtcommons.common.Constant;
import com.zb.kl.kldtcommons.common.attr.AttrDynamic;
import com.zb.kl.kldtmetadata.metadata.EventDefinition;
import com.zb.kl.kldtmetadata.metadata.SubscriptionDefinition;
import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtmetadata.types.TimeValue;
import com.zb.kl.kldtmetadata.types.basictypes.BasicString;
import com.zb.kl.kldtmetadata.types.basictypes.BasicVariant;
import com.zb.kl.kldtmetadata.types.basictypes.IBasicType;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.kldtmetadata.utils.DataSchemaDefinitionFactory;
import com.zb.kl.kldtmetadata.utils.DataSetInstanceFactory;
import com.zb.kl.kldtskeleton.entity.EventTopic;
import com.zb.kl.kldtskeleton.eventrouting.EventRouter;
import com.zb.kl.kldtskeleton.skeleton.BaseSkeleton;
import com.zb.kl.kldtskeleton.skeleton.DigitalTwinOption;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;

import java.util.*;

/**
 * @Author: wyt
 * @CreateTime: 2024-09-27  16:10
 * @Description: TODO
 */
@Slf4j
@Getter
public class PropertyChangeEvent implements IEventProvider {



    private static final String EVENT_ENTITY_DATA_CHANGE = "EVENT_EntityDataChange";

    BaseSkeleton baseSkeleton;
    EventRouter eventRouter = EventRouter.getInstance();

    public PropertyChangeEvent(BaseSkeleton baseSkeleton) {
        this.baseSkeleton = baseSkeleton;
    }

    @Override
    public BaseSkeleton getSkeleton() {
        return this.baseSkeleton;
    }

    @Override
    public String getCacheKey() {
        return Constant.DIGITAL_TWIN_EVENT_TOPIC;
    }

    @Override
    public Logger getLogger() {
        return log;
    }

    @Override
    public Map<String, EventDefinition> getEventDefinitions() {
        return baseSkeleton.option(DigitalTwinOption.EVENT_DEFINITION_MAP);
    }

    @Override
    public void eventHandler(AttrDynamic params) {
        try {
            String propertyName = params.getAttr("propertyName");
            String aspectPropName = params.getAttr("aspectPropName");
            String abilityCode = params.getAttr("abilityCode");
            TimeValue oldValue = params.getAttr("oldValue");
            IBasicType propertyValue = params.getAttr("propertyValue");
            EventDefinition eventDefinition = getEventDefinition(EVENT_ENTITY_DATA_CHANGE);
            if (eventDefinition == null) {
                return;
            }
            EventRouter eventRouter = EventRouter.getInstance();
            String memberCode = propertyName+"#"+aspectPropName;
            //TODO: 待完善
            String topic = eventRouter.generateTopic(abilityCode, baseSkeleton.getCode(), EVENT_ENTITY_DATA_CHANGE, memberCode,
                    null, null, null, null);

            Object value = eventRouter.getIgniteCacheAble().getHashValue(Constant.DIGITAL_TWIN_EVENT_TOPIC, topic);
            if(value == null) {
                // 无topic
                return;
            }
            EventTopic eventTopic = eventRouter.getObjectMapper().readValue(value.toString(), EventTopic.class);
            Map<String, List<SubscriptionDefinition>> subscribedEventCodes = eventTopic.getSubscribedEventCodes();
            List<SubscriptionDefinition> subscribedCodes = subscribedEventCodes.get(memberCode);

            // 没有订阅者订阅该事件
            if(CollUtil.isEmpty(subscribedCodes)){
                return;
            }
            // 获取该事件所有订阅者所在ip
            List<UUID> uuidList = subscribedCodes.stream().map(SubscriptionDefinition::getUuid).toList();
            Set<UUID> ips = new HashSet<>(uuidList);
            log.info("propertyChangeEvent {} topic: {},  memberCode: {}", Constant.DIGITAL_TWIN_EVENT_TOPIC, topic, memberCode);
            DataSet dataSet = DataSetInstanceFactory.createDataSetFromDataSchema(DataSchemaDefinitionFactory.CHECK_SCRIPT_RESULT);
            KVCollection result = new KVCollection();
            result.put("propertyCode", new BasicString(propertyName));
            if (null != oldValue.getValue()) {
                result.put("oldValue", BasicVariant.convertFromObject(oldValue.getValue()));
            } else {
                result.put("oldValue", null);
            }
            result.put("newValue", BasicVariant.convertFromObject(propertyValue));
            dataSet.addRow(result);
            fireEvent(EVENT_ENTITY_DATA_CHANGE, dataSet, ips);
            log.info("propertyChangeEvent {} success", memberCode);
        } catch (Exception e) {
            log.error("propertyChangeEvent error", e);
        }
    }

}
