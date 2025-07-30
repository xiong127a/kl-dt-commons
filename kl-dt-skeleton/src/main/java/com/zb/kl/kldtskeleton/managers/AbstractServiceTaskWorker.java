package com.zb.kl.kldtskeleton.managers;

import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.zb.kl.kldtcommons.common.exceptions.StatusCodeException;
import com.zb.kl.kldtcommons.utils.response.Response;
import com.zb.kl.kldtmetadata.metadata.DataSchemaDefinition;
import com.zb.kl.kldtmetadata.metadata.FieldDefinition;
import com.zb.kl.kldtmetadata.metadata.ServiceDefinition;
import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtmetadata.types.DataType;
import com.zb.kl.kldtmetadata.types.basictypes.APIResponse;
import com.zb.kl.kldtmetadata.types.basictypes.BasicBoolean;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.kldtskeleton.entity.LocalStoreInfo;
import com.zb.kl.kldtskeleton.skeleton.DigitalTwin;
import com.zb.kl.kldtskeleton.skeleton.DigitalTwinProperty;
import com.zb.kl.kldtskeleton.utils.IgniteCacheAble;
import com.zb.kl.kldtskeleton.utils.ParamsVerifyUtil;
import com.zb.kl.kldtskeleton.utils.ThreadLocalUtil;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * @Author: wyt
 * @CreateTime: 2025-07-22  15:31
 * @Description: TODO
 */
@Slf4j
public class AbstractServiceTaskWorker {

    private final IgniteCacheAble igniteCacheAble;

    public AbstractServiceTaskWorker(IgniteCacheAble igniteCacheAble){
        this.igniteCacheAble = igniteCacheAble;
    }
    public Object invokeDigitalTwinService(Map<String, String> headers, Map<String, Object> variables) throws  Exception{
        String twinCode = headers.get("twinCode");
        DigitalTwin digitalTwin = DigitalTwinManager.getInstance().getEntity(twinCode);
        if (null == digitalTwin) {
            log.error("引擎容器中没有孪生体[twinCode={}]实例。", twinCode);
            return Response.failure(String.format("引擎容器中没有孪生体[twinCode=%s]实例，请在管理中心页面重新编辑保存该孪生体，必要时可以监控后台日志。", twinCode));
        }
        String abilityCode = headers.get("abilityCode");
        String entityCode = headers.get("entityCode");
        String serviceCode = headers.get("serviceCode");
        Response<?> verified = ParamsVerifyUtil.verifyTwinCode(abilityCode, entityCode, twinCode, igniteCacheAble);
        if (null != verified) {
            return verified;
        }
        LocalStoreInfo.LocalStoreInfoBuilder storeInfoBuilder = LocalStoreInfo.builder()
                .twinCode(twinCode)
                .serviceCode(headers.get("serviceCode"))
                .abilityCode(abilityCode)
                .entityCode(entityCode).entityDataId(entityCode);
        try {
            ThreadLocalUtil.setLocalStoreInfo(storeInfoBuilder.build());

            boolean isAddEntityReq = ParamsVerifyUtil.ADD_TWIN_ENTITY_SERVICES.contains(serviceCode);
            if (isAddEntityReq) {
                if (digitalTwin.hasTwinEntity(entityCode)) {
                    return Response.failure("实体[" + entityCode + "]已存在");
                }
            } else if (ParamsVerifyUtil.HAS_TWIN_ENTITY_SERVICE.equals(serviceCode)) {
                //如果是判断是否有当前实体，直接在此处处理
                DataSet dataSet = new DataSet(new DataSchemaDefinition(Lists.newArrayList(new FieldDefinition("result", DataType.BOOLEAN))));
                KVCollection kvCollection = new KVCollection();
                kvCollection.put("result", new BasicBoolean(digitalTwin.hasTwinEntity(entityCode)));
                dataSet.addRow(kvCollection);
                return Response.success(dataSet.toJSONFormatMap());
            }

            return invokeDigitalTwinService(variables, serviceCode, digitalTwin, headers.get("accept"), null, headers.get("format"));
        } finally {
            ThreadLocalUtil.clear();
        }
    }

