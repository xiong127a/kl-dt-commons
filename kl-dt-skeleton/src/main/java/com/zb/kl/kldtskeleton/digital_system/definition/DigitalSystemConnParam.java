package com.zb.kl.kldtskeleton.digital_system.definition;

import lombok.Data;

import java.io.Serial;

/**
 * @author: guo hao
 * @date: 2024/1/31 17:23
 * @description: digital system connection param
 */
@Data
public abstract class DigitalSystemConnParam extends ConnectionParam {

    @Serial
    private static final long serialVersionUID = -4768379496502530739L;

    /**
     * 初始化连接
     */
    public abstract void init();

}
