package com.zb.kl.kldtcommons.managers;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Maps;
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
    public void createEntity(DigitalTwin entity) throws Exception {
        String abilityAndTwinName = entity.getAbilityAndTwinName();

        if (null == abilityAndTwinName) {
            throw StatusCodeException.error(StatusCode.E_INTERNAL_ERROR, "Lack Necessity Msg eg Ability, Name, ProcessCode");
        }

        String processCodeAndTwinName = entity.getProcessCodeAndTwinName();
        if (null == processCodeAndTwinName) {
            throw StatusCodeException.error(StatusCode.E_INTERNAL_ERROR, "Lack Necessity Msg eg Ability, ProcessCode, Name");
        }

        Map<String, DigitalTwin> digitalTwinMap = getDigitalTwinCollection().get(abilityAndTwinName);
        if (null != digitalTwinMap && null != digitalTwinMap.get(processCodeAndTwinName)) {
            throw new Exception("unable to create Digital Twin because entityName " + entity.getName() + ", processCode " + entity.getProcessCode() + " name " + entity.getName() + " Already exist !");
        }

        digitalTwinMap = getDigitalTwinCollection().computeIfAbsent(abilityAndTwinName, k -> new HashMap<>());
        digitalTwinMap.put(processCodeAndTwinName, entity);

        String hostAddress = InetAddressUtil.getLocalHostLANAddress().getHostAddress();
        entity.setHostAddress(hostAddress);
        //孪生体跨节点调用使用
        RedisUtil.addHashValue(abilityAndTwinName, hostAddress, DigitalTwinStatus.INITIALIZE_DIGITAL.getCode());

        //刘成更新孪生体时使用 update_[能力中心]_[数字线程code]_[孪生体模型名称]
        String updateKey = "update_" + entity.getAbility() + "_" + entity.getProcessCode() + "_" + entity.getName();
        RedisUtil.addHashValue(updateKey, hostAddress, DigitalTwinStatus.INITIALIZE_DIGITAL.getCode());

        LOGGER.info("AbilityAndTwinName = [{}], DigitalTwinManagerMap = [{}]", abilityAndTwinName, JSON.toJSONString(getDigitalTwinCollection()));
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

    @Override
    public void preCreateEntity(DigitalTwin entity) {
        String abilityAndTwinName = entity.getAbilityAndTwinName();

        String processCodeAndTwinName = entity.getProcessCodeAndTwinName();

        Map<String, DigitalTwin> updateDigitalTwinMap = updateEntityCollections.computeIfAbsent(abilityAndTwinName, k -> new HashMap<>(16));

        updateDigitalTwinMap.put(processCodeAndTwinName, entity);

        try {
            String hostAddress = InetAddressUtil.getLocalHostLANAddress().getHostAddress();

            entity.setHostAddress(hostAddress);
        } catch (UnknownHostException e) {
            LOGGER.error("Get local host error ! Set local host to redis error !", e);
        }
    }

    @Override
    public DigitalTwin getEntity(DigitalTwin digitalTwin) {
        //执行孪生体服务时,只会传入能力中心id与孪生体名称,所以不用校验流程id的值
        String abilityAndTwinName = digitalTwin.getAbility() + "_" + digitalTwin.getName();

        Map<String, DigitalTwin> digitalTwinMap = getDigitalTwinCollection().get(abilityAndTwinName);
        if (null != digitalTwinMap) {

            if (StrUtil.isNotBlank(digitalTwin.getProcessCode())) {
                LOGGER.warn("Use DigitalTwin ProcessCode And DigitalTwin Id Get DigitalTwin !");

                String processCodeAndTwinName = digitalTwin.getProcessCodeAndTwinName();

                DigitalTwin result = digitalTwinMap.get(processCodeAndTwinName);

                if (null != result) {
                    return result;
                }

                LOGGER.error(digitalTwin.getName() + " DigitalTwin Not Found !");
            }

            Optional<DigitalTwin> digitalTwinOptional = digitalTwinMap.values().stream().findAny();

            return digitalTwinOptional.orElse(null);
        } else {
            //本地管理器中未找到
            if (RedisUtil.hasKey(abilityAndTwinName)) {
                //其他节点有该孪生体
                Map<Object, Object> twinMap = RedisUtil.getHashEntries(abilityAndTwinName);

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
    public void deleteEntity(DigitalTwin digitalTwin) {
        String abilityAndTwinName = digitalTwin.getAbilityAndTwinName();
        String processCodeAndTwinName = digitalTwin.getProcessCodeAndTwinName();

        if (null == abilityAndTwinName || null == processCodeAndTwinName) {
            LOGGER.warn("Lack Necessity Msg eg Ability, Name");

            return;
        }

        getDigitalTwinCollection().remove(abilityAndTwinName);

        RedisUtil.hashDelete(abilityAndTwinName,processCodeAndTwinName);
    }

    @Override
    public void updateEntity(DigitalTwin digitalTwin) {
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
    public boolean hasEntity(DigitalTwin digitalTwin) {
        String abilityAndTwinName = digitalTwin.getAbilityAndTwinName();
        if (null == abilityAndTwinName) {
            LOGGER.warn("Lack Necessity Msg eg Entity, Ability, Name");

            return false;
        }

        return getDigitalTwinCollection().containsKey(abilityAndTwinName);
    }

    @Override
    public void replaceEntity(DigitalTwin entity) {
        String abilityAndTwinName = entity.getAbilityAndTwinName();

        Map<String, DigitalTwin> digitalTwinMap = updateEntityCollections.get(abilityAndTwinName);
        if (null != digitalTwinMap) {
            String processCodeAndTwinName = entity.getProcessCodeAndTwinName();

            DigitalTwin digitalTwin = digitalTwinMap.get(processCodeAndTwinName);

            if (null != digitalTwin) {
                Map<String, DigitalTwin> entityMap = entityCollections.computeIfAbsent(abilityAndTwinName, k -> new HashMap<>(16));

                entityMap.put(processCodeAndTwinName, entity);
            } else {
                LOGGER.error("DigitalTwinMap lack current wait update digital twin !");
            }
        } else {
            LOGGER.error("UpdateEntityCollections lack current wait update digital twin !");
        }
    }

    @Override
    public DigitalTwin getPreEntity(DigitalTwin entity) {
        String abilityAndTwinName = entity.getAbilityAndTwinName();

        Map<String, DigitalTwin> digitalTwinMap = updateEntityCollections.get(abilityAndTwinName);
        if (null != digitalTwinMap) {
            return digitalTwinMap.get(entity.getProcessCodeAndTwinName());
        }

        return null;
    }

    public Map<String, Map<String, DigitalTwin>> getDigitalTwinCollection() {
        return entityCollections;
    }


    @Override
    public Map<String, DigitalTwin> getEntityCollection() {

        Map<String, DigitalTwin> result = Maps.newHashMap();

        for (Map<String, DigitalTwin> twinMap : getDigitalTwinCollection().values()) {

            for (DigitalTwin digitalTwin : twinMap.values()) {

                result.put(digitalTwin.getName(), digitalTwin);
            }
        }


        return result;


        //TODO:get ablity center id from ThreadLocal
      /*String ablityCenterID = ThreadLocalUtil.getAblityCenterID();
        return entityCollections.get(ablityCenterID);*/

//      throw new UnsupportedOperationException();
    }

}
