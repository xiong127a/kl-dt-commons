package com.zb.kl.kldtcommons.managers;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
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
    /**
     * Map<能力中心id_孪生体id,Map<流程id_孪生体id,孪生体>>
     */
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
        String centerIdAndTwinName = getCenterIdAndTwinName(entity);

        if (null == centerIdAndTwinName) {
            throw StatusCodeException.error(StatusCode.E_INTERNAL_ERROR, "Lack Necessity Msg eg Center, Name, FlowId");
        }

        String flowIdAndTwinName = getProcessCodeAndTwinName(entity);
        if (null == flowIdAndTwinName) {
            throw StatusCodeException.error(StatusCode.E_INTERNAL_ERROR, "Lack Necessity Msg eg Center, FlowId, Name");
        }

        Map<String, DigitalTwin> digitalTwinMap = getDigitalTwinCollection().get(centerIdAndTwinName);
        if (null != digitalTwinMap) {
            if (null != digitalTwinMap.get(flowIdAndTwinName)) {
                throw new Exception("unable to create Digital Twin because entityName " + entity.getName() + ", flowId "
                        + entity.getProcessCode() + " name " + entity.getName() + " Already exist !");
            }
        }

        digitalTwinMap = getDigitalTwinCollection().computeIfAbsent(centerIdAndTwinName, k -> new HashMap<>());

        digitalTwinMap.put(flowIdAndTwinName, entity);

        String hostAddress = InetAddressUtil.getLocalHostLANAddress().getHostAddress();
        entity.setHostAddress(hostAddress);
        //孪生体跨节点调用使用
        RedisUtil.addHashValue(centerIdAndTwinName, hostAddress, DigitalTwinStatus.INITIALIZE_DIGITAL.getCode());

        //刘成更新孪生体时使用 update_[能力中心]_[数字线程code]_[孪生体模型名称]
        String updateKey = "update_" + entity.getCenter() + "_" + entity.getProcessCode() + "_" + entity.getName();
        RedisUtil.addHashValue(updateKey, hostAddress, DigitalTwinStatus.INITIALIZE_DIGITAL.getCode());

        LOGGER.info("CenterIdAndTwinName = [{}], DigitalTwinManagerMap = [{}]", centerIdAndTwinName, JSON.toJSONString(getDigitalTwinCollection()));
    }

    /**
     * todo 初始化对象，目前是设置服务处理器集合
     *
     * @param entity
     */
    public void initializeDigitalTwin(DigitalTwin entity) {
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
    public void startDigitalTwin(DigitalTwin entity) {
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
    public void offLineDigitalTwin(DigitalTwin entity) {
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
    public void stopDigitalTwin(DigitalTwin entity) {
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
    public void cleanupDigitalTwin(DigitalTwin entity) {
        try {
            entity.cleanupDigitalTwin();
        } catch (Throwable e) {
            LOGGER.error("Unable To Cleanup DigitalTwin {} in {}", entity.getName(), getModelType().name(), e);
        }
    }

    @Override
    protected void preCreateEntityReally(DigitalTwin entity) {
        String centerIdAndTwinName = getCenterIdAndTwinName(entity);

        String flowIdAndTwinName = getProcessCodeAndTwinName(entity);

        Map<String, DigitalTwin> updateDigitalTwinMap = updateEntityCollections.computeIfAbsent(centerIdAndTwinName, k -> new HashMap<>(16));

        updateDigitalTwinMap.put(flowIdAndTwinName, entity);

        String hostAddress;
        try {
            hostAddress = InetAddressUtil.getLocalHostLANAddress().getHostAddress();
        } catch (UnknownHostException e) {
            LOGGER.error("Get local host error ! Set local host to redis error !", e);

            return;
        }

        entity.setHostAddress(hostAddress);
    }

    @Override
    public DigitalTwin getEntityReally(DigitalTwin digitalTwin) {
        //执行孪生体服务时,只会传入能力中心id与孪生体名称,所以不用校验流程id的值
        String centerIdAndTwinName = digitalTwin.getCenter() + "_" + digitalTwin.getName();

        Map<String, DigitalTwin> digitalTwinMap = getDigitalTwinCollection().get(centerIdAndTwinName);
        if (null != digitalTwinMap) {

            if (StrUtil.isNotBlank(digitalTwin.getProcessCode()) && StrUtil.isNotBlank(digitalTwin.getId())) {
                LOGGER.warn("Use DigitalTwin FlowId And DigitalTwin Id Get DigitalTwin !");

                String flowIdAndTwinName = getProcessCodeAndTwinName(digitalTwin);

                DigitalTwin result = digitalTwinMap.get(flowIdAndTwinName);

                if (null != result) {
                    return result;
                }

                LOGGER.error(digitalTwin.getName() + " DigitalTwin Not Found !");
            }

            Optional<DigitalTwin> digitalTwinOptional = digitalTwinMap.values().stream().findAny();

            return digitalTwinOptional.orElse(null);
        } else {
            //本地管理器中未找到
            if (RedisUtil.hasKey(centerIdAndTwinName)) {
                //其他节点有该孪生体
                Map<Object, Object> twinMap = RedisUtil.getHashEntries(centerIdAndTwinName);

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
            //其他节点也没有该孪生体或者该孪生体的状态不是提供服务状态
            LOGGER.error(digitalTwin.getName() + " DigitalTwin Not Found !");

            return null;
        }
    }

    @Override
    public void deleteEntityReally(DigitalTwin digitalTwin) {
        String centerIdAndTwinName = getCenterIdAndTwinName(digitalTwin);
        if (null == centerIdAndTwinName) {
            LOGGER.warn("Lack Necessity Msg eg Entity, FlowId, Name");

            return;
        }

        getDigitalTwinCollection().remove(centerIdAndTwinName);

        RedisUtil.delete(centerIdAndTwinName);
    }

    @Override
    public void updateEntityReally(DigitalTwin digitalTwin) {
        //todo update
        if (null == digitalTwin || StrUtil.isBlank(digitalTwin.getId())) {

            LOGGER.warn("Lack Necessity Msg eg Entity, Id");

            return;
        }

        Map<String, DigitalTwin> digitalTwinMap = getDigitalTwinCollection().get(digitalTwin.getId());

        if (null != digitalTwinMap) {

            for (Map.Entry<String, DigitalTwin> entry : digitalTwinMap.entrySet()) {
                String flowTwinId = entry.getKey();
                digitalTwinMap.put(flowTwinId, digitalTwin);
            }
        }
    }

    @Override
    public boolean hasEntityReally(DigitalTwin digitalTwin) {
        String centerIdAndTwinName = getCenterIdAndTwinName(digitalTwin);
        if (null == centerIdAndTwinName) {
            LOGGER.warn("Lack Necessity Msg eg Entity, Center, Name");

            return false;
        }

        return getDigitalTwinCollection().containsKey(centerIdAndTwinName);
    }

    @Override
    protected void replaceEntityReally(DigitalTwin entity) {
        String centerIdAndTwinName = getCenterIdAndTwinName(entity);

        Map<String, DigitalTwin> digitalTwinMap = updateEntityCollections.get(centerIdAndTwinName);
        if (null != digitalTwinMap) {
            String flowIdAndTwinName = getProcessCodeAndTwinName(entity);

            DigitalTwin digitalTwin = digitalTwinMap.get(flowIdAndTwinName);

            if (null != digitalTwin) {
                Map<String, DigitalTwin> entityMap = entityCollections.computeIfAbsent(centerIdAndTwinName, k -> new HashMap<>(16));

                entityMap.put(flowIdAndTwinName, entity);
            } else {
                LOGGER.error("DigitalTwinMap lack current wait update digital twin !");
            }
        } else {
            LOGGER.error("UpdateEntityCollections lack current wait update digital twin !");
        }
    }

    @Override
    protected DigitalTwin getPreEntityReally(DigitalTwin entity) {
        String centerIdAndTwinName = getCenterIdAndTwinName(entity);

        Map<String, DigitalTwin> digitalTwinMap = updateEntityCollections.get(centerIdAndTwinName);
        if (null != digitalTwinMap) {
            return digitalTwinMap.get(getProcessCodeAndTwinName(entity));
        }

        return null;
    }

    public Map<String, Map<String, DigitalTwin>> getDigitalTwinCollection() {
        return entityCollections;
    }


    @Override
    public Map<String, DigitalTwin> getEntityCollection() {

      //TODO:get ablity center id from ThreadLocal
      /*String ablityCenterID = ThreadLocalUtil.getAblityCenterID();
        return entityCollections.get(ablityCenterID);*/

      throw new UnsupportedOperationException();
    }

    /**
     * 获取孪生体管理器中 能力中心+孪生体名称的值
     * @param entity
     * @return centerId_digitalTwinId
     */
    public String getCenterIdAndTwinName(DigitalTwin entity) {
        if (null == entity || StrUtil.isBlank(entity.getCenter()) || StrUtil.isBlank(entity.getProcessCode()) || StrUtil.isBlank(entity.getName())) {
            LOGGER.warn("Lack Necessity Msg eg Entity Center FlowId Name");

            return null;
        }

        return entity.getCenter() + "_" + entity.getName();
    }

    /**
     * 获取孪生体管理器中 流程id+孪生体名称的值
     * @param entity
     * @return flowId_digitalTwinId
     */
    public String getProcessCodeAndTwinName(DigitalTwin entity) {
        if (null == entity || StrUtil.isBlank(entity.getProcessCode()) || StrUtil.isBlank(entity.getName())) {
            LOGGER.warn("Lack Necessity Msg eg Entity, FlowId, Name");

            return null;
        }

        return entity.getProcessCode() + "_" + entity.getName();
    }
}
