package com.zb.kl.kldtcommons.digital_system.demo.test;

import com.zb.kl.kldtcommons.digital_system.demo.digital_model.TestAspectModel;
import com.zb.kl.kldtcommons.digital_system.demo.digital_system.TestDigitalSystem;
import com.zb.kl.kldtcommons.digital_system.demo.digital_system.TestDigitalSystemConnParam;

/**
 * @author: guo hao
 * @date: 2024/2/1 15:25
 * @description:
 */
public class Test {

    public static void main(String[] args) {

        //

        // 1、创建数字系统实例
        TestDigitalSystem digitalSystem = new TestDigitalSystem();

        // 2、根据数字模型对应数字系统连接参数反序列化生成连接参数对象
        TestDigitalSystemConnParam connParam = new TestDigitalSystemConnParam();

        // 3、初始化数字系统
        digitalSystem.init(connParam);

        // 4、创建数字模型实例
        TestAspectModel aspectModel = new TestAspectModel();

        // 5、为数字模型设置数字系统实例
        aspectModel.setProvider(digitalSystem);

        // 6、调用可执行对象
        System.out.println(aspectModel.test(null));
    }

}
