package com.zb.kl.kldtconnector.dameng;

import com.zb.kl.kldtskeleton.digital_system.digital_system.database.DatabaseDigitalSystemConnParam;
import com.zb.kl.kldtcommons.enums.DbType;
import com.zb.kl.kldtmetadata.types.DataSet;

/**
 * @author: guo hao
 * @date: 2024/5/29 9:42
 * @description: dameng connector test
 */
public class Test {

    public static void main(String[] args) throws Exception {
        DamengDigitalSystem digitalSystem = new DamengDigitalSystem();

        DatabaseDigitalSystemConnParam connParam = new DatabaseDigitalSystemConnParam();
        connParam.setDbType(DbType.DAMENG);
        connParam.setHost("192.168.4.120");
        connParam.setPort(5236);
        connParam.setDatabase("KUNLUN");
        connParam.setUsername("SYSDBA");
        connParam.setPassword("SYSDBA");

        connParam.setConnectionParams("{\"database\":\"KUNLUN\",\"jdbcUrl\":\"jdbc:dm://192.168.4.120:5236/KUNLUN\",\"address\":\"jdbc:dm://192.168.4.120:5236\",\"user\":\"SYSDBA\",\"password\":\"SYSDBA\",\"driverClassName\":\"dm.jdbc.driver.DmDriver\"}");

        digitalSystem.init(connParam);

        DataSet dataSet = digitalSystem.select("KUNLUN", "t_static_coor", null);
        System.out.println(dataSet.getRows());

    }
}
