package com.zb.kl.kldtcommons.managers;

import cn.hutool.core.util.StrUtil;
import com.zb.kl.kldtcommons.common.exceptions.StatusCode;
import com.zb.kl.kldtcommons.common.exceptions.StatusCodeException;
import com.zb.kl.kldtcommons.enums.DigitalTwinStatus;
import com.zb.kl.kldtcommons.metadata.TwinningDefinition;
import com.zb.kl.kldtcommons.skeleton.DigitalTwin;
import com.zb.kl.kldtcommons.types.ModelType;
import com.zb.kl.kldtcommons.utils.InetAddressUtil;
import com.zb.kl.kldtcommons.utils.RedisUtil;

import java.net.UnknownHostException;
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

    private final Map<String, Map<String, DigitalTwin>> updateEntityCollections = new ConcurrentHashMap<>();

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
        String centerIdAndTwinId = getCenterIdAndTwinId(entity);

        if (null == centerIdAndTwinId) {
            throw StatusCodeException.error(StatusCode.E_INTERNAL_ERROR, "Lack Necessity Info eg Entity, Name, FlowId, Id");
        }

        String flowIdAndTwinId = getFlowIdAndTwinId(entity);
        if (null == flowIdAndTwinId) {
            throw StatusCodeException.error(StatusCode.E_INTERNAL_ERROR, "Lack Necessity Info eg Entity, FlowId, Id");
        }

        Map<String, DigitalTwin> digitalTwinMap = getEntityCollection().get(centerIdAndTwinId);
        if (null != digitalTwinMap) {
            if (null != digitalTwinMap.get(flowIdAndTwinId)) {
                throw new Exception("unable to create Digital Twin because entityName " + entity.getName() + ", flowId "
                        + entity.getFlowId() + " id " + entity.getId() + " Already exist !");
            }
        }

        digitalTwinMap = getEntityCollection().computeIfAbsent(centerIdAndTwinId, k -> new HashMap<>());

        digitalTwinMap.put(flowIdAndTwinId, entity);

        String hostAddress = InetAddressUtil.getLocalHostLANAddress().getHostAddress();
        entity.setHostAddress(hostAddress);
        //孪生体跨节点调用使用
        RedisUtil.addHashValue(centerIdAndTwinId, hostAddress, DigitalTwinStatus.INITIALIZE_DIGITAL.getCode());
    }

    @Override
    protected void preCreateEntityReally(DigitalTwin entity) {
        String centerIdAndTwinId = getCenterIdAndTwinId(entity);

        String flowIdAndTwinId = getFlowIdAndTwinId(entity);

        Map<String, DigitalTwin> updateDigitalTwinMap = updateEntityCollections.computeIfAbsent(centerIdAndTwinId, k -> new HashMap<>(16));

        updateDigitalTwinMap.put(flowIdAndTwinId, entity);

        String hostAddress;
        try {
            hostAddress = InetAddressUtil.getLocalHostLANAddress().getHostAddress();
        } catch (UnknownHostException e) {
            LOGGER.error("Get local host error ! Set local host to redis error !", e);

            return;
        }

        entity.setHostAddress(hostAddress);
        // update_[能力中心]_[数字线程code]_[孪生体模型id],刘成使用查找更新孪生体在哪个节点上
        RedisUtil.addHashValue("update_" + entity.getCenter() + "_" + entity.getFlowId() + "_" + entity.getId(), hostAddress, DigitalTwinStatus.INITIALIZE_DIGITAL.getCode());
    }

    @Override
    public DigitalTwin getEntityReally(DigitalTwin digitalTwin) {
        //执行孪生体服务时,只会传入能力中心id与孪生体id,所以不用校验流程id的值
        String centerIdAndTwinId = digitalTwin.getCenter() + "_" + digitalTwin.getId();

        Map<String, DigitalTwin> digitalTwinMap = getEntityCollection().get(centerIdAndTwinId);
        if (null != digitalTwinMap) {

            if (StrUtil.isNotBlank(digitalTwin.getFlowId()) && StrUtil.isNotBlank(digitalTwin.getId())) {
                LOGGER.warn("Use DigitalTwin FlowId And DigitalTwin Id Get DigitalTwin !");

                String flowIdAndTwinId = getFlowIdAndTwinId(digitalTwin);
                if (null == flowIdAndTwinId) {
                    LOGGER.error("Lack flowId and twinId !");

                    return null;
                }

                DigitalTwin result = digitalTwinMap.get(flowIdAndTwinId);

                if (null == result) {
                    LOGGER.warn(digitalTwin.getName() + " DigitalTwin Not Found !");
                }

                return result;
            }

            Optional<DigitalTwin> digitalTwinOptional = digitalTwinMap.values().stream().findAny();

            return digitalTwinOptional.orElse(null);

        } else {
            //本地管理器中未找到
            if (RedisUtil.hasKey(centerIdAndTwinId)) {
                //其他节点有该孪生体
                Map<Object, Object> twinMap = RedisUtil.getHashEntries(centerIdAndTwinId);

                for (Map.Entry<Object, Object> twinEntry : twinMap.entrySet()) {

                    if (DigitalTwinStatus.START.equals(twinEntry.getValue())) {
                        //启用状态的孪生体
                        String hostAddress = String.valueOf(twinEntry.getKey());

                        DigitalTwin twin = new DigitalTwin();
                        twin.setHostAddress(hostAddress);

                        //返回该孪生体所在节点ip
                        return twin;
                    }
                }
            }
            //其他节点也没有该孪生体
            LOGGER.warn(digitalTwin.getName() + " DigitalTwin Not Found !");

            return null;
        }
    }

    @Override
    public void deleteEntityReally(DigitalTwin digitalTwin) {
        String centerIdAndTwinId = getCenterIdAndTwinId(digitalTwin);
        if (null == centerIdAndTwinId) {
            LOGGER.warn("Lack Necessity Info eg Entity, FlowId, Id");

            return;
        }

        getEntityCollection().remove(centerIdAndTwinId);

        RedisUtil.delete(centerIdAndTwinId);
    }

    @Override
    public void updateEntityReally(DigitalTwin digitalTwin) {
        //todo update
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
        String centerIdAndTwinId = getCenterIdAndTwinId(digitalTwin);
        if (null == centerIdAndTwinId) {
            LOGGER.warn("Lack Necessity Info eg Entity, Center, Id");

            return false;
        }

        return getEntityCollection().containsKey(centerIdAndTwinId);
    }

    @Override
    protected void replaceEntityReally(DigitalTwin entity) {
        String centerIdAndTwinId = getCenterIdAndTwinId(entity);

        Map<String, DigitalTwin> digitalTwinMap = updateEntityCollections.get(centerIdAndTwinId);
        if (null != digitalTwinMap) {
            String flowIdAndTwinId = getFlowIdAndTwinId(entity);

            DigitalTwin digitalTwin = digitalTwinMap.get(flowIdAndTwinId);

            if (null != digitalTwin) {
                Map<String, DigitalTwin> entityMap = entityCollections.computeIfAbsent(centerIdAndTwinId, k -> new HashMap<>(16));

                entityMap.put(flowIdAndTwinId, entity);
            }else {
                LOGGER.error("DigitalTwinMap lack current wait update digital twin !");
            }
        }else {
            LOGGER.error("UpdateEntityCollections lack current wait update digital twin !");
        }
    }

    @Override
    protected DigitalTwin getPreEntityReally(DigitalTwin entity) {
        String centerIdAndTwinId = getCenterIdAndTwinId(entity);

        Map<String, DigitalTwin> digitalTwinMap = updateEntityCollections.get(centerIdAndTwinId);
        if (null != digitalTwinMap) {
            return digitalTwinMap.get(getFlowIdAndTwinId(entity));
        }

        return null;
    }

    public Map<String, Map<String, DigitalTwin>> getEntityCollection() {
        return entityCollections;
    }

    /**
     * 获取孪生体管理器中 能力中心+孪生体id的值
     * @param entity
     * @return centerId_digitalTwinId
     */
    public String getCenterIdAndTwinId(DigitalTwin entity) {
        if (null == entity || StrUtil.isBlank(entity.getCenter()) || StrUtil.isBlank(entity.getFlowId()) || StrUtil.isBlank(entity.getId())) {
            LOGGER.warn("Lack Necessity Info eg Entity Center FlowId Id");

            return null;
        }

        return entity.getCenter() + "_" + entity.getId();
    }

    /**
     * 获取孪生体管理器中 流程id+孪生体id的值
     * @param entity
     * @return flowId_digitalTwinId
     */
    public String getFlowIdAndTwinId(DigitalTwin entity) {
        if (null == entity || StrUtil.isBlank(entity.getFlowId()) || StrUtil.isBlank(entity.getId())) {
            LOGGER.warn("Lack Necessity Info eg Entity, FlowId, Id");

            return null;
        }

        return entity.getFlowId() + "_" + entity.getId();
    }
}
