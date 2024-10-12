package com.zb.kl.kldtskeleton.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author: guo hao
 * @date: 2024/1/10 11:24
 * @description: 数字线程 entity
 */
@Data
@TableName("digital_thread_definition")
public class DigitalThreadEntity2 implements Serializable {
    @Serial
    private static final long serialVersionUID = 4008667850896938483L;
    /**
     * 孪生体所属实体code
     */
    private String belongEntityCode;

    /**
     * 逻辑删除 0: 未删除; 1: 已删除
     */
    private Integer deleteFlag;

    /**
     * 数字线程 code
     */
    private String code;

}
