package com.zb.kl.kldtcommons.digital_system.instance.noah.test;

import com.zb.kl.kldtcommons.digital_system.instance.noah.NoahDigitalSystem;
import com.zb.kl.kldtcommons.digital_system.instance.noah.NoahDigitalSystemConnParam;
import com.zb.kl.kldtcommons.enums.DbType;

import java.util.HashMap;
import java.util.Map;

/**
 * @author: guo hao
 * @date: 2024/2/1 15:25
 * @description:
 */
public class Test {

    public static void main(String[] args) {
        testShare();
    }

    public static void testShare() {
        //

        // 1、创建数字系统实例
        NoahDigitalSystem digitalSystem = new NoahDigitalSystem();

        // 2、根据数字模型对应数字系统连接参数反序列化生成连接参数对象
        NoahDigitalSystemConnParam connParam = new NoahDigitalSystemConnParam();
        connParam.setDbType(DbType.NOAH);
        connParam.setHost("192.168.1.214");
        connParam.setPort(39080);
        connParam.setConnectionParams("{\"url\":\"http://192.168.1.214:39080\",\"systemKey\":\"d6ed2c7d43ef4ac0bab87c890343f616\"," +
                "\"kafkaUrl\":\"192.168.5.169:9092,192.168.5.170:9092,192.168.5.171:9092\"}");

        // 3、初始化数字系统
        digitalSystem.init(connParam);

        // 4、创建数字模型实例
        FlightPathAspectModel aspectModel = new FlightPathAspectModel();

        // 5、为数字模型设置数字系统实例
        aspectModel.setProvider(digitalSystem);

        Map<String, String> mapping = new HashMap<>();
        mapping.put("yyyu", "yyyu");
        mapping.put("you", "you");
        // 6、调用可执行对象
        aspectModel.test(mapping, "test-group");
    }

    public static void testServer() {
        //

        // 1、创建数字系统实例
        NoahDigitalSystem digitalSystem = new NoahDigitalSystem();

        // 2、根据数字模型对应数字系统连接参数反序列化生成连接参数对象
        NoahDigitalSystemConnParam connParam = new NoahDigitalSystemConnParam();
        connParam.setDbType(DbType.NOAH);
        connParam.setHost("192.168.1.214");
        connParam.setPort(39080);
        connParam.setConnectionParams("{\"address\":\"http://192.168.1.214:39080\",\"systemKey\":\"d6ed2c7d43ef4ac0bab87c890343f616\"}");

        // 3、初始化数字系统
        digitalSystem.init(connParam);

        // 4、创建数字模型实例
        FlightPlanAspectModel aspectModel = new FlightPlanAspectModel();

        // 5、为数字模型设置数字系统实例
        aspectModel.setProvider(digitalSystem);

        Map<String, Object> param = new HashMap<>();
        param.put("current", 1);
        param.put("size", 10);

        // 6、调用可执行对象
        System.out.println(aspectModel.test(param));
    }

}
