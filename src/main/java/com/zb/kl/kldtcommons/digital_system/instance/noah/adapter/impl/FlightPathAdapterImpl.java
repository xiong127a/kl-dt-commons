package com.zb.kl.kldtcommons.digital_system.instance.noah.adapter.impl;

import cn.hutool.core.date.DateTime;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.kldtcommons.digital_system.definition.DigitalSystem;
import com.zb.kl.kldtcommons.digital_system.instance.noah.NoahDigitalSystemConnParam;
import com.zb.kl.kldtcommons.digital_system.instance.noah.adapter.FlightPathAdapter;
import com.zb.kl.kldtcommons.digital_system.instance.noah.test.FlightPathAspectModel;
import com.zb.kl.kldtcommons.metadata.DataSchemaDefinition;
import com.zb.kl.kldtcommons.metadata.FieldDefinition;
import com.zb.kl.kldtcommons.types.DataSet;
import com.zb.kl.kldtcommons.types.DataType;
import com.zb.kl.kldtcommons.types.collections.KVCollection;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;

/**
 * @author: guo hao
 * @date: 2024/3/4 17:24
 * @description: process flight path impl
 */
@Slf4j
public class FlightPathAdapterImpl extends FlightPathAdapter<FlightPathAspectModel, NoahDigitalSystemConnParam> {

    private static final String FLIGHT_PATH_TOPIC = "test-momo-test";

    private String consumeGroupId;

    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    private NoahDigitalSystemConnParam connParam;

    private DigitalSystem digitalSystem;

    private Map<FieldDefinition, String> mapping;

    public FlightPathAdapterImpl() {

    }

    public FlightPathAdapterImpl(NoahDigitalSystemConnParam connParam) {
        this.connParam = connParam;
    }

    @Override
    public String getAspectModelName() {
        return null;
    }

    @Override
    public void init(NoahDigitalSystemConnParam connParam, String abilityId, String digitalTwinId, String propId, DigitalSystem digitalSystem) {
        this.connParam = connParam;
        this.consumeGroupId = abilityId + "-" + digitalTwinId + "-" + propId;
        this.digitalSystem = digitalSystem;
    }


    @Override
    public void processFlightPath() {
        log.info("start consume flight-path-message");

        String kafkaUrl;
        if (ObjectUtils.isEmpty(this.connParam.getCustomParams())
                || !StringUtils.hasText(kafkaUrl = this.connParam.getCustomParams().getKafkaUrl())) {
            throw new RuntimeException("The kafka-server cannot be empty!");
        }

        this.buildMapping();

        KafkaConsumer<String, String> consumer = null;

        ObjectMapper objectMapper = new ObjectMapper();

        try {
            //todo  待修改
//            consumer = this.createConsumer(kafkaUrl, FLIGHT_PATH_TOPIC, FLIGHT_PATH_GROUP);

            consumer = this.createConsumer(kafkaUrl, FLIGHT_PATH_TOPIC, consumeGroupId);
            ConsumerRecords<String, String> records;

//            pollKafkaMsg(consumer,objectMapper);
            KafkaConsumer<String, String> finalConsumer = consumer;
            executorService.execute(() -> {
                while (true) {
                    try {
                        pollKafkaMsg(finalConsumer, objectMapper);
                    } catch (InterruptedException e) {
                        throw new RuntimeException();
                    } catch (Exception e) {
                        log.error(e.getMessage());

                        throw new RuntimeException();
                    }
                }
            });

            log.info("Binding aspectModelId= [{}], groupId = [{}], topic = [{}],", getAspectModel().getId(), consumeGroupId, FLIGHT_PATH_TOPIC);
        } catch (RuntimeException runtimeException) {
            log.info("executorService shutdownNow completed ! e = [{}]", runtimeException.getMessage());
        } catch (Exception e) {
            log.info("Failed to consume flight-path-message!", e);
            e.printStackTrace();
        } finally {
            if (!ObjectUtils.isEmpty(consumer)) {
                //todo
//                consumer.close();
            }
        }
    }

    @Override
    public String getEntityIdColumnName() {
        return "flightId";
    }

    @Override
    public void destroyExecuteService() {
        executorService.shutdownNow();

        log.info("executorService shutdownNow completed !");
    }

    private boolean pollKafkaMsg(KafkaConsumer<String, String> consumer, ObjectMapper objectMapper) throws Exception {
        ConsumerRecords<String, String> records;
        try {
            records = consumer.poll(Duration.ofMillis(1000));

            String message;
            List<Map<String, Object>> listMap;
            for (ConsumerRecord<String, String> record : records) {
                DataSet dataSet = new DataSet();
                dataSet.setDataSchema(getDataSchemaDefinition());
                if (!StringUtils.hasText(message = record.value())) {
                    continue;
                }

                listMap = objectMapper.readValue(message, new TypeReference<List<Map<String, Object>>>() {
                });

                if (CollectionUtils.isEmpty(listMap)) {
                    continue;
                }

                for (Map<String, Object> map : listMap) {

                    if (CollectionUtils.isEmpty(map)) {
                        continue;
                    }

                    KVCollection kvCollection = new KVCollection();

                    FieldDefinition key;
                    String value;
                    for (Map.Entry<FieldDefinition, String> entry : mapping.entrySet()) {
                        if (ObjectUtils.isEmpty(key = entry.getKey()) || !StringUtils.hasText(value = entry.getValue())) {
                            continue;
                        }

                        if (!map.containsKey(value)) {
                            continue;
                        }

                    /*if (ObjectUtils.isEmpty(dataSet)) {
                        dataSet = new DataSet();
                    }

                    kvCollection = new KVCollection();*/
                        kvCollection.setValue(key.getName(), map.get(value), DataType.fromFriendlyName(key.getDataType()));
                    }

                    dataSet.addRow(kvCollection);
                    this.callback(dataSet);
                    //todo mock event name
//                    digitalSystem.fireEvent(digitalSystem.getEventDefinition("mockEvent1"), DateTime.now(), dataSet);
                    dataSet.removeAllRows();
                }
            }

        } catch (InterruptedException interruptedException) {
            log.info("InterruptedException error !", interruptedException);
            throw interruptedException;
        } catch (Exception e) {
            log.info("Failed to poll flight-path-message!", e);
            throw e;
        }
        return false;
    }

    /**
     * build mapping relation
     */
    private void buildMapping() {
        DataSchemaDefinition schemaDefinition;
        List<FieldDefinition> fields;
        if (ObjectUtils.isEmpty(schemaDefinition = this.getDataSchemaDefinition())
                || CollectionUtils.isEmpty(fields = schemaDefinition.getFields())) {
            throw new RuntimeException("The data schema definition cannot be empty!");
        }

        mapping = new HashMap<>();

        mapping.put(fields.get(0), "flight_id");
        mapping.put(fields.get(1), "longitude");
        mapping.put(fields.get(2), "latitude");
        mapping.put(fields.get(3), "high");
    }
}
