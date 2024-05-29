package com.zb.kl.kldtcommons.digital_system.digital_system.database;

import lombok.*;

import java.io.Serial;
import java.io.Serializable;

/**
 * database custom connection param
 *
 * @author qianyue
 * @since 2024-05-20
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DatabaseCustomParam implements Serializable {

    @Serial
    private static final long serialVersionUID = 5053539047723201728L;

    private String user;

    private String password;

    private String address;

    private String database;

    private String jdbcUrl;

    private String driverClassName;

    private String validationQuery;

}
