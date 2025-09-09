package com.zb.kl.kldtskeleton.digital_system.definition;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.date.DateTime;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.Maps;
import com.zb.kl.kldtcommons.common.exceptions.CommonException;
import com.zb.kl.kldtcommons.common.exceptions.StatusCode;
import com.zb.kl.kldtcommons.common.exceptions.StatusCodeException;
import com.zb.kl.kldtcommons.enums.DbType;
import com.zb.kl.kldtmetadata.metadata.*;
import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtmetadata.types.ModelType;
import com.zb.kl.kldtmetadata.types.OriginType;
import com.zb.kl.kldtmetadata.types.basictypes.IBasicType;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.kldtskeleton.entity.DtEvent;
import com.zb.kl.kldtskeleton.eventrouting.EventRouter;
import com.zb.kl.kldtskeleton.handlers.IServiceHandler;
import com.zb.kl.kldtskeleton.llm.ILLMService;
import com.zb.kl.kldtskeleton.service.IEventProvider;
import com.zb.kl.kldtskeleton.service.IServiceProvider;
import com.zb.kl.kldtskeleton.skeleton.BaseSkeleton;
import com.zb.kl.kldtskeleton.skeleton.DigitalTwin;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author: guo hao
 * @date: 2024/1/31 17:34
 * @description: digital system
 */
@Slf4j
@Getter
@Setter
public abstract class DigitalSystem<T extends DigitalSystemConnParam> extends BaseSkeleton implements IEventProvider, IServiceProvider {
    private static final ObjectMapper objectMapper = new ObjectMapper();
    private final Map<String, EventDefinition> eventDefinitionMap = Maps.newHashMap();
    /**
     * 能力中心 code
     */
    private String abilityCode;
    /**
     * 数字系统 code
     */
    private String digitalSystemCode;
    private DigitalSystemDefinition definition;

    private ILLMService llmService;

    /**
     * 连接参数
     */
    private T connParam;
    private Map<String, ServiceDefinition> serviceDefinitionMap;
    private Map<String, ServiceImplementationDefinition> serviceImplementationDefinitionMap;
    /*Handler collection*/
    private Map<String, IServiceHandler> serviceHandlerCollection;

    private static Class<? extends DigitalSystem> getSkeletonClass(DigitalSystemDefinition document) throws ClassNotFoundException {

        if (null == document || null == document.getSkeleton()) {

            return null;
        }

        ClassLoader classLoader = document.getClassLoader();
        if (null == classLoader) {

            classLoader = DigitalTwin.class.getClassLoader();
        }

        return Class.forName(document.getSkeleton(), true, classLoader).asSubclass(DigitalSystem.class);
    }

    private static Class<? extends ILLMService> getLLMService(DigitalSystemDefinition document) throws ClassNotFoundException {
        if (null == document || null == document.getSkeleton()) {
            return null;
        }

        ClassLoader classLoader = document.getClassLoader();
        if (null == classLoader) {
            classLoader = DigitalTwin.class.getClassLoader();
        }

        return Class.forName(document.getSkeleton(), true, classLoader).asSubclass(ILLMService.class);
    }


    public static DigitalSystem<DigitalSystemConnParam> fromDocument(DigitalSystemDefinition definition) {
        try {
            DigitalSystem digitalSystem = null;
            if("LLM".equals(definition.getDigitalSystemConnParam().get("dbType"))){
                ILLMService service = getLLMService(definition).asSubclass(ILLMService.class).getDeclaredConstructor().newInstance();
                service.getDigitalSystem().llmService = service;
                digitalSystem = service.getDigitalSystem();
            }else{
                digitalSystem = getSkeletonClass(definition).asSubclass(DigitalSystem.class).getDeclaredConstructor().newInstance();
            }
            digitalSystem.setDigitalSystemCode(definition.getCode());
            digitalSystem.setDefinition(definition);
            digitalSystem.setServiceDefinitionMap(definition.getServices());
            digitalSystem.setServiceImplementationDefinitionMap(definition.getServiceImplementations());
            digitalSystem.setEventDefinitionMap(definition.getEvents());

            return digitalSystem;
        } catch (ClassNotFoundException e) {
            log.error("ClassNotFoundException error !", e);

            throw CommonException.error("ClassNotFoundException error !", e);
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException |
                 NoSuchMethodException e) {
            log.error("Class new instance error !", e);

            throw CommonException.error("Class new instance error !", e);
        }
    }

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
    public String getCode() {
        return this.connParam == null ? "" : this.connParam.getName();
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
        try {
            Class<? extends DigitalSystemConnParam> connectionClazz = Class.forName(getTypeClass().getName()).asSubclass(DigitalSystemConnParam.class);
            DigitalSystemConnParam digitalSystemConnection = objectMapper.convertValue(definition.getDigitalSystemConnParam(), connectionClazz);

            //todo 数字系统管理器中使用code作为键,定义中也使用code作为键
            setConnParam((T) digitalSystemConnection);
            setId(Convert.toStr(definition.getDigitalSystemConnParam().get("id")));
            init(connParam);
            initializeHandlers();
        } catch (Exception e) {
            throw new RuntimeException("Digital system init error !", e);
        }
    }

