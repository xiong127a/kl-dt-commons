package com.zb.kl.kldtskeleton.handlers.adapters;

import com.google.common.collect.Lists;
import com.zb.kl.kldtcommons.common.exceptions.CommonException;
import com.zb.kl.kldtmetadata.metadata.ServiceDefinition;
import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.kldtskeleton.entity.AssociationEntity;
import com.zb.kl.kldtskeleton.managers.DigitalTwinManager;
import com.zb.kl.kldtskeleton.skeleton.DigitalTwin;
import org.mozilla.javascript.Context;
import org.mozilla.javascript.NativeJavaObject;
import org.mozilla.javascript.Scriptable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.Serial;


/**
 * 实体关系适配器，js代码片段执行时将js AssociationEntity对象包装成java AssociationEntityAdapter对象
 *
 * @date 2024/7/22 15:19
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
public class AssociationEntityAdapter extends NativeJavaObject {
    @Serial
    private static final long serialVersionUID = 8642299708602890602L;
    private static final Logger LOG = LoggerFactory.getLogger(DigitalTwinAdapter.class);
    private static final DigitalTwinManager DIGITAL_TWIN_MANAGER = DigitalTwinManager.getInstance();

    AssociationEntityAdapter(Scriptable scope, Object javaObject, Class staticType) {
        super(scope, javaObject, staticType);
    }

    @Override
    public void delete(String name) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Object get(String name, Scriptable start) {
        AssociationEntity association = getEntity();
        KVCollection firstRow;
        String relationCode = association.getRelationCode();
        try {
            DataSet dataSet = DigitalTwin.getRelationEntityCode(association.getTwinCode(), Lists.newArrayList(relationCode), null, null, null, null);

            firstRow = dataSet.getFirstRow();

            if (null == firstRow) {
                LOG.error("Get twin code [{}] relation code [{}] is null", association.getTwinCode(), relationCode);

                throw CommonException.error(String.format("Get twin code [%s] relation code [%s] is null", association.getTwinCode(), relationCode));
            }
        } catch (Exception e) {
            LOG.error("Obtain twin code [{}] relation code [{}] error.", association.getTwinCode(), relationCode, e);

            throw CommonException.error(String.format("Obtain twin code [%s] relation code [%s] error", association.getTwinCode(), relationCode), e);
        }

        String relationTwinCode = firstRow.getStringValue("relationTwinCode");
        DigitalTwin digitalTwin = DIGITAL_TWIN_MANAGER.getEntity(relationTwinCode);

        if (null == digitalTwin) {
            LOG.error("Not obtain assign digital twin [{}] object", relationTwinCode);

            throw CommonException.error(String.format("Not obtain assign digital twin [%s] object", relationTwinCode));
        }

        if (LOG.isDebugEnabled()) {
            LOG.debug("Getting [{}] from entity relations [{}].", name, relationTwinCode);
        }

        try {
            ServiceDefinition serviceDefinition = digitalTwin.getServiceDefinition(name);
            if (null != serviceDefinition) {

                if (LOG.isDebugEnabled()) {

                    LOG.debug("Found a service [{}] in entity [{}].", name, relationTwinCode);
                }

                /*
                 * js中解析AssociationEntities关键字时，将该对象包装成digitalTwin对象，如果不在同一节点，
                 * 则包装成remoteDigitalTwin对象，执行executeService时进行远程调用，服务细节封装在executeService方法中
                 */
                /*if (digitalTwin instanceof RemoteDigitalTwin remoteDigitalTwin) {
                    RemoteFunction remoteFunction = new RemoteFunction(remoteDigitalTwin, name);
                    remoteFunction.setRelationCode(relationCode);

                    return remoteFunction;
                }*/

                VirtualFunction virtualFunction = new VirtualFunction(digitalTwin, name);
                virtualFunction.setRelationCode(relationCode);

                return virtualFunction;
            } else {
                LOG.error("Unsupported obtain relation twin property [{}]", name);

                throw CommonException.error(String.format("Unsupported obtain relation twin property [%s]", name));
            }
        } catch (Exception e) {

            LOG.error("Get a property [" + name + "] in entity [" + relationTwinCode + "] failed.", e);
            Context.throwAsScriptRuntimeEx(e);
        }

        return Scriptable.NOT_FOUND;
    }

    @Override
    public String getClassName() {

        return "AssociationEntity";
    }


    @Override
    public String toString() {

        return javaObject.toString();
    }

    private AssociationEntity getEntity() {

        return (AssociationEntity) javaObject;
    }

}
