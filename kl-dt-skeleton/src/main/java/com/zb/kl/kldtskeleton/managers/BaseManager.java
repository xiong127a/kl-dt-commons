package com.zb.kl.kldtskeleton.managers;

import com.zb.kl.kldtmetadata.metadata.BaseDefinition;
import com.zb.kl.kldtmetadata.types.ModelType;
import com.zb.kl.kldtskeleton.skeleton.BaseSkeleton;
import com.zb.kl.kldtcommons.common.RESTAPIConstants;
import com.zb.kl.kldtcommons.common.exceptions.CommonException;
import com.zb.kl.kldtcommons.common.exceptions.InvalidRequestException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 *  基础管理器
 *
 * @author wangxy
 * @since 2024-01-09
 */
public abstract class BaseManager<T extends BaseSkeleton, D extends BaseDefinition> {
    public static final Logger LOGGER = LoggerFactory.getLogger(BaseManager.class);

    protected final Map<String, T> entityCollections = new ConcurrentHashMap<>();

    protected final Map<String, T> updateEntityCollections = new ConcurrentHashMap<>();

    protected ModelType entityType = ModelType.Unknown;

    /**********************************API FOR LIFECYCLE*****************************START/
     /**
     *
     * @param entity
     */
    public void initializeEntity(T entity) {
        try {
            entity.initializeEntity();
        } catch (Throwable e) {
            LOGGER.error("Unable To Initialize Entity {} in {}", entity.getCode(), getModelType().name(), e);

            throw CommonException.error(String.format("Unable To Initialize Entity [%s] in [%s], Failed reason is [%s]", entity.getCode(), getModelType().name(), e.getMessage()));
        }
    }

    public void cleanupEntity(T entity) {
        try {
            entity.cleanupEntity();
        } catch (Throwable e) {
            LOGGER.error("Unable To cleanup Entity {} in {}", entity.getCode(), getModelType().name(), e);

            throw CommonException.error(String.format("Unable To cleanup Entity [%s] in [%s], Failed reason is [%s]", entity.getCode(), getModelType().name(), e.getMessage()));
        }
    }

    public void initializeAllEntities() {

        LOGGER.info("Initializing all [{}] Entity······", entityType.name());
        getEntityCollection().values().parallelStream().forEach(entity -> {

            LOGGER.info("Initializing [{}] Entity[{}]······", entity.getCode(), entityType.name());

            try {

                initializeEntity(entity);
            } catch (Exception e) {

                LOGGER.error(entityType.name() + "[" + entity.getCode() + "] init failed.", e);

                throw CommonException.error(String.format("Unable To Initialize Entity [%s] in [%s], Failed reason is [%s]", entity.getCode(), getModelType().name(), e.getMessage()));
            }
        });

        LOGGER.info("Initialize all [{}] Entity finished.", entityType.name());
    }

    /**********************************API FOR LIFECYCLE*****************************END/

     /**
     * 使用定义信息构建对象
     *
     * @param document
     * @return
     * @throws Exception
     */
    public abstract T fromDocument(D document) throws Exception;

    /**
     * 创建对象交给管理器管理
     *
     * @param entity
     * @throws Exception
     */
    public void createEntity(T entity) throws Exception {
        getEntityCollection().put(entity.getId(), entity);
    }

    /**
     * 孪生体更新时,预创建孪生体
     *
     * @param entity
     * @throws Exception
     */
    public void preCreateEntity(T entity) throws Exception {
        getUpdateEntityCollections().put(entity.getId(), entity);
    }

    /**
     * 创建对象交给管理器管理
     *
     * @param baseSkeleton
     * @return
     */
    public T getEntity(T baseSkeleton) {
        if (null == baseSkeleton) {
            return null;
        }

        return getEntityCollection().get(baseSkeleton.getId());
    }

    public T getEntityById(String id) {
        if (null == id) {
            return null;
        }

        return getEntityCollection().get(id);
    }

    /**
     * 更新对象
     *
     * @param baseSkeleton
     * @return
     */
    public void updateEntity(T baseSkeleton) {
        getEntityCollection().put(baseSkeleton.getId(), baseSkeleton);
    }

    /**
     * 是否有该对象
     *
     * @param baseSkeleton
     * @return
     */
    public boolean hasEntity(T baseSkeleton) {
        if (null == baseSkeleton) {
            return false;
        }

        return getEntityCollection().containsKey(baseSkeleton.getId());
    }

    /**
     * 孪生体更新时，替换真正孪生体管理器中的孪生体
     *
     * @param entity
     * @throws Exception
     */
    public void replaceEntity(T entity) throws Exception {
        T t = updateEntityCollections.get(entity.getId());

        if (null != t) {
            entityCollections.put(entity.getId(), t);
        }
    }

    public ModelType getModelType() {
        return this.entityType;
    }

    public int getTotalCount() {

        return getEntityCollection().size();
    }

    /**
     * 从更新容器中获取实例
     * @param baseSkeleton
     * @return
     */
    public T getPreEntity(T baseSkeleton) {
        return getUpdateEntityCollections().get(baseSkeleton.getId());
    }

    protected T checkExists(T baseSkeleton) throws Exception {
        T existingEntity = getEntity(baseSkeleton);

        if (existingEntity == null) {
            throw new InvalidRequestException(getModelType().name() + " " + baseSkeleton.getCode() + " Does Not Exist",
                    RESTAPIConstants.StatusCode.STATUS_NOT_FOUND);
        }

        return existingEntity;
    }

    /**
     * 删除特定数字线程中的孪生体
     *
     * @param entity 包含twinId,ability
     * @throws Exception
     */
    public void deleteEntity(T entity) throws Exception {
        T oldEntity = checkExists(entity);

        if (oldEntity.isBuildIn()) {
            throw new Exception("Cannot delete system entity [" + entity.getCode() + "]");
        }

        getEntityCollection().remove(entity.getId());
    }

    public Map<String, T> getEntityCollection() {
        return entityCollections;
    }

    public Map<String, T> getUpdateEntityCollections() {
        return updateEntityCollections;
    }

}
