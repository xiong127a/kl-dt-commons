package com.zb.kl.kldtppp.entity.dto;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;

import java.util.Map;

/**
 * @Author: wyt
 * @CreateTime: 2025-08-07  16:22
 * @Description: TODO
 */
@Getter
@Setter
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class UpdateTableData extends TableData{
    /**
     * 查询条件
     */
    Map<String, Object> queryConditions;
}
