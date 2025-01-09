package com.zb.kl.kldtcommons.jdbckl;

import com.zb.kl.kldtcommons.entity.dto.DataBaseTableInfo;
import com.zb.kl.kldtcommons.jdbckl.handler.ResultSetHandler;
import org.junit.Test;

import java.sql.SQLException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author: wyt
 * @CreateTime: 2024-12-09  15:53
 * @Description: TODO
 */
public class TestWyt {

    @Test
    public void test() throws SQLException {
        DataSourceConf conf = new DataSourceConf();
        conf.setUrl("jdbc:mysql://192.168.5.163:3306/kl_dt_models");
        conf.setDriverClassName("com.mysql.cj.jdbc.Driver");
        conf.setUsername("root");
        conf.setPassword("Jd2019");
        conf.setLogSql(true);
        JDBCBootstrap.start(conf);

        String sql = "select count(1) from model_information where parent_id = ?";
        Map<String, Object> map = KLJdbc.queryForMap(KLJdbc.currentUse(), sql, "c0771e783a83473c9d2bf1b627c9cc99");
        System.out.println(map);
        //
        List<String> codeList = List.of("code", "create_time", "creator_id", "deleted", "description",  "model_type","icon", "id", "last_modified_timestamp",
                "name", "ordinal", "origin_type", "parent_id", "status", "update_time", "updater_id", "url", "version", "qqqqq");

        sql = "SELECT COLUMN_NAME, COLUMN_TYPE FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = ? AND TABLE_NAME = ?";
        List<Object[]> array = KLJdbc.query(KLJdbc.currentUse(), sql, ResultSetHandler.arrayListHandler(), "kl_dt_models", "model_information");

        Map<String, DataBaseTableInfo> tableInfoMap = array.stream()
                .collect(Collectors.toMap(
                        column -> column[0].toString(),
                        column -> new DataBaseTableInfo(column[0].toString(), column[1].toString())
                ));

        tableInfoMap.remove("_KEY");tableInfoMap.remove("_VAL");

//        System.out.println("***********  "+ tableInfoMap);

        Set<String> codeSet = new HashSet<>(codeList);
        Set<String> columnSet = tableInfoMap.keySet();

        List<String> add = new ArrayList<>(codeSet);
        add.removeAll(columnSet);
        System.out.println("add: "+add);
        // 移除codeSet 交集 数据
        List<String> discard = new ArrayList<>(columnSet);
        discard.removeAll(codeSet);
        System.out.println("discard: " + discard);

//        String tableName = "model_information";
//        for(String columnName : discard){
//            String dropColumnSql = "ALTER TABLE " + tableName + " DROP COLUMN " + columnName;
//            KLJdbc.update(dropColumnSql);
//        }
//
//        for(String columnName : add){
//            String addColumnSql = "ALTER TABLE " + tableName + " ADD COLUMN " + columnName + " VARCHAR(255) DEFAULT '' NOT NULL";
//            KLJdbc.update(addColumnSql);
//        }

        sql = "select * from model_information where model_type = ? ";
        List<Map<String, Object>> arrayMap = KLJdbc.query(KLJdbc.currentUse(), sql, ResultSetHandler.mapListHandler(), "DigitalTwin");
        arrayMap.forEach(System.out::println);

        sql = "create table DT_wyt_PROP_C_DATATABLE_TEST( \n" +
                "ID VARCHAR(255) NOT NULL PRIMARY KEY, \n" +
                "ABILITY_CODE VARCHAR(255) DEFAULT '' NOT NULL, \n" +
                "TWIN_CODE VARCHAR(255) DEFAULT '' NOT NULL, \n" +
                "ENTITY_CODE VARCHAR(255) DEFAULT '' NOT NULL, \n" +
                "ADS_test VARCHAR (255) DEFAULT ''  , \n" +
                "CREATE_TIME TIMESTAMP,\n" +
                "UPDATE_TIME TIMESTAMP \n" +
                ");";
        KLJdbc.update(sql);
    }
}
