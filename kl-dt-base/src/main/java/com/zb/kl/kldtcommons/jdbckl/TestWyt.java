package com.zb.kl.kldtcommons.jdbckl;

import com.zb.kl.kldtcommons.jdbckl.handler.ResultSetHandler;
import org.junit.Test;

import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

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

        sql = "SELECT COLUMN_NAME FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = ? AND TABLE_NAME = ?";
        List<Object[]> array = KLJdbc.query(KLJdbc.currentUse(), sql, ResultSetHandler.arrayListHandler(), "kl_dt_models", "model_information");
        array.forEach(o -> System.out.println(Arrays.toString(o)));
        System.out.println();

    }
}
