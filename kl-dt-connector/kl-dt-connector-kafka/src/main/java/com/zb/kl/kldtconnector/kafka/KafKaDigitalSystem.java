package com.zb.kl.kldtconnector.kafka;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateTime;
import com.zb.kl.kldtcommons.enums.DbType;
import com.zb.kl.kldtmetadata.metadata.DataSchemaDefinition;
import com.zb.kl.kldtmetadata.metadata.EventDefinition;
import com.zb.kl.kldtmetadata.metadata.FieldDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.*;
import com.zb.kl.kldtmetadata.types.*;
import com.zb.kl.kldtmetadata.types.basictypes.BasicString;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.kldtmetadata.utils.JSONUtilities;
import com.zb.kl.kldtskeleton.digital_system.definition.DigitalSystem;
import com.zb.kl.kldtskeleton.utils.ThreadLocalUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.json.JSONObject;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/**
 * @author: guo hao
 * @date: 2024/5/27 16:19
 * @description: kafka digital system
 */

@KLConfigurationTables(definitions = {
        @KLConfigurationTable(code = "authentication", name = "authentication", description = "认证信息", items = {
                @KLFieldDefinition(code = "kafkaUrl", name = "kafkaUrl", dataType = "STRING", ordinal = 0),
                @KLFieldDefinition(code = "authType", name = "认证方式", dataType = "STRING", ordinal = 1),
                @KLFieldDefinition(code = "topicName", name = "端口", dataType = "STRING", description = "如果不存在将自动创建", ordinal = 2)
        })
})
@KLEventDefinitions(events = {
        @KLEventDefinition(code = "EVENT_KafkaMessageReceivedEvent", name = "EVENT_KafkaMessageReceivedEvent",
                category = EventCategory.EVENT, originType = OriginType.Builtin, eventType = EventType.SERVICE,
                fields = {
                        @KLFieldDefinition(code = "kafkaMessage", name = "kafkaMessage", dataType = "STRING", ordinal = 0)
                })
})
@KLDigitalSystem(code = "KAFKA")
@KLDigitalTwin(code = "KAFKA", name = "KAFKA数字系统", description = "KAFKA数字系统")
@Slf4j
public class KafKaDigitalSystem extends DigitalSystem<KafkaDigitalSystemConnParam, KafkaMessageQueueServer<String, String>> {
    private static final String KAFKA_MESSAGE_RECEIVED_EVENT = "EVENT_KafkaMessageReceivedEvent";

    private static final String KAFKA_MESSAGE = "kafkaMessage";

    private final Executor executor = Executors.newCachedThreadPool();

    private final Map<String, Boolean> taskState = new ConcurrentHashMap<>();

    @Override
    public void init(KafkaDigitalSystemConnParam connParam) {

        this.setConnParam(connParam);

        connParam.init();

        datasource = new KafkaMessageQueueServer<>(this.getId(), DbType.KAFKA.getName(), this.getConnParam().getCustomParam());
        if (noDigitalSystemEntityInvoke()){
            return;
        }
        entityDatasourceMap.put(ThreadLocalUtil.getEntityCode(), datasource);

        this.pullAndEvent();
    }

    @KLServiceResult(code = "result", name = "result", dataType = "NOTHING")
    @KLServiceDefinition(code = "destroyDatasource", name = "destroyDatasource", description = "销毁数据源")
    @Override
    public void destroyDatasource(String entityCode) {
        entityDatasourceMap.remove(entityCode);
        if (taskState.containsKey(entityCode)) {
            taskState.put(entityCode, false);
        }
        configInfoMap.remove(entityCode);
    }

    @Override
    public boolean checkConnected() {
        return true;
    }

