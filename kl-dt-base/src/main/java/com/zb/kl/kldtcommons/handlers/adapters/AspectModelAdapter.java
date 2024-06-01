package com.zb.kl.kldtcommons.handlers.adapters;


import com.zb.kl.kldtcommons.common.utils.JSONUtilities;
import com.zb.kl.kldtcommons.service.IPropertyProvider;
import com.zb.kl.kldtcommons.service.IServiceProvider;
import com.zb.kl.kldtcommons.handlers.DSLConverter;
import com.zb.kl.kldtcommons.handlers.ValueConverter;
import com.zb.kl.kldtcommons.metadata.FieldDefinition;
import com.zb.kl.kldtcommons.metadata.ServiceDefinition;
import com.zb.kl.kldtcommons.skeleton.AspectModel;
import com.zb.kl.kldtcommons.types.DataSet;
import com.zb.kl.kldtcommons.types.DataType;
import com.zb.kl.kldtcommons.types.basictypes.BasicDataSet;
import com.zb.kl.kldtcommons.types.basictypes.BasicJSON;
import com.zb.kl.kldtcommons.types.basictypes.IBasicType;
import com.zb.kl.kldtcommons.utils.ThreadLocalUtil;
import org.json.JSONArray;
import org.json.JSONObject;
import org.mozilla.javascript.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public final class AspectModelAdapter extends NativeJavaObject {

    private static Logger LOG = LoggerFactory.getLogger(AspectModelAdapter.class);

    private Object[] ids;

    AspectModelAdapter(Scriptable scope, Object javaObject, Class staticType) {

        super(scope, javaObject, staticType);
        this.ids = null;
    }

    @Override
    public void delete(String name) {
    }

    @Override
    public Object get(String name, Scriptable start) {

        String aspectName = getEntity().getName();
        if (LOG.isDebugEnabled()) {
            LOG.debug("Getting [{}] from aspect [{}].", name, aspectName);
        }

        try {
            //执行产生孪生体实体初始化脚本时,获取不到当前数字模型关联的孪生体属性值
            ThreadLocalUtil.getLocalStoreInfo().setDigitalTwinPropertyName(getEntity().getDigitalTwinPropertyName());

            /*Found from com.zb.kl.kldtcommons.service*/
            if (isServiceProvider()) {

                ServiceDefinition serviceDefinition = getServiceProvider().getServiceDefinition(name);
                if (null != serviceDefinition) {

                    if (LOG.isDebugEnabled()) {

                        LOG.debug("Found a com.zb.kl.kldtcommons.service [{}] in aspect [{}].", name, aspectName);
                    }

                    return new VirtualFunction(getServiceProvider(), name);
                }
            }

            /*Found from property*/
            if (isPropertyProvider() && getPropertyProvider().hasProperty(name)) {

                if (LOG.isDebugEnabled()) {

                    LOG.debug("Found a property [{}] in aspect [{}]", name, aspectName);
                }

                IBasicType rawValue = getPropertyProvider().getPropertyValue(name);
                if (null != rawValue) {

                    if (LOG.isDebugEnabled()) {

                        LOG.debug("The value for property [{}] in aspect was [{}].", name,
                                aspectName, rawValue.getStringValue());
                    }

                    Object value = rawValue.getValue();
                    Context cx = Context.getCurrentContext();

                    return cx.getWrapFactory().wrap(cx, this, value, null);
                }
            }

            if (LOG.isDebugEnabled()) {

                LOG.debug("Getting [{}] in aspect [{}] was unsuccessful: the name was not found.",
                        name, aspectName);
            }

            return Scriptable.NOT_FOUND;

        } catch (Exception e) {

            LOG.error("Get a property [" + name + "] in aspect [" + aspectName + "] failed.", e);
            Context.throwAsScriptRuntimeEx(e);
        }

        return Scriptable.NOT_FOUND;
    }

    @Override
    public String getClassName() {

        return "AspectModel";
    }

    @Override
    public Object[] getIds() {

        return ids;
    }

    @Override
    public boolean has(String name, Scriptable start) {

        return super.has(name, start);
    }

    @Override
    public void put(String name, Scriptable start, Object value) {

        if (!isPropertyProvider()) {
            return;
        }

        String aspectName = getEntity().getName();
        if (LOG.isDebugEnabled()) {

            LOG.debug("Putting [{}] on aspect [{}].", name, aspectName);
        }

        try {

            if (!getPropertyProvider().hasProperty(name)) {

                throw new Exception("Property : [" + name + "] not found on " + getPropertyProvider().getName());
            }
            //todo need special handle
            String originPropertyName = ThreadLocalUtil.getDigitalTwinPropertyName();
            ThreadLocalUtil.setDigitalTwinPropertyName(getEntity().getDigitalTwinPropertyName());
            DataType dataType = getPropertyProvider().getPropertyType(name);
            ThreadLocalUtil.setDigitalTwinPropertyName(originPropertyName);
            if (LOG.isDebugEnabled()) {

                LOG.debug("In put [{}] on aspect [{}], the field type was [{}].", name,
                        aspectName, dataType.name());
            }

            /*Process the parameter value is a DataSet */
            if (value instanceof DataSet) {

                if (LOG.isDebugEnabled()) {

                    LOG.debug("In put [{}] on aspect [{}], the value was a dataset.",
                            name, aspectName);
                }

                DataSet table = (DataSet) value;
                if (DataType.DATASET == dataType) {

                    getPropertyProvider().setPropertyValue(name, new BasicDataSet(table));
                    return;
                }

                if (table.getRowCount() <= 0) {

                    if (LOG.isDebugEnabled()) {

                        LOG.debug("In put [{}] on aspect [{}], the value dataset had no rows",
                                name, aspectName);
                    }

                    return;
                }

                List<FieldDefinition> fieldNames = table.getDataSchema().getFields();
                if (fieldNames.isEmpty()) {

                    if (LOG.isDebugEnabled()) {

                        LOG.debug("In put [{}] on aspect [{}], the value dataset had no fields.",
                                name, aspectName);
                    }

                    return;
                }

                Object rawValue = table.getRow(0).getValue((String) fieldNames.get(0).getName());
                rawValue = DSLConverter.convert(rawValue, start);
                IBasicType convertedValue = DataType.convertToPrimitive(rawValue,
                        getPropertyProvider().getPropertyType(name));

                if (LOG.isDebugEnabled()) {
                    LOG.debug("In put [{}] on aspect [{}], the converted value was [{}].",
                            name, aspectName, convertedValue.getStringValue());
                }

                getPropertyProvider().setPropertyValue(name, convertedValue);

                return;
            }

            /*Process the parameter value is JOSN */
            if (dataType == DataType.JSON) {

                if (value instanceof NativeObject) {

                    JSONObject jsonObject = ValueConverter.nativeObjectToJSON((NativeObject) value, start);
                    if (LOG.isDebugEnabled()) {

                        LOG.debug("In put [{}] on aspect [{}], the JSONObject value was [{}].",
                                name, aspectName, JSONUtilities.writeJSON(jsonObject));
                    }

                    getPropertyProvider().setPropertyValue(name, new BasicJSON(jsonObject));
                    return;
                }

                if (value instanceof NativeArray) {

                    JSONArray jsonArray = ValueConverter.nativeArrayToJSON((NativeArray) value, start);
                    if (LOG.isDebugEnabled()) {

                        LOG.debug("In put [{}] on aspect [{}], the JSONArray value was [{}].",
                                name, aspectName, JSONUtilities.writeJSONArray(jsonArray));
                    }

                    getPropertyProvider().setPropertyValue(name, new BasicJSON(JSONUtilities.wrapJSONArray(jsonArray)));
                    return;
                }

                Object rawValue = Context.jsToJava(value, ScriptRuntime.ObjectClass);
                rawValue = DSLConverter.convert(rawValue, start);
                IBasicType convertedValue = DataType.convertToPrimitive(rawValue, dataType);

                if (LOG.isDebugEnabled()) {

                    LOG.debug("In put [{}] on aspect [{}], the converted value was [{}].",
                            name, aspectName, convertedValue.getStringValue());
                }

                getPropertyProvider().setPropertyValue(name, convertedValue);
                return;
            }

            value = DSLConverter.convert(value, start);
            IBasicType convertedValue = DataType.convertToPrimitive(Context.jsToJava(value, ScriptRuntime.ObjectClass), dataType);

            if (LOG.isDebugEnabled()) {
                LOG.debug("In put [{}] on aspect [{}], the converted value was [{}].",
                        name, aspectName, (convertedValue == null ? "NULL" : convertedValue.getStringValue()));
            }

            getPropertyProvider().setPropertyValue(name, convertedValue);
        } catch (Exception e) {
            Context.throwAsScriptRuntimeEx((Throwable) e);
        }
    }

    @Override
    public String toString() {

        return javaObject.toString();
    }

    private AspectModel getEntity() {

        return (AspectModel) javaObject;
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
