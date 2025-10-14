package com.zb.kl.kldtskeleton.utils;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.*;

/**
 * 线程池配置
 *
 * @author lenovo
 */
@Configuration
@EnableAsync
@Primary
public class ThreadPoolUtil {

    /**
     * 系统可用计算资源
     */
    private static final int CPU_COUNT = Runtime.getRuntime().availableProcessors();
    /**
     * 核心线程数
     */
    private static final int CORE_POOL_SIZE = Math.max(2, Math.min(CPU_COUNT - 1, 4));
    /**
     * 最大线程数
     */
    private static final int MAXIMUM_POOL_SIZE = CPU_COUNT * 2;
    /**
     * 空闲线程存活时间
     */
    private static final int KEEP_ALIVE_SECONDS = 30;
    /**
     * 工作队列
     */
    private static final BlockingQueue<Runnable> POOL_WORK_QUEUE = new LinkedBlockingQueue<>(128);

    public static ThreadPoolExecutor createThreadPool(String threadNamePrefix) {
        return new ThreadPoolExecutor(CORE_POOL_SIZE,
                MAXIMUM_POOL_SIZE,
                KEEP_ALIVE_SECONDS,
                TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(128),
                runnable -> {
                    Thread thread = new Thread(runnable);
                    thread.setName(threadNamePrefix + "-" + thread.getId());
                    return thread;
                },
                new ThreadPoolExecutor.CallerRunsPolicy());
    }


    @Bean("myThreadPoll")
    public ThreadPoolTaskExecutor myThreadPoll() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();

        executor.setCorePoolSize(CORE_POOL_SIZE);
        //核心线程数
        executor.setMaxPoolSize(MAXIMUM_POOL_SIZE);
        //缓存队列
        executor.setQueueCapacity(20);
        //允许的空闲时间
        executor.setKeepAliveSeconds(KEEP_ALIVE_SECONDS);
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.setThreadNamePrefix("zb-kl-engine-");

        executor.initialize();

        return executor;
    }

    @Bean("agentExecutePoll")
    public ThreadPoolTaskExecutor agentExecutePoll() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();

        executor.setCorePoolSize(CORE_POOL_SIZE);
        //核心线程数
        executor.setMaxPoolSize(MAXIMUM_POOL_SIZE);
        //缓存队列
        executor.setQueueCapacity(20);
        //允许的空闲时间
        executor.setKeepAliveSeconds(KEEP_ALIVE_SECONDS);
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.DiscardOldestPolicy());
        executor.setThreadNamePrefix("agentExecutePoll-");

        executor.initialize();

        return executor;
    }
}
