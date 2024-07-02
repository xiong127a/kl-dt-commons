package com.zb.kl.kldtcommons.digital_system.definition;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.zb.kl.kldtcommons.enums.DbType;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Map;

/**
 * @author: guo hao
 * @date: 2024/1/31 17:04
 * @description: connection param
 */
@Data
public class ConnectionParam implements Serializable {

    @Serial
    private static final long serialVersionUID = 3070189195445011718L;

    /**
     * 唯一标识
     */
    private Long id;

    /**
     * 名称
     */
    private String name;

    /**
     * db type
     */
    private DbType dbType;

    /**
     * host
     */
    private String host;

    /**
     * port
     */
    private Integer port;

    /**
     * database
     */
    private String database;

    /**
     * 用户名
     */
    @JsonProperty("userName")
    private String username;

    /**
     * 密码
     */
    private String password;

    /**
     * 描述
     */
    private String note;

    /**
     * 连接参数
     */
    private String connectionParams;

    /**
     * 其它连接参数
     */
    private transient Map<String, Object> other;

}
