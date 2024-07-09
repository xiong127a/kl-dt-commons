package com.zb.kl.kldtskeleton.digital_system.digital_system.message_queue;

import org.springframework.util.StringUtils;

/**
 * @author: guo hao
 * @date: 2024/5/27 16:31
 * @description: abstract message queue server
 */
public abstract class AbstractMessageQueueServer implements MessageQueueServer {

    protected String server;

    public AbstractMessageQueueServer(String server) {
        if (!StringUtils.hasText(server)) {
            throw new RuntimeException("the url of kafka cannot be empty!");
        }
        this.server = server;
    }

    public String getServer() {
        return server;
    }
}
