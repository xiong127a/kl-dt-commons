package com.zb.kl.kldtppp.entity.dto;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

/**
 * @Author: wyt
 * @CreateTime: 2025-08-07  14:02
 * @Description: TODO
 */
@Getter
@Setter
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ColumnDefinition {
    String tableName;
    String columnName;
    String columnType;
    Boolean isVector;
}
