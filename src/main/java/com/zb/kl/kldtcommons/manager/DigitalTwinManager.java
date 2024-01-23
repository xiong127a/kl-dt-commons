package com.zb.kl.kldtcommons.manager;

import com.zb.kl.kldtcommons.metadata.TwinningDefinition;
import com.zb.kl.kldtcommons.skeleton.DigitalTwin;
import com.zb.kl.kldtcommons.types.ModelType;

/**
 * @author wangxy
 * @since 2024-01-09
 */
public final class DigitalTwinManager extends BaseManager<DigitalTwin, TwinningDefinition> {

    private static DigitalTwinManager singleton;

    private DigitalTwinManager() {

        entityType = ModelType.DigitalTwin;
    }

    public static DigitalTwinManager getInstance() {

        if (singleton == null) {

            synchronized (DigitalTwinManager.class) {

                if (singleton == null) {

                    singleton = new DigitalTwinManager();
                }
            }
        }

        return singleton;
    }

    @Override
    public DigitalTwin fromDocument(TwinningDefinition document) throws Exception {

        if (null == document) {

            throw new Exception("Invalid document for create DigitalTwin. document can't be null.");
        }

        return DigitalTwin.fromDocument(document);
    }

}
