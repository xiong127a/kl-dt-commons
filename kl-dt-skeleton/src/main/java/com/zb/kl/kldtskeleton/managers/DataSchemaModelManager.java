package com.zb.kl.kldtskeleton.managers;

import com.zb.kl.kldtmetadata.metadata.AspectDefinition;
import com.zb.kl.kldtmetadata.types.ModelType;
import com.zb.kl.kldtskeleton.skeleton.AspectModel;

/**
 * @date 2024/10/28 18:00
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
public class DataSchemaModelManager extends BaseManager<AspectModel, AspectDefinition> {
    private DataSchemaModelManager() {
        entityType = ModelType.DataSchema;
    }

    public static DataSchemaModelManager getInstance() {
        return DataSchemaModelManager.SingletonHolder.SINGLETON;
    }

    private static final class SingletonHolder {
        static final DataSchemaModelManager SINGLETON = new DataSchemaModelManager();
    }

    @Override
    public AspectModel fromDocument(AspectDefinition document) throws Exception {
        return AspectModel.fromDocument(document);
    }
}
