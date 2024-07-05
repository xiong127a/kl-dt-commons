package com.zb.kl.kldskeleton.handlers;

import com.zb.kl.kldskeleton.skeleton.DigitalTwin;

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
