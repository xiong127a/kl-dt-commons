package com.zb.kl.kldtskeleton.handlers.adapters;

import com.zb.kl.kldtmetadata.metadata.ServiceDefinition;
import com.zb.kl.kldtmetadata.types.DataType;
import com.zb.kl.kldtmetadata.types.basictypes.IBasicType;
import com.zb.kl.kldtskeleton.entity.LocalStoreInfo;
import com.zb.kl.kldtskeleton.handlers.DSLConverter;
import com.zb.kl.kldtskeleton.service.IPropertyProvider;
import com.zb.kl.kldtskeleton.service.IServiceProvider;
import com.zb.kl.kldtskeleton.skeleton.DigitalTwin;
import com.zb.kl.kldtskeleton.utils.DigitalEntityReserver;
import lombok.Getter;
import lombok.Setter;
import org.mozilla.javascript.Context;
import org.mozilla.javascript.NativeJavaObject;
import org.mozilla.javascript.ScriptRuntime;
import org.mozilla.javascript.Scriptable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * @date 2025/4/9 10:58
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
public class DigitalEntityAdapter extends NativeJavaObject {
    private static final Logger LOG = LoggerFactory.getLogger(DigitalEntityAdapter.class);

    @Getter
    @Setter
    private String entityCode;

    @Getter
    @Setter
    private String abilityCode;

    public DigitalEntityAdapter(Scriptable scope, Object javaObject, Class<?> staticType) {
        super(scope, javaObject, staticType);
    }

    @Override
    public Object get(String name, Scriptable start) {
        String entityName = getEntity().getCode();
        if (LOG.isDebugEnabled()) {
            LOG.debug("Getting [{}] from entity [{}].", name, entityName);
        }

        try {

            /*Found from service*/
            if (isServiceProvider()) {

                ServiceDefinition serviceDefinition = getServiceProvider().getServiceDefinition(name);
                if (null != serviceDefinition) {

                    if (LOG.isDebugEnabled()) {

                        LOG.debug("Found a service [{}] in entity [{}].", name, entityName);
                    }

                    VirtualFunction virtualFunction = new VirtualFunction(getServiceProvider(), name);
                    virtualFunction.setAbilityCode(abilityCode);
                    virtualFunction.setEntityCode(entityCode);
                    return virtualFunction;
                }
            }

            /*Found from property*/
            if (isPropertyProvider() && hasProperty(name)) {

                DataType propType = getPropertyProvider().getPropertyType(name);
                if (LOG.isDebugEnabled()) {

                    LOG.debug("Found a property [{}] in entity [{}]", name, entityName);
                }

                Context cx = Context.getCurrentContext();
                if (DataType.ASPECT == propType) {

                    LOG.warn("当前仅支持基本属性的设置");
                    return Scriptable.NOT_FOUND;
                }

                LocalStoreInfo localStoreInfo = LocalStoreInfo.builder()
                        .abilityCode(abilityCode)
                        .twinCode(getEntity().getCode())
                        .entityCode(entityCode)
                        .entityDataId(entityCode)
                        .build();

                try (DigitalEntityReserver ignore = new DigitalEntityReserver(localStoreInfo);) {
                    // 因为基本信息存到了ignite中，所以可以不通过服务调用，直接从ignite中取值
                    IBasicType rawValue = getPropertyProvider().getPropertyValue(name);
                    if (null != rawValue) {

                        if (LOG.isDebugEnabled()) {

                            LOG.debug("The value for property [{}], entityName = {}, in entity was [{}].", name, entityName, rawValue.getStringValue());
                        }

                        Object value = rawValue.getValue();

                        return cx.getWrapFactory().wrap(cx, this, value, null);
                    }
                }

            }

            if (LOG.isDebugEnabled()) {

                LOG.debug("Getting [{}] in entity [{}] was unsuccessful: the name was not found.", name, entityName);
            }

            return Scriptable.NOT_FOUND;

        } catch (Exception e) {

            LOG.error("Get a property [" + name + "] in entity [" + entityName + "] failed.", e);
            Context.throwAsScriptRuntimeEx(e);
        }

        return Scriptable.NOT_FOUND;
    }

    // 当前仅支持基本属性的设置，避免孪生体在本地时，查询非基本属性返回true
    private boolean hasProperty(String name) {
        return List.of("code", "name", "description", "parentName", "lineage", "organizationTree","alias").contains(name);
    }

    @Override
    public void put(String name, Scriptable start, Object value) {

        if (!isPropertyProvider()) {
            return;
        }

        String entityName = getEntity().getCode();
        if (LOG.isDebugEnabled()) {

            LOG.debug("Putting [{}] on entity [{}].", name, entityName);
        }

        try {

            if (!hasProperty(name)) {

                throw new Exception("Property : [" + name + "] not found on " + getPropertyProvider().getCode());
            }

            DataType dataType = getPropertyProvider().getPropertyType(name);
            if (LOG.isDebugEnabled()) {

                LOG.debug("In put [{}] on entity [{}], the field type was [{}].", name,
                        entityName, dataType.name());
            }

            value = DSLConverter.convert(value, start);
            IBasicType convertedValue = DataType.convertToPrimitive(Context.jsToJava(value, ScriptRuntime.ObjectClass), dataType);

            if (LOG.isDebugEnabled()) {
                LOG.debug("In put [{}] on entity [{}], the converted value was [{}].",
                        name, entityName, (convertedValue == null ? "NULL" : convertedValue.getStringValue()));
            }

            LocalStoreInfo localStoreInfo = LocalStoreInfo.builder()
                    .abilityCode(abilityCode)
                    .twinCode(getEntity().getCode())
                    .entityCode(entityCode)
                    .entityDataId(entityCode)
                    .build();

            try (DigitalEntityReserver ignore = new DigitalEntityReserver(localStoreInfo);) {
                getPropertyProvider().setPropertyValue(name, convertedValue);
            }
        } catch (Exception e) {
            Context.throwAsScriptRuntimeEx(e);
        }
    }

    @Override
    public String getClassName() {

        return "DigitalEntity";
    }

    @Override
    public String toString() {

        return javaObject.toString();
    }

    private DigitalTwin getEntity() {

        return (DigitalTwin) javaObject;
    }

    private IPropertyProvider getPropertyProvider() {

        return (IPropertyProvider) javaObject;
    }

    private IServiceProvider getServiceProvider() {

        return (IServiceProvider) javaObject;
    }

    private boolean isPropertyProvider() {

        return javaObject instanceof IPropertyProvider;
    }

    private boolean isServiceProvider() {
        return javaObject instanceof IServiceProvider;
    }
}

