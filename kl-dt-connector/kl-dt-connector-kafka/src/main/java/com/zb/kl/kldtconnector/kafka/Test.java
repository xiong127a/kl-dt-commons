package com.zb.kl.kldtconnector.kafka;

import com.zb.kl.kldtcommons.enums.DbType;
import org.json.JSONObject;

/**
 * @author: guo hao
 * @date: 2024/5/24 17:47
 * @description:
 */
public class Test {

    public static void main(String[] args) throws Exception {

        KafKaDigitalSystem digitalSystem = new KafKaDigitalSystem();

        KafkaDigitalSystemConnParam connParam = new KafkaDigitalSystemConnParam();
        connParam.setName("momo-test");
        connParam.setDbType(DbType.KAFKA);

        connParam.setConnectionParams("{\"kafkaUrl\":\"192.168.5.169:9092,192.168.5.170:9092,192.168.5.171:9092\",\"authType\":\"NONE\",\"topicName\":\"momoTest\"}");

        digitalSystem.init(connParam);

        JSONObject object = new JSONObject();
        for (int i = 0; i < 10; i++) {
            Thread.sleep(5000);
            object.put("name", "Zed");
            object.put("R", "瞬狱影杀阵");
            object.put("count", i + 1);
//            digitalSystem.sendOne(object, null);
        }

    }
}
