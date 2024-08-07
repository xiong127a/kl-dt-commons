package com.zb.kl.kldtskeleton.managers;

import com.zb.kl.kldtcommons.common.RESTAPIConstants;
import com.zb.kl.kldtcommons.common.exceptions.InvalidRequestException;
import com.zb.kl.kldtmetadata.metadata.TwinningDefinition;
import com.zb.kl.kldtmetadata.types.ModelType;
import com.zb.kl.kldtskeleton.skeleton.DigitalTwin;
import com.zb.kl.kldtskeleton.utils.IgniteCacheAble;
import com.zb.kl.kldtskeleton.utils.SpringContextUtil;

import java.util.Map;

/**
 *
 * @author wangxy
 * @since 2024-01-09
 */
public final class DigitalTwinManager extends BaseManager<DigitalTwin, TwinningDefinition> {
    /**
     * Map<能力中心code-孪生体code-流程code，孪生体>
     */
    private final DigitalTwinCollection twinEntityCollections = new DigitalTwinCollection();
    
    private final IgniteCacheAble igniteCacheAble = SpringContextUtil.getBean(IgniteCacheAble.class);

    private DigitalTwinManager() {
        entityType = ModelType.DigitalTwin;
    }

    private static volatile DigitalTwinManager SINGLETON;

    public static DigitalTwinManager getInstance() {
        if (null == SINGLETON){
            synchronized (DigitalTwinManager.class){
                if (null == SINGLETON){
                    SINGLETON = new DigitalTwinManager();
                }
            }
        }

        return SINGLETON;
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
        twinEntityCollections.put(entity.getAbilityTwinProcessCodes(), entity);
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
        updateEntityCollections.put(entity.getAbilityTwinProcessCodes(), entity);
    }

    @Override
    public DigitalTwin getEntity(String entityKey) {
        return twinEntityCollections.get(entityKey);
    }

    @Override
    protected DigitalTwin checkExists(DigitalTwin digitalTwin) throws Exception {
        DigitalTwin existingEntity = getEntity(digitalTwin.getAbilityTwinProcessCodes());

        if (existingEntity == null) {
            throw new InvalidRequestException(getModelType().name() + " " + digitalTwin.getCode() + " Does Not Exist",
                    RESTAPIConstants.StatusCode.STATUS_NOT_FOUND);
        }

        return existingEntity;
    }

    @Override
    public void deleteEntity(DigitalTwin digitalTwin) {
        String abilityTwinProcessCode = digitalTwin.getAbilityTwinProcessCodes();
        String hostAddress = digitalTwin.getHostAddress();

        twinEntityCollections.remove(abilityTwinProcessCode);
        updateEntityCollections.remove(abilityTwinProcessCode);

        boolean abilityTwinProcessCodeResult = igniteCacheAble.hashDel(abilityTwinProcessCode, hostAddress);
        String twinIpKey = digitalTwin.getGateIpKey();
        boolean twinIpResult = igniteCacheAble.hashDel(twinIpKey, digitalTwin.getId());
        String twinServiceKey = digitalTwin.getGateServiceKey();
        boolean twinServiceResult = igniteCacheAble.hashDel(twinServiceKey, hostAddress);
        String twinDefinitionRedisKey = digitalTwin.getTwinDefinitionRedisKey();
        boolean twinDefinitionResult = igniteCacheAble.delKey(twinDefinitionRedisKey);

        LOGGER.warn("Remove Engine create digital twin information for use. Key = [{}] hashKey = [{}] execute result = [{}]", abilityTwinProcessCode, digitalTwin.getCode(), abilityTwinProcessCodeResult);
        LOGGER.warn("Remove Gateway create digital twin information for use. Key = [{}] hashKey = [{}] execute result = [{}]", twinIpKey, digitalTwin.getId(), twinIpResult);
        LOGGER.warn("Remove Gateway execute service information for use. Key = [{}] hashKey = [{}] execute result = [{}]", twinServiceKey, hostAddress, twinServiceResult);
        LOGGER.warn("Remove twin definition. Key = [{}] execute result = [{}]", twinDefinitionRedisKey, twinDefinitionResult);
    }

    @Override
    public boolean hasEntity(String entityKey) {
        return twinEntityCollections.containsKey(entityKey);
    }

    @Override
    public Map<String, DigitalTwin> getEntityCollection() {
        return twinEntityCollections;
    }
}
