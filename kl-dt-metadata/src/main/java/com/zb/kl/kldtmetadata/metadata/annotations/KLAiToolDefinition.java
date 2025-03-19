package com.zb.kl.kldtmetadata.metadata.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * AI工具定义
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface KLAiToolDefinition {

    //工具code,如:magicAgentTool
    String code();

    //工具名称,如:录屏回放执行工具
    String name();

    //服务类型：1-本地服务/边缘服务，2-远程服务，3-通用服务
    String serviceType();

    //工具描述,如:录屏回放执行工具
    String description() default "";

    //工具入参,如{"properties":{"apiKey":{"type":"string","description":"大模型密钥,如：sk-f11Yuhk0kymwzVBy15Ba991b77A343B684744c4d775e0d95"},"baseUrl":{"type":"string","description":"大模型地址,如：http://192.168.20.67:3000/v1"},"model":{"type":"string","description":"模型名称,如：deepseek-r1-distill-qwen"},"task":{"type":"string","description":"任务：去12306官网，帮我订一张今天北京到天津的车票"}},"required":["apiKey","baseUrl","model","task"]}
    String parameters() default "";

    //补充信息，如：{"isRequired: false"}
    String[] extraInfos() default {};
}

