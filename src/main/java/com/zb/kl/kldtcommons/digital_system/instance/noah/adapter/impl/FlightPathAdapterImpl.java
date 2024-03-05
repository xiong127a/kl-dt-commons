package com.zb.kl.kldtcommons.digital_system.instance.noah.adapter.impl;

import com.zb.kl.kldtcommons.digital_system.instance.noah.NoahDigitalSystemConnParam;
import com.zb.kl.kldtcommons.digital_system.instance.noah.adapter.FlightPathAdapter;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.util.Collections;
import java.util.Properties;

/**
 * @author: guo hao
 * @date: 2024/3/4 17:24
 * @description: process flight path impl
 */
@Slf4j
public class FlightPathAdapterImpl extends NoahBaseService implements FlightPathAdapter {

    private static final String FLIGHT_PATH_TOPIC = "test-momo";

    private static final String FLIGHT_PATH_TOPIC_GROUP = "test-momo-GROUP";

    private NoahDigitalSystemConnParam connParam;

    public FlightPathAdapterImpl(NoahDigitalSystemConnParam connParam) {
        this.connParam = connParam;
    }

    @Override
    public String getAspectModelName() {
        return null;
    }

    @Override
    public void processFlightPath() {
        log.info("start consume flight-path-message");

        Properties properties = this.buildConsumerProperties();

        KafkaConsumer<String, String> consumer = null;

        try {
            consumer = new KafkaConsumer<>(properties);
            consumer.subscribe(Collections.singletonList(FLIGHT_PATH_TOPIC));
            ConsumerRecords<String, String> records;
            while (true) {
                try {
                    records = consumer.poll(Duration.ofMillis(1000));

                    for (ConsumerRecord<String, String> record : records) {
                        System.out.println(record.value());
                    }

                    // todo invoke aspect model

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

    /**
     * build kafka consumer properties
     * @return
     */
    private Properties buildConsumerProperties() {
        String bootstrapServer;
        if (ObjectUtils.isEmpty(connParam.getCustomParams())
                || !StringUtils.hasText(bootstrapServer = connParam.getCustomParams().getKafkaUrl())) {
            throw new RuntimeException("The kafka url does not exist!");
        }

        Properties properties = new Properties();
        properties.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServer);
        properties.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, true);
        properties.put(ConsumerConfig.AUTO_COMMIT_INTERVAL_MS_CONFIG, 2000);
        properties.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "latest");
        properties.put(ConsumerConfig.MAX_POLL_RECORDS_CONFIG, 500);
        properties.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        properties.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        properties.put(ConsumerConfig.GROUP_ID_CONFIG, FLIGHT_PATH_TOPIC_GROUP);

        return properties;
    }
}
