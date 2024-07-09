package com.zb.kl.kldtskeleton.utils;

import cn.hutool.core.util.StrUtil;
import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;


/**
 * @date 2024/6/11 14:40
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@Component
public class RedissonUtil {

    private static String host;

    private static String port;

    private static String password;

    private static String cluster;

    private static RedissonClient redissonClient;

    public RedissonUtil(@Value("${spring.redis.host:}") String host, @Value("${spring.redis.port:}") String port,
                        @Value("${spring.redis.password:}") String password, @Value("${spring.redis.cluster.nodes:}") String cluster) {
        RedissonUtil.host = host;
        RedissonUtil.port = port;
        RedissonUtil.password = password;
        RedissonUtil.cluster = cluster;
    }

    public static RedissonClient getRedissonClient() {
        if (null != redissonClient) {
            return redissonClient;
        }

        Config config = new Config();

        if (StrUtil.isNotBlank(cluster)) {
            String[] nodes = cluster.replace("\\s+", "").split(",");

            for (String node : nodes) {
                config.useClusterServers().addNodeAddress("redis://" + node).setPassword(password);
            }
        } else {
            config.useSingleServer().setAddress("redis://" + host + ":" + port).setPassword(password);
        }

        redissonClient = Redisson.create(config);

        return redissonClient;
    }
}
