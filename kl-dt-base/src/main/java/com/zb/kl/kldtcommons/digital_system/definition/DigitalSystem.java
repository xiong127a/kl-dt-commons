package com.zb.kl.kldtcommons.digital_system.definition;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.Maps;
import com.zb.kl.kldtcommons.entity.DtEvent;
import com.zb.kl.kldtcommons.entity.EventRouter;
import com.zb.kl.kldtcommons.entity.PublisherReference;
import com.zb.kl.kldtcommons.enums.DbType;
import com.zb.kl.kldtcommons.metadata.DigitalSystemDefinition;
import com.zb.kl.kldtcommons.metadata.EventDefinition;
import com.zb.kl.kldtcommons.metadata.FieldDefinition;
import com.zb.kl.kldtcommons.parser.managers.InternalDigitalSystemManager;
import com.zb.kl.kldtcommons.skeleton.BaseSkeleton;
import com.zb.kl.kldtcommons.types.DataSet;
import com.zb.kl.kldtcommons.types.ModelType;
import com.zb.kl.kldtcommons.types.OriginType;
import lombok.extern.slf4j.Slf4j;
import com.zb.kl.kldtcommons.service.IEventProvider;
import org.json.JSONObject;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * @author: guo hao
 * @date: 2024/1/31 17:34
 * @description: digital system
 */
@Slf4j
public abstract class DigitalSystem<T extends DigitalSystemConnParam> extends BaseSkeleton implements IEventProvider {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    /**
     * 数字系统 code
     */
    private String digitalSystemCode;

    /**
     * 连接参数
     */
    private T connParam;

    private final Map<String, EventDefinition> eventDefinitionMap = Maps.newHashMap();

    public Class<T> getTypeClass() {
        Type superClass = getClass().getGenericSuperclass();
        ParameterizedType parameterizedType = (ParameterizedType) superClass;
        Type[] typeArguments = parameterizedType.getActualTypeArguments();
        return (Class<T>) typeArguments[0];
    }

    /**
     * 初始化数字系统
     * @param connParam
     */
    public abstract void init(T connParam);

    /**
     * 校验连接状态
     * @return
     */
    public abstract boolean checkConnected();

    /**
     * 获取数字系统名称
     * @return
     */
    @Override
    public String getName() {
        return this.connParam.getName();
    }

    /**
     * 获取数字系统 db type
     * @return
     */
    public DbType getDbType() {
        return this.connParam.getDbType();
    }

    public T getConnParam() {
        return connParam;
    }

    public void setConnParam(T connParam) {
        this.connParam = connParam;
    }

    @Override
    public OriginType getOrigin() {
        return OriginType.Extension;
    }

    @Override
    public void initializeEntity() {
        init(connParam);
    }

    @Override
    public void cleanupEntity() {

    }

    public void setEventDefinitionMap(List<EventDefinition> eventDefinitions) {
        if (CollUtil.isEmpty(eventDefinitions)) {
            log.error("DigitalSystem setEventDefinitionMap error ! EventDefinitions cannot be blank !");

            return;
        }

        for (EventDefinition eventDefinition : eventDefinitions) {
            String name = eventDefinition.getName();

            eventDefinitionMap.put(name, eventDefinition);
        }
    }

    public String getDigitalSystemCode() {
        return digitalSystemCode;
    }

    public void setDigitalSystemCode(String digitalSystemCode) {
        this.digitalSystemCode = digitalSystemCode;
    }

    @Override
    public ModelType getModelType() {
        return ModelType.DigitalSystem;
    }

    public static DigitalSystem<DigitalSystemConnParam> fromDocument(DigitalSystemDefinition definition) {
        DigitalSystemData digitalSystemData = definition.getDigitalSystemData();
        String digitalSystemConnectionPath = digitalSystemData.getDigitalSystemConnectionPath();
        String digitalSystemPath = digitalSystemData.getDigitalSystemPath();

        if (StrUtil.isBlank(digitalSystemConnectionPath) || StrUtil.isBlank(digitalSystemPath)) {
            log.error("digitalSystem class or connection class not be blank !");

            return null;
        }

        try {
            Class<? extends DigitalSystemConnParam> connectionClazz = Class.forName(digitalSystemConnectionPath).asSubclass(DigitalSystemConnParam.class);
            DigitalSystemConnParam digitalSystemConnection = OBJECT_MAPPER.convertValue(definition.getDigitalSystemConnParam(), connectionClazz);

            DigitalSystem digitalSystem = Class.forName(digitalSystemPath).asSubclass(DigitalSystem.class).getDeclaredConstructor().newInstance();

            digitalSystem.setConnParam(digitalSystemConnection);
//            digitalSystem.init(digitalSystemConnection);
            digitalSystem.setDigitalSystemCode(digitalSystemData.getDigitalSystemCode());
            digitalSystem.setId(digitalSystemData.getId());

            InternalDigitalSystemManager internalDigitalSystemManager = InternalDigitalSystemManager.getInstance();
            DigitalSystemDefinition digitalSystemDefinition = internalDigitalSystemManager.get(digitalSystemData.getDigitalSystemCode());

            if (null != digitalSystemDefinition && CollUtil.isNotEmpty(digitalSystemDefinition.getEvents())){
                digitalSystem.setEventDefinitionMap(digitalSystemDefinition.getEvents());
            }

            return digitalSystem;
        } catch (ClassNotFoundException e) {
            log.error("ClassNotFoundException error !", e);
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException | NoSuchMethodException e) {
            log.error("Class new instance error !", e);
        }

        return null;
    }

    @Override
    public void fireEvent(String eventCode, DateTime dateTime, DataSet dataSet) throws Exception {
        EventDefinition eventDefinition = getEventDefinition(eventCode);

        fireEvent(eventDefinition, dateTime, dataSet);
    }

    @Override
    public void fireEvent(EventDefinition eventDefinition, DateTime dateTime, DataSet dataSet) throws Exception {
        List<FieldDefinition> fields = eventDefinition.getFields();

        DataSet eventData = DataSet.fromFieldDefinitions(fields, dataSet);
        DtEvent dtEvent = DtEvent.builder()
                .eventName(eventDefinition.getName())
                .sourceEntity(digitalSystemCode)
                .sourceType(getModelType())
                .eventTime(DateTime.now())
                .eventData(eventData)
                .build();

        PublisherReference publisher = new PublisherReference();
        publisher.setEventProvider(this);

        EventRouter eventRouter = EventRouter.getInstance();
        eventRouter.sendEvent(publisher, dtEvent);
    }

    @Override
    public Map<String, EventDefinition> getEventDefinitions() {
        return eventDefinitionMap;
    }


    @Override
    public EventDefinition getEventDefinition(String eventName) {
        return eventDefinitionMap.get(eventName);
    }

    /**
     * check params
     * @param params
     * @return
     */
    public boolean checkParams(Object... params) {
        if (ObjectUtils.isEmpty(params)) {
            return false;
        }

        for (Object param : params) {
            if (!ObjectUtils.isEmpty(param)) {
                continue;
            }

            return false;
        }

        return true;
    }

    /**
     * json array to List< Map< String, object>>
     * @param list
     * @return
     */
    public List<Map<String, Object>> jsonArrayToListMap(List<JSONObject> list) {
        if (CollectionUtils.isEmpty(list)) {
            return Collections.emptyList();
        }

        Map<String, Object> map;
        List<Map<String, Object>> result = new ArrayList<>(list.size());
        for (JSONObject object : list) {
            map = object.toMap();
            result.add(map);
        }
        return result;
    }
}
