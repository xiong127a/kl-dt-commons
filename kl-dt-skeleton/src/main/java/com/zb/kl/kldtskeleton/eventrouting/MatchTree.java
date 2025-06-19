package com.zb.kl.kldtskeleton.eventrouting;

import cn.hutool.core.collection.CollUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.zb.kl.kldtcommons.common.Constant;
import com.zb.kl.kldtmetadata.metadata.SubscriptionDefinition;
import com.zb.kl.kldtskeleton.skeleton.DigitalTwin;
import com.zb.kl.kldtskeleton.utils.IgniteCacheAble;
import com.zb.kl.kldtskeleton.utils.SpringContextUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.ignite.Ignite;
import org.apache.ignite.cluster.ClusterGroup;

import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
public class MatchTree {

    private final EventRouter eventRouter;
    private final ObjectMapper objectMapper;
    private final Ignite ignite = SpringContextUtil.getBean(Ignite.class);
    private final IgniteCacheAble igniteCacheAble = SpringContextUtil.getBean(IgniteCacheAble.class);

    public MatchTree(EventRouter eventRouter) {
        this.eventRouter = eventRouter;
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
    }

    public ClusterGroup getClusterGroup(Set<UUID> ips) {
        return ignite.cluster().forNodeIds(ips);
    }

    /**
     * 生成缓存key
     * @param abilityCode 能力中心
     * @param eventTwinCode 事件源孪生体编码
     * @param eventCode 事件编码
     */
    public String cacheKeyCreate(String abilityCode, String eventTwinCode, String eventCode) {
        log.info("此处被执行过*********************************");
        return abilityCode + "_" + eventTwinCode + "_" + eventCode;
    }

    /**
     * 判断是否订阅了该事件
     * @param cacheKey
     * @param memberCode
     * @throws Exception
     */
    public Set<UUID> isEventSubscribe(String cacheKey, String memberCode) throws Exception {
        /*log.info("此处被执行过^^^^^^^^^^^^^^^^^^^^^^^^^^,判断是否订阅了该事件得方法：isEventSubscribe");
        if (cacheKey.contains(Constant.DIGITAL_TWIN_PROPERTY_CHANGE_EVENT) ||
                cacheKey.contains(Constant.DIGITAL_TWIN_PROPERTY_UPDATE_EVENT)) {
            log.info("此处被执行过$$$$$$$$$$$$$$$$$$$$$,其中的缓存key为:{},成员编码为:{}",cacheKey,memberCode);
            Object value = igniteCacheAble.getHashValue(cacheKey, memberCode);
            if (value == null) {
                log.info("此处被执行过$$$$$$$$$$$$$$$$$$$$$,没有从缓存中获取到匹配的值!!!");
                return null;
            }
            List<SubscriptionDefinition> subscribedCodes = objectMapper.readValue(value.toString(), new TypeReference<>() {
            });
            if (CollUtil.isEmpty(subscribedCodes)) {
                log.info("此处被执行过$$$$$$$$$$$$$$$$$$$$$,订阅列表为空！！！");
                return null;
            }
            log.info("此处被执行过$$$$$$$$$$$$$$$$$$$$$,该事件所有订阅者所在ip为:{}",subscribedCodes.stream().map(SubscriptionDefinition::getUuid).collect(Collectors.toSet()));
            // 获取该事件所有订阅者所在ip
            return subscribedCodes.stream().map(SubscriptionDefinition::getUuid).collect(Collectors.toSet());
        } else {
            log.info("此处被执行过(((((((((((((((,缓存的key不是属性变更事件和属性更新事件！！！");
            Set<SubscriptionDefinition> subscribedCodes = igniteCacheAble.getSet(cacheKey);
            if (CollUtil.isEmpty(subscribedCodes)) {
                log.info("此处被执行过(((((((((((((((,订阅列表为空！！！");
                return null;
            }
            log.info("此处被执行过(((((((((((((((,该事件所有订阅者所在ip为:{}",subscribedCodes.stream().map(SubscriptionDefinition::getUuid).collect(Collectors.toSet()));
            return subscribedCodes.stream().map(SubscriptionDefinition::getUuid).collect(Collectors.toSet());
        }*/

        log.info("此处被执行过^^^^^^^^^^^^^^^^^^^^^^^^^^,判断是否订阅了该事件得方法：isEventSubscribe");
        if (cacheKey.contains(Constant.DIGITAL_TWIN_PROPERTY_CHANGE_EVENT) ||
                cacheKey.contains(Constant.DIGITAL_TWIN_PROPERTY_UPDATE_EVENT)) {
            log.info("此处被执行过$$$$$$$$$$$$$$$$$$$$$,其中的缓存key为:{},成员编码为:{}",cacheKey,memberCode);
            Set<SubscriptionDefinition> subscribedCodes = igniteCacheAble.getValue(cacheKey, memberCode);

            if (CollUtil.isEmpty(subscribedCodes)) {
                log.info("此处被执行过$$$$$$$$$$$$$$$$$$$$$,订阅列表为空！！！");
                return null;
            }
            log.info("此处被执行过$$$$$$$$$$$$$$$$$$$$$,该事件所有订阅者所在ip为:{}",subscribedCodes.stream().map(SubscriptionDefinition::getUuid).collect(Collectors.toSet()));
            // 获取该事件所有订阅者所在ip
            return subscribedCodes.stream().map(SubscriptionDefinition::getUuid).collect(Collectors.toSet());
        } else {
            log.info("此处被执行过(((((((((((((((,缓存的key不是属性变更事件和属性更新事件！！！");
            Set<SubscriptionDefinition> set = igniteCacheAble.getValue(cacheKey);
            if (null == set) {
                log.info("此处被执行过(((((((((((((((,订阅列表为空！！！");
                return null;
            }

            Set<UUID> uuids = set.stream().map(SubscriptionDefinition::getUuid).collect(Collectors.toSet());
            log.info("此处被执行过(((((((((((((((,该事件所有订阅者所在ip为:{}",uuids);
            return uuids;
        }

    }


