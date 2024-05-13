package com.zb.kl.kldtcommons.managers;


import com.zb.kl.kldtcommons.metadata.AspectDefinition;
import com.zb.kl.kldtcommons.skeleton.AspectModel;
import com.zb.kl.kldtcommons.types.ModelType;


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

    private static final class SingletonHolder {
        static final AspectModelManager SINGLETON = new AspectModelManager();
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
}
