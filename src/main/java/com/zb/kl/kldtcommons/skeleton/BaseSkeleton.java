package com.zb.kl.kldtcommons.skeleton;

import com.zb.kl.kldtcommons.entities.interfaces.IServiceProvider;
import com.zb.kl.kldtcommons.handlers.IServiceHandler;
import com.zb.kl.kldtcommons.handlers.JavaScriptServiceHandler;
import com.zb.kl.kldtcommons.handlers.JavaServiceHandler;
import com.zb.kl.kldtcommons.metadata.ServiceDefinition;
import com.zb.kl.kldtcommons.metadata.ServiceImplementationDefinition;
import com.zb.kl.kldtcommons.types.ModelType;
import com.zb.kl.kldtcommons.types.OriginType;
import com.zb.kl.kldtcommons.types.collections.ExtraInfoCollection;

import java.util.HashMap;
import java.util.Map;

/**
 * @author wangxy
 * @since 2024-01-09
 */
public abstract class BaseSkeleton {

    private String id;
    private String name;
    private String displayName;
    private String description;

    private OriginType originType = OriginType.Unknown;

    private ExtraInfoCollection extraInfos = new ExtraInfoCollection();


    public String getID() {
        return this.id;
    }

    public void setID(String value) {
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

    public String getDisplayName() {
        return this.displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public boolean isBuildIn() {
        return getOriginType() == OriginType.Builtin;
    }

    public boolean isExtension() {
        return getOriginType() == OriginType.Extension;
    }

    public OriginType getOriginType() {
        return this.originType;
    }

    public void setOriginType(OriginType originType) {
        this.originType = originType;
    }

    public void initialize() {
    }

    public void entityCleanup() {
    }

    public abstract void active();

    public abstract ModelType getModelType();

    public void setExtraInfos(ExtraInfoCollection value) {
        this.extraInfos = value;
    }

    public ExtraInfoCollection getExtraInfos() {
        return this.extraInfos;
    }

    @Override
    public String toString() {
        return "Id." + getID() + ":ModelType." + getModelType() + ":Name." + getName();
    }

    public Map<String, IServiceHandler> initializeHandlers(IServiceProvider serviceProvider, Class reflectionClass, Map<String, ServiceImplementationDefinition> services) {

        Map<String, IServiceHandler> handlers = new HashMap<>();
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
                IServiceHandler handler = createServiceHandler(serviceProvider, impl, reflectionClass);

                if (handler != null) {
                    handlers.put(serviceName, handler);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        });

        return handlers;
    }


    private IServiceHandler createServiceHandler(IServiceProvider serviceProvider, ServiceImplementationDefinition serviceImplementation, Class reflectionClass) throws Exception {
        IServiceHandler handler = null;

        if (serviceImplementation.getProcessType().equals("java")) {
            handler = new JavaServiceHandler(reflectionClass);
        } else if (serviceImplementation.getProcessType().equals("js")) {
            handler = JavaScriptServiceHandler.class.newInstance();
        }

        if (handler != null) {
            handler.setServiceImplementation(serviceImplementation);
            handler.setServiceDefinition(serviceProvider.getServiceDefinition(serviceImplementation.getName()));
            handler.initialize();
        }

        return handler;
    }


}
