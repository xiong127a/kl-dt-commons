package com.zb.kl.kldtcommons.digital_system.enums;

/**
 * @author: guo hao
 * @date: 2024/5/22 15:33
 * @description: sql enum
 */
public enum StringEnum {

    SIGN_0(" * ", "*"),
    SIGN_1(" = ", "="),
    SIGN_2(", ", ","),
    SIGN_3(" '", "左撇号"),
    SIGN_4("' ", "右撇号"),
    SIGN_5(" ( ", "左括号"),
    SIGN_6(" ) ", "右括号"),
    SIGN_7(" ", "空格"),
    SIGN_8("/", "斜杠"),
    SIGN_9("_", "下划线"),
    SIGN_10("\"", "双引号"),
    SIGN_11("'", "单引号"),
    SIGN_12(".", "点"),
    SIGN_20(";", ";"),

    /**
     * sql key
     */
    SELECT(" select ", "select"),
    DISTINCT(" distinct ", "distinct"),
    COUNT(" count(*) ", "count(*)"),
    FROM(" from ", "from"),
    LEFT_JOIN(" left join ", "left join"),
    INNER_JOIN(" inner join ", "inner join"),
    RIGHT_JOIN(" right join ", "right join"),
    ON(" on ", "on"),
    WHERE(" where ", "where"),
    AND(" and ", "and"),
    BETWEEN(" between ", "between"),
    GROUP_BY(" group by ", "group by"),
    HAVING(" having ", "having"),
    ORDER_BY(" order by ", "order by"),
    ASC(" asc", "asc"),
    DESC(" desc ", "desc"),
    LIMIT(" limit ", "limit"),
    DEFAULT_CONDITION(" 1 = 1 ", "default condition"),

    /**
     * condition key
     */
    CONDITION_COLUMN("column", "column name"),
    CONDITION_VALUE("value", "condition value"),
    CONDITION_TYPE("type", "condition type"),
    CONDITION_CONDITION("condition", "operator"),

    /**
     * result key
     */
    CURRENT_PAGE("currentPage", "current page"),
    PAGE_SIZE("pageSize", "page size"),
    TOTAL("total", "total"),
    TOTAL_PAGE("totalPage", "total page"),
    DATA_LIST("dataList", "data list"),

    /**
     * jdbc connection key
     */
    USER("user", "user"),
    PASSWORD("password", "password"),
    ADDRESS("address", "address"),
    DATABASE("database", "database"),
    JDBC_URL("jdbcUrl", "jdbcUrl"),
    DRIVER_CLASS_NAME("driverClassName", "driverClassName"),
    VALIDATION_QUERY("validationQuery", "validationQuery"),

    /**
     * message queue key
     */
    ACTIVE_MQ("active_mq", "active_mq"),
    RABBIT_MQ("rabbit_mq", "rabbit_mq"),
    ROCKET_MQ("rocket_mq", "rocket_mq"),
    KAFKA("kafka", "kafka"),


    /**
     * kafka connection key
     */
    SERVER("server", "server")

    ;

    private final String code;

    private final String name;

    StringEnum(String code, String name) {
        this.code = code;
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }
}
