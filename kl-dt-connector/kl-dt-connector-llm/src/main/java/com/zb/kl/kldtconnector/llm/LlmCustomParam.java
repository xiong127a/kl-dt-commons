package com.zb.kl.kldtconnector.llm;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LlmCustomParam implements Serializable {

    //{\"other\":{\"aa\":\"aa222\"},\"model\":\"deepseek-r1-distill-qwen\",\"host\":\"192.168.20.67\",\"path\":\"v1\",\"port\":3000,\"secretKey\":\"Bearer sk-f11Yuhk0kymwzVBy15Ba991b77A343B684744c4d775e0d95\",\"temperature\":\"0.6\",\"topP\":\"0.95\",\"maxTokens\":\"8000\"}{\"other\":{\"aa\":\"aa222\"},\"model\":\"deepseek-r1-distill-qwen\",\"host\":\"192.168.20.67\",\"path\":\"v1\",\"port\":3000,\"secretKey\":\"Bearer sk-f11Yuhk0kymwzVBy15Ba991b77A343B684744c4d775e0d95\",\"temperature\":\"0.6\",\"topP\":\"0.95\",\"maxTokens\":\"8000\"}

    @Serial
    private static final long serialVersionUID = 4152279851934244174L;

    //模型名称：deepseek-r1-distill-qwen
    protected String model;
    //IP地址:192.168.20.67
    protected String host;
    //路径:v1
    protected String path;
    //端口,3000
    protected Integer port;
    //密钥：Bearer sk-f11Yuhk0kymwzVBy15Ba991b77A343B684744c4d775e0d95
    protected String secretKey;
    //温度:0.6
    protected String temperature;
    //核参数:0.95
    protected String topP;
    //最大token数:8000
    protected String maxTokens;

    private Object other; // 新增other字段

}
