package com.zb.kl.kldtmetadata.a2a.server;

import com.zb.kl.kldtmetadata.a2a.core.ServerAdapter;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Mono;

/**
 *
 */
@Slf4j
@Getter
public class A2AServer {
    private ServerAdapter serverAdapter;
    private String state = "closed";

    public A2AServer(ServerAdapter serverAdapter) {
        this.serverAdapter = serverAdapter;
    }

    public A2AServer close() {
        this.serverAdapter.close();
        log.info("A2AServer closed");
        this.state = "closed";
        return this;
    }

    public Mono<Void> closeGracefully() {
        return this.serverAdapter.closeGracefully();
    }

    public A2AServer start() {
        this.serverAdapter.start();
        log.info("A2AServer started");
        this.state = "running";
        return this;
    }

}
