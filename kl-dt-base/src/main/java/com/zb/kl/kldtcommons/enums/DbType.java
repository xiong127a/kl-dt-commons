package com.zb.kl.kldtcommons.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;

/**
 * @author: guo hao
 * @date: 2024/1/31 17:19
 * @description: db type
 */
public enum DbType {

    MYSQL(0, "mysql"),
    POSTGRESQL(1, "postgresql"),
    HIVE(2, "hive"),
    SPARK(3, "spark"),
    CLICKHOUSE(4, "clickhouse"),
    ORACLE(5, "oracle"),
    SQLSERVER(6, "sqlserver"),
    DB2(7, "db2"),
    PRESTO(8, "presto"),
    H2(9, "h2"),
    REDSHIFT(10, "redshift"),
    ATHENA(11, "athena"),
    TRINO(12, "trino"),
    STARROCKS(13, "starrocks"),
    AZURESQL(14, "azuresql"),
    DAMENG(15, "dameng"),
    OCEANBASE(16, "oceanbase"),
    SSH(17, "ssh"),
    KYUUBI(18, "kyuubi"),
    DATABEND(19, "databend"),
    SNOWFLAKE(20, "snowflake"),
    VERTICA(21, "vertica"),
    HANA(22, "hana"),
    DORIS(23, "doris"),
    NOAH(24, "noah"),
    KAFKA(25, "kafka"),
    LLM(26, "llm");

    @EnumValue
    private final Integer code;

    private final String name;

    DbType(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public Integer getCode() {
        return code;
    }

    public String getName() {
        return name;
    }
}
