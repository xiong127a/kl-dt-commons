package com.zb.kl.kldtskeleton.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.kldtcommons.common.exceptions.StatusCode;
import com.zb.kl.kldtcommons.common.exceptions.StatusCodeException;
import com.zb.kl.kldtcommons.entity.dto.aitools.DtJsResult;
import com.zb.kl.kldtcommons.entity.dto.aitools.McpResult;
import com.zb.kl.kldtcommons.entity.dto.aitools.ToolResult;
import com.zb.kl.kldtcommons.enums.ToolTypeEnum;
import com.zb.kl.kldtmetadata.metadata.FieldDefinition;
import com.zb.kl.kldtmetadata.metadata.ServiceDefinition;
import com.zb.kl.kldtmetadata.types.DataSet;
import com.zb.kl.kldtmetadata.types.DataType;
import com.zb.kl.kldtmetadata.types.basictypes.BasicJSON;
import com.zb.kl.kldtmetadata.types.basictypes.BasicMap;
import com.zb.kl.kldtmetadata.types.basictypes.BasicString;
import com.zb.kl.kldtmetadata.types.basictypes.IBasicType;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.kldtmetadata.utils.JSONUtilities;
import com.zb.kl.kldtskeleton.managers.AiToolsManager;
import com.zb.kl.kldtskeleton.managers.DigitalTwinManager;
import com.zb.kl.kldtskeleton.skeleton.AiToolsModel;
import com.zb.kl.kldtskeleton.skeleton.DigitalTwin;
import com.zb.kl.kldtskeleton.utils.ThreadLocalUtil;
import io.modelcontextprotocol.spec.McpSchema;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import reactor.core.publisher.Sinks;

import java.util.List;
import java.util.Map;

/**
 * @date 2025/4/28 17:21
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

public interface ICallToolAbleAgent {
    Logger log = LoggerFactory.getLogger(ICallToolAbleAgent.class);
    ObjectMapper objectMapper = new ObjectMapper();

    // 调用工具相关的内置实现
    default ToolResult<?> executeTool(String toolCode, String toolParam, String outName, Sinks.Many<String> eventSink) {
        try {

            // 根据工具分类分别执行
            if (toolCode.startsWith(ToolTypeEnum.INTERNAL.name())) {
                AiToolsModel aiToolEntity = AiToolsManager.getInstance().getEntity("aiTools");

                KVCollection kvCollection = new KVCollection();
                JSONObject params = JSONUtilities.readJSON(toolParam);
                ServiceDefinition serviceDefinition = aiToolEntity.getServiceDefinition(outName);
                if (null == serviceDefinition) {
                    log.error("* 工具" + outName + "执行失败,未找到工具定义\\n");
                    throw StatusCodeException.error(StatusCode.E_NOT_FOUND, "* 工具" + outName + "执行失败,未找到工具定义");
                }
                if ("magicAgentToolEnhanced".equals(outName)) {
                    // magicAgentToolEnhanced特殊处理
                    kvCollection.put("parms", new BasicJSON(params));
                } else {
                    List<FieldDefinition> fieldDefinitions = serviceDefinition.getParameters();
                    for (FieldDefinition fieldDefinition : fieldDefinitions) {
                        String param = fieldDefinition.getCode();
                        Object value = null;
                        if (params.has(param)) {
                            value = params.get(param);
                        }
                        if (null == value) {
                            value = fieldDefinition.getDefaultValue();
                        }

                        if (null == value && fieldDefinition.isRequired()) {
                            log.error("*工具{}执行失败，大模型未解析出必填参数值{}，参数：{}", outName, fieldDefinition.getCode(), toolParam);
                            throw StatusCodeException.error(StatusCode.E_NOT_FOUND,
                                    String.format("*工具%s执行失败，大模型未解析出必填参数值%s，参数：%s", outName, fieldDefinition.getCode(), toolParam));
                        }

                        kvCollection.setValue(param, value, DataType.lookup(fieldDefinition.getDataType()));
                    }
                }

                return (ToolResult<?>) aiToolEntity.executeService(outName, kvCollection);
            } else if (toolCode.startsWith(ToolTypeEnum.MCP.name())) {
                DigitalTwin digitalTwin = DigitalTwinManager.getInstance().getEntity(ThreadLocalUtil.getTwinCode());

                KVCollection kvCollection = new KVCollection();
                kvCollection.put("params", new BasicMap(objectMapper.readValue(toolParam, Map.class)));
                kvCollection.put("entityCode", new BasicString(ThreadLocalUtil.getEntityCode()));
                kvCollection.put("toolCode", new BasicString(toolCode.replace("MCP#","")));

                McpSchema.CallToolResult callToolResult = (McpSchema.CallToolResult) digitalTwin.executeService("executeTool", kvCollection);
                McpResult mcpResult = new McpResult();
                mcpResult.setOutput(callToolResult);
                return mcpResult;
            } else if (toolCode.startsWith(ToolTypeEnum.DT.name())) {
                DigitalTwin digitalTwin = DigitalTwinManager.getInstance().getEntity(ThreadLocalUtil.getTwinCode());
                String[] split = toolCode.split("#");

                JSONObject params = JSONUtilities.readJSON(toolParam);
                ServiceDefinition serviceDefinition = digitalTwin.getServiceDefinition(split[1]);
                List<FieldDefinition> fieldDefinitions = serviceDefinition.getParameters();
                KVCollection kvCollection = new KVCollection();
                for (FieldDefinition fieldDefinition : fieldDefinitions) {
                    String param = fieldDefinition.getCode();
                    Object value = null;
                    if (params.has(param)) {
                        value = params.get(param);
                    }
                    if (null == value) {
                        value = fieldDefinition.getDefaultValue();
                    }

                    if (null == value && fieldDefinition.isRequired()) {
                        log.error("*工具{}执行失败，大模型未解析出必填参数值{}，参数：{}", outName, fieldDefinition.getCode(), toolParam);
                        throw StatusCodeException.error(StatusCode.E_NOT_FOUND,
                                String.format("*工具%s执行失败，大模型未解析出必填参数值%s，参数：%s", outName, fieldDefinition.getCode(), toolParam));
                    }

                    kvCollection.setValue(param, value, DataType.lookup(fieldDefinition.getDataType()));
                }

                DataSet dataSet = (DataSet) digitalTwin.executeService(split[1], kvCollection);
                DtJsResult dtJsResult = new DtJsResult();
                if (dataSet.isEmpty()){
                    return dtJsResult;
                }
                IBasicType<?,?> iBasicType = dataSet.getFirstRow().get(serviceDefinition.getResult().getCode());
                dtJsResult.setOutput(iBasicType.getStringValue());
                return dtJsResult;
            }
            return null;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
