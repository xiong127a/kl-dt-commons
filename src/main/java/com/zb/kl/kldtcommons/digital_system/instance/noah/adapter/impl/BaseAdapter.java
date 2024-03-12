package com.zb.kl.kldtcommons.digital_system.instance.noah.adapter.impl;

import com.zb.kl.kldtcommons.common.utils.HttpClient;
import com.zb.kl.kldtcommons.digital_system.instance.noah.NoahDigitalSystemConnParam;
import com.zb.kl.kldtcommons.skeleton.AspectModel;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.util.StringUtils;

import java.util.*;

/**
 * @author: guo hao
 * @date: 2024/2/27 15:43
 * @description: noah base adapter
 */
public class BaseAdapter {
    private static final String SYSTEM_KEY = "System-key";

    /**
     * create kafka consumer
     * @param server
     * @param topic
     * @param groupId
     * @return
     */
    public KafkaConsumer<String, String> createConsumer(String server, String topic, String groupId) {
        Properties properties = this.buildConsumerProperties(server, groupId);

        KafkaConsumer<String, String> consumer;
        try {
            consumer = new KafkaConsumer<>(properties);

            consumer.subscribe(Collections.singletonList(topic));

            return consumer;
        } catch (Exception e) {
            throw new RuntimeException("Failed to create kafka consumer!", e);
        }
    }

    /**
     * build kafka consumer properties
     * @param server
     * @param groupId
     * @return
     */
    private Properties buildConsumerProperties(String server, String groupId) {
        if (!StringUtils.hasText(server)) {
            throw new RuntimeException("The kafka url does not exist!");
        }

        Properties properties = new Properties();
        properties.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, server);
        properties.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, true);
        properties.put(ConsumerConfig.AUTO_COMMIT_INTERVAL_MS_CONFIG, 2000);
        properties.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "latest");
        properties.put(ConsumerConfig.MAX_POLL_RECORDS_CONFIG, 500);
        properties.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        properties.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        properties.put(ConsumerConfig.GROUP_ID_CONFIG, groupId);

        return properties;
    }

    /**
     * init http client
     * @return
     */
    public HttpClient initHttpClient(NoahDigitalSystemConnParam connParam) {
        Map<String, String> header = new HashMap<>();
        header.put(SYSTEM_KEY, connParam.getCustomParams().getSystemKey());
        return new HttpClient(header);
    }

}
