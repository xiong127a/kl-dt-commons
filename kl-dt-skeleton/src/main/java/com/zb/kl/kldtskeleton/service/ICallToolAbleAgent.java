package com.zb.kl.kldtskeleton.service;

import com.zb.kl.kldtcommons.common.exceptions.StatusCode;
import com.zb.kl.kldtcommons.common.exceptions.StatusCodeException;
import com.zb.kl.kldtcommons.entity.dto.aitools.ToolResult;
import com.zb.kl.kldtmetadata.metadata.FieldDefinition;
import com.zb.kl.kldtmetadata.metadata.ServiceDefinition;
import com.zb.kl.kldtmetadata.types.DataType;
import com.zb.kl.kldtmetadata.types.basictypes.BasicJSON;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.kldtmetadata.utils.JSONUtilities;
import com.zb.kl.kldtskeleton.managers.AiToolsManager;
import com.zb.kl.kldtskeleton.skeleton.AiToolsModel;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * @date 2025/4/28 17:21
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

public interface ICallToolAbleAgent {
    Logger log = LoggerFactory.getLogger(ICallToolAbleAgent.class);
    // 调用工具相关的内置实现
    default ToolResult<?> executeTool(String toolCode, String toolParam) {
        try {
            AiToolsModel aiToolEntity = AiToolsManager.getInstance().getEntity("aiTools");

            KVCollection kvCollection = new KVCollection();
            JSONObject params = JSONUtilities.readJSON(toolParam);
            ServiceDefinition serviceDefinition = aiToolEntity.getServiceDefinition(toolCode);
            if (null == serviceDefinition) {
                log.error("* 工具" + toolCode + "执行失败,未找到工具定义\\n");
                throw StatusCodeException.error(StatusCode.E_NOT_FOUND, "* 工具" + toolCode + "执行失败,未找到工具定义");
            }
            if ("magicAgentToolEnhanced".equals(toolCode)) {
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
                        log.error("*工具{}执行失败，大模型未解析出必填参数值{}，参数：{}", toolCode, fieldDefinition.getCode(), toolParam);
                        throw StatusCodeException.error(StatusCode.E_NOT_FOUND,
                                String.format("*工具%s执行失败，大模型未解析出必填参数值%s，参数：%s", toolCode, fieldDefinition.getCode(), toolParam));
                    }

                    kvCollection.setValue(param, value, DataType.lookup(fieldDefinition.getDataType()));
                }
            }

            return (ToolResult<?>) aiToolEntity.executeService(toolCode, kvCollection);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
