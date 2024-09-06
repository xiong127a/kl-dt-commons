package com.zb.kl.kldtskeleton.managers;

import com.zb.kl.kldtcommons.common.RESTAPIConstants;
import com.zb.kl.kldtcommons.common.exceptions.InvalidRequestException;
import com.zb.kl.kldtcommons.common.exceptions.StatusCode;
import com.zb.kl.kldtcommons.common.exceptions.StatusCodeException;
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
        if (null == SINGLETON) {
            synchronized (DigitalTwinManager.class) {
                if (null == SINGLETON) {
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
        twinEntityCollections.put(entity.getCode(), entity);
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
        updateEntityCollections.put(entity.getCode(), entity);
    }

    @Override
    public DigitalTwin getEntity(String twinCode) {
        return twinEntityCollections.get(twinCode);
    }

    @Override
    protected DigitalTwin checkExists(String twinCode) throws Exception {
        DigitalTwin existingEntity = getEntity(twinCode);

        if (existingEntity == null) {
            throw new InvalidRequestException(getModelType().name() + " " + twinCode + " Does Not Exist",
                    RESTAPIConstants.StatusCode.STATUS_NOT_FOUND);
        }

        return existingEntity;
    }

    @Override
    public void replaceEntity(String twinCode) throws Exception {
        DigitalTwin digitalTwin = updateEntityCollections.get(twinCode);

        if (null == digitalTwin) {
            LOGGER.error("From UpdateEntityCollections obtain pre created twin [twinCode={}] failed. Please check process.", twinCode);

            throw StatusCodeException.error(StatusCode.E_NOT_FOUND,
                    String.format("From UpdateEntityCollections obtain pre created twin [%s] failed. Please check process.", twinCode));
        }

        twinEntityCollections.put(twinCode, digitalTwin);
    }

    @Override
    public void deleteEntity(String twinCode) {
        twinEntityCollections.remove(twinCode);
        updateEntityCollections.remove(twinCode);

        String twinCodeCacheKey = DigitalTwin.getTwinCodeCacheKey(twinCode);
        boolean removedTwinCodeCacheResult = igniteCacheAble.delKey(twinCodeCacheKey);

        String twinDefinitionRedisKey = DigitalTwin.getTwinDefinitionRedisKey(twinCode);
        boolean twinDefinitionResult = igniteCacheAble.delKey(twinDefinitionRedisKey);

        LOGGER.warn("Removed twin service cache [twinCode={}] completed.", removedTwinCodeCacheResult);
        LOGGER.warn("Remove twin definition cache [twinCode={}] completed.", twinDefinitionResult);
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
