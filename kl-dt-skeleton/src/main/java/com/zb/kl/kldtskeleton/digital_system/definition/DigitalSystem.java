package com.zb.kl.kldtskeleton.digital_system.definition;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.date.DateTime;
import com.zb.kl.kldtcommons.common.exceptions.CommonException;
import com.zb.kl.kldtcommons.entity.DigitalTwinEntityConfig;
import com.zb.kl.kldtcommons.enums.DbType;
import com.zb.kl.kldtmetadata.metadata.BaseModelDefinition;
import com.zb.kl.kldtmetadata.metadata.DigitalSystemDefinition;
import com.zb.kl.kldtmetadata.metadata.EventDefinition;
import com.zb.kl.kldtmetadata.metadata.FieldDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLDigitalTwin;
import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtmetadata.types.ModelType;
import com.zb.kl.kldtskeleton.entity.DtEvent;
import com.zb.kl.kldtskeleton.eventrouting.EventRouter;
import com.zb.kl.kldtskeleton.llm.ILLMService;
import com.zb.kl.kldtskeleton.managers.DigitalTwinManager;
import com.zb.kl.kldtskeleton.skeleton.DigitalTwin;
import com.zb.kl.kldtskeleton.utils.ThreadLocalUtil;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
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
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author: guo hao
 * @date: 2024/1/31 17:34
 * @description: digital system
 */

@KLDigitalTwin(code = "DigitalSystem", name = "数字系统")
@Getter
@Setter
@Slf4j
public abstract class DigitalSystem<T extends DigitalSystemConnParam, E> extends DigitalTwin {
    private DigitalSystemDefinition definition;

    private ILLMService llmService;
    /**
     * 数字系统 code: KAFKA、MYSQL、DAMENG、LLM、NOAH
     */
    private String digitalSystemCode;
    /**
     * 连接参数
     */
    private T connParam;

    /**
     * <EntityCode, ConfigInfo>
     */
    protected final Map<String, String> configInfoMap = new ConcurrentHashMap<>();

    protected final Map<String, E> entityDatasourceMap = new ConcurrentHashMap<>();

    protected E datasource;

    protected boolean noDigitalSystemEntityInvoke(){
        String twinCode = ThreadLocalUtil.getTwinCode();
        DigitalTwin digitalTwin = DigitalTwinManager.getInstance().getEntity(twinCode);
        return !(digitalTwin instanceof DigitalSystem<?, ?>);
    }

    public static DigitalSystem<?, ?> fromDocument(DigitalSystemDefinition definition) {
        try {
            DigitalSystem<?, ?> digitalSystem;
            if ("LLM".equals(definition.getDigitalSystemConnParam().get("dbType"))) {
                ILLMService service = Class.forName(definition.getSkeleton(), true, DigitalTwin.class.getClassLoader()).asSubclass(ILLMService.class)
                        .getDeclaredConstructor().newInstance();
                service.getDigitalSystem().llmService = service;
                digitalSystem = service.getDigitalSystem();
            } else {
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
     *
     * 初始化数字系统
     * @param connParam
     */
    public abstract void init(T connParam);

    public abstract void init();

    /**
     * 校验连接状态
     * @return
     */
    public abstract boolean checkConnected();

    /**
     * 获取数字系统名称
     * @return
     */
    /*@Override
    public String getCode() {
        return this.connParam == null ? "" : this.connParam.getName();
    }*/

    /**
     * 获取数字系统 db type
     * @return
     */
    public DbType getDbType() {
        return this.connParam.getDbType();
    }

    public void initializeDigitalSystem() {
        try {
            Class<? extends DigitalSystemConnParam> connectionClazz = Class.forName(getTypeClass().getName()).asSubclass(DigitalSystemConnParam.class);
            DigitalSystemConnParam digitalSystemConnection = objectMapper.convertValue(definition.getDigitalSystemConnParam(), connectionClazz);

            setConnParam((T) digitalSystemConnection);
            setId(Convert.toStr(definition.getDigitalSystemConnParam().get("id")));
            init(connParam);
            initializeDigitalSystemHandlers();
        } catch (Exception e) {
            throw new RuntimeException("Digital system init error !", e);
        }
    }

    private static Class<? extends DigitalSystem> getSkeletonClass(BaseModelDefinition document) throws ClassNotFoundException {
        if (null == document || null == document.getSkeleton()) {

            return null;
        }

        ClassLoader classLoader = document.getClassLoader();
        if (null == classLoader) {

            classLoader = DigitalTwin.class.getClassLoader();
        }

        return Class.forName(document.getSkeleton(), true, classLoader).asSubclass(DigitalSystem.class);
    }

    /**
     * DigitalSystemCollection 类初始化数字系统实例时，通过此方法初始化数字系统服务
     * 数字系统本体初始化服务时，通过 DigitalTwin 的 initializeHandlers 方法初始化数字系统本体服务
     */
    public void initializeDigitalSystemHandlers() {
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

    @Override
    public ModelType getModelType() {
        return ModelType.DigitalSystem;
    }

    @Override
    public void fireEvent(String eventCode, DateTime dateTime, DataSet dataSet) throws Exception {
        EventDefinition eventDefinition = getEventDefinition(eventCode);

        List<FieldDefinition> fields = eventDefinition.getFields();

        DataSet eventData = DataSet.fromFieldDefinitions(fields, dataSet);
        DtEvent dtEvent = DtEvent.builder()
                .abilityCode(getAbilityCode())
                .eventCode(eventDefinition.getCode())
                .triggerCode(getDigitalSystemCode())
                .triggerEntityCode(getId())
                .sourceEntityCode(getId())
                .sourceType(getModelType())
                .eventTime(dateTime)
                .eventData(eventData)
                .build();

        String cacheKey = EventRouter.getInstance().getMatchTree().cacheKeyCreate(null, getDigitalSystemCode(), eventCode);
        EventRouter.getInstance().sendEvent(cacheKey, dtEvent);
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

    public void destroyDatasource(String entityCode) {

    }

    protected boolean noUpdateDigitalSystemEntityConfig() {
        String entityCode = ThreadLocalUtil.getEntityCode();
        DigitalTwinEntityConfig twinEntityConfig = entityConfigMapper.getByEntityCode(entityCode);

        if (twinEntityConfig == null) {
            log.warn("无法获取孪生体实体[{}]配置信息。", entityCode);
            // 说明不是通过数字系统实体方式调用，它的更新是通过监听缓存中数字系统定义改变达成的，直接返回
            return true;
        }

        String configInfo = twinEntityConfig.getConfigInfo();
        String oldConfigInfo = configInfoMap.get(entityCode);
        if (null != oldConfigInfo) {
            if (!oldConfigInfo.equals(configInfo)) {
                // 如果配置信息有改动，则重新创建
                destroyDatasource(entityCode);
            } else {
                return true;
            }
        }

        configInfoMap.put(entityCode, configInfo);
        return false;
    }
}
