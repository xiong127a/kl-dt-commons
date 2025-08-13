package com.zb.kl.kldtconnector.kafka;

import cn.hutool.core.date.DateTime;
import com.alibaba.fastjson.JSON;
import com.zb.kl.kldtmetadata.metadata.DataSchemaDefinition;
import com.zb.kl.kldtmetadata.metadata.EventDefinition;
import com.zb.kl.kldtmetadata.metadata.FieldDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.*;
import com.zb.kl.kldtmetadata.types.*;
import com.zb.kl.kldtmetadata.types.basictypes.BasicString;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.kldtskeleton.digital_system.definition.DigitalSystem;
import com.zb.kl.kldtskeleton.entity.DtEvent;
import com.zb.kl.kldtskeleton.eventrouting.EventRouter;
import com.zb.kl.kldtskeleton.utils.ThreadLocalUtil;
import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.kafka.clients.consumer.Consumer;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.ConsumerRecords;
import org.json.JSONObject;
import org.springframework.util.StringUtils;

import java.time.Duration;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/**
 * @author: guo hao
 * @date: 2024/5/27 16:19
 * @description: kafka digital system
 */
@KLEventDefinitions(events = {
        @KLEventDefinition(code = "EVENT_KafkaMessageReceivedEvent", name = "EVENT_KafkaMessageReceivedEvent",
                category = EventCategory.EVENT, originType = OriginType.Builtin, eventType = EventType.SERVICE,
                fields = {
                        @KLFieldDefinition(code = "kafkaMessage", name = "kafkaMessage", dataType = "STRING", ordinal = 0)
                })
})
@KLDigitalSystem(code = "KAFKA")
public class KafKaDigitalSystem extends DigitalSystem<KafkaDigitalSystemConnParam> {
    private static final String KAFKA_MESSAGE_RECEIVED_EVENT = "EVENT_KafkaMessageReceivedEvent";

    private static final Log logger = LogFactory.getLog(KafKaDigitalSystem.class);

    private static final String KAFKA_MESSAGE = "kafkaMessage";

    private final Executor executor = Executors.newSingleThreadExecutor();

    private KafkaMessageQueueServer<String, String> kafkaMessageQueueServer;

    @Override
    public void init(KafkaDigitalSystemConnParam connParam) {

        this.setConnParam(connParam);

        connParam.init();

        this.kafkaMessageQueueServer = new KafkaMessageQueueServer<>(this.getId(), this.getDbType().name(),
                this.getConnParam().getCustomParam());

        //todo
//        if (this.getConnParam().getCustomParam().isSendMsgReceiveEventFlag()) {
        this.pullAndEvent();
//        }
    }

    @Override
    public boolean checkConnected() {
        return true;
    }

    @KLServiceDefinition(code = "sendOne", name = "sendOne", description = "发送消息")
    public void sendOne(@KLServiceParameter(code = "message", name = "message", dataType = "JSON", extraInfos = {"isRequired: true"}) JSONObject object,
                        @KLServiceParameter(code = "topic", name = "topic", dataType = "STRING", extraInfos = {"isRequired: false"}) String topic) throws Exception {
        if (!this.checkParams(object)) {
            throw new RuntimeException("Parameter message cannot be empty!");
        }

        if (StringUtils.hasText(topic)) {
            this.kafkaMessageQueueServer.setTopic(topic);
        }

        this.kafkaMessageQueueServer.send(object.toString());
    }

    @KLServiceDefinition(code = "sendTwo", name = "sendTwo", description = "发送消息")
    public void sendTwo(@KLServiceParameter(code = "message", name = "message", dataType = "JSON", extraInfos = {"isRequired: true"}) JSONObject object,
                        @KLServiceParameter(code = "topic", name = "topic", dataType = "STRING", extraInfos = {"isRequired: false"}) String topic,
                        @KLServiceParameter(code = "key", name = "key", dataType = "STRING", extraInfos = {"isRequired: true"}) String key) throws Exception {
        if (!this.checkParams(object, key)) {
            throw new RuntimeException("Parameter message or key cannot be empty!");
        }

        if (StringUtils.hasText(topic)) {
            this.kafkaMessageQueueServer.setTopic(topic);
        }

        this.kafkaMessageQueueServer.send(key, object.toString());
    }

