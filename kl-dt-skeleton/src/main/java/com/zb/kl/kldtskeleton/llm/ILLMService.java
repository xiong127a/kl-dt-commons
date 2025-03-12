package com.zb.kl.kldtskeleton.llm;

import com.zb.kl.kldtcommons.utils.response.Response;
import com.zb.kl.kldtskeleton.digital_system.definition.DigitalSystem;
import reactor.core.publisher.Flux;

public interface ILLMService {

    /**
     * 非流式
     * @param content 请求内容
     */
    Response<Object> chatNoStream(String content);

    /**
     * 流式
     * @param content 请求内容
     */
    Flux<String> chatStream(String content);

    DigitalSystem getDigitalSystem();
}
