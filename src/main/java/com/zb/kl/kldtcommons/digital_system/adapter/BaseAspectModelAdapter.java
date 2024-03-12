package com.zb.kl.kldtcommons.digital_system.adapter;

import com.zb.kl.kldtcommons.digital_system.definition.DigitalSystemAdapter;
import com.zb.kl.kldtcommons.skeleton.AspectModel;

/**
 * @date 2024/3/6 11:03
 * @author chenghuikang
 * @version 1.0
 * @description 接收数字系统推送的数据
 *                  1.调用getDataSchemaDefinition获取定义的数据格式
 *                  2.调用receiveNewData方法
 **/
public abstract class BaseAspectModelAdapter<T extends AspectModel> implements DigitalSystemAdapter {
    protected T aspectModel;

    public void setAspectMode(T aspectMode) {
        this.aspectModel = aspectMode;
    }

}
