package com.zb.kl.kldtcommons.digital_system.definition;

import lombok.*;

/**
 * @author: guo hao
 * @date: 2024/1/31 17:23
 * @description: digital system connection param
 */
@Data
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public abstract class DigitalSystemConnParam extends ConnectionParam {

    private static final long serialVersionUID = -4768379496502530739L;

    /**
     * 初始化连接
     */
    protected abstract void init();

}
