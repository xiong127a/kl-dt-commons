package com.zb.kl.kldtskeleton.handlers.adapters;

import cn.hutool.core.convert.Convert;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.Maps;
import com.zb.kl.kldtcommons.utils.response.Response;
import com.zb.kl.kldtmetadata.metadata.FieldDefinition;
import com.zb.kl.kldtmetadata.metadata.ServiceDefinition;
import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtmetadata.types.DataType;
import com.zb.kl.kldtmetadata.types.basictypes.IBasicType;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.kldtmetadata.utils.JSONUtilities;
import com.zb.kl.kldtskeleton.handlers.DSLConverter;
import com.zb.kl.kldtskeleton.handlers.ValueConverter;
import com.zb.kl.kldtskeleton.managers.RemoteDigitalTwin;
import com.zb.kl.kldtskeleton.resource.utils.HttpUtilities;
import com.zb.kl.kldtskeleton.utils.DigitalEntityReserver;
import com.zb.kl.kldtskeleton.utils.ThreadLocalUtil;
import lombok.Setter;
import org.json.JSONArray;
import org.json.JSONObject;
import org.mozilla.javascript.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;

/**
 * js 代码片段中获取当前实体关联实体，且关联实体位于不同节点时，包装成远程函数进行调用
 */
// js中解析AssociationEntities关键字时，将该对象包装成digitalTwin对象，如果不在同一节点，
// 则包装成remoteDigitalTwin对象，执行executeService时进行远程调用，服务细节封装在executeService方法中
@Deprecated
public final class RemoteFunction implements Function {
    private static final Logger LOG = LoggerFactory.getLogger(RemoteFunction.class);

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final String name;
    private final RemoteDigitalTwin target;
    @Setter
    private String relationCode;

    RemoteFunction(RemoteDigitalTwin target, String name) {
        this.target = target;
        this.name = name;
    }

