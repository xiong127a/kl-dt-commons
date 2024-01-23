package com.zb.kl.kldtcommons.manager;

import com.zb.kl.kldtcommons.metadata.AspectDefinition;
import com.zb.kl.kldtcommons.skeleton.AspectModel;
import com.zb.kl.kldtcommons.types.ModelType;

/**
 * @author wangxy
 * @since 2024-01-09
 */
public final class AspectModelManager extends BaseManager<AspectModel, AspectDefinition> {

    private static AspectModelManager singleton;

    private AspectModelManager() {

        entityType = ModelType.AspectModel;
    }

    public static AspectModelManager getInstance() {

        if (singleton == null) {

            synchronized (AspectModelManager.class) {

                if (singleton == null) {

                    singleton = new AspectModelManager();
                }
            }
        }

        return singleton;
    }

    @Override
    public AspectModel fromDocument(AspectDefinition document) throws Exception {

        if (null == document) {

            throw new Exception("Invalid document for create AspectModel. document can't be null.");
        }

        return AspectModel.fromDocument(document);
    }


}
