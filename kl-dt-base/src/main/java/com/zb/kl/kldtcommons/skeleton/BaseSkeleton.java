package com.zb.kl.kldtcommons.skeleton;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.zb.kl.kldtcommons.handlers.DroolsServiceHandler;
import com.zb.kl.kldtcommons.service.IServiceProvider;
import com.zb.kl.kldtcommons.service.IEventProvider;
import com.zb.kl.kldtcommons.handlers.IServiceHandler;
import com.zb.kl.kldtcommons.handlers.JavaScriptServiceHandler;
import com.zb.kl.kldtcommons.handlers.JavaServiceHandler;
import com.zb.kl.kldtcommons.metadata.EventDefinition;
import com.zb.kl.kldtcommons.metadata.FieldDefinition;
import com.zb.kl.kldtcommons.metadata.ServiceDefinition;
import com.zb.kl.kldtcommons.metadata.ServiceImplementationDefinition;
import com.zb.kl.kldtcommons.metadata.SubscriptionDefinition;
import com.zb.kl.kldtcommons.types.DataType;
import com.zb.kl.kldtcommons.types.ModelType;
import com.zb.kl.kldtcommons.types.OriginType;
import com.zb.kl.kldtcommons.types.ProcessType;
import com.zb.kl.kldtcommons.types.collections.ExtraInfoCollection;


/**
 *  基础骨架
 *
 * @author wangxy
 * @since 2024-01-09
 */
public abstract class BaseSkeleton {
    private String id;
    private String name;
    private String showName;
    private String description;

    private OriginType origin = OriginType.Unknown;

    private ExtraInfoCollection extraInfos = new ExtraInfoCollection();

    public String getId() {
        return this.id;
    }

    public void setId(String value) {
        this.id = value;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public String getShowName() {
        return this.showName;
    }

    public void setShowName(String showName) {
        this.showName = showName;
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

    public void setExtraInfos(ExtraInfoCollection value) {
        this.extraInfos = value;
    }

    public ExtraInfoCollection getExtraInfos() {
        return this.extraInfos;
    }

    @Override
    public String toString() {
        return "Id." + getId() + ":ModelType." + getModelType() + ":Name." + getName();
    }

    protected Map<String, IServiceHandler> initializeHandlers(IServiceProvider serviceProvider, Class reflectionClass, Map<String, ServiceImplementationDefinition> services) {
        Map<String, IServiceHandler> handlers = new HashMap<>(16);

        if (null == services || services.isEmpty()) {
            return handlers;
        }

        services.values().forEach(impl -> {
            String serviceName = impl.getName();

            // We should ignore subscription's implementations
            ServiceDefinition def = serviceProvider.getServiceDefinition(serviceName);

            if (def == null) {
                return;
            }

            try {
                IServiceHandler handler = createServiceHandler(def, impl, reflectionClass);

                if (handler != null) {
                    handlers.put(serviceName, handler);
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
            handler = new JavaServiceHandler(reflectionClass);
        } else if (ProcessType.JS.name().equalsIgnoreCase(serviceImplementation.getProcessType())) {
            handler = JavaScriptServiceHandler.class.getDeclaredConstructor().newInstance();
        } else if (ProcessType.DROOLS.name().equalsIgnoreCase(serviceImplementation.getProcessType())) {
            //drools规则处理器
            handler = DroolsServiceHandler.class.getDeclaredConstructor().newInstance();
        }else {
            //todo 自定义数字模型 服务实现缺少processType，暂时这样处理
            handler = JavaScriptServiceHandler.class.getDeclaredConstructor().newInstance();
        }

        if (handler != null) {
            handler.setServiceDefinition(serviveDef);
            handler.setServiceImplementation(serviceImplementation);

            handler.initialize();
        }

        return handler;
    }

    protected IServiceHandler createEventHandler(SubscriptionDefinition subscriptDef,
                                                 IEventProvider eventProvider, Class reflectionClass) throws Exception {
        String sourceEntity = subscriptDef.getSourceEntity();
        ModelType sourceType = subscriptDef.getSourceType();
        EventDefinition eventDef = eventProvider.getEventDefinition(subscriptDef.getEventName());

        if (null == eventDef) {

            throw new Exception("Unable to create event handler in entity[" + sourceType.name()
                    + ":" + sourceEntity + "] for event[" + subscriptDef.generateEventUid()
                    + "], No event definition found.");
        }


        ServiceImplementationDefinition serviceImpl = subscriptDef.buildServiceImplDefinition();

        IServiceHandler handler = null;
        if (ProcessType.JAVA.name().equalsIgnoreCase(serviceImpl.getProcessType())) {
            handler = new JavaServiceHandler(reflectionClass);
        } else if (ProcessType.JS.name().equalsIgnoreCase(serviceImpl.getProcessType())) {
            handler = JavaScriptServiceHandler.class.getDeclaredConstructor().newInstance();
        } else if (ProcessType.DROOLS.name().equalsIgnoreCase(serviceImpl.getProcessType())) {
            handler = DroolsServiceHandler.class.getDeclaredConstructor().newInstance();
        }

        ServiceDefinition serviceDef = createServiceDefinition(eventDef, subscriptDef);
        serviceDef.setName(serviceImpl.getName());

        if (handler != null) {
            handler.setServiceDefinition(serviceDef);
            handler.setServiceImplementation(serviceImpl);

            handler.initialize();
        }

        return handler;
    }

    private ServiceDefinition createServiceDefinition(final EventDefinition eventDef,
                                                      final SubscriptionDefinition subscriptDef) {

        ServiceDefinition serviceDef = new ServiceDefinition();

        List<FieldDefinition> parameters = serviceDef.getParameters();
        parameters.add(new FieldDefinition("eventName", "Event name", DataType.STRING));
        parameters.add(new FieldDefinition("eventTime", "Event Timestamp", DataType.TIMESTAMP));
        parameters.add(new FieldDefinition("entityName", "Event source entity name", DataType.STRING));
        parameters.add(new FieldDefinition("entityType", "Event source entity Type", DataType.STRING));
        parameters.add(new FieldDefinition("eventData", "Event data", DataType.DATASET));

        serviceDef.setResult(new FieldDefinition("result", "The new data of AspectModel", DataType.DATASET));

        serviceDef.setExtraInfos(subscriptDef.getExtraInfos());

        return serviceDef;
    }
}
