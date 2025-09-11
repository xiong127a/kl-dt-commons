package com.zb.kl.kldtconnector.llm;

import okhttp3.ConnectionPool;
import okhttp3.OkHttpClient;

import java.util.concurrent.TimeUnit;

/**
 * @date 2025/7/28 14:45
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
public class OkHttpClients {
    private static final OkHttpClient CLIENT = new OkHttpClient.Builder()
            .connectionPool(new ConnectionPool(100, 5, TimeUnit.MINUTES)) // 设置连接池
            .connectTimeout(30, TimeUnit.SECONDS) // 连接超时时间
            .readTimeout(900, TimeUnit.SECONDS) // 读取超时时间
            .writeTimeout(120, TimeUnit.SECONDS) // 写入超时时间
            .build();

    public static OkHttpClient getClient() {
        return CLIENT;
    }
}