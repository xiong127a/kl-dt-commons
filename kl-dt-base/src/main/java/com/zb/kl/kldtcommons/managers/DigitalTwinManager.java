package com.zb.kl.kldtcommons.managers;

import com.zb.kl.kldtcommons.common.exceptions.StatusCode;
import com.zb.kl.kldtcommons.common.exceptions.StatusCodeException;
import com.zb.kl.kldtcommons.metadata.TwinningDefinition;
import com.zb.kl.kldtcommons.skeleton.DigitalTwin;
import com.zb.kl.kldtcommons.types.ModelType;
import com.zb.kl.kldtcommons.utils.RedisUtil;
import lombok.SneakyThrows;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 *
 * @author wangxy
 * @since 2024-01-09
 */
public final class DigitalTwinManager extends BaseManager<DigitalTwin, TwinningDefinition> {
    /**
     * Map<能力中心code-孪生体code-流程code，孪生体>
     */
    private final DigitalTwinCollection entityCollections = new DigitalTwinCollection();

    /**
     * Map<能力中心code-孪生体code-流程code，孪生体>
     */
    private final Map<String, DigitalTwin> updateEntityCollections = new ConcurrentHashMap<>();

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
    public void createEntity(DigitalTwin entity) throws Exception {
        String abilityTwinProcessCode = entity.getAbilityTwinProcessCode();

        if (null == abilityTwinProcessCode) {
            throw StatusCodeException.error(StatusCode.E_INTERNAL_ERROR, "Lack Necessity Msg eg Ability, Name, ProcessCode");
        }

        entityCollections.put(abilityTwinProcessCode, entity);

        LOGGER.info("Manager crateEntity completed, abilityTwinProcessCode = [{}], keys of entityCollection  = [{}]", abilityTwinProcessCode, entityCollections.keySet());
    }

    /**
     * todo 初始化孪生体，目前是激活孪生体状态
     *
     * @param entity
     */
    public void startDigitalTwin(DigitalTwin entity) {
        try {
            entity.startDigitalTwin();
        } catch (Throwable e) {
            LOGGER.error("Unable To Start Digital {} in {}", entity.getCode(), getModelType().name(), e);
        }
    }

    /**
     * todo 下线孪生体，目前是将孪生体状态设置为off_line，不可对外提供服务
     *
     * @param entity
     */
    public void offLineDigitalTwin(DigitalTwin entity) {
        try {
            entity.offLineDigitalTwin();
        } catch (Throwable e) {
            LOGGER.error("Unable To offLineDigitalTwin Digital {} in {}", entity.getCode(), getModelType().name(), e);
        }
    }

    /**
     * todo 停止孪生体对象服务,所有进程终结,解决订阅关系,目前未实现
     *
     * @param entity
     */
    public void stopDigitalTwin(DigitalTwin entity) {
        try {
            entity.stopDigitalTwin();
        } catch (Throwable e) {
            LOGGER.error("Unable To Stop DigitalTwin {} in {}", entity.getCode(), getModelType().name(), e);
        }
    }

    @Override
    public void preCreateEntity(DigitalTwin entity) {
        String abilityTwinProcessCode = entity.getAbilityTwinProcessCode();
        updateEntityCollections.put(abilityTwinProcessCode, entity);
    }

    @Override
    public DigitalTwin getEntity(DigitalTwin digitalTwin) {
        String getAbilityTwinCode = digitalTwin.getAbilityTwinCode();

        if (null == getAbilityTwinCode) {
            LOGGER.warn("Lack Necessity Msg eg Entity, Ability, Name");

            return null;
        }

        return entityCollections.get(getAbilityTwinCode);
    }

    @Override
    public void deleteEntity(DigitalTwin digitalTwin) {
        String abilityTwinProcessCode = digitalTwin.getAbilityTwinProcessCode();
        String hostAddress = digitalTwin.getHostAddress();

        entityCollections.remove(abilityTwinProcessCode);
        updateEntityCollections.remove(abilityTwinProcessCode);

        LOGGER.info("Manager deleteEntity completed, abilityTwinProcessCode = [{}], keys of entityCollection  = [{}]", abilityTwinProcessCode, entityCollections.keySet());

        RedisUtil.delete("DEFINITION:CODE:" + digitalTwin.getCode());
        Long abilityAndTwinCodeResult = RedisUtil.hashDelete(abilityTwinProcessCode, hostAddress);
        Long abilityAndProcessCodeResult = RedisUtil.hashDelete(digitalTwin.getAbilityAndProcessCode(), digitalTwin.getId());
        Long abilityTwinCodeGatewayResult = RedisUtil.hashDelete(digitalTwin.getAbilityTwinCodeGateway(), hostAddress);
        Long updateKeyResult = RedisUtil.hashDelete(digitalTwin.getUpdateKey(), hostAddress);

        LOGGER.warn("Remove Engine create digital twin information for use. Key = [{}] hashKey = [{}] execute result = [{}]", abilityTwinProcessCode, digitalTwin.getCode(), abilityAndTwinCodeResult);
        LOGGER.warn("Remove Gateway create digital twin information for use. Key = [{}] hashKey = [{}] execute result = [{}]", digitalTwin.getAbilityAndProcessCode(), digitalTwin.getId(), abilityAndProcessCodeResult);
        LOGGER.warn("Remove Gateway execute service information for use. Key = [{}] hashKey = [{}] execute result = [{}]", digitalTwin.getAbilityTwinCodeGateway(), hostAddress, abilityTwinCodeGatewayResult);
        LOGGER.warn("Remove Builder project update digital twin information for use. Key = [{}] hashKey = [{}] execute result = [{}]", digitalTwin.getUpdateKey(), hostAddress, updateKeyResult);
    }

    @Override
    public boolean hasEntity(DigitalTwin digitalTwin) {
        String abilityTwinProcessCode = digitalTwin.getAbilityTwinProcessCode();
        if (null == abilityTwinProcessCode) {
            LOGGER.warn("Lack Necessity Msg eg Entity, Ability, Name");

            return false;
        }

        return entityCollections.containsKey(abilityTwinProcessCode);
    }

    @Override
    public void replaceEntity(DigitalTwin entity) {
        String abilityTwinProcessCode = entity.getAbilityTwinProcessCode();

        entityCollections.put(abilityTwinProcessCode, entity);
    }

    @Override
    public DigitalTwin getPreEntity(DigitalTwin entity) {
        String abilityTwinProcessCode = entity.getAbilityTwinProcessCode();

        return updateEntityCollections.get(abilityTwinProcessCode);
    }

    @Override
    public Map<String, DigitalTwin> getEntityCollection() {
        return entityCollections;
    }

}
