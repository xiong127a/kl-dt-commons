package com.zb.kl.kldtcommons.manager;

import com.zb.kl.kldtcommons.common.RESTAPIConstants;
import com.zb.kl.kldtcommons.common.exceptions.InvalidRequestException;
import com.zb.kl.kldtcommons.metadata.BaseDefinition;
import com.zb.kl.kldtcommons.skeleton.BaseSkeleton;
import com.zb.kl.kldtcommons.types.ModelType;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author wangxy
 * @since 2024-01-09
 */
public abstract class BaseManager<T extends BaseSkeleton, D extends BaseDefinition> {

    public static final Logger LOGGER = LoggerFactory.getLogger(BaseManager.class);

    protected ModelType entityType = ModelType.Unknown;

    private Map<String, T> entityCollections = new ConcurrentHashMap<String, T>();

    public ModelType getModelType() {

        return this.entityType;
    }

    public void active(T t) {
        t.active();
    }

    public Map<String, T> getEntityCollection() {
        return entityCollections;
    }

    public int getTotalCount() {

        return getEntityCollection().size();
    }

    public T checkExists(String entityName) throws Exception {
        T existingEntity = getEntity(entityName);

        if (existingEntity == null) {
            throw new InvalidRequestException(getModelType().name() + " " + entityName + " Does Not Exist",
                    RESTAPIConstants.StatusCode.STATUS_NOT_FOUND);
        }

        return existingEntity;
    }

    public boolean hasEntity(String entityName) {
        if (StringUtils.isBlank(entityName)) {
            return false;
        }

        return getEntityCollection().containsKey(entityName);
    }

    public T getEntity(String name) {

        if (name == null || "".equals(name)) {

            return null;
        }

        T entity = (T) getEntityCollection().get(name);

        return entity;
    }

    public void initializeEntity(T entity) {

        try {

            entity.initialize();

        } catch (Throwable e) {

            LOGGER.error("Unable To Initialize Entity {} in {}", entity.getName(), getModelType().name(), e);
        }
    }

    public void createEntity(T entity) throws Exception {

        if (entity == null || StringUtils.isBlank(entity.getName())) {

            return;
        }

        if (getEntityCollection().get(entity.getName()) != null) {

            throw new Exception("Unable add Entity " + entity.getName() + " to manager. Already exists.");
        }


        getEntityCollection().put(entity.getName(), entity);
    }

    public void deleteEntity(String entityName) throws Exception {

        T entity = checkExists(entityName);

        if (entity.isBuildIn()) {
            throw new Exception("Cannot delete system entity [" + entityName + "]");
        }

        getEntityCollection().remove(entityName);
    }

    public void updateEntity(T entity) throws Exception {

        String entityName = entity.getName();
        T oldEntity = checkExists(entityName);

        if (oldEntity.isBuildIn()) {
            throw new Exception("Cannot update system entity [" + entityName + "]");
        }

        getEntityCollection().put(entity.getName(), entity);
    }

    public abstract T fromDocument(D document) throws Exception;

}