    @Override
    public Object call(Context cx, Scriptable scope, Scriptable thisObj, Object[] args) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("Calling service[{}] on [{}].", name, target.getCode());
        }

        try {
            ServiceDefinition serviceDefinition = target.getServiceDefinition(name);
            if (null == serviceDefinition) {

                throw new Exception("Service : [" + name + "] not found on " + target.getCode());
            }

            /*0. transit tracking information */
            KVCollection values = new KVCollection();

            /*1. parser the arguments*/
            List<FieldDefinition> parameters = serviceDefinition.getParameters();
            if (!parameters.isEmpty() && args.length > 0) {

                if (args.length != 1) {

                    throw new Exception("Too many parameters for service [" + name + "] on [" + target.getCode() + "].");
                }

                Object paramValue = Context.jsToJava(args[0], ScriptRuntime.ObjectClass);
                if (null != paramValue) {

                    if (paramValue instanceof NativeObject) {

                        JSONObject jsonObject = ValueConverter.nativeObjectToJSON((NativeObject) paramValue, scope);
                        if (LOG.isDebugEnabled()) {

                            LOG.debug("Calling service [{}] on [{}]  with data [{}].",
                                    name, target.getCode(), JSONUtilities.writeJSON(jsonObject));
                        }

                        for (FieldDefinition parameter : parameters) {

                            String paramName = parameter.getCode();
                            Object oValue = jsonObject.opt(paramName);
                            if (null == oValue || oValue == JSONObject.NULL) {

                                if (LOG.isDebugEnabled()) {

                                    LOG.debug("When calling service [{}] on [{}] parameter [{}] had no value assigned.",
                                            name, target.getCode(), paramName);
                                }

                                continue;
                            }

                            oValue = DSLConverter.convert(oValue, scope);
                            IBasicType convertedValue = DataType.convertToPrimitive(oValue, DataType.fromFriendlyName(parameter.getDataType()));

                            if (LOG.isDebugEnabled()) {

                                LOG.debug("When calling service [{}] on [{}] parameter [{}] had a value of [{}]",
                                        name, target.getCode(), paramName, convertedValue.getStringValue());
                            }

                            values.put(paramName, convertedValue);
                        }

                    } else {

                        if (!(paramValue instanceof NativeArray)) {

                            throw new Exception("Invalid parameter type for service : [" + name + "] on " + target.getCode());
                        }

                        JSONObject jsonObject = JSONUtilities.wrapJSONArray(ValueConverter.nativeArrayToJSON((NativeArray) paramValue, scope));

                        if (LOG.isDebugEnabled()) {

                            LOG.debug("Calling service [{}] on [{}] with data [{}].",
                                    name, target.getCode(), JSONUtilities.writeJSON(jsonObject));
                        }

                        for (FieldDefinition parameter : parameters) {

                            String paramName = parameter.getCode();
                            Object oValue = jsonObject.opt(paramName);
                            if (null == oValue || oValue == JSONObject.NULL) {

                                if (LOG.isDebugEnabled()) {

                                    LOG.debug("When calling service [{}] on [{}] parameter [{}] had no value assigned.",
                                            name, target.getCode(), paramName);
                                }

                                continue;
                            }

                            IBasicType convertedValue = DataType.convertToPrimitive(oValue, DataType.fromFriendlyName(parameter.getDataType()));

                            if (LOG.isDebugEnabled()) {

                                LOG.debug("When calling service [{}] on [{}] parameter [{}] had a value of [{}].",
                                        name, target.getCode(), paramName, convertedValue.getStringValue());
                            }

                            values.put(paramName, convertedValue);
                        }
                    }
                }
            }

            String responseStr;
            Map<String, Object> requestParams = Maps.newHashMap();
            values.forEach((requestName, ibasicType) -> requestParams.put(requestName, ibasicType.getValue()));
            // 两个实体间建立了关系
            try (DigitalEntityReserver ignore = new DigitalEntityReserver(target, relationCode, name, values)) {

                String entityCode = "entityCode";
                if (!requestParams.containsKey(entityCode)){
                    //It's check whether it has Entity code.
                    requestParams.put("entityCode", ThreadLocalUtil.getEntityCode());
                }

                requestParams.put("abilityCode", ThreadLocalUtil.getAbilityCode());

                /*2. execute service*/
                String url = String.format("%s:7667/kunlun/dt/api/entity/%s/Services/%s", target.getHostAddress(), target.getCode(), name);
                responseStr = HttpUtilities.postWithTrace(url, objectMapper.writeValueAsString(requestParams));
            }

            Map<String, Object> responseMap = objectMapper.readValue(responseStr, new TypeReference<>() {
            });

            DataSet serviceResult = new DataSet();
            if (Response.COMMON_SUCCESS == Convert.toInt(responseMap.get("code"))) {

                Map<String, Object> data = (Map<String, Object>) responseMap.get("data");
                JSONObject jsonObject = new JSONObject();

                JSONArray schemaJSONArray = new JSONArray();
                List<Map<String, Object>> schemaMaps = (List<Map<String, Object>>) data.get("schema");
                for (Map<String, Object> schemaMap : schemaMaps) {
                    schemaJSONArray.put(schemaMap);
                }
                jsonObject.put("schema", schemaJSONArray);

                JSONArray dataJSONArray = new JSONArray();
                List<Map<String, Object>> dataMaps = (List<Map<String, Object>>) data.get("data");
                for (Map<String, Object> dataMap : dataMaps) {
                    dataJSONArray.put(dataMap);
                }
                jsonObject.put("data", dataJSONArray);

                serviceResult = DataSet.fromJSON(jsonObject);
            }

            /*3. process the result*/
            FieldDefinition fd = serviceDefinition.getResult();
            if (LOG.isDebugEnabled()) {
                LOG.debug("Service [{}] on [{}] has a return type of [{}]",
                        name, target.getCode(), fd.getDataType());
            }

            if (DataType.fromFriendlyName(fd.getDataType()) == DataType.NOTHING) {

                if (LOG.isDebugEnabled()) {

                    LOG.debug("Service [{}] on [{}] had no return type (was NOTHING)", name, target.getCode());
                }

                return null;
            }

            if (DataType.fromFriendlyName(fd.getDataType()) == DataType.DATASET) {

                return cx.getWrapFactory().wrap(cx, scope, serviceResult, null);
            }

            int rows = serviceResult.getRowCount();
            if (rows <= 0) {

                if (LOG.isDebugEnabled()) {

                    LOG.debug("Service [{}] on [{}] had no rows in the result dataset, so null is being returned.",
                            name, target.getCode());
                }

                return null;
            }

            KVCollection returnValues = serviceResult.getRow(0);
            IBasicType returnValuePrimitives = returnValues.get(fd.getCode());
            if (null == returnValuePrimitives) {

                if (LOG.isDebugEnabled()) {

                    LOG.debug("Service [{}] on [{}] had a result value of null.", name, target.getCode());
                }

                return null;
            }

            if (LOG.isDebugEnabled()) {
                LOG.debug("Service [{}] on [{}] had a result value of {}",
                        name, target.getCode(), returnValuePrimitives.getStringValue());
            }

            /*if (DataType.fromFriendlyName(fd.getDataType()) == DataType.JSON) {

                return new JsonParser(cx, scope).parseValue(returnValuePrimitives.getStringValue());
            }*/

            return cx.getWrapFactory().wrap(cx, scope, returnValuePrimitives.getValue(), null);
        } catch (Exception e) {

            //TODO: when has exception, how can we do?
            Context.throwAsScriptRuntimeEx(e);
            return null;

            // change to service execution error exception
      /*if (e instanceof ServiceExecutionException) {
        throw (ServiceExecutionException) e;
      } else {
        throw new ServiceExecutionException(e);
      }*/
        }
    }

    @Override
    public Scriptable construct(final Context cx, final Scriptable scope, final Object[] args) {
        return null;
    }

    @Override
    public void delete(final String name) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void delete(final int index) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Object get(final String name, final Scriptable start) {
        return null;
    }

    @Override
    public Object get(final int index, final Scriptable start) {
        return null;
    }

    @Override
    public String getClassName() {
        return null;
    }

    @Override
    public Object getDefaultValue(final Class<?> hint) {
        return null;
    }

    @Override
    public Object[] getIds() {
        return null;
    }

    @Override
    public Scriptable getParentScope() {
        return null;
    }

    @Override
    public void setParentScope(final Scriptable parent) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Scriptable getPrototype() {
        return null;
    }

    @Override
    public void setPrototype(final Scriptable prototype) {
        throw new UnsupportedOperationException();
    }

    @Override
    public boolean has(final String name, final Scriptable start) {
        return false;
    }

    @Override
    public boolean has(final int index, final Scriptable start) {
        return false;
    }

    @Override
    public boolean hasInstance(final Scriptable instance) {
        return false;
    }

    @Override
    public void put(final String name, final Scriptable start, final Object value) {
        throw new UnsupportedOperationException();
    }

    @Override
    public void put(final int index, final Scriptable start, final Object value) {
        throw new UnsupportedOperationException();
    }
}