    public final void initializeHandlers() {
        try {
            Class<? extends DigitalSystem> clazz = getSkeletonClass(definition);

            /* 1.initialize handler*/
            if (null != serviceHandlerCollection) {
                log.warn("DigitalTwin [{}] [{}] handler already initialized.", getCode(), serviceHandlerCollection.size());
            } else {
                serviceHandlerCollection = initializeHandlers(this, clazz, serviceImplementationDefinitionMap);
            }

        } catch (Exception ex) {
            log.error("DigitalTwin [{}] initialize failed.", getCode());

            throw new RuntimeException(ex);
        }
    }

    protected KVCollection getKvCollection(String serviceCode, KVCollection params) throws StatusCodeException {
        ServiceDefinition serviceDefinition = getServiceDefinition(serviceCode);

        if (log.isDebugEnabled()) {
            StringBuilder sb = new StringBuilder();
            if (params != null) {

                Set<String> paramSet = params.keySet();
                for (String param : paramSet) {
                    sb.append(param).append("=").append(params.getStringValue(param)).append("; ");
                }
            }

            log.debug("[{}] Process start: {}({})", getCode(), serviceCode, params == null ? "NULL..." : sb.toString());
        }

        if (null == serviceDefinition) {
            throw new StatusCodeException(StatusCode.E_NOT_IMPLEMENTED,
                    "DigitalTwin [" + getCode() + "] does not implement [" + serviceCode + "]");
        }

        if (params == null) {
            params = new KVCollection();
        }

        for (FieldDefinition parameter : serviceDefinition.getParameters()) {
            if (!params.containsKey(parameter.getCode())) {
                IBasicType<?, ?> defaultValue = parameter.getDefaultValue();

                if (defaultValue != null) {
                    params.put(parameter.getCode(), defaultValue);
                }
            }
        }
        return params;
    }

    @Override
    public Object executeService(String serviceCode, KVCollection params) throws Exception {
        params = getKvCollection(serviceCode, params);

        IServiceHandler handler = serviceHandlerCollection.get(serviceCode);

        if (handler != null) {
            return handler.processService(this, params);
        }

        throw new StatusCodeException(StatusCode.E_NOT_IMPLEMENTED, "No handler defined for "
                + serviceCode + "] on thing [" + getCode() + "]");
    }

    @Override
    public void cleanupEntity() {

    }

    public void setEventDefinitionMap(List<EventDefinition> eventDefinitions) {
        if (CollUtil.isEmpty(eventDefinitions)) {
            log.warn("EventDefinitions is blank. Not set eventDefinitionMap property.");

            return;
        }

        for (EventDefinition eventDefinition : eventDefinitions) {
            String name = eventDefinition.getCode();

            eventDefinitionMap.put(name, eventDefinition);
        }
    }

    public String getDigitalSystemCode() {
        return digitalSystemCode;
    }

    public void setDigitalSystemCode(String digitalSystemCode) {
        this.digitalSystemCode = digitalSystemCode;
    }

    public DigitalSystemDefinition getDefinition() {
        return definition;
    }

    @Override
    public ModelType getModelType() {
        return ModelType.DigitalSystem;
    }

    private void setDefinition(DigitalSystemDefinition definition) {
        this.definition = definition;
    }

    @Override
    public void fireEvent(String eventCode, DateTime dateTime, DataSet dataSet) throws Exception {
        EventDefinition eventDefinition = getEventDefinition(eventCode);

        List<FieldDefinition> fields = eventDefinition.getFields();

        DataSet eventData = DataSet.fromFieldDefinitions(fields, dataSet);
        DtEvent dtEvent = DtEvent.builder()
                .abilityCode(abilityCode)
                .eventCode(eventDefinition.getCode())
                .triggerCode(digitalSystemCode)
                .triggerEntityCode(getId())
                .sourceEntityCode(getId())
                .sourceType(getModelType())
                .eventTime(dateTime)
                .eventData(eventData)
                .build();

        String cacheKey = EventRouter.getInstance().getMatchTree().cacheKeyCreate(null, getDigitalSystemCode(), eventCode);
        EventRouter.getInstance().sendEvent(cacheKey, dtEvent);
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


    public void setServiceDefinitionMap(List<ServiceDefinition> serviceDefinitions) {
        if (null == serviceDefinitions || serviceDefinitions.isEmpty()) {
            return;
        }

        this.serviceDefinitionMap = serviceDefinitions.stream().collect(Collectors.toMap(ServiceDefinition::getCode, p -> p));
    }

    public void setServiceImplementationDefinitionMap(List<ServiceImplementationDefinition> serviceImplementationDefinitions) {
        if (null == serviceImplementationDefinitions || serviceImplementationDefinitions.isEmpty()) {
            return;
        }

        this.serviceImplementationDefinitionMap = serviceImplementationDefinitions.stream().collect(Collectors.toMap(ServiceImplementationDefinition::getCode, p -> p));
    }

    public void setServiceDefinitionMap(Map<String, ServiceDefinition> serviceDefinitionMap) {
        this.serviceDefinitionMap = serviceDefinitionMap;
    }

    public void setServiceImplementationDefinitionMap(Map<String, ServiceImplementationDefinition> serviceImplementationDefinitionMap) {
        this.serviceImplementationDefinitionMap = serviceImplementationDefinitionMap;
    }

    @Override
    public ServiceDefinition getServiceDefinition(String name) {
        return serviceDefinitionMap.get(name);
    }

    public void setAbilityCode(String abilityCode) {
        this.abilityCode = abilityCode;
    }

    @Override
    public void fireEventNoEventCode(DataSet dataSet) throws Exception {

    }


}
