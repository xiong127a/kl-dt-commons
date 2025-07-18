package com.zb.kl.kldtskeleton.skeleton;

import com.zb.kl.kldtskeleton.managers.DataSchemaModelManager;

/**
 * @date 2024/10/25 17:30
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
public class DataSchemaModel extends AspectModel{
    @Override
    public void initializeEntity() {
        // 创建实体时初始化属性，在ignite中缓存数据；并在内存中构建对象
//        initializeProperties();

        try {
            DataSchemaModelManager.getInstance().createEntity(this);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
