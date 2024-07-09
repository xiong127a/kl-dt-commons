package com.zb.kl.kldtskeleton.managers;


import com.zb.kl.kldtmetadata.metadata.AspectDefinition;
import com.zb.kl.kldtmetadata.types.ModelType;
import com.zb.kl.kldtskeleton.skeleton.AspectModel;


/**
 * 数字模型管理器
 *
 * @author wangxy
 * @since 2024-01-09
 */
public final class AspectModelManager extends BaseManager<AspectModel, AspectDefinition> {
    private AspectModelManager() {
        entityType = ModelType.AspectModel;
    }

    public static AspectModelManager getInstance() {
        return SingletonHolder.SINGLETON;
    }

    @Override
    public AspectModel fromDocument(AspectDefinition document) throws Exception {
        if (null == document) {
            throw new Exception("Invalid document for create AspectModel. document can't be null.");
        }

        return AspectModel.fromDocument(document);
    }

    private static final class SingletonHolder {
        static final AspectModelManager SINGLETON = new AspectModelManager();
    }
}
