package com.zb.kl.kldtcommons.entity;

import com.zb.kl.kldtcommons.service.IEventChannel;
import lombok.extern.slf4j.Slf4j;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

/**
 * @date 2024/4/18 16:15
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@Slf4j
public class BlockingQueueChannel implements IEventChannel {
    private static final BlockingQueueChannel BLOCKING_QUEUE_CHANNEL = new BlockingQueueChannel();

    public static BlockingQueueChannel getInstance() {
        return BLOCKING_QUEUE_CHANNEL;
    }

    private static final BlockingQueue<DtEvent> BLOCKING_QUEUE = new ArrayBlockingQueue(100);

    @Override
    public void sendEventToChannel(DtEvent dtEvent) throws Exception {
        BLOCKING_QUEUE.put(dtEvent);
    }

    public void listenChannel() {
        try {
            DtEvent dtEvent = BLOCKING_QUEUE.take();

            EventRouter eventRouter = EventRouter.getInstance();

            eventRouter.dispatchEvent(dtEvent);
        } catch (InterruptedException e) {
            log.error("Blocking take error !", e);
        }
    }
}
