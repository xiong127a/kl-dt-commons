package com.zb.kl.kldtconnector.mysql;

import com.zb.kl.kldtskeleton.digital_system.digital_system.database.DatabaseDigitalSystemConnParam;
import com.zb.kl.kldtcommons.enums.DbType;
import com.zb.kl.kldtmetadata.types.DataSet;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * @author: guo hao
 * @date: 2024/5/22 15:51
 * @description:
 */
public class Test {

    public static void main(String[] args) throws Exception {

        MysqlDigitalSystem digitalSystem = new MysqlDigitalSystem();

        DatabaseDigitalSystemConnParam connParam = new DatabaseDigitalSystemConnParam();
        connParam.setDbType(DbType.MYSQL);
        connParam.setHost("192.168.5.163");
        connParam.setPort(3306);
        connParam.setDatabase("kl_dt_models");
        connParam.setUsername("root");
        connParam.setPassword("Jd2019");

        connParam.setConnectionParams("{\"database\":\"kl_dt_models\",\"jdbcUrl\":\"jdbc:mysql://192.168.5.163:3306/kl_dt_models?useUnicode=true&characterEncoding=UTF-8&useSSL=true&allowMultiQueries=true&&serverTimezone=GMT%2b8\",\"user\":\"root\",\"password\":\"Jd2019\",\"driverClassName\":\"com.mysql.cj.jdbc.Driver\"}");

        digitalSystem.init(connParam);

        System.out.println(digitalSystem.checkConnected());

        List<JSONObject> condition = new ArrayList<>();
        JSONObject nameCondition = new JSONObject();
        nameCondition.put("column", "name");
        nameCondition.put("value", "%ck%");
        nameCondition.put("type", 1);
        nameCondition.put("condition", "like");
        condition.add(nameCondition);

        JSONObject createCondition = new JSONObject();
        createCondition.put("column", "create_time");
        createCondition.put("value", "2024-05-09 11:11:11,2024-05-09 23:59:59");
        createCondition.put("type", 3);
        condition.add(createCondition);

        DataSet dataSet = digitalSystem.select("kl_dt_models", "digital_thread_definition", condition);
        System.out.println(dataSet.getData());

    }

}