    @KLServiceResult(code = "result", name = "result", dataType = "NOTHING")
    @KLServiceDefinition(code = "sendMessage", name = "发送消息", description = "发送消息")
    public void sendMessage(@KLServiceParameter(code = "message", name = "message", dataType = "JSON", extraInfos = {"isRequired: true"}) JSONObject message,
                            @KLServiceParameter(code = "topic", name = "topic", dataType = "STRING", extraInfos = {"isRequired: false"}) String topic,
                            @KLServiceParameter(code = "key", name = "key", dataType = "STRING", extraInfos = {"isRequired: false"}) String key,
                            @KLServiceParameter(code = "partition", name = "partition", dataType = "INT", extraInfos = {"isRequired: false"}) Integer partition,
                            @KLServiceParameter(code = "timestamp", name = "timestamp", dataType = "LONG", extraInfos = {"isRequired: false"}) Long timestamp) throws Exception {
        if (!this.checkParams(message)) {
            throw new RuntimeException("Parameter message cannot be empty!");
        }

        String entityCode = ThreadLocalUtil.getEntityCode();
        init();
        if (StringUtils.hasText(topic)) {
            if (noDigitalSystemEntityInvoke()) {
                datasource.setTopic(topic);
                return;
            }
            this.entityDatasourceMap.get(entityCode).setTopic(topic);
        }

        if (noDigitalSystemEntityInvoke()) {
            datasource.send(topic, partition, timestamp, key, message.toString());
            return;
        }
        this.entityDatasourceMap.get(entityCode).send(topic, partition, timestamp, key, message.toString());
    }

    /**
     * pull and event
     */
    private void pullAndEvent() {
        String entityCode = ThreadLocalUtil.getEntityCode();

        this.executor.execute(() -> {
            try (Consumer<String, String> consumer = entityDatasourceMap.get(entityCode).createConsumer();) {
                try {
                    while (taskState.computeIfAbsent(entityCode, k -> true)) {
                        ConsumerRecords<String, String> records = consumer.poll(Duration.ofMillis(1000));
                        this.launchEvent(records);
                    }
                    taskState.remove(entityCode);
                } catch (Exception e) {
                    log.error("Pull message exception!", e);
                }
            } catch (Exception e) {
                log.error("create consumer exception!", e);
            }
        });
    }

    /**
     * launch event
     * @param records
     * @throws Exception
     */
    private void launchEvent(ConsumerRecords<String, String> records) throws Exception {

        EventDefinition dataEvent = this.getEventDefinition(KAFKA_MESSAGE_RECEIVED_EVENT);
        if (dataEvent == null) {
            log.error("The KafkaMessageReceivedEvent is null!");
            return;
        }

        String message;
        KVCollection row;
        DataSet dataSet = new DataSet(getDataSchemaDefinition());
        for (ConsumerRecord<String, String> record : records) {
            if (!StringUtils.hasText(message = record.value())) {
                continue;
            }
            log.debug("Receive message: " + message);

            row = new KVCollection();
            row.put(KAFKA_MESSAGE, new BasicString(message));
            dataSet.addRow(row);

            this.fireEvent(KAFKA_MESSAGE_RECEIVED_EVENT, DateTime.now(), dataSet);
        }
    }

    /**
     * get data schema definition
     * @return
     */
    public DataSchemaDefinition getDataSchemaDefinition() {
        DataSchemaDefinition dataSchemaDefinition = new DataSchemaDefinition();
        dataSchemaDefinition.addFieldDefinition(new FieldDefinition(KAFKA_MESSAGE, DataType.STRING.name()));
        return dataSchemaDefinition;
    }

    @Override
    public void init() {
        if (noDigitalSystemEntityInvoke()) {
            // 如果不是通过数字系统实体调用时，不需要这种方式初始化
            log.warn("不是数字系统实体调用服务，不需要通过这种方式初始化");
            return;
        }

        if (noUpdateDigitalSystemEntityConfig()) {
            return;
        }

        String entityCode = ThreadLocalUtil.getEntityCode();
        // 如果存在该实体配置，则停止该实体配置之前配置创建的kafka consumer
        if (taskState.containsKey(entityCode)) {
            taskState.put(entityCode, false);
        }
        JSONObject jsonObject = JSONUtilities.readJSON(configInfoMap.get(entityCode));

        KafkaDigitalSystemConnParam digitalSystemConnParam = new KafkaDigitalSystemConnParam();
        KafkaCustomParam kafkaCustomParam = new KafkaCustomParam();
        digitalSystemConnParam.setCustomParam(kafkaCustomParam);

        BeanUtil.copyProperties(jsonObject.getJSONArray("authentication").getJSONObject(0).toMap(), kafkaCustomParam);

        init(digitalSystemConnParam);
    }
}
