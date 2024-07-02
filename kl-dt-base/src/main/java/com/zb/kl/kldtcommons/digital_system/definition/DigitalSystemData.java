package com.zb.kl.kldtcommons.digital_system.definition;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author: guo hao
 * @date: 2024/2/2 15:18
 * @description: digital system data
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DigitalSystemData implements Serializable {

    @Serial
    private static final long serialVersionUID = -8485233364199620807L;

    /**
     * 数字系统 code
     */
    private String digitalSystemCode;

    /**
     * 数字系统定义类全名
     */
    private String digitalSystemPath;

    /**
     * 数字系统连接参数类全名
     */
    private String digitalSystemConnectionPath;

    /**
     * 数字系统 id
     */
    private String id;

}
