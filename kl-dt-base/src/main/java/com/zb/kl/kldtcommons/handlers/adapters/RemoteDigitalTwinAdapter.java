package com.zb.kl.kldtcommons.handlers.adapters;

import com.zb.kl.kldtcommons.managers.RemoteDigitalTwin;
import org.mozilla.javascript.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


/**
 * @date 2024/5/17 18:18
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
public class RemoteDigitalTwinAdapter extends NativeJavaObject {
    private static final Logger LOG = LoggerFactory.getLogger(RemoteDigitalTwinAdapter.class);

    private final RemoteDigitalTwin remoteDigitalTwin;

    public RemoteDigitalTwinAdapter(Scriptable scope, Object javaObject, Class staticType) {
        super(scope, javaObject, staticType);
        remoteDigitalTwin = (RemoteDigitalTwin) javaObject;
    }

    @Override
    public void delete(String name) {
    }


    @Override
    public Object get(String serviceName, Scriptable start) {
        String entityName = remoteDigitalTwin.getCode();

        if (LOG.isDebugEnabled()) {
            LOG.debug("Getting [{}] from entity [{}].", serviceName, entityName);
        }

        return new RemoteFunction(remoteDigitalTwin, serviceName);
    }

    @Override
    public String getClassName() {
        return "DigitalTwin";
    }

    @Override
    public boolean has(String name, Scriptable start) {

        return false;
    }

    @Override
    public void put(String name, Scriptable start, Object value) {


    }

    @Override
    public String toString() {

        return javaObject.toString();
    }

}