    @KLServiceDefinition(code = "sendThree", name = "sendThree", description = "发送消息")
    public void sendThree(@KLServiceParameter(code = "message", name = "message", dataType = "JSON", extraInfos = {"isRequired: true"}) JSONObject object,
                          @KLServiceParameter(code = "topic", name = "topic", dataType = "STRING", extraInfos = {"isRequired: false"}) String topic,
                          @KLServiceParameter(code = "key", name = "key", dataType = "STRING", extraInfos = {"isRequired: true"}) String key,
                          @KLServiceParameter(code = "partition", name = "partition", dataType = "INT", extraInfos = {"isRequired: true"}) int partition) throws Exception {
        if (!this.checkParams(object, key)) {
            throw new RuntimeException("Parameter message or key or partition cannot be empty!");
        }

        if (StringUtils.hasText(topic)) {
            this.kafkaMessageQueueServer.setTopic(topic);
        }

        this.kafkaMessageQueueServer.send(partition, key, object.toString());
    }

    @KLServiceDefinition(code = "sendFour", name = "sendFour", description = "发送消息")
    public void sendFour(@KLServiceParameter(code = "message", name = "message", dataType = "JSON", extraInfos = {"isRequired: true"}) JSONObject object,
                         @KLServiceParameter(code = "topic", name = "topic", dataType = "STRING", extraInfos = {"isRequired: false"}) String topic,
                         @KLServiceParameter(code = "key", name = "key", dataType = "STRING", extraInfos = {"isRequired: true"}) String key,
                         @KLServiceParameter(code = "partition", name = "partition", dataType = "INT", extraInfos = {"isRequired: true"}) int partition,
                         @KLServiceParameter(code = "timestamp", name = "timestamp", dataType = "LONG", extraInfos = {"isRequired: true"}) long timestamp) throws Exception {
        if (!this.checkParams(object, key)) {
            throw new RuntimeException("Parameter message or key or partition or timestamp cannot be empty!");
        }

        if (StringUtils.hasText(topic)) {
            this.kafkaMessageQueueServer.setTopic(topic);
        }

        this.kafkaMessageQueueServer.send(partition, timestamp, key, object.toString());
    }

    /**
     * pull and event
     */
    private void pullAndEvent() {
        Consumer<String, String> consumer = null;
        try {
            consumer = this.kafkaMessageQueueServer.createConsumer();
            Consumer<String, String> finalConsumer = consumer;
            this.executor.execute(() -> {
                ConsumerRecords<String, String> records;
                while (true) {
                    try {
                        records = finalConsumer.poll(Duration.ofMillis(1000));
                        this.launchEvent(records);
                    } catch (Exception e) {
                        logger.error("Pull message exception!", e);
                    }
                }
            });
        } catch (Exception e) {
            logger.error("create consumer exception!", e);
        }
    }

    /**
     * launch event
     * @param records
     * @throws Exception
     */
    private void launchEvent(ConsumerRecords<String, String> records) throws Exception {

        EventDefinition dataEvent = this.getEventDefinition(KAFKA_MESSAGE_RECEIVED_EVENT);
        if (dataEvent == null) {
            logger.error("The KafkaMessageReceivedEvent is null!");
            return;
        }

        String message;
        KVCollection row;
        DataSet dataSet = new DataSet(getDataSchemaDefinition());
        for (ConsumerRecord<String, String> record : records) {
            if (!StringUtils.hasText(message = record.value())) {
                continue;
            }
            logger.debug("Receive message: " + message);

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

    /**
     * 发送事件(不带事件code)
     *
     * @param dataSet
     * @throws Exception
     */
    @KLServiceDefinition(code = "fireEventNoEventCode", name = "发送事件(不带事件code)", description = "发送事件(不带事件code)", category = CategoryType.EVENT)
    @KLServiceResult(code = "result", name = "结果", description = "结果", dataType = "NOTHING")
    @Override
    public void fireEventNoEventCode(
            @KLServiceParameter(code = "dataSet", name = "事件数据", description = "事件数据", dataType = "DATASET", extraInfos = {"isRequired:true"}) DataSet dataSet
    ) throws Exception {
        String entityCode = null;
        KVCollection firstRow = dataSet.getFirstRow();
        if (!firstRow.isEmpty() && firstRow.containsKey("entityCode")) {
            //兼容实体生命周期事件，entityCode不能从线程中获取
            entityCode = firstRow.getStringValue("entityCode");
        }

        DtEvent dtEvent = DtEvent.builder()
                .abilityCode(ThreadLocalUtil.getAbilityCode())
                .triggerCode(getCode())
                .triggerEntityCode(entityCode != null ? entityCode : ThreadLocalUtil.getEntityCode())
                .eventCode(null)
                .sessionId(ThreadLocalUtil.getSessionId())
                .eventTime(DateTime.now())
                .eventData(dataSet)
                .sourceEntityCode(entityCode != null ? entityCode : ThreadLocalUtil.getEntityCode())
                .sourceType(getModelType())
                .build();
        String cacheKey = EventRouter.getInstance().getMatchTree().cacheKeyCreate(null, getCode(), null);
        EventRouter.getInstance().sendEvent(cacheKey, dtEvent);
    }
}
