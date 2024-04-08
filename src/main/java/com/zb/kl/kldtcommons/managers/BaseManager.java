package com.zb.kl.kldtcommons.managers;

import com.zb.kl.kldtcommons.common.RESTAPIConstants;
import com.zb.kl.kldtcommons.common.exceptions.InvalidRequestException;
import com.zb.kl.kldtcommons.metadata.BaseDefinition;
import com.zb.kl.kldtcommons.skeleton.BaseSkeleton;
import com.zb.kl.kldtcommons.types.ModelType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


/**
 *  基础管理器
 *
 * @author wangxy
 * @since 2024-01-09
 */
public abstract class BaseManager<T extends BaseSkeleton, D extends BaseDefinition> {
    public static final Logger LOGGER = LoggerFactory.getLogger(BaseManager.class);

    protected ModelType entityType = ModelType.Unknown;

    /**********************************API FOR LIFECYCLE*****************************START/
     /**
     * todo 初始化对象，目前是设置对象的属性值
     *
     * @param entity
     */
    public void initializeEntity(T entity) {
        try {
            entity.initializeEntity();
        } catch (Throwable e) {
            LOGGER.error("Unable To Initialize Entity {} in {}", entity.getName(), getModelType().name(), e);
        }
    }

    /**
     * todo 初始化对象，目前是设置服务处理器集合
     *
     * @param entity
     */
    public void initializeDigitalTwin(T entity) {
        try {
            entity.initializeDigitalTwin();
        } catch (Throwable e) {
            LOGGER.error("Unable To Initialize DigitalTwin {} in {}", entity.getName(), getModelType().name(), e);
        }
    }

    /**
     * todo 初始化孪生体，目前是激活孪生体状态
     *
     * @param entity
     */
    public void startDigitalTwin(T entity) {
        try {
            entity.startDigitalTwin();
        } catch (Throwable e) {
            LOGGER.error("Unable To Start Digital {} in {}", entity.getName(), getModelType().name(), e);
        }
    }

    /**
     * todo 下线孪生体，目前是将孪生体状态设置为off_line，不可对外提供服务
     *
     * @param entity
     */
    public void offLineDigitalTwin(T entity) {
        try {
            entity.offLineDigitalTwin();
        } catch (Throwable e) {
            LOGGER.error("Unable To offLineDigitalTwin Digital {} in {}", entity.getName(), getModelType().name(), e);
        }
    }

    /**
     * todo 停止孪生体对象服务,所有进程终结,解决订阅关系,目前未实现
     *
     * @param entity
     */
    public void stopDigitalTwin(T entity) {
        try {
            entity.stopDigitalTwin();
        } catch (Throwable e) {
            LOGGER.error("Unable To Stop DigitalTwin {} in {}", entity.getName(), getModelType().name(), e);
        }
    }

    /**
     * 清理孪生体对象服务,依赖所有资源都置为null,等待垃圾回收器回收
     *
     * @param entity
     */
    public void cleanupDigitalTwin(T entity) {
        try {
            entity.cleanupDigitalTwin();
        } catch (Throwable e) {
            LOGGER.error("Unable To Cleanup DigitalTwin {} in {}", entity.getName(), getModelType().name(), e);
        }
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
    protected abstract void createEntityReally(T entity) throws Exception;

    /**
     * 孪生体更新时,预创建孪生体
     *
     * @param entity
     */
    protected abstract void preCreateEntityReally(T entity) throws Exception;

    /**
     * 创建对象交给管理器管理
     *
     * @param baseSkeleton
     * @return
     */
    protected abstract T getEntityReally(T baseSkeleton);

    /**
     * 删除对象
     *
     * @param baseSkeleton
     * @return
     */
    protected abstract void deleteEntityReally(T baseSkeleton);

    /**
     * 更新对象
     *
     * @param baseSkeleton
     * @return
     */
    protected abstract void updateEntityReally(T baseSkeleton);

    /**
     * 是否有该对象
     *
     * @param baseSkeleton
     * @return
     */
    protected abstract boolean hasEntityReally(T baseSkeleton);

    /**
     * 孪生体更新时，替换真正孪生体管理器中的孪生体
     *
     * @param entity
     * @throws Exception
     */
    protected abstract void replaceEntityReally(T entity) throws Exception;

    public ModelType getModelType() {
        return this.entityType;
    }

    /*public int getTotalCount() {

        return getEntityCollection().size();
    }*/

    public boolean hasEntity(T baseSkeleton) {
        if (null == baseSkeleton) {
            return false;
        }

        return hasEntityReally(baseSkeleton);
    }

    public T getEntity(T baseSkeleton) {
        if (null == baseSkeleton) {
            return null;
        }

        return getEntityReally(baseSkeleton);
    }

    public T getPreEntity(T baseSkeleton) {
        if (null == baseSkeleton) {
            return null;
        }

        return getPreEntityReally(baseSkeleton);
    }

    /**
     * 从更新容器中获取实例
     * @param baseSkeleton
     * @return
     */
    protected abstract T getPreEntityReally(T baseSkeleton);

    public void createEntity(T entity) throws Exception {
        createEntityReally(entity);
    }

    public void preCreateEntity(T entity) throws Exception {
        preCreateEntityReally(entity);
    }

    public void replaceEntity(T entity) throws Exception {
        replaceEntityReally(entity);
    }

    public T checkExists(T baseSkeleton) throws Exception {
        T existingEntity = getEntity(baseSkeleton);

        if (existingEntity == null) {
            throw new InvalidRequestException(getModelType().name() + " " + baseSkeleton.getName() + " Does Not Exist",
                    RESTAPIConstants.StatusCode.STATUS_NOT_FOUND);
        }

        return existingEntity;
    }

    /**
     * 删除特定数字线程中的孪生体
     *
     * @param entity 包含twinId,flowId
     * @throws Exception
     */
    public void deleteEntity(T entity) throws Exception {
        T oldEntity = checkExists(entity);

        if (oldEntity.isBuildIn()) {
            throw new Exception("Cannot delete system entity [" + entity.getName() + "]");
        }

        deleteEntityReally(entity);
    }

    /**
     * 更新所有twinId关联的数字线程孪生体(twinId相同,flowId不同)
     *
     * @param entity 更新孪生体(不需要包含flowId)
     * @throws Exception
     */
    public void updateEntity(T entity) throws Exception {
        T oldEntity = checkExists(entity);

        if (oldEntity.isBuildIn()) {
            throw new Exception("Cannot update system entity [" + entity.getName() + "]");
        }

        updateEntityReally(entity);
    }

}