    private String getTwinIdentity(DigitalTwin digitalTwin){
        return digitalTwin.getCode()+"#"+ System.identityHashCode(digitalTwin);
    }
    /***
     * 缓存订阅 与事件绑定关系
     * @param cacheKey
     * @param subscript
     * @throws Exception
     */
    public void cacheSubscribe(String cacheKey, SubscriptionDefinition subscript, DigitalTwin digitalTwin) throws Exception {
        /*// 缓存订阅topic
        subscript.setUuid(ignite.cluster().localNode().id());
        if (cacheKey.contains(Constant.DIGITAL_TWIN_PROPERTY_CHANGE_EVENT) ||
                cacheKey.contains(Constant.DIGITAL_TWIN_PROPERTY_UPDATE_EVENT)) {
            // 属性改变事件 key = cacheKey, hashKey = memberCode
            List<SubscriptionDefinition> subscribedCodes;
            Object value = igniteCacheAble.getHashValue(cacheKey, subscript.getTrigger().getMemberCode());
            if (value == null) {
                subscribedCodes = Lists.newArrayList(subscript);
            } else {
                subscribedCodes = objectMapper.readValue(value.toString(), new TypeReference<>() {
                });
                if (CollUtil.isNotEmpty(subscribedCodes)) {
                    List<String> subCodeList = subscribedCodes.stream().map(SubscriptionDefinition::getCode).toList();
                    if (!subCodeList.contains(subscript.getCode())) {
                        // 如果缓存中没该订阅者，则添加
                        subscribedCodes.add(subscript);
                    } else {
                        // 已有订阅者则更新uuid
                        subscribedCodes.stream().filter(def -> def.getCode().equals(subscript.getCode())).findFirst().ifPresent(def -> def.setUuid(subscript.getUuid()));
                    }
                }
            }

            igniteCacheAble.addHashValue(cacheKey, subscript.getTrigger().getMemberCode(), objectMapper.writeValueAsString(subscribedCodes));
        } else {
            Set<SubscriptionDefinition> subscribedCodes = igniteCacheAble.getSet(cacheKey);
            if (CollUtil.isEmpty(subscribedCodes)) {
                // 无订阅者，则添加
                subscribedCodes = Sets.newHashSet(subscript);
            } else {
                // 已有订阅者，则更新uuid
                subscribedCodes.stream().filter(def -> def.getCode().equals(subscript.getCode())).findFirst().ifPresent(def -> def.setUuid(subscript.getUuid()));
            }
            igniteCacheAble.addSet(cacheKey, subscribedCodes);
        }
        log.info("cacheSubscribe " + cacheKey + " subscript: " + subscript.getCode());*/

        // 缓存订阅topic
        subscript.setUuid(ignite.cluster().localNode().id());
        if (cacheKey.contains(Constant.DIGITAL_TWIN_PROPERTY_CHANGE_EVENT) ||
                cacheKey.contains(Constant.DIGITAL_TWIN_PROPERTY_UPDATE_EVENT)) {
            // 属性改变事件 key = cacheKey, hashKey = memberCode
            igniteCacheAble.addValue(cacheKey, subscript.getTrigger().getMemberCode(), getTwinIdentity(digitalTwin), subscript);
        } else {
            igniteCacheAble.addValue(cacheKey, getTwinIdentity(digitalTwin), subscript);
        }
        log.info("cacheSubscribe " + cacheKey + " subscript: " + subscript.getCode());
    }

