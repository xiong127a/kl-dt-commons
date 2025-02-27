package com.zb.kl.kldtconnector.llm;

import com.zb.kl.kldtcommons.enums.DbType;

/**
 * LLM测试
 */
public class LlmDigitalSystemTest {

    public static void main(String[] args) throws Exception {

        LlmDigitalSystem digitalSystem = new LlmDigitalSystem();

        LlmDigitalSystemConnParam connParam = new LlmDigitalSystemConnParam();
        connParam.setName("momo-test");
        connParam.setDbType(DbType.LLM);

        connParam.setConnectionParams("{\\\"other\\\":{\\\"aa\\\":\\\"aa222\\\"},\\\"model\\\":\\\"deepseek-r1-distill-qwen\\\",\\\"host\\\":\\\"192.168.20.67\\\",\\\"path\\\":\\\"v1\\\",\\\"port\\\":3000,\\\"secretKey\\\":\\\"Bearer sk-f11Yuhk0kymwzVBy15Ba991b77A343B684744c4d775e0d95\\\",\\\"temperature\\\":\\\"0.6\\\",\\\"topP\\\":\\\"0.95\\\",\\\"maxTokens\\\":\\\"8000\\\"}");

        digitalSystem.init(connParam);

        String content = "你好";
        digitalSystem.chat(content);

    }
}
