package com.zb.kl.kldtcommons.digital_system;

import com.zb.kl.kldtcommons.enums.DbType;

/**
 * @author: guo hao
 * @date: 2024/1/31 17:34
 * @description: digital system
 */
public abstract class DigitalSystem<T extends DigitalSystemConnParam> {

    /**
     * 连接参数
     */
    private T connParam;

    /**
     * 初始化数字系统
     * @param connParam
     */
    public abstract void init(T connParam);

    /**
     * 校验连接状态
     * @return
     */
    public abstract boolean checkConnected();

    /**
     * 获取数字系统名称
     * @return
     */
    public String getName() {
        return this.connParam.getName();
    }

    /**
     * 获取数字系统 db type
     * @return
     */
    public DbType getDbType() {
        return this.connParam.getDbType();
    }

    public T getConnParam() {
        return connParam;
    }

    public void setConnParam(T connParam) {
        this.connParam = connParam;
    }

}
