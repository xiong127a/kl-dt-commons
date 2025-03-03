package com.zb.kl.kldtconnector.llm;

import com.zb.kl.kldtcommons.enums.DbType;
import com.zb.kl.kldtcommons.utils.response.Response;
import org.junit.Test;

/**
 * LLM数据源连接器测试
 */
public class LlmDigitalSystemTest {

    /**
     * 会话-非流式
     * @throws Exception
     */
    @Test
    public void chatNoStream() throws Exception {
        LlmDigitalSystem digitalSystem = new LlmDigitalSystem();

        LlmDigitalSystemConnParam connParam = new LlmDigitalSystemConnParam();
        connParam.setName("LLM link");
        connParam.setDbType(DbType.LLM);
        connParam.setConnectionParams("{\"model\":\"deepseek-r1-distill-qwen\",\"host\":\"192.168.20.67\",\"path\":\"v1/chat/completions\",\"port\":3000,\"secretKey\":\"Bearer sk-f11Yuhk0kymwzVBy15Ba991b77A343B684744c4d775e0d95\",\"temperature\":\"0.6\",\"topP\":\"0.95\",\"maxTokens\":\"8000\"}");
        digitalSystem.init(connParam);

        String sessionid = "1";
        //String content = "你好,我叫A";
        String content = "你好,我叫A，很高兴认识你，有什么要帮助的吗？还记得我叫什么吗";
        Response response = digitalSystem.chatNoStream(sessionid, content);
        System.out.println(response.getData());
    }

    /**
     * 会话-流式
     * @throws Exception
     */
    @Test
    public void chatStream() throws Exception {
        LlmDigitalSystem digitalSystem = new LlmDigitalSystem();

        LlmDigitalSystemConnParam connParam = new LlmDigitalSystemConnParam();
        connParam.setName("LLM link");
        connParam.setDbType(DbType.LLM);
        connParam.setConnectionParams("{\"model\":\"deepseek-r1-distill-qwen\",\"host\":\"192.168.20.67\",\"path\":\"v1/chat/completions\",\"port\":3000,\"secretKey\":\"Bearer sk-f11Yuhk0kymwzVBy15Ba991b77A343B684744c4d775e0d95\",\"temperature\":\"0.6\",\"topP\":\"0.95\",\"maxTokens\":\"8000\"}");
        digitalSystem.init(connParam);

        String content = "对大模型和人类的关系展开阐述";
        //订阅webflux流式响应输出
        digitalSystem.chatStream(content).subscribe(System.out::print);
    }

}