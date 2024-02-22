package com.zb.kl.kldtcommons.managers;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.zb.kl.kldtcommons.metadata.TwinningDefinition;
import com.zb.kl.kldtcommons.skeleton.DigitalTwin;
import com.zb.kl.kldtcommons.types.ModelType;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 *
 * @author wangxy
 * @since 2024-01-09
 */
public final class DigitalTwinManager extends BaseManager<DigitalTwin, TwinningDefinition> {
    private final Map<String, Map<String, DigitalTwin>> entityCollections = new ConcurrentHashMap<>();

    private DigitalTwinManager() {
        entityType = ModelType.DigitalTwin;
    }

    private static final class SingletonHolder {
        static final DigitalTwinManager SINGLETON = new DigitalTwinManager();
    }

    public static DigitalTwinManager getInstance() {
        return SingletonHolder.SINGLETON;
    }

    @Override
    public DigitalTwin fromDocument(TwinningDefinition document) throws Exception {
        if (null == document) {
            throw new Exception("Invalid document for create DigitalTwin. document can't be null.");
        }

        return DigitalTwin.fromDocument(document);
    }

    @Override
    public void createEntityReally(DigitalTwin entity) throws Exception {
        if (null == entity || StrUtil.isBlank(entity.getName()) || StrUtil.isBlank(entity.getFlowId()) || StrUtil.isBlank(entity.getId())) {
            LOGGER.warn("Lack Necessity Info eg Entity, Name, FlowId, Id");

            return;
        }

        Map<String, DigitalTwin> digitalTwinMap = getEntityCollection().get(entity.getId());

        if (null != digitalTwinMap) {

            if (null != digitalTwinMap.get(entity.getFlowId() + entity.getId())) {
                throw new Exception("unable to create Digital Twin because entityName " + entity.getName() + ", flowId "
                        + entity.getFlowId() + " id " + entity.getId() + " Already exist !");
            }
        }

        digitalTwinMap = getEntityCollection().computeIfAbsent(entity.getId(), k -> new HashMap<>());

        digitalTwinMap.put(entity.getFlowId() + entity.getId(), entity);
    }

    @Override
    public DigitalTwin getEntityReally(DigitalTwin digitalTwin) {
        if (StrUtil.isBlank(digitalTwin.getId())) {

            LOGGER.error("Lack Necessity Info EntityId !");

            return null;
        }

        Map<String, DigitalTwin> digitalTwinMap = getEntityCollection().get(digitalTwin.getId());
        if (null != digitalTwinMap) {

            if (StrUtil.isNotBlank(digitalTwin.getFlowId()) && StrUtil.isNotBlank(digitalTwin.getId())) {
                LOGGER.warn("Use DigitalTwin FlowId And DigitalTwin Id Get DigitalTwin !");

                DigitalTwin result = digitalTwinMap.get(digitalTwin.getFlowId() + digitalTwin.getId());

                if (null == result) {
                    LOGGER.warn(digitalTwin.getName() + " DigitalTwin Not Found !");
                }

                return result;
            }

            Optional<DigitalTwin> digitalTwinOptional = digitalTwinMap.values().stream().findAny();

            return digitalTwinOptional.orElse(null);

        } else {
            LOGGER.warn(digitalTwin.getName() + " DigitalTwin Not Found !");

            return null;
        }
    }

    @Override
    public void deleteEntityReally(DigitalTwin digitalTwin) {
        if (null == digitalTwin || StrUtil.isBlank(digitalTwin.getFlowId()) || StrUtil.isBlank(digitalTwin.getId())) {

            LOGGER.warn("Lack Necessity Info eg Entity, FlowId, Id");

            return;
        }

        Map<String, DigitalTwin> digitalTwinMap = getEntityCollection().get(digitalTwin.getId());

        if (null != digitalTwinMap) {
            digitalTwinMap.remove(digitalTwin.getFlowId() + digitalTwin.getId());

            if (CollUtil.isEmpty(digitalTwinMap)) {
                getEntityCollection().remove(digitalTwin.getId());
            }
        }
    }

    @Override
    public void updateEntityReally(DigitalTwin digitalTwin) {
        if (null == digitalTwin || StrUtil.isBlank(digitalTwin.getId())) {

            LOGGER.warn("Lack Necessity Info eg Entity, Id");

            return;
        }

        Map<String, DigitalTwin> digitalTwinMap = getEntityCollection().get(digitalTwin.getId());

        if (null != digitalTwinMap) {

            for (Map.Entry<String, DigitalTwin> entry : digitalTwinMap.entrySet()) {
                String flowTwinId = entry.getKey();
                digitalTwinMap.put(flowTwinId, digitalTwin);
            }

        }
    }

    @Override
    public boolean hasEntityReally(DigitalTwin digitalTwin) {
        if (StrUtil.isBlank(digitalTwin.getFlowId()) || StrUtil.isBlank(digitalTwin.getId())) {
            return false;
        }

        if (!getEntityCollection().containsKey(digitalTwin.getId())) {
            return false;
        }

        return getEntityCollection().get(digitalTwin.getId()).containsKey(digitalTwin.getFlowId() + digitalTwin.getId());
    }

    public Map<String, Map<String, DigitalTwin>> getEntityCollection() {
        return entityCollections;
    }
}
