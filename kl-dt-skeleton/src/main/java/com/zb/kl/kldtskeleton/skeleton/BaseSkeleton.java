package com.zb.kl.kldtskeleton.skeleton;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.kldtcommons.common.attr.AttrOptionDynamic;
import com.zb.kl.kldtcommons.common.attr.AttrOptions;
import com.zb.kl.kldtmetadata.metadata.FieldDefinition;
import com.zb.kl.kldtmetadata.metadata.ServiceDefinition;
import com.zb.kl.kldtmetadata.metadata.ServiceImplementationDefinition;
import com.zb.kl.kldtmetadata.metadata.SubscriptionDefinition;
import com.zb.kl.kldtmetadata.types.DataType;
import com.zb.kl.kldtmetadata.types.ModelType;
import com.zb.kl.kldtmetadata.types.OriginType;
import com.zb.kl.kldtmetadata.types.ProcessType;
import com.zb.kl.kldtmetadata.types.collections.ExtraInfoCollection;
import com.zb.kl.kldtskeleton.handlers.AbstractServiceHandler;
import com.zb.kl.kldtskeleton.handlers.IServiceHandler;
import com.zb.kl.kldtskeleton.service.IEventProvider;
import com.zb.kl.kldtskeleton.service.IServiceProvider;
import lombok.Getter;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 *  基础骨架
 *
 * @author wangxy
 * @since 2024-01-09
 */
public abstract class BaseSkeleton implements AttrOptionDynamic {

    @Getter
    final AttrOptions options = new AttrOptions();

    private String id;
    private String code;
    private String name;
    private String description;

    private OriginType origin = OriginType.Unknown;

    private ExtraInfoCollection extraInfos = new ExtraInfoCollection();

    public String getId() {
        return this.id;
    }

