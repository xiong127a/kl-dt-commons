package com.zb.kl.kldtskeleton.handlers;

import com.zb.kl.kldtskeleton.skeleton.DigitalTwin;

/**
 * @date 2024/7/5 11:36
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
public interface DigitalTwinInitScriptHandlerAble {
    void initializeHandler(String source);

    String generateDigitalEntityID(DigitalTwin twin) throws Exception;
}
