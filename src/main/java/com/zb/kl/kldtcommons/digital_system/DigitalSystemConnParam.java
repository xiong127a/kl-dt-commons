package com.zb.kl.kldtcommons.digital_system;

import com.zb.kl.kldtcommons.enums.DbType;
import lombok.*;
import lombok.experimental.SuperBuilder;

/**
 * @author: guo hao
 * @date: 2024/1/31 17:23
 * @description: digital system connection param
 */
@Data
@ToString(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public abstract class DigitalSystemConnParam extends ConnectionParam {

    private static final long serialVersionUID = -4768379496502530739L;

    /**
     * db type
     */
    protected DbType dbType;

    /**
     * 初始化连接
     */
    protected abstract void init();

}
