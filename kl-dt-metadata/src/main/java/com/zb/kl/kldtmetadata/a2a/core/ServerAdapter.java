package com.zb.kl.kldtmetadata.a2a.core;

import com.zb.kl.kldtmetadata.a2a.server.A2AServer;
import reactor.core.publisher.Mono;

/**
 * 
 */
public interface ServerAdapter {
    default void close() {
        this.closeGracefully().subscribe();
    }

    Mono<Void> closeGracefully();

    String EVENT_MESSAGE = "message";

    void start();

    A2AServer getServer();
}
