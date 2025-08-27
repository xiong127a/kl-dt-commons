package com.zb.kl.kldtmetadata.metadata;

import com.alibaba.fastjson.JSON;
import com.zb.kl.kldtmetadata.metadata.annotations.KLUnvalid;
import com.zb.kl.kldtmetadata.types.ModelType;
import com.zb.kl.kldtmetadata.types.OriginType;
import com.zb.kl.kldtmetadata.types.constants.ExtraInfos;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 孪生体
 *
 * @author qianyue
 * @since 2024-01-09
 */
@Slf4j
@Data
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class TwinningDefinition extends BaseModelDefinition {

    @KLUnvalid
    public static String text = "{\"id\":\"DigitalTwin-2\",\"name\":\"twinbody2\",\"description\":\"孪生体\",\"type\":\"DigitalTwin\",\"origin\":\"UserDef\",\"parentId\":\"DigitalTwin1\",\"template\":\"DigitalTwin1\",\"iconUrl\":\"iconUrl\",\"version\":\"V1\",\"lastModifiedTimestamp\":123456789,\"entityReferences\":{\"lineage\":[],\"reference\":[]},\"configurationTables\":{},\"properties\":[{\"name\":\"aspect2_2\",\"description\":\"属性2\",\"dataType\":\"ASPECT\",\"ordinal\":0,\"dataSchema\":\"\",\"isLocalOnly\":true,\"isPrivate\":true,\"isReadOnly\":true,\"isPersistent\":true,\"isLogged\":true,\"extraInfo\":{}},{\"name\":\"aspect2_3\",\"description\":\"属性3\",\"dataType\":\"ASPECT\",\"ordinal\":0,\"dataSchema\":\"\",\"isLocalOnly\":true,\"isPrivate\":true,\"isReadOnly\":true,\"isPersistent\":true,\"isLogged\":true,\"extraInfo\":{}}],\"propertyBindings\":[{\"name\":\"aspect2_2\",\"aspectID\":\"Aspect-2\",\"digitalSystemID\":\"digitalSystemID-2\",\"description\":\"数字模型2\",\"extraInfo\":{}},{\"name\":\"aspect2_3\",\"aspectID\":\"Aspect-3\",\"digitalSystemID\":\"digitalSystemID-3\",\"description\":\"数字模型3\",\"extraInfo\":{}}],\"alertDefinitions\":[],\"services\":[{\"name\":\"sumAll\",\"isLocalOnly\":true,\"allowOverride\":false,\"asyncExec\":false,\"description\":\"求和\",\"category\":\"\",\"parameters\":[],\"results\":{\"name\":\"sumResult\",\"description\":\"\",\"dataType\":\"DOUBLE\",\"order\":\"\"},\"resultSchema\":\"\",\"extraInfos\":{}}],\"serviceImplementations\":[{\"name\":\"sumAll\",\"description\":\"求和\",\"processType\":\"js\",\"extraInfos\":{\"code\":\"result = thiz.sumAspectProp() + thiz.getDouPropertyValue({\\\"aspect\\\":\\\"aspect2_2\\\", \\\"prop\\\":\\\"doubleProp\\\"})+ thiz.getFloPropertyValue({\\\"aspect\\\":\\\"aspect2_3\\\", \\\"prop\\\":\\\"floatProp\\\" });\"}}],\"eventDefinitions\":[],\"subscriptionDefinitions\":[],\"resources\":{}}";
    @Deprecated
    private String displayName;
    private String parentId;
    private String lineages;

    private List<PropertyBindingDefinition> propertyBindings = new ArrayList<>();
    private List<ConfigurationTableDefinition> configurationTables = new ArrayList<>();

    public static TwinningDefinition from(String text) {
        return JSON.parseObject(text, TwinningDefinition.class);
    }

    public static void main(String[] args) {
        System.out.println(text);
        TwinningDefinition document = TwinningDefinition.from(text);
        System.out.println(JSON.toJSONString(document));
    }

    @Override
    public ModelType getModelType() {
        return ModelType.DigitalTwin;
    }

    public TwinningDefinition build(TwinningDefinition base) {

        if (base == null) {
            log.warn("The twin[{}] build parameter cannot be null. interrupted!", this.getCode());
            return null;
        }
        base = JSON.parseObject(JSON.toJSONString(base), TwinningDefinition.class);

        TwinningDefinition model = new TwinningDefinition();
        buildBase(model);

        // 继承血缘
//        model.setLineages(base.getLineages() + "->" + this.getName());
        if (StringUtils.isBlank(parentId)) {
            model.setLineages(this.getCode());
        } else {
            model.setLineages(base.getLineages() + "->" + this.getCode());
            model.getEntityReferences().getLineages().addAll(base.getEntityReferences().getLineages());
            // TODO 父孪生体模型关系是否继承
        }
        model.getEntityReferences().getLineages().add(this.getCode());
//        model.getEntityReferences().getReferences().addAll(this.getEntityReferences().getReferences()); // 下面merge时加入过
        model.setParentId(parentId);

        if (StringUtils.isBlank(this.getSkeleton())) {
            model.setSkeleton(base.getSkeleton());
        } else {
            model.setSkeleton(this.getSkeleton());
        }

        if (StringUtils.isBlank(this.getIconUrl())) {
            model.setIconUrl(base.getIconUrl());
        } else {
            model.setIconUrl(this.getIconUrl());
        }

        // merge the RelationshipDefinition
        // 继承关系定义（排除隐式关系 如属性相关的数字模型）
        List<RelationshipDefinition> references = this.getEntityReferences().getReferences();
        List<RelationshipDefinition> baseReferences = base.getEntityReferences().getReferences();
        Set<String> collectRelationshipSet = references.stream().map(RelationshipDefinition::getCode).collect(Collectors.toSet());
        if (!references.isEmpty()) {
            references.parallelStream().forEachOrdered(e -> {
//                e.setSourceType(OriginType.UserDef.name());
//                e.setSourceCode(model.getCode());
                model.getEntityReferences().getReferences().add(e);
            });
        }
        if (null != baseReferences && !baseReferences.isEmpty()) {
            baseReferences.parallelStream().forEachOrdered(e -> {
                if (!collectRelationshipSet.contains(e.getCode())) {
                    e.setSourceType(OriginType.Extension.name());
                    model.getEntityReferences().getReferences().add(e);
                }
            });
        }
        // merge the PropertyDocument
        List<PropertyDefinition> baseProps = base.getProperties();
        List<PropertyDefinition> properties = this.getProperties();
        Set<String> collect = this.getProperties().stream().map(PropertyDefinition::getName).collect(Collectors.toSet());
        if (!properties.isEmpty()) {
            properties.parallelStream().forEachOrdered(prop -> {
//                prop.setSourceName(this.getName());
//                prop.setSourceCode(model.getCode());
//                prop.setSourceType(OriginType.UserDef.name());
                model.getProperties().add(prop);
            });
        }
        if (null != baseProps && !baseProps.isEmpty()) {
            baseProps.parallelStream().forEachOrdered(prop -> {
                if (!collect.contains(prop.getName())) {
                    prop.setSourceType(OriginType.Builtin.name().equals(prop.getSourceType()) ? OriginType.Builtin.name() : OriginType.Extension.name());
                    model.getProperties().add(prop);
                }
            });
        }
        //merge the ServiceDocument
        Map<String, Boolean> baseOverrideMap = new HashMap<>();
        Set<String> serviceCollect = this.getServices().stream().map(ServiceDefinition::getCode).collect(Collectors.toSet());
        List<ServiceDefinition> serviceDefinitions = this.getServices();
        if (null != serviceDefinitions && !serviceDefinitions.isEmpty()) {
            serviceDefinitions.parallelStream().forEachOrdered(prop -> {
//                prop.setSourceCode(model.getCode());
//                prop.setSourceType(OriginType.UserDef.name());
                model.getServices().add(prop);
            });
        }
        List<ServiceDefinition> baseServiceDefinitions = base.getServices();
        if (null != baseServiceDefinitions && !baseServiceDefinitions.isEmpty()) {
            baseServiceDefinitions.parallelStream().forEachOrdered(prop -> {
                /* 若重写为true, 子服务中有重名的服务则生效；
                   若重写为false, 子服务中有重名的服务则先删除，把当前服务加进去 */
                boolean isOverride = false;
                Map<String, Object> extraInfos = prop.getExtraInfos();
                if (extraInfos != null) {
                    Object o = extraInfos.get(ExtraInfos.EXTRA_INFO_ISOVERRIDE);
                    if (o != null) {
                        isOverride = (Boolean) o;
                    }
                }
                baseOverrideMap.put(prop.getCode(), isOverride);
                if (!isOverride && serviceCollect.contains(prop.getCode())) {
                    model.getServices().removeIf(service -> service.getCode().equals(prop.getCode()));
                    serviceCollect.remove(prop.getCode());
                }
                if (!serviceCollect.contains(prop.getCode())) {
                    String origin = OriginType.General.name().equals(prop.getSourceType()) ? OriginType.General.name() : (OriginType.Builtin.name().equals(prop.getSourceType()) ? OriginType.Builtin.name() : OriginType.Extension.name());
                    prop.setSourceType(origin);
                    model.getServices().add(prop);
                }
            });
        }
        // merge the ServiceImplementationDocument
        Set<String> serviceImplCollect = this.getServiceImplementations().stream().map(ServiceImplementationDefinition::getCode).collect(Collectors.toSet());
        List<ServiceImplementationDefinition> serviceImplementationDefinitions = this.getServiceImplementations();
        if (null != serviceImplementationDefinitions && !serviceImplementationDefinitions.isEmpty()) {
            serviceImplementationDefinitions.parallelStream().forEachOrdered(prop -> {
                model.getServiceImplementations().add(prop);
            });
        }
        List<ServiceImplementationDefinition> baseServiceImplementationDefinitions = base.getServiceImplementations();
        if (null != baseServiceImplementationDefinitions && !baseServiceImplementationDefinitions.isEmpty()) {
            baseServiceImplementationDefinitions.parallelStream().forEachOrdered(prop -> {
                boolean isOverride = baseOverrideMap.get(prop.getCode());
                if (!isOverride && serviceImplCollect.contains(prop.getCode())) {
                    model.getServiceImplementations().removeIf(service -> service.getCode().equals(prop.getCode()));
                    serviceImplCollect.remove(prop.getCode());
                }
                if (!serviceImplCollect.contains(prop.getCode())) {
                    model.getServiceImplementations().add(prop);
                }
            });
        }
        // merge the PropertyBindingDocument
        Set<String> bindingCollect = this.getPropertyBindings().stream().map(PropertyBindingDefinition::getName).collect(Collectors.toSet());
        List<PropertyBindingDefinition> propertyBindingDefinitions = this.getPropertyBindings();
        if (null != propertyBindingDefinitions && !propertyBindingDefinitions.isEmpty()) {
            propertyBindingDefinitions.parallelStream().forEachOrdered(prop -> {
                model.getPropertyBindings().add(prop);
            });
        }
        List<PropertyBindingDefinition> basePropertyBindingDefinitions = base.getPropertyBindings();
        if (null != basePropertyBindingDefinitions && !basePropertyBindingDefinitions.isEmpty()) {
            basePropertyBindingDefinitions.parallelStream().forEachOrdered(prop -> {
                if (!bindingCollect.contains(prop.getName())) {
                    model.getPropertyBindings().add(prop);
                }
            });
        }
        // 继承事件定义
        if(this.getEvents() != null){
            Set<String> eventCollect = this.getEvents().stream().map(EventDefinition::getName).collect(Collectors.toSet());
            List<EventDefinition> eventDefinitions = this.getEvents();
            if (null != eventDefinitions && !eventDefinitions.isEmpty()) {
                eventDefinitions.parallelStream().forEachOrdered(prop -> {
//                    prop.setSourceCode(model.getCode());
//                    prop.setSourceType(OriginType.UserDef.name());
                    model.getEvents().add(prop);
                });
            }
            List<EventDefinition> baseEventDefinitions = base.getEvents();
            if (null != baseEventDefinitions && !baseEventDefinitions.isEmpty()) {
                baseEventDefinitions.parallelStream().forEachOrdered(prop -> {
                    if (!eventCollect.contains(prop.getName())) {
                        prop.setSourceType(OriginType.Builtin.name().equals(prop.getSourceType()) ? OriginType.Builtin.name() : OriginType.Extension.name());
                        model.getEvents().add(prop);
                    }
                });
            }
        }
        // 继承订阅定义
        if(this.getSubscriptions() != null){
            Set<String> subscriptionCollect = this.getSubscriptions().stream().map(SubscriptionDefinition::getName).collect(Collectors.toSet());
            List<SubscriptionDefinition> subscriptionDefinitions = this.getSubscriptions();
            if (null != subscriptionDefinitions && !subscriptionDefinitions.isEmpty()) {
                subscriptionDefinitions.parallelStream().forEachOrdered(prop -> model.getSubscriptions().add(prop));
            }
            List<SubscriptionDefinition> baseSubscriptionDefinitions = base.getSubscriptions();
            if (null != baseSubscriptionDefinitions && !baseSubscriptionDefinitions.isEmpty()) {
                baseSubscriptionDefinitions.parallelStream().forEachOrdered(prop -> {
                    if (!subscriptionCollect.contains(prop.getName())) {
                        prop.setSourceType(OriginType.Builtin.name().equals(prop.getSourceType()) ? OriginType.Builtin.name() : OriginType.Extension.name());
                        model.getSubscriptions().add(prop);
                    }
                });
            }
        }
        // 继承配置
        if(this.getConfigurationTables() != null){
            Set<String> confCollect = this.getConfigurationTables().stream().map(ConfigurationTableDefinition::getCode).collect(Collectors.toSet());
            List<ConfigurationTableDefinition> definitions = this.getConfigurationTables();
            if (null != definitions && !definitions.isEmpty()) {
                definitions.parallelStream().forEachOrdered(prop -> model.getConfigurationTables().add(prop));
            }
            List<ConfigurationTableDefinition> baseDefinitions = base.getConfigurationTables();
            if (null != baseDefinitions && !baseDefinitions.isEmpty()) {
                baseDefinitions.parallelStream().forEachOrdered(prop -> {
                    if (!confCollect.contains(prop.getCode())) {
                        prop.setSourceType(OriginType.Builtin.name().equals(prop.getSourceType()) ? OriginType.Builtin.name() : OriginType.Extension.name());
                        model.getConfigurationTables().add(prop);
                    }
                });
            }
        }


        return model;
    }


}
