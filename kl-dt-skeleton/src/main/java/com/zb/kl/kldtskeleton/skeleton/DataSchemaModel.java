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
        initializeProperties();

        try {
            DataSchemaModelManager.getInstance().createEntity(this);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