    public void setId(String value) {
        this.id = value;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public boolean isBuildIn() {
        return getOrigin() == OriginType.Builtin;
    }

    public boolean isExtension() {
        return getOrigin() == OriginType.Extension;
    }

    public OriginType getOrigin() {
        return this.origin;
    }

    public void setOrigin(OriginType origin) {
        this.origin = origin;
    }

    /**
     * todo 初始化对象，目前是设置对象的属性值
     */
    public abstract void initializeEntity();

    /**
     * 清理entity
     * @throws Exception
     */
    public abstract void cleanupEntity() throws Exception;

    /**
     * todo 初始化对象，目前是设置服务处理器集合
     */
    //public abstract void initializeDigitalTwin();

    /**
     * todo 启动孪生体，将孪生体状态设置为active，可以被外部服务调用
     */
    //public abstract void startDigitalTwin();

    /**
     * 下线孪生体，目前是将孪生体状态设置为off_line，不可对外提供服务
     */
    //public abstract void offLineDigitalTwin();

    /**
     * 停止孪生体对象服务,所有进程终结
     */
    //public abstract void stopDigitalTwin();

    /**
     * 清理孪生体对象服务,依赖所有资源都置为null,等待垃圾回收器回收
     */
    //public abstract void cleanupDigitalTwin();

    /**
     * 获取模型类型
     *
     * @return
     */
    public abstract ModelType getModelType();

    public ExtraInfoCollection getExtraInfos() {
        return this.extraInfos;
    }

    public void setExtraInfos(ExtraInfoCollection value) {
        this.extraInfos = value;
    }

    @Override
    public String toString() {
        //return "Id." + getId() + ":ModelType." + getModelType() + ":Name." + getCode();
        String id = getId() == null ? "" : getId();
        String modelType = getModelType() == null ? "" : String.valueOf(getModelType());
        String code = null == getCode() ? "" : getCode();
        return new StringBuilder("Id.").append(id)
                .append(":ModelType.").append(modelType)
                .append(":Name.").append(code).toString();
    }

    protected Map<String, IServiceHandler> initializeHandlers(IServiceProvider serviceProvider, Class reflectionClass, Map<String, ServiceImplementationDefinition> services) {
        Map<String, IServiceHandler> handlers = new HashMap<>(16);

        if (null == services || services.isEmpty()) {
            return handlers;
        }

        services.values().forEach(impl -> {
            String serviceCode = impl.getCode();

            // We should ignore subscription's implementations
            ServiceDefinition def = serviceProvider.getServiceDefinition(serviceCode);

            if (def == null) {
                return;
            }

            try {
                IServiceHandler handler = createServiceHandler(def, impl, reflectionClass);

                if (handler != null) {
                    handlers.put(serviceCode, handler);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        });

        return handlers;
    }

    protected IServiceHandler createServiceHandler(ServiceDefinition serviveDef, ServiceImplementationDefinition serviceImplementation, Class reflectionClass) throws Exception {
        IServiceHandler handler = null;

        if (ProcessType.JAVA.name().equalsIgnoreCase(serviceImplementation.getProcessType())) {

            AbstractServiceHandler abstractServiceHandler = Class.forName("com.zb.kl.handlers.JavaServiceHandler")
                    .asSubclass(AbstractServiceHandler.class).getDeclaredConstructor().newInstance();

            if (null != reflectionClass) {
                abstractServiceHandler.setProviderClazz(reflectionClass);
            }

            handler = abstractServiceHandler;
        } else if (ProcessType.JS.name().equalsIgnoreCase(serviceImplementation.getProcessType())) {

            handler = Class.forName("com.zb.kl.handlers.JavaScriptServiceHandler")
                    .asSubclass(IServiceHandler.class).getDeclaredConstructor().newInstance();
        } else if (ProcessType.DROOLS.name().equalsIgnoreCase(serviceImplementation.getProcessType())) {

            handler = Class.forName("com.zb.kl.handlers.DroolsServiceHandler")
                    .asSubclass(IServiceHandler.class).getDeclaredConstructor().newInstance();
        }

        if (handler != null) {
            handler.setServiceDefinition(serviveDef);
            handler.setServiceImplementation(serviceImplementation);

            handler.initialize();
        }

        return handler;
    }

    protected IServiceHandler createEventHandler(SubscriptionDefinition subscriptDef, IEventProvider eventProvider,
                                                 Class reflectionClass, ObjectMapper objectMapper) throws Exception {
//        String sourceEntity = subscriptDef.getSourceEntity();
//        String sourceEntityCode = subscriptDef.getSourceEntityCode();
//        ModelType sourceType = subscriptDef.getSourceModelType();
//        EventDefinition eventDef = eventProvider.getEventDefinition(subscriptDef.getEventCode());

        //TODO: 判断事件是否存在
//        if (null == eventDef) {

//            throw new Exception("Unable to create event handler in entity[" + sourceType.name()
//                    + ":" + sourceEntity + "] for event[" + subscriptDef.generateEventUid(sourceEntityCode)
//                    + "], No event serviceImpl found.");


//            throw new RuntimeException("Unable to create event handler. No event definition found.");
//        }

        String processType = subscriptDef.getCallback().getProcessType();

        /*IServiceHandler handler = null;
        if (ProcessType.JAVA.name().equalsIgnoreCase(processType)) {
            handler = Class.forName("com.zb.kl.handlers.JavaServiceHandler")
                    .asSubclass(IServiceHandler.class).getDeclaredConstructor().newInstance();
        } else if (ProcessType.JS.name().equalsIgnoreCase(processType)) {
            handler = Class.forName("com.zb.kl.handlers.JavaScriptServiceHandler")
                    .asSubclass(IServiceHandler.class).getDeclaredConstructor().newInstance();
        } else if (ProcessType.DROOLS.name().equalsIgnoreCase(processType)) {
            handler = Class.forName("com.zb.kl.handlers.DroolsServiceHandler")
                    .asSubclass(IServiceHandler.class).getDeclaredConstructor().newInstance();
        }else if (ProcessType.DIGITAL_THREADER.name().equalsIgnoreCase(processType)){
            handler = Class.forName("com.zb.kl.handlers.DigitalThreadServiceHandler")
                    .asSubclass(IServiceHandler.class).getDeclaredConstructor().newInstance();
        }*/

        IServiceHandler handler = null;
        if (ProcessType.JS.name().equalsIgnoreCase(processType)) {
            handler = Class.forName("com.zb.kl.handlers.JavaScriptServiceHandler")
                    .asSubclass(IServiceHandler.class).getDeclaredConstructor().newInstance();
        } else if (ProcessType.DIGITAL_THREADER.name().equalsIgnoreCase(processType)) {
            handler = Class.forName("com.zb.kl.handlers.DigitalThreadServiceHandler")
                    .asSubclass(IServiceHandler.class).getDeclaredConstructor().newInstance();
        }

        if (null == handler) {
            return null;
        }

        handler.setServiceDefinition(createServiceDefinition(subscriptDef.getCode()));
        handler.setServiceImplementation(createServiceImpl(processType, subscriptDef, objectMapper));

        handler.initialize();

        return handler;
    }

    @NotNull
    private ServiceImplementationDefinition createServiceImpl(String processType, SubscriptionDefinition subscriptDef, ObjectMapper objectMapper) {
        ServiceImplementationDefinition serviceImpl = new ServiceImplementationDefinition();
        serviceImpl.setCode(subscriptDef.getCode());
        serviceImpl.setProcessType(processType);

        SubscriptionDefinition.Callback callback = objectMapper.convertValue(subscriptDef.getCallback(), new TypeReference<>() {
        });

        Map<String, Object> map = new HashMap<>();
        if (ProcessType.JS.name().equalsIgnoreCase(processType)){
            map.put("source", callback.getProcessCode());
        }else {
            Map<String,Object> processMap;
            try {
                processMap = objectMapper.readValue(callback.getProcessCode(), new TypeReference<>() {
                });
            } catch (JsonProcessingException e) {
                throw new RuntimeException(e);
            }

            map.put("digitalThreadCode",processMap.get("digitalThreadCode"));
            map.put("startParams",processMap.get("startParams"));
        }

        serviceImpl.setExtraInfos(map);
        return serviceImpl;
    }

    private ServiceDefinition createServiceDefinition(String subscribeCode) {

        ServiceDefinition serviceDef = new ServiceDefinition();

        List<FieldDefinition> parameters = serviceDef.getParameters();
        parameters.add(new FieldDefinition("eventName", "Event name", DataType.STRING));
        parameters.add(new FieldDefinition("eventTime", "Event Timestamp", DataType.TIMESTAMP));
        parameters.add(new FieldDefinition("entityName", "Event source entity name", DataType.STRING));
        parameters.add(new FieldDefinition("entityType", "Event source entity Type", DataType.STRING));
        parameters.add(new FieldDefinition("eventData", "Event data", DataType.DATASET));

        serviceDef.setResult(new FieldDefinition("result", "Subscription processing result", DataType.DATASET));

        serviceDef.setCode(subscribeCode);

        return serviceDef;
    }
}
