package com.zb.kl.kldtconnector.mysql;

import lombok.*;

import java.io.Serializable;

/**
 * Mysql连接信息
 *
 * @author qianyue
 * @since 2024-05-20
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MysqlCustomParam implements Serializable {

    private String user;

    private String password;

    private String address;

    private String database;

    private String jdbcUrl;

    private String driverClassName;

    private String validationQuery;

}
