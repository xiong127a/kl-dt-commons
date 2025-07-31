package com.zb.kl.kldtconnector.kafka;

import com.zb.kl.kldtskeleton.digital_system.digital_system.message_queue.AbstractMessageQueueServer;
import com.zb.kl.kldtskeleton.digital_system.enums.StringEnum;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.AdminClientConfig;
import org.apache.kafka.clients.admin.ListTopicsResult;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.Producer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.util.StringUtils;

import java.util.*;

/**
 * @author: guo hao
 * @date: 2024/5/27 16:35
 * @description: kafka message queue server
 * @param <K> the type of message key
 * @param <V> the type of message value
 */
public class KafkaMessageQueueServer<K, V> extends AbstractMessageQueueServer {

    private static final Log logger = LogFactory.getLog(KafkaMessageQueueServer.class);

    private final String id;

    private final String dbType;

    private final KafkaCustomParam customParam;

    private Producer<K, V> producer;

    public KafkaMessageQueueServer(String id, String dbType, KafkaCustomParam customParam) {

        super(customParam.getKafkaUrl());

        if (!StringUtils.hasText(customParam.getTopicName())) {
            throw new RuntimeException("The topic cannot be empty!");
        }

        this.id = id;
        this.dbType = dbType;
        this.customParam = customParam;

        this.checkAndCreateTopic();
    }

    @Override
    public String getType() {
        return StringEnum.KAFKA.getCode();
    }

    /**
     * create admin client
     * @return
     */
    public AdminClient createAdminClient() {
        Properties properties = new Properties();
        properties.put(AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG, this.server);
        return AdminClient.create(properties);
    }

    /**
     * create producer
     * @return
     */
    public Producer<K, V> createProducer() {
        if (this.producer == null) {
            this.producer = new KafkaProducer<>(this.buildProducerProperties());
        }

        return this.producer;
    }

    /**
     * create consumer
     * @return
     */
    public Consumer<K, V> createConsumer() {
        return this.createConsumer(this.customParam.getTopicName());
    }

    /**
     * create consumer
     * @return
     */
    public Consumer<K, V> createConsumer(String topic) {
        Properties properties = this.buildConsumerProperties();

        Consumer<K, V> consumer;
        try {
            consumer = new KafkaConsumer<>(properties);
            consumer.subscribe(Collections.singletonList(topic));
            return consumer;
        } catch (Exception e) {
            throw new RuntimeException("Failed to create kafka consumer!", e);
        }
    }

    /**
     * send
     * @param data
     * @exception
     */
    /*public void send(V data) throws Exception {
        ProducerRecord<K, V> record = new ProducerRecord<>(this.customParam.getTopicName(), data);
        this.send(record);
    }

    *//**
     * send
     * @param key
     * @param data
     * @exception
     *//*
    public void send(K key, V data) throws Exception {
        ProducerRecord<K, V> record = new ProducerRecord<>(this.customParam.getTopicName(), key, data);
        this.send(record);
    }

    *//**
     * send
     * @param partition
     * @param key
     * @param data
     * @exception
     *//*
    public void send(int partition, K key, V data) throws Exception {
        ProducerRecord<K, V> record = new ProducerRecord<>(this.customParam.getTopicName(), partition, key, data);
        this.send(record);
    }*/

    /**
     * send
     * @param partition
     * @param timestamp
     * @param key
     * @param data
     * @exception
     */
    public void send(String topic,Integer partition, Long timestamp, K key, V data) throws Exception {
        if (!StringUtils.hasText(topic)) {
            topic = this.customParam.getTopicName();
        }
        ProducerRecord<K, V> record = new ProducerRecord<>(topic, partition, timestamp, key, data);
        this.send(record);
    }

    /**
     * send
     * @param record
     * @exception
     */
    public void send(ProducerRecord<K, V> record) throws Exception {
        Producer<K, V> producer;
        try {
            producer = this.createProducer();
            producer.send(record);
        } catch (Exception e) {
            throw new Exception(String.format("Failed to send message to kafka-topic %s", this.customParam.getTopicName()), e);
        }
    }

    public void setTopic(String topic) {
        this.customParam.setTopicName(topic);
    }

    /**
     * check and create topic
     */
    private void checkAndCreateTopic() {
        try (AdminClient client = this.createAdminClient()) {
            ListTopicsResult topics = client.listTopics();
            Set<String> names = topics.names().get();
            if (names.contains(this.customParam.getTopicName())) {
                return;
            }

            List<NewTopic> newTopics = new ArrayList<>();
            newTopics.add(new NewTopic(this.customParam.getTopicName(), 1, (short) 1));

            client.createTopics(newTopics);
        } catch (Exception e) {
            logger.error("Check or create topic exception!", e);
        }
    }

    /**
     * build kafka producer properties
     * @return
     */
    private Map<String, Object> buildProducerProperties() {
        Map<String, Object> map = new HashMap<>();
        map.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, server);
        map.put(ProducerConfig.ACKS_CONFIG, "1");
        map.put(ProducerConfig.RETRIES_CONFIG, "3");
        map.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        map.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        return map;
    }

    /**
     * build kafka consumer properties
     * @return
     */
    private Properties buildConsumerProperties() {
        Properties properties = new Properties();
        properties.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, this.server);
        properties.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, true);
        properties.put(ConsumerConfig.AUTO_COMMIT_INTERVAL_MS_CONFIG, 2000);
        properties.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "latest");
        properties.put(ConsumerConfig.MAX_POLL_RECORDS_CONFIG, 500);
        properties.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        properties.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        properties.put(ConsumerConfig.GROUP_ID_CONFIG, this.dbType + StringEnum.SIGN_9.getCode() +
                this.customParam.getTopicName() + StringEnum.SIGN_9.getCode() + this.id);

        return properties;
    }
}
