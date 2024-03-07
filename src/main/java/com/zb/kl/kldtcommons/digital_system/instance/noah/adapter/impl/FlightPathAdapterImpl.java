package com.zb.kl.kldtcommons.digital_system.instance.noah.adapter.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.kldtcommons.digital_system.instance.noah.NoahDigitalSystemConnParam;
import com.zb.kl.kldtcommons.digital_system.instance.noah.adapter.FlightPathAdapter;
import com.zb.kl.kldtcommons.metadata.DataSchemaDefinition;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.util.*;

/**
 * @author: guo hao
 * @date: 2024/3/4 17:24
 * @description: process flight path impl
 */
@Slf4j
public class FlightPathAdapterImpl extends BaseAdapter implements FlightPathAdapter {

    private static final String FLIGHT_PATH_TOPIC = "test-momo";

    private static final String FLIGHT_PATH_GROUP = "test-group";

    private final NoahDigitalSystemConnParam connParam;

    public FlightPathAdapterImpl(NoahDigitalSystemConnParam connParam) {
        this.connParam = connParam;
    }

    @Override
    public String getAspectModelName() {
        return null;
    }

    @Override
    public void processFlightPath(Map<String, String> mapping) {
        log.info("start consume flight-path-message");

        String kafkaUrl;
        if (ObjectUtils.isEmpty(this.connParam.getCustomParams())
                || !StringUtils.hasText(kafkaUrl = this.connParam.getCustomParams().getKafkaUrl())) {
            throw new RuntimeException("The kafka-server cannot be empty!");
        }

        KafkaConsumer<String, String> consumer = null;

        ObjectMapper objectMapper = new ObjectMapper();

        try {
            consumer = this.createConsumer(kafkaUrl, FLIGHT_PATH_TOPIC, FLIGHT_PATH_GROUP);
            ConsumerRecords<String, String> records;

            while (true) {
                try {
                    records = consumer.poll(Duration.ofMillis(1000));

                    String message;
                    Map<String, Object> map;
                    Map<String, Object> params = null;
                    for (ConsumerRecord<String, String> record : records) {
                        if (!StringUtils.hasText(message = record.value())) {
                            continue;
                        }

                        map = objectMapper.readValue(message, new TypeReference<Map<String, Object>>() {});
                        if (CollectionUtils.isEmpty(map)) {
                            continue;
                        }

                        if (CollectionUtils.isEmpty(mapping)) {
                            this.callBack(map);
                            continue;
                        }

                        String key, value;
                        for (Map.Entry<String, String> entry : mapping.entrySet()) {
                            if (!StringUtils.hasText(key = entry.getKey()) || !StringUtils.hasText(value = entry.getValue())) {
                                continue;
                            }

                            if (!map.containsKey(value)) {
                                continue;
                            }

                            if (CollectionUtils.isEmpty(params)) {
                                params = new HashMap<>();
                            }

                            params.put(key, map.get(value));
                        }

                        this.callBack(params);
                    }

                } catch (Exception e) {
                    log.info("Failed to poll flight-path-message!", e);
                    e.printStackTrace();
                    break;
                }
            }
        } catch (Exception e) {
            log.info("Failed to consume flight-path-message!", e);
            e.printStackTrace();
        } finally {
            if (!ObjectUtils.isEmpty(consumer)) {
                consumer.close();
            }
        }
    }
}
