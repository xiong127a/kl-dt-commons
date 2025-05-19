package com.zb.kl.kldtconnector.llm;

import com.zb.kl.kldtcommons.enums.DbType;
import org.junit.Test;

/**
 * LLM数据源连接器测试
 */
public class LlmConnectorTest {

    /**
     * 非流式
     * @throws Exception
     */
    @Test
    public void chatNoStream() throws Exception {
        LlmDigitalSystem digitalSystem = new LlmDigitalSystem();

        LlmDigitalSystemConnParam connParam = new LlmDigitalSystemConnParam();
        connParam.setName("LLM link");
        connParam.setDbType(DbType.LLM);
        //公司本地部署的模型
        //connParam.setConnectionParams("{\"model\":\"deepseek-r1-distill-qwen\",\"host\":\"192.168.20.67\",\"path\":\"v1/chat/completions\",\"port\":3000,\"secretKey\":\"Bearer sk-f11Yuhk0kymwzVBy15Ba991b77A343B684744c4d775e0d95\",\"temperature\":\"0.6\",\"topP\":\"0.95\",\"maxTokens\":\"8000\"}");
        //阿里云上的千问
        connParam.setConnectionParams("{\"model\":\"qwen-max\",\"host\":\"https://dashscope.aliyuncs.com\",\"path\":\"compatible-mode/v1/chat/completions\",\"secretKey\":\"sk-c4fb7633a1fc4076a9be923b55450c62\",\"maxTokens\":\"5000\"}");
        digitalSystem.init(connParam);

        String userContent = "你好，我叫A";
        String content = "[{\"role\":\"user\",\"content\":\"" + userContent + "\"}]";
        String result = digitalSystem.chatNoStream(content);
        System.out.println(result);
    }

    /**
     * 流式
     * @throws Exception
     */
    @Test
    public void chatStream() throws Exception {
        LlmDigitalSystem digitalSystem = new LlmDigitalSystem();

        LlmDigitalSystemConnParam connParam = new LlmDigitalSystemConnParam();
        connParam.setName("LLM link");
        connParam.setDbType(DbType.LLM);
        //公司本地部署的模型
        //connParam.setConnectionParams("{\"model\":\"deepseek-r1-distill-qwen\",\"host\":\"192.168.20.67\",\"path\":\"v1/chat/completions\",\"port\":3000,\"secretKey\":\"Bearer sk-f11Yuhk0kymwzVBy15Ba991b77A343B684744c4d775e0d95\",\"temperature\":\"0.6\",\"topP\":\"0.95\",\"maxTokens\":\"8000\"}");
        //阿里云上的千问
        connParam.setConnectionParams("{\"model\":\"qwen-max\",\"host\":\"https://dashscope.aliyuncs.com\",\"path\":\"compatible-mode/v1/chat/completions\",\"secretKey\":\"sk-c4fb7633a1fc4076a9be923b55450c62\",\"maxTokens\":\"5000\"}");

        digitalSystem.init(connParam);

        String userContent = "对大模型和人类的关系展开阐述";
        String content = "[{\"role\":\"user\",\"content\":\"" + userContent + "\"}]";
        //订阅webflux流式响应输出
        digitalSystem.chatStream(content).subscribe(System.out::print);
    }

}