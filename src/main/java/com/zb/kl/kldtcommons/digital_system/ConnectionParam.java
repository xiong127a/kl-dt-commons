package com.zb.kl.kldtcommons.digital_system;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.io.Serializable;
import java.util.Map;

/**
 * @author: guo hao
 * @date: 2024/1/31 17:04
 * @description: connection param
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class ConnectionParam implements Serializable {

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
     * 其它连接参数
     */
    private Map<String, String> other;

}