    private Object invokeDigitalTwinService(Map<String, Object> params, String serviceCode, DigitalTwin digitalTwin, String accept, HttpServletResponse response, String format) {
        Object dataSet = null;
        Object propertyCodeObj = params.get("propertyCode");
        ServiceDefinition serviceDefinition = null;
        if (propertyCodeObj != null) {
            DigitalTwinProperty twinProperty = digitalTwin.internalGetProperty(propertyCodeObj.toString());
            if (twinProperty != null && twinProperty.getAspectModel() != null) {
                serviceDefinition = twinProperty.getAspectModel().getServiceDefinition(serviceCode);
            }
        } else {
            serviceDefinition = digitalTwin.getServiceDefinition(serviceCode);
        }
        if (serviceDefinition == null) {
            if (propertyCodeObj == null) {
                return Response.failure(String.format("孪生体中[twinCode=%s]中[serviceCode=%s]服务未初始化完成，请在管理中心重新编辑该孪生体并保存，必要时可以监控后台日志。",
                        digitalTwin.getCode(), serviceCode));
            }

            return Response.failure(String.format("孪生体中[twinCode=%s]中属性[propCode=%s]上[serviceCode=%s]服务未初始化完成，请在管理中心重新编辑该孪生体并保存，必要时可以监控后台日志。",
                    digitalTwin.getCode(), propertyCodeObj, serviceCode));
        }
        List<FieldDefinition> fieldDefinitions = serviceDefinition.getParameters();
        KVCollection kvCollection = new KVCollection();
        DataSchemaDefinition ds = new DataSchemaDefinition();
        for (FieldDefinition fieldDefinition : fieldDefinitions) {
            ds.addFieldDefinition(fieldDefinition);
            String param = fieldDefinition.getCode();
            Object value = params.get(param);
            if (null == value) {
                value = fieldDefinition.getDefaultValue();
            }

            if (null == value && fieldDefinition.isRequired()) {
                return Response.failure(String.format("执行孪生体[twinCode=%s]中[serviceCode=%s]服务时，[param=%s]为必须参数，请补充该参数。",
                        digitalTwin.getCode(), serviceCode, param));
            }

            try {
                kvCollection.setValue(param, value, DataType.lookup(fieldDefinition.getDataType()));
            } catch (Exception e) {
                log.error("执行孪生体[twinCode={}]的[serviceCode={}]服务时，给类型为[dataType={}]的参数[paramCode={}]设置值[value={}]失败。",
                        digitalTwin.getCode(), serviceCode, fieldDefinition.getDataType(), param, value, e);
                if (e instanceof StatusCodeException sce) {
                    return Response.failure(sce.getStatusCode().getCode(), sce.getStatusCodeMsg());
                }

                return Response.failure(String.format("执行孪生体[twinCode=%s]的[serviceCode=%s]服务时失败，失败原因为[reason=%s]。",
                        digitalTwin.getCode(), serviceCode, e.getMessage()));
            }
        }

        try {
            if (propertyCodeObj != null) {
                DigitalTwinProperty twinProperty = digitalTwin.internalGetProperty(propertyCodeObj.toString());
                if (twinProperty != null && twinProperty.getAspectModel() != null) {
                    dataSet = twinProperty.getAspectModel().executeService(serviceCode, kvCollection);
                }
            } else {
                dataSet = digitalTwin.executeService(serviceCode, kvCollection);
                if (dataSet instanceof DataSet d) {
                    serviceEvent(digitalTwin, ds, kvCollection, serviceCode, d);
                }
            }

            if (dataSet instanceof DataSet dataSetResult) {
                if ("true".equals(format)) {
                    return Response.success(dataSetResult.toJSONFormatMap());
                }
                return Response.success(dataSetResult.toJSON().toMap());
            } else if (dataSet instanceof Mono<?> mono) {
                return APIResponse.success(mono.block());
            } else if (dataSet instanceof Flux<?> flux) {
                if (MediaType.TEXT_EVENT_STREAM_VALUE.equals(accept)) {
                    return flux;
                }

                response.setContentType(MediaType.APPLICATION_OCTET_STREAM_VALUE);
                response.setCharacterEncoding("UTF-8");
                flux.subscribe(item -> {
                    try {
                        String data = item.toString();
                        data += "\n";
                        log.info("此处被执行过+++++++++++++++++++++++++,订阅消息！！！，消息内容为:{}", com.alibaba.fastjson.JSONObject.toJSONString(data));
//                        System.out.println(data);
                        response.getWriter().write(data);
                        response.getWriter().flush();
                    } catch (IOException e) {
                        log.error("Error writing to response", e);
                    }
                }, e -> {
                    log.error("Error in flux stream", e);
                    try {
                        response.getWriter().write("Error: " + e.getMessage());
                        response.getWriter().flush();
                    } catch (IOException ioe) {
                        log.error("Error writing error message to response", ioe);
                    }
                }, () -> {
                    try {
                        response.getWriter().close();
                    } catch (IOException e) {
                        log.error("Error closing response writer", e);
                    }
                });

                return null;
            } else if (dataSet instanceof APIResponse<?> apiResponse) {
                //此处用fastjson转一下是因为org.json.JSONObject不支持序列化APIResponse,会将data中元素转为"empty": false,fastjson没有这个问题
                return JSON.toJSON(apiResponse);
            } else {
                return Response.success(dataSet);
            }
        } catch (Exception e) {
            log.error("执行孪生体[twinCode={}]中[serviceCode={}]服务失败。", digitalTwin.getCode(), serviceCode, e);
            return Response.failure(String.format("执行孪生体[twinCode=%s]中[serviceCode=%s]服务失败，失败原因[reason=%s]。", digitalTwin.getCode(), serviceCode, e.getMessage()));
        }
    }

    public void serviceEvent(DigitalTwin twin, DataSchemaDefinition ds, KVCollection kvList, String serviceCode, DataSet dataSet) {
        // 触发事件
        DataSet paramDS = new DataSet();
        paramDS.setSchema(ds);
        paramDS.addRow(kvList);
        twin.twinEntityServiceEvent(twin.getCode(), serviceCode, paramDS, dataSet);
    }

}
