package com.zb.kl.kldtskeleton.handlers.adapters;

import com.zb.kl.kldtcommons.common.exceptions.CommonException;
import com.zb.kl.kldtcommons.enums.DbType;
import com.zb.kl.kldtmetadata.metadata.ServiceDefinition;
import com.zb.kl.kldtskeleton.digital_system.definition.DigitalSystem;
import org.mozilla.javascript.Context;
import org.mozilla.javascript.NativeJavaObject;
import org.mozilla.javascript.Scriptable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Locale;


/**
 * @date 2024/7/22 15:19
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
public class DigitalSystemAdapter extends NativeJavaObject {
    private static final Logger LOG = LoggerFactory.getLogger(DigitalTwinAdapter.class);

    DigitalSystemAdapter(Scriptable scope, Object javaObject, Class staticType) {
        super(scope, javaObject, staticType);
    }

    @Override
    public void delete(String name) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Object get(String name, Scriptable start) {
        DigitalSystem digitalSystem = getEntity();

        try {
            if (DbType.MYSQL.getName().toUpperCase(Locale.ROOT).equals(name)
                    || DbType.KAFKA.getName().toUpperCase(Locale.ROOT).equals(name)
                    || DbType.NOAH.getName().toUpperCase(Locale.ROOT).equals(name)) {
                return digitalSystem;
            }

            ServiceDefinition serviceDefinition = digitalSystem.getServiceDefinition(name);
            if (null != serviceDefinition) {

                if (LOG.isDebugEnabled()) {

                    LOG.debug("Found a service [{}] in entity [{}].", name, digitalSystem);
                }

                return new VirtualFunction(digitalSystem, name);
            } else {
                LOG.error("Unsupported obtain digital system property [{}]", name);

                throw CommonException.error(String.format("Unsupported obtain digital system property [%s]", name));
            }
        } catch (Exception e) {

            LOG.error("Get a property [" + name + "] in entity [" + digitalSystem + "] failed.", e);
            Context.throwAsScriptRuntimeEx(e);
        }

        return Scriptable.NOT_FOUND;
    }

    @Override
    public String getClassName() {

        return "DigitalSystem";
    }


    @Override
    public String toString() {

        return javaObject.toString();
    }

    private DigitalSystem getEntity() {

        return (DigitalSystem) javaObject;
    }

}
