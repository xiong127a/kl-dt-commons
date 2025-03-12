package com.zb.kl.kldtconnector.llm;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.kldtskeleton.digital_system.definition.DigitalSystemConnParam;
import com.zb.kl.kldtskeleton.digital_system.enums.StringEnum;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;

import java.io.Serial;
import java.util.Map;

/**
 * @description: LLM digital system connection params
 */
public class LlmDigitalSystemConnParam extends DigitalSystemConnParam {

    @Serial
    private static final long serialVersionUID = -565944340955519730L;

    private static final Log logger = LogFactory.getLog(LlmDigitalSystemConnParam.class);

    private LlmCustomParam llmCustomParam;

    @Override
    public void init() {
        logger.info("init LLM digital-system-connection-param");

        //大模型连接信息：{\"model\":\"deepseek-r1-distill-qwen\",\"host\":\"192.168.20.67\",\"path\":\"v1\",\"port\":3000,\"secretKey\":\"Bearer sk-f11Yuhk0kymwzVBy15Ba991b77A343B684744c4d775e0d95\",\"temperature\":\"0.6\",\"topP\":\"0.95\",\"maxTokens\":\"8000\"}
        String connectionParams;
        if (StringUtils.hasText(connectionParams = this.getConnectionParams())) {
            ObjectMapper mapper = new ObjectMapper();
            try {
                if(llmCustomParam == null){
                    llmCustomParam = new LlmCustomParam();
                }
                Map<String, Object> map = mapper.readValue(connectionParams, new TypeReference<>() {});
                Object value;
                if (!ObjectUtils.isEmpty(value = map.get("model"))) {
                    llmCustomParam.setModel(value.toString());
                }
                if (!ObjectUtils.isEmpty(value = map.get("host"))) {
                    llmCustomParam.setHost(value.toString());
                }
                if (!ObjectUtils.isEmpty(value = map.get("path"))) {
                    llmCustomParam.setPath(value.toString());
                }
                if (!ObjectUtils.isEmpty(value = map.get("port"))) {
                    llmCustomParam.setPort(Integer.parseInt(value.toString()));
                }
                if (!ObjectUtils.isEmpty(value = map.get("secretKey"))) {
                    llmCustomParam.setSecretKey(value.toString());
                }
                if (!ObjectUtils.isEmpty(value = map.get("temperature"))) {
                    llmCustomParam.setTemperature(value.toString());
                }
                if (!ObjectUtils.isEmpty(value = map.get("topP"))) {
                    llmCustomParam.setTopP(value.toString());
                }
                if (!ObjectUtils.isEmpty(value = map.get("maxTokens"))) {
                    llmCustomParam.setMaxTokens(value.toString());
                }
            } catch (Exception e) {
                logger.error("Failed to parse LLM connection-params " + connectionParams, e);
            }
        }
    }

    public LlmCustomParam getLlmCustomParam() {
        return llmCustomParam;
    }

    public static void main(String[] args) {
        String json = "{\"other\":{\"aa\":\"aa222\"},\"model\":\"deepseek-r1-distill-qwen\",\"host\":\"192.168.20.67\",\"path\":\"v1/chat/completions\",\"port\":3000,\"secretKey\":\"Bearer sk-f11Yuhk0kymwzVBy15Ba991b77A343B684744c4d775e0d95\",\"temperature\":\"0.6\",\"topP\":\"0.95\",\"maxTokens\":\"8000\"}";
        LlmDigitalSystemConnParam param = new LlmDigitalSystemConnParam();
        param.setConnectionParams(json);
        param.init();
        System.out.println(param.llmCustomParam);
    }
}