    /**
     * 清理缓存
     * @param subDef
     * @param cacheKey
     * @throws Exception
     */
    public void cleanSubscriber(SubscriptionDefinition subDef, String cacheKey,DigitalTwin digitalTwin) throws Exception {
       /* if (cacheKey.contains(Constant.DIGITAL_TWIN_PROPERTY_CHANGE_EVENT) ||
                cacheKey.contains(Constant.DIGITAL_TWIN_PROPERTY_UPDATE_EVENT)) {
            Object value = igniteCacheAble.getHashValue(cacheKey, subDef.getTrigger().getMemberCode());
            if (value == null) {
                return;
            }
            List<SubscriptionDefinition> subscribedCodes = objectMapper.readValue(value.toString(), new TypeReference<>() {
            });
            if (removeSubDef(CollUtil.isEmpty(subscribedCodes), subscribedCodes, subDef.getCode())) return;

            if (!subscribedCodes.isEmpty()){
                igniteCacheAble.addHashValue(cacheKey, subDef.getTrigger().getMemberCode(), objectMapper.writeValueAsString(subscribedCodes));
            }else {
                igniteCacheAble.hashDel(cacheKey, subDef.getTrigger().getMemberCode());
            }
        } else {
            Set<SubscriptionDefinition> subscribedCodes = igniteCacheAble.getSet(cacheKey);
            if (removeSubDef(CollUtil.isEmpty(subscribedCodes), subscribedCodes == null ? null : new ArrayList<>(subscribedCodes), subDef.getCode())) return;

            if (!subscribedCodes.isEmpty()){
                igniteCacheAble.addSet(cacheKey, subscribedCodes);
            }else {
                igniteCacheAble.delKey(cacheKey);
            }
        }*/

        if (cacheKey.contains(Constant.DIGITAL_TWIN_PROPERTY_CHANGE_EVENT) ||
                cacheKey.contains(Constant.DIGITAL_TWIN_PROPERTY_UPDATE_EVENT)) {
            igniteCacheAble.delKey(cacheKey,subDef.getTrigger().getMemberCode(),getTwinIdentity(digitalTwin));
        } else {
            igniteCacheAble.delKey(cacheKey, getTwinIdentity(digitalTwin));
        }
    }

    private static boolean removeSubDef(boolean isNull, List<SubscriptionDefinition> subscribedCodes, String subDefCode) {
        if (isNull) {
            return true;
        }
        Iterator<SubscriptionDefinition> subDef = subscribedCodes.iterator();
        // 删除该订阅者
        while (subDef.hasNext()) {
            if (subDef.next().getCode().equals(subDefCode)) {
                subDef.remove();
                break;
            }
        }
        return false;
    }
}
