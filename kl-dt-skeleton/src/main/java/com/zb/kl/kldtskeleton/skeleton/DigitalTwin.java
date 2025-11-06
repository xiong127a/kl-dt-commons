package com.zb.kl.kldtskeleton.skeleton;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.google.common.base.Stopwatch;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.zb.kl.kldtcommons.common.Constant;
import com.zb.kl.kldtcommons.common.exceptions.CommonException;
import com.zb.kl.kldtcommons.common.exceptions.StatusCode;
import com.zb.kl.kldtcommons.common.exceptions.StatusCodeException;
import com.zb.kl.kldtcommons.entity.*;
import com.zb.kl.kldtcommons.enums.DigitalTwinStatus;
import com.zb.kl.kldtcommons.utils.NetUtil;
import com.zb.kl.kldtcommons.utils.SnowflakeIdWorker;
import com.zb.kl.kldtcommons.utils.response.Response;
import com.zb.kl.kldtmetadata.metadata.*;
import com.zb.kl.kldtmetadata.metadata.annotations.*;
import com.zb.kl.kldtmetadata.model.ConfigurationTableDataSet;
import com.zb.kl.kldtmetadata.types.*;
import com.zb.kl.kldtmetadata.types.basictypes.*;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.kldtmetadata.types.collections.KVCollectionList;
import com.zb.kl.kldtmetadata.types.constants.ExtraInfos;
import com.zb.kl.kldtmetadata.types.data.filters.*;
import com.zb.kl.kldtmetadata.types.data.sorters.GenericSorter;
import com.zb.kl.kldtmetadata.types.data.sorters.SortCollection;
import com.zb.kl.kldtmetadata.utils.DataSchemaDefinitionFactory;
import com.zb.kl.kldtmetadata.utils.DataSetInstanceFactory;
import com.zb.kl.kldtmetadata.utils.EntityUtilities;
import com.zb.kl.kldtmetadata.utils.JSONUtilities;
import com.zb.kl.kldtppp.entity.dto.*;
import com.zb.kl.kldtppp.entity.dto.nebula.*;
import com.zb.kl.kldtppp.graphdb.GraphDBOperations;
import com.zb.kl.kldtppp.tsdb.TSDBPersistence;
import com.zb.kl.kldtskeleton.config.YmlPropConfig;
import com.zb.kl.kldtskeleton.entity.AssociationEntity;
import com.zb.kl.kldtskeleton.entity.DtEvent;
import com.zb.kl.kldtskeleton.entity.LocalStoreInfo;
import com.zb.kl.kldtskeleton.eventrouting.EventRouter;
import com.zb.kl.kldtskeleton.handlers.IServiceHandler;
import com.zb.kl.kldtskeleton.managers.BaseManager;
import com.zb.kl.kldtskeleton.managers.DigitalTwinManager;
import com.zb.kl.kldtskeleton.mapper.*;
import com.zb.kl.kldtskeleton.parser.managers.InternalAiToolsManager;
import com.zb.kl.kldtskeleton.service.*;
import com.zb.kl.kldtskeleton.skeleton.option.DigitalTwinOption;
import com.zb.kl.kldtskeleton.skeleton.service.DigitalTwinSkeletonService;
import com.zb.kl.kldtskeleton.utils.*;
import io.modelcontextprotocol.spec.McpSchema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.json.JSONArray;
import org.json.JSONObject;
import org.mozilla.javascript.Scriptable;
import org.slf4j.MDC;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;

@Slf4j
@KLPropertyDefinitions(properties = {
        @KLPropertyDefinition(code = "code", name = "编码", description = "编码", dataType = "STRING", extraInfos = {"propertyType:Constant", "isReadOnly:true", "isBuiltIn:true"}),
        @KLPropertyDefinition(code = "name", name = "名称", description = "名称", dataType = "STRING", extraInfos = {"propertyType:Constant", "isReadOnly:true", "isBuiltIn:true"}),
        @KLPropertyDefinition(code = "description", name = "描述", description = "描述", dataType = "STRING", extraInfos = {"propertyType:Constant", "isReadOnly:true", "isBuiltIn:true"}),
        @KLPropertyDefinition(code = "parentName", name = "父智能体名称", description = "父智能体名称", dataType = "STRING", extraInfos = {"propertyType:Constant", "isReadOnly:true", "isBuiltIn:true"})
})
@KLEventDefinitions(events = {
        @KLEventDefinition(code = Constant.DIGITAL_TWIN_PROPERTY_CHANGE_EVENT, name = "实体属性变化事件",
                description = "当实体属性值发生变化时，系统将根据变化条件自动触发该事件",
                category = EventCategory.EVENT, originType = OriginType.Builtin, eventType = EventType.PROPERTY,
                fields = {
                        @KLFieldDefinition(code = "propertyCode", name = "属性编码", dataType = "STRING", description = "值发生变化的属性编码", ordinal = 1),
                        @KLFieldDefinition(code = "oldValue", name = "旧值", dataType = "VARIANT", description = "变化前的属性值", ordinal = 2),
                        @KLFieldDefinition(code = "newValue", name = "新值", dataType = "VARIANT", description = "变化后的属性值", ordinal = 3)
                }),
        @KLEventDefinition(code = Constant.DIGITAL_TWIN_ANY_PROPERTY_EVENT, name = "任意实体属性变化事件",
                description = "任意实体属性值发生变化时，触发该事件",
                category = EventCategory.EVENT, originType = OriginType.Builtin, eventType = EventType.PROPERTY,
                fields = {
                        @KLFieldDefinition(code = "propertyCode", name = "属性编码", dataType = "STRING", description = "值发生变化的属性编码", ordinal = 1),
                        @KLFieldDefinition(code = "oldValue", name = "旧值", dataType = "VARIANT", description = "变化前的属性值", ordinal = 2),
                        @KLFieldDefinition(code = "newValue", name = "新值", dataType = "VARIANT", description = "变化后的属性值", ordinal = 3)
                }),
        @KLEventDefinition(code = Constant.DIGITAL_TWIN_PROPERTY_UPDATE_EVENT, name = "实体属性跟踪事件",
                description = "当实体属性值发生变化时，自动触发该事件",
                category = EventCategory.EVENT, originType = OriginType.Builtin, eventType = EventType.PROPERTY,
                fields = {
                        @KLFieldDefinition(code = "propertyCode", name = "属性编码", dataType = "STRING", description = "值发生变化的属性编码", ordinal = 1),
                        @KLFieldDefinition(code = "oldValue", name = "旧值", dataType = "VARIANT", description = "变化前的属性值", ordinal = 2),
                        @KLFieldDefinition(code = "newValue", name = "新值", dataType = "VARIANT", description = "变化后的属性值", ordinal = 3),
                        @KLFieldDefinition(code = "timestamp", name = "更新时间", dataType = "TIMESTAMP", description = "属性值更新时间", ordinal = 4)
                }),
        @KLEventDefinition(code = Constant.DIGITAL_TWIN_ONLINE_OFFLINE_EVENT, name = "本体上下线事件",
                description = "本体上下线触发的事件 ",
                category = EventCategory.EVENT, originType = OriginType.Builtin, eventType = EventType.DIGITAL_TWIN,
                fields = {
                        @KLFieldDefinition(code = "status", name = "状态", dataType = "STRING", description = "上下线事件状态 OFFLINE:下线，ONLINE:上线", ordinal = 1),
                        @KLFieldDefinition(code = "triggerTime", name = "触发时间", dataType = "TIMESTAMP", description = "上下线事件发生的时间", ordinal = 2)
                }),
        @KLEventDefinition(code = Constant.DIGITAL_TWIN_RELATION_CHANGE_EVENT, name = "本体关系变化事件",
                description = "本体关系变化触发的事件 ",
                category = EventCategory.EVENT, originType = OriginType.Builtin, eventType = EventType.RELATION,
                fields = {
                        @KLFieldDefinition(code = "relationCode", name = "关系编码", dataType = "String", description = "关系编码", ordinal = 1),
                        @KLFieldDefinition(code = "oldRelation", name = "老关系信息", dataType = "DataSet", description = "老本体实体关系信息", ordinal = 2),
                        @KLFieldDefinition(code = "newRelation", name = "新关系信息", dataType = "DataSet", description = "新本体实体关系信息", ordinal = 3),
                        @KLFieldDefinition(code = "relationProperty", name = "关系属性", dataType = "DataSet", description = "关系属性", ordinal = 4)
                }),
        @KLEventDefinition(code = Constant.DIGITAL_TWIN_ENTITY_SERVICE_EVENT, name = "实体服务执行事件",
                description = "本体实体服务执行结束后触发 ",
                category = EventCategory.EVENT, originType = OriginType.Builtin, eventType = EventType.SERVICE,
                fields = {
                        @KLFieldDefinition(code = "twinCode", name = "本体Code", dataType = "STRING", description = "本体", ordinal = 1),
                        @KLFieldDefinition(code = "serviceCode", name = "服务编码", dataType = "STRING", description = "服务编码", ordinal = 2),
                        @KLFieldDefinition(code = "params", name = "参数", dataType = "DataSet", description = "服务需要传的参数", ordinal = 3),
                        @KLFieldDefinition(code = "result", name = "结果", dataType = "DataSet", description = "服务结果集", ordinal = 4)
                }),
        @KLEventDefinition(code = Constant.DIGITAL_TWIN_ENTITY_LIFE_CYCLE_EVENT, name = "实体生命周期事件",
                description = "实体创建和销毁的时候触发 ",
                category = EventCategory.EVENT, originType = OriginType.Builtin, eventType = EventType.ENTITY,
                fields = {
                        @KLFieldDefinition(code = "twinCode", name = "本体code", dataType = "STRING", description = "本体", ordinal = 1),
                        @KLFieldDefinition(code = "entityCode", name = "实体code", dataType = "STRING", description = "实体code", ordinal = 2),
                        @KLFieldDefinition(code = "status", name = "状态", dataType = "STRING", description = "CREATE:创建，DESTROY:销毁", ordinal = 3),
                }),
})
@KLRelationDefinitions(relations = {
        @KLRelationDefinition(id = Constant.REF_entity_belong_org, code = Constant.REF_entity_belong_org, name = "属于", description = "实体属于某个组织", linkType = LinkType.O2M,
                modelId = "a2c8d521d473471ba2aece630b8e9845", modelCode = "DT_organization", modelName = "组织", modelType = ModelType.DigitalTwin,
                memberName = "本体属于某个组织", memberType = MemberType.Relation, relationshipType = RelationshipType.ASSOCIATION, sourceCode = "DigitalTwin", sourceType = OriginType.Builtin),
})
@KLDigitalTwin(code = "DigitalTwin")
public class DigitalTwin extends BaseSkeleton implements IServiceProvider, IPropertyProvider, IEventObserver, IEventProvider, IMcpServerProvider, IConfigurableProvider {

    public static final String LOCAL_HOST_IPV4 = NetUtil.getFirstNonLoopbackAddress(true, false);

    @Getter
    @Setter
    private String abilityCode;
    /**
     * 本体所在节点ip
     */
    @Getter
    @Setter
    private String hostAddress;
    @Getter
    @Setter
    private String parentName;
    /**
     * 本体状态:
     * 1-active,可以对外提供服务
     */
    @Setter
    @Getter
    private Integer status;
    private static final String SET_ASPECT_PROP_VALUES_DESC = """
            Aspect property values in JSON format:
            {
              "<propertyName1>": <value1>,
              "<propertyName2>": <value2>
              ...
            }""";

    protected static final ObjectMapper objectMapper;

    private static final Set<String> innerProperties;

    /*DigitalTwin properties*/
    @Getter
    private Map<String, PropertyDefinition> propertyDefinitionMap;
    @Getter
    protected Map<String, PropertyBindingDefinition> propertyBindingDefinitionMap;
    @Getter
    protected Map<String, ConfigurationTableDefinition> configurationTableDefinitionMap;
    @Getter
    @Setter
    private Map<String, DigitalTwinProperty> propertyCollection;
    @Getter
    private Map<String, BaseModelDefinition> aspectDefinitionMap;
    @Getter
    @Setter
    private Map<String, BaseAspectModel> propName2AspectCollection;

    @Getter
    private Map<String, ServiceDefinition> serviceDefinitionMap;
    @Getter
    protected Map<String, ServiceImplementationDefinition> serviceImplementationDefinitionMap;

    /*Handler collection*/
    @JsonIgnore
    @Getter
    @Setter
    protected Map<String, IServiceHandler> serviceHandlerCollection;
    private Map<String, IServiceHandler> eventHandlerCollection;
    private final Map<String, List<SubscriptionDefinition>> eventCodeSubscriptionsCollection = new ConcurrentHashMap<>();
    @Getter
    private Map<String, SubscriptionDefinition> subscriptionDefinitionMap;

    @Getter
    @Setter
    private TwinningDefinition twinningDefinition;

    @Getter
    @Setter
    private String iconUrl;

    protected final SnowflakeIdWorker idWorker = new SnowflakeIdWorker(1, 1);

    /*JS context*/
    private Scriptable scriptable;
    protected static final DigitalTwinEntityMapper digitalTwinEntityMapper = SpringContextUtil.getBean(DigitalTwinEntityMapper.class);
    private static final DigitalTwinEntityAliasMapper aliasMapper = SpringContextUtil.getBean(DigitalTwinEntityAliasMapper.class);
    private static final BuilderTwinningMapper builderTwinningMapper = SpringContextUtil.getBean(BuilderTwinningMapper.class);
    private static final DigitalTwinMixEntityMapper digitalTwinMixEntityMapper = SpringContextUtil.getBean(DigitalTwinMixEntityMapper.class);
    private static final DigitalTwinEntityRelationMapper entityRelationMapper = SpringContextUtil.getBean(DigitalTwinEntityRelationMapper.class);
    protected static final DigitalTwinEntityConfigMapper entityConfigMapper = SpringContextUtil.getBean(DigitalTwinEntityConfigMapper.class);
    protected static final DigitalTwinEntityMcpMapper entityMcpMapper = SpringContextUtil.getBean(DigitalTwinEntityMcpMapper.class);
    private static final GraphDBOperations graphDBOperations = SpringContextUtil.getBean(GraphDBOperations.class);
    protected static final IgniteCacheAble igniteCacheAble = SpringContextUtil.getBean(IgniteCacheAble.class);
    protected static final YmlPropConfig ymlPropConfig = SpringContextUtil.getBean(YmlPropConfig.class);
    private final BaseManager<DigitalTwin, TwinningDefinition> digitalTwinManager = DigitalTwinManager.getInstance();
    private final ThreadPoolExecutor poolExecutor = ThreadPoolUtil.createThreadPool("DigitalTwin");
    private final TSDBPersistence tsdbPersistence = SpringContextUtil.getBean(TSDBPersistence.class);
    private final DigitalTwinEntityConfigMapper configMapper = SpringContextUtil.getBean(DigitalTwinEntityConfigMapper.class);
    //DigitalTwin的业务处理类,把DigitalTwin中一些方法提取到DigitalTwinService中,DigitalTwin只是方法声明,DigitalTwinServiceImpl在engine
    private final DigitalTwinSkeletonService digitalTwinSkeletonService = SpringContextUtil.getBean(DigitalTwinSkeletonService.class);

    public DigitalTwin() {
    }

    static {
        innerProperties = new HashSet<>(7);
        innerProperties.add("code");
        innerProperties.add("name");
        innerProperties.add("description");
        innerProperties.add("parentName");
        innerProperties.add("lineage");
        innerProperties.add("organizationTree");
        innerProperties.add("alias");

        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
    }


    private static DigitalTwin createDigitalTwinInstance(TwinningDefinition document) throws Exception {
        Class<? extends DigitalTwin> skeleton = getSkeletonClass(document);

        if (null == skeleton) {
            return null;
        }

        return skeleton.getDeclaredConstructor().newInstance();
    }

    @KLServiceDefinition(code = "addOrganizationEntity", name = "添加组织实体", category = CategoryType.ENTITY, description = "添加组织实体")
    @KLServiceResult(code = "result", name = "添加组织实体操作结果", description = "添加组织实体操作结果", dataType = "DataSet")
    public DataSet addOrganizationEntity(
            @KLServiceParameter(code = "entityName", name = "实体名称", description = "实体名称", dataType = "STRING") String entityName,
            @KLServiceParameter(code = "entityCode", name = "实体编码", description = "实体编码", dataType = "STRING") String entityCode,
            @KLServiceParameter(code = "twinCode", name = "本体code", description = "本体code", dataType = "STRING") String twinCode,
            @KLServiceParameter(code = "twinName", name = "本体名称", description = "本体名称", dataType = "STRING") String twinName,
            @KLServiceParameter(code = "organizationId", name = "上级组织id", description = "上级组织id", dataType = "STRING") String organizationId,
            @KLServiceParameter(code = "description", name = "描述", description = "描述", dataType = "STRING") String description,
            @KLServiceParameter(code = "abilityCode", name = "能力code", description = "能力code", dataType = "STRING") String abilityCode,
            @KLServiceParameter(code = "entityType", name = "实体类型", description = "1-组织实体;2-元素实体;3-管理中心实体;4-融合实体;5-实体对齐数据", dataType = "INT") Integer entityType,
            @KLServiceParameter(code = "relationCode", name = "关系code", description = "关系code", dataType = "STRING") String relationCode,
            @KLServiceParameter(code = "relationName", name = "关系名称", description = "关系名称", dataType = "STRING") String relationName,
            @KLServiceParameter(code = "primaryEntityCode", name = "主实体code", description = "主实体code", dataType = "STRING", extraInfos = {"isRequired:false"}) String primaryEntityCode,
            @KLServiceParameter(code = "secondaryEntityCode", name = "副实体code", description = "副实体code", dataType = "STRING", extraInfos = {"isRequired:false"}) String secondaryEntityCode,
            @KLServiceParameter(code = "settingInfo", name = "LLM设置信息", description = "LLM设置信息", dataType = "DataSet") DataSet settingInfo,
//            @KLServiceParameter(code = "mcpInfo", name = "MCP设置信息", description = "MCP设置信息", dataType = "DataSet") DataSet mcpInfo,
            @KLServiceParameter(code = "userId", name = "用户id", description = "用户id", dataType = "STRING") String userId,
            @KLServiceParameter(code = "userName", name = "用户名称", description = "用户名称", dataType = "STRING") String userName) throws Exception {
        if (StringUtils.isEmpty(entityName)) {
            throw new RuntimeException("addOrganizationEntity entityName 参数不能为null");
        }
        if (StringUtils.isEmpty(entityCode)) {
            throw new RuntimeException("addOrganizationEntity entityCode 参数不能为null");
        }
        if (StringUtils.isEmpty(twinCode)) {
            throw new RuntimeException("addOrganizationEntity twinCode 参数不能为null");
        }
        final DataSet dataSet = DataSetInstanceFactory.createDataSetFromDataSchema(DataSchemaDefinitionFactory.CHECK_SCRIPT_RESULT);
        if (digitalTwinEntityMapper.countByCode(entityCode) > 0) {
            dataSet.addRow(buildResult(false, "entityCode = " + entityCode + " 已存在"));
            return dataSet;
        }
//        if (digitalTwinEntityMapper.countByName(entityName) > 0) {
//            dataSet.addRow(buildResult(false, "entityName = " + entityName + " 已存在"));
//            return dataSet;
//        }

        String id = idWorker.nextId() + "";
        try {
            if (StrUtil.isNotEmpty(organizationId)) {
                DigitalTwinEntity organizationEntity = digitalTwinEntityMapper.getById(organizationId);
                if (organizationEntity == null) {
                    organizationEntity = digitalTwinEntityMapper.queryEntityByCode(organizationId);
                    if (organizationEntity != null) {
                        organizationId = organizationEntity.getId();
                    }
                }
            }

            // 初始化实体属性值，并持久化实体对象
            this.addTwinEntity(entityCode, description, null, entityName, organizationId, abilityCode, entityType, relationCode, relationName, id, twinName, 2,
                    primaryEntityCode, secondaryEntityCode, userId, userName);

            if (settingInfo != null && settingInfo.getLength() > 0) {
                DateTime dateTime = DateUtil.date();
                DigitalTwinEntityConfig digitalTwinEntityConfig = new DigitalTwinEntityConfig().setId(idWorker.nextId() + "").setEntityId(id).setEntityCode(entityCode).setConfigInfo(settingInfo.toString()).setCreateTime(dateTime).setUpdateTime(dateTime);
                entityConfigMapper.insert(digitalTwinEntityConfig);
            }
//            if (mcpInfo != null && mcpInfo.getLength() > 0) {
//                DateTime dateTime = DateUtil.date();
//                DigitalTwinEntityMcp digitalTwinEntityMcp = new DigitalTwinEntityMcp().setId(idWorker.nextId() + "").setEntityId(id).setEntityCode(entityCode).setMcpInfo(mcpInfo.toString()).setCreateTime(dateTime).setUpdateTime(dateTime);
//                entityMcpMapper.insert(digitalTwinEntityMcp);
//            }

            if ((entityType == 2 || entityType == 4) && StrUtil.isNotEmpty(relationCode)) {
                // 元素实体 需要设置与组织本体关系
                DigitalTwin organizedDigitalTwin = DigitalTwinManager.getInstance().getEntity(Constant.ORGANIZATION);
                DigitalTwinEntity organizedEntity = digitalTwinEntityMapper.getById(organizationId);
                if (organizedDigitalTwin != null && organizedEntity != null) {
                    LocalStoreInfo newStoreInfo = LocalStoreInfo.builder()
                            .abilityCode(abilityCode)
                            .twinCode(Constant.ORGANIZATION)
                            .entityCode(organizedEntity.getEntityCode())
                            .entityDataId(organizedEntity.getEntityCode())
                            .build();
                    try (DigitalEntityReserver ignored = new DigitalEntityReserver(newStoreInfo)) {
                        // 设置当前本体实体关联本体实体code
                        organizedDigitalTwin.setRelationEntityCode(relationCode, twinCode, entityCode);
                    }
                }
            }
        } catch (Exception e) {
            log.error("addOrganizationEntity 添加组织本体程序异常", e);
            throw new RuntimeException("addOrganizationEntity 添加组织本体程序异常", e);
        }
        dataSet.addRow(buildResult(true, id));
        return dataSet;
    }

    /**
     * @param id     实体id
     * @param list   实体关系列表
     * @param idList 某一节点下的所有子节点id
     */
    public void buildChileTreeByRelation(String id, List<DigitalTwinEntityRelation> list, Set<String> idList) {
        for (DigitalTwinEntityRelation entity : list) {
            if (CharSequenceUtil.isEmpty(entity.getOrganizationId())) {
                continue;
            }
            if (entity.getOrganizationId().equals(id)) {
                idList.add(entity.getEntityId());
                buildChileTreeByRelation(entity.getEntityId(), list, idList);
            }
        }
    }

    @KLServiceDefinition(code = "updateOrganizationEntity", name = "编辑组织实体", category = CategoryType.ENTITY, description = "添加组织实体")
    @KLServiceResult(code = "result", name = "编辑组织实体操作结果", description = "编辑组织实体操作结果", dataType = "DataSet")
    public DataSet updateOrganizationEntity(
            @KLServiceParameter(code = "entityId", name = "实体id", description = "实体id", dataType = "STRING") String entityId,
            @KLServiceParameter(code = "entityName", name = "实体名称", description = "实体名称", dataType = "STRING") String entityName,
            @KLServiceParameter(code = "entityCode", name = "实体编码", description = "实体编码", dataType = "STRING") String entityCode,
            @KLServiceParameter(code = "organizationId", name = "上级组织", description = "上级组织", dataType = "STRING") String organizationId,
            @KLServiceParameter(code = "description", name = "描述", description = "描述", dataType = "STRING") String description,
            @KLServiceParameter(code = "settingInfo", name = "LLM设置信息", description = "LLM设置信息", dataType = "DataSet") DataSet settingInfo,
            @KLServiceParameter(code = "userId", name = "用户id", description = "用户id", dataType = "STRING") String userId) throws Exception {

        final DataSet dataSet = DataSetInstanceFactory.createDataSetFromDataSchema(DataSchemaDefinitionFactory.CHECK_SCRIPT_RESULT);

        if (StringUtils.isEmpty(entityId)) {
            throw new RuntimeException("addOrganizationEntity entityId 参数不能为null");
        }
        DigitalTwinEntity entity = digitalTwinEntityMapper.getById(entityId);

        if (!entity.getEntityCode().equals(entityCode)) {
            if (digitalTwinEntityMapper.countByCode(entityCode) > 0) {
                dataSet.addRow(buildResult(false, "entityCode = " + entityCode + " 已存在"));
                return dataSet;
            }
        }
        if (!entity.getEntityName().equals(entityName)) {
            if (digitalTwinEntityMapper.countByNameUserId(entityName, entity.getUserId(), null) > 0) {
                dataSet.addRow(buildResult(false, "entityName = " + entityName + " 已存在"));
                return dataSet;
            }
        }

        // 如果是组织实体，并且修改了上级组织，则判断是否是当前组织的子节点
        if (entity.getEntityType() == 1 && !entity.getOrganizationId().equals(organizationId)) {
            List<DigitalTwinEntityRelation> list = entityRelationMapper.getTwinEntityByEntityType(entity.getAbilityCode(), 1, null);
            // 获取organizationId节点下所有子节点
            Set<String> idSet = new HashSet<>();
            buildChileTreeByRelation(entity.getOrganizationId(), list, idSet);
            if (idSet.contains(organizationId)) {
                dataSet.addRow(buildResult(false, "不能选择当前组织的下级组织"));
                return dataSet;
            }
        }

        String preAbilityCode = entity.getAbilityCode();
        String preEntityCode = entity.getEntityCode();

        entity.setEntityCode(entityCode);
        entity.setEntityName(entityName);
        entity.setUpdateTime(DateUtil.date());
        entity.setDescription(description);
        entity.setOrganizationId(organizationId);
        digitalTwinEntityMapper.update(entity);

        if (settingInfo != null && settingInfo.getLength() > 0) {
            DateTime dateTime = DateUtil.date();
            DigitalTwinEntityConfig entityConfig = entityConfigMapper.getByEntityId(entityId);
            entityConfig.setConfigInfo(settingInfo.toString());
            entityConfig.setUpdateTime(dateTime);
            entityConfigMapper.updateById(entityConfig);
        }

        // 更新关联表中的数据
        long entityCodeCount = entityRelationMapper.countByEntityCode(entityCode);
        if (entityCodeCount > 0) {
            if (StrUtil.isEmpty(organizationId)) {
                DigitalTwinEntityRelation entityRelation = new DigitalTwinEntityRelation();
                entityRelation.setEntityId(entity.getId()).setEntityCode(entityCode).setEntityName(entityName).setEntityCodeWhere(preEntityCode);
                entityRelationMapper.updateByCode(entityRelation);
            } else if (entity.getEntityType() != 3) {
                // 删除原有关联数据
                DateTime dateTime = DateUtil.date();
                entityRelationMapper.deleteByEntityAbilityCode(preEntityCode, preAbilityCode);
                String[] organizationIds = organizationId.split(",");
                for (String id : organizationIds) {
                    DigitalTwinEntityRelation entityRelation = new DigitalTwinEntityRelation();
                    entityRelation.setId(idWorker.nextId() + "")
                            .setEntityId(entityId)
                            .setEntityCode(entityCode)
                            .setEntityName(entityName)
                            .setEntityType(entity.getEntityType())
                            .setTwinCode(entity.getTwinCode())
                            .setTwinId(entity.getTwinId())
                            .setTwinName(entity.getTwinName())
                            .setManageCenterFlag(0)
                            .setAbilityCode(preAbilityCode)
                            .setOrganizationId(id)
                            .setCreateTime(dateTime)
                            .setUserId(userId)
                            .setUpdateTime(dateTime);
                    entityRelationMapper.save(entityRelation);
                }
            }
        }

        List<DigitalTwinEntityAlias> aliasList = aliasMapper.getEntityAliasList(entityId);
        if (CollUtil.isNotEmpty(aliasList)) {
            aliasMapper.updateEntityName(entityName, entityId);
        }
        dataSet.addRow(buildResult(true, "修改成功！！"));
        return dataSet;
    }

    private KVCollection buildResult(final boolean status, final String msg) {
        final KVCollection result = new KVCollection();
        result.put("status", new BasicBoolean(status));
        result.put("message", new BasicString(msg));
        return result;
    }

    @KLServiceDefinition(code = "listAllTools", name = "查询工具列表(含内置工具)", category = CategoryType.MCP, description = "查询工具列表(含内置工具)")
    @KLServiceResult(code = "result", name = "result", description = "true", dataType = "JSON_ARRAY")
    public JSONArray listAllTools(
            @KLServiceParameter(code = "entityCode", name = "entityCode", dataType = "STRING", extraInfos = {"isRequired: true"}) String entityCode,
            @KLServiceParameter(code = "otherMcpArr", name = "otherMcpArr", dataType = "JSON_ARRAY", extraInfos = {"isRequired: false"}) List<JSONObject> otherMcpArr
    ) {
        JSONArray resultArr = new JSONArray();
        // 内置工具
        List<JSONObject> tools = new ArrayList<>();
        List<AiToolsDefinition> builtinTools = new ArrayList<>(InternalAiToolsManager.getInstance().values());
        List<AiToolsServiceDefinition> services = new ArrayList<>(builtinTools.stream()
                .flatMap(aiToolsDefinition -> aiToolsDefinition.getAiToolsServices().stream())
                .toList());
        List<AiToolsServiceDefinition> list = new ArrayList<>(services.stream().filter(e -> (e.getVisibleFlag() == null) || e.getVisibleFlag()).toList());
        for (ServiceDefinition serviceDefinition : list) {
            McpSchema.Tool tool = new McpSchema.Tool(serviceDefinition.getCode(), serviceDefinition.getDescription(), parseJsonSchema(serviceDefinition));
            JSONObject toolObj = new JSONObject();
            toolObj.put("code", tool.name());
            toolObj.put("description", tool.description());
            try {
                String s = objectMapper.writeValueAsString(tool.inputSchema());
                toolObj.put("inputSchema", new JSONObject(s));
            } catch (JsonProcessingException e) {
                throw new RuntimeException(e);
            }
            tools.add(toolObj);
        }
        JSONObject internalObj = new JSONObject();
        internalObj.put("code", "internalTools");
        internalObj.put("tools", tools);
        internalObj.put("description", "");
        resultArr.put(internalObj);
        // js服务工具
        //McpSchema.ListToolsResult listToolsResult = this.listTools(entityCode, null);
        McpSchema.ListToolsResult listToolsResult = this.listUserDefTools(entityCode, null);

        List<JSONObject> jsTools = new ArrayList<>();
        if (listToolsResult.tools() != null) {
            for (McpSchema.Tool tool : listToolsResult.tools()) {
                JSONObject toolObj = new JSONObject();
                toolObj.put("code", tool.name());
                toolObj.put("description", tool.description());
                try {
                    String s = objectMapper.writeValueAsString(tool.inputSchema());
                    toolObj.put("inputSchema", new JSONObject(s));
                } catch (JsonProcessingException e) {
                    throw new RuntimeException(e);
                }
                jsTools.add(toolObj);
            }
        }
        JSONObject jsObj = new JSONObject();
        jsObj.put("code", "jsTools");
        jsObj.put("tools", jsTools);
        jsObj.put("description", "");
        resultArr.put(jsObj);
        return resultArr;
    }

    @KLServiceDefinition(code = "listTools", name = "查询工具列表", description = "查询工具列表", category = CategoryType.MCP)
    @KLServiceResult(code = "result", name = "result", description = "true", dataType = "LIST_TOOLS_RESULT")
    @Override
    public McpSchema.ListToolsResult listTools(
            @KLServiceParameter(code = "entityCode", name = "entityCode", dataType = "STRING", extraInfos = {"isRequired: true"}) String entityCode,
            @KLServiceParameter(code = "userId", name = "userId", dataType = "STRING") String userId
    ) {
        Map<String, ServiceDefinition> serviceDefMap = this.getServiceDefinitionMap();
        List<McpSchema.Tool> tools = new ArrayList<>();
        for (ServiceDefinition serviceDefinition : serviceDefMap.values()) {
            Map<String, Object> extraInfos = serviceDefinition.getExtraInfos();
            Object isExternalMcp = null;
            if (extraInfos != null) {
                isExternalMcp = extraInfos.get(ExtraInfos.EXTRA_INFO_ISEXTERNALMCP);
            }
            if (OriginType.UserDef.name().equals(serviceDefinition.getSourceType()) && (isExternalMcp != null && isExternalMcp.equals(true))) {
                McpSchema.Tool tool = new McpSchema.Tool(serviceDefinition.getCode(), serviceDefinition.getDescription(), parseJsonSchema(serviceDefinition));
                tools.add(tool);
            }
        }
        return new McpSchema.ListToolsResult(tools, null);
    }

    /**
     * 查询用户自定义服务
     * @param entityCode
     * @param userId
     * @return
     */
    public McpSchema.ListToolsResult listUserDefTools(String entityCode, String userId) {
        Map<String, ServiceDefinition> serviceDefMap = this.getServiceDefinitionMap();
        List<McpSchema.Tool> tools = new ArrayList<>();
        for (ServiceDefinition serviceDefinition : serviceDefMap.values()) {
            if (OriginType.UserDef.name().equals(serviceDefinition.getSourceType())) {
                McpSchema.Tool tool = new McpSchema.Tool(serviceDefinition.getCode(), serviceDefinition.getDescription(), parseJsonSchema(serviceDefinition));
                tools.add(tool);
            }
        }
        return new McpSchema.ListToolsResult(tools, null);
    }

    private McpSchema.JsonSchema parseJsonSchema(ServiceDefinition serviceDefinition) {
        String type = "object";
        Map<String, Object> properties = new HashMap<>();
        List<String> required = new ArrayList<>();
        serviceDefinition.getParameters().forEach(parameter -> {
            Map<String, Object> obj = new HashMap<>();

            obj.put("type", parameter.getDataType());
            obj.put("description", parameter.getDescription());
            properties.put(parameter.getCode(), obj);
            //必填参数
            if (parameter.isRequired()) {
                required.add(parameter.getCode());
            }
        });

        Boolean additionalProperties = false;
        return new McpSchema.JsonSchema(type, properties, required, additionalProperties);
    }

    @KLServiceDefinition(code = "executeTool", name = "执行工具", description = "执行工具", category = CategoryType.MCP)
    @KLServiceResult(code = "result", name = "工具执行结果", description = "工具执行结果", dataType = "CALL_TOOL_RESULT")
    @Override
    public McpSchema.CallToolResult executeTool(
            @KLServiceParameter(code = "entityCode", name = "entityCode", dataType = "STRING", extraInfos = {"isRequired: true"}) String entityCode,
            @KLServiceParameter(code = "toolCode", name = "toolCode", dataType = "STRING", extraInfos = {"isRequired: true"}) String toolCode,
            @KLServiceParameter(code = "params", name = "params", dataType = "MAP") Map<String, Object> params
    ) throws Exception {
        KVCollection kvCollection = new KVCollection();
        for (String key : params.keySet()) {
            Object o = params.get(key);
            if (o instanceof Long) {
                kvCollection.setLongValue(key, o);
            } else if (o instanceof Integer) {
                kvCollection.setIntegerValue(key, o);
            } else if (o instanceof Double) {
                kvCollection.setNumberValue(key, o);
            } else if (o instanceof Boolean) {
                kvCollection.setBooleanValue(key, o);
            } else {
                kvCollection.setStringValue(key, o);
            }
        }
        Object result = this.executeService(toolCode, kvCollection);
        return new McpSchema.CallToolResult(JSON.toJSONString(result), false);
    }

    private static Class<? extends DigitalTwin> getSkeletonClass(TwinningDefinition document) throws ClassNotFoundException {

        if (null == document || null == document.getSkeleton()) {

            return null;
        }

        ClassLoader classLoader = document.getClassLoader();
        if (null == classLoader) {

            classLoader = DigitalTwin.class.getClassLoader();
        }

        return Class.forName(document.getSkeleton(), true, classLoader).asSubclass(DigitalTwin.class);
    }

    public static DigitalTwin fromDocument(final TwinningDefinition document) throws Exception {
        if (null == document) {
            throw new StatusCodeException(StatusCode.E_BAD_REQUEST, "Cannot create DigitalTwin due to Document is NULL");
        }

        EntityUtilities.validateEntityName(document.getCode());

        String templateName = document.getParentId();

        DigitalTwin entity = createDigitalTwinInstance(document);
        if (entity == null) {
            throw new StatusCodeException(StatusCode.E_BAD_REQUEST, "Cannot create DigitalTwin due to skeleton of template [" + templateName + "] not exists.");
        }
        entity.setIconUrl(document.getIconUrl());
        entity.setId(document.getId());
        entity.setCode(document.getCode());
        entity.setName(document.getName());
        entity.setDescription(document.getDescription());
        entity.setPropertyDefinitionMap(document.getProperties());
        entity.setPropertyBindingDefinitionMap(document.getPropertyBindings());
        entity.setServiceDefinitionMap(document.getServices());
        entity.setServiceImplementationDefinitionMap(document.getServiceImplementations());
        entity.setTwinningDefinition(document);
        entity.setTemplateName(document.getParentId());
        entity.setSubscriptionDefinitionMap(document.getSubscriptions());
        entity.setConfigurationTableDefinitionMap(document.getConfigurationTables());
        // 事件定义
        entity.option(DigitalTwinOption.EVENT_DEFINITION_MAP, entity.setEventDefinitionMap(document.getEvents()));

        entity.setHostAddress(LOCAL_HOST_IPV4);

        return entity;
    }

    private void setConfigurationTableDefinitionMap(List<ConfigurationTableDefinition> configurationTables) {
        if (null == configurationTables || configurationTables.isEmpty()) {
            return;
        }

        this.configurationTableDefinitionMap = configurationTables.stream().collect(Collectors.toMap(ConfigurationTableDefinition::getCode, p -> p));
    }

    private void setConfigurationTableDefinitionMap(Map<String, ConfigurationTableDefinition> configurationTableDefinitionMap) {
        this.configurationTableDefinitionMap = configurationTableDefinitionMap;
    }

    /**
     * 设置事件定义
     *
     * @param eventDefinitions
     * @return
     */
    public Map<String, EventDefinition> setEventDefinitionMap(List<EventDefinition> eventDefinitions) {
        if (CollUtil.isEmpty(eventDefinitions)) {
            log.warn("EventDefinitions is blank. Not set eventDefinitionMap property.");
            return null;
        }
        Map<String, EventDefinition> eventDefinitionMap = new HashMap<>();
        for (EventDefinition eventDefinition : eventDefinitions) {
            String code = eventDefinition.getCode();
            eventDefinitionMap.put(code, eventDefinition);
        }
        return eventDefinitionMap;
    }

    public static boolean isInnerProperty(String name) {
        return innerProperties.contains(name);
    }

    public static DataSet getRelationEntityCode(String sourceTwinCode, List<String> relationCodes, String targetTwinCode, Boolean recursive, Boolean includeDeleted, DigitalTwin digitalTwin) throws Exception {
        try {
            DataSet dataSet = new DataSet();
            dataSet.setSchema(new DataSchemaDefinition(Lists.newArrayList(
                    new FieldDefinition("relationCode", "relationCode", "relationCode", DataType.STRING),
                    new FieldDefinition("relationName", "relationName", "relationName", DataType.STRING),
                    new FieldDefinition("abilityCode", "abilityCode", "abilityCode", DataType.STRING),
                    new FieldDefinition("twinCode", "twinCode", "twinCode", DataType.STRING),
                    new FieldDefinition("twinId", "twinId", "twinId", DataType.STRING),
                    new FieldDefinition("entityCode", "entityCode", "entityCode", DataType.STRING),
                    new FieldDefinition("entityName", "entityName", "entityName", DataType.STRING),
                    new FieldDefinition("relationTwinCode", "relationTwinCode", "relationTwinCode", DataType.STRING),
                    new FieldDefinition("relationTwinId", "relationTwinId", "relationTwinId", DataType.STRING),
                    new FieldDefinition("relationEntities", "relationEntities", "relationEntities", DataType.ARRAY))));

            Stopwatch stopwatch = Stopwatch.createStarted();
            String preEntityCode = ThreadLocalUtil.getEntityCode();
            KVCollectionList kvCollections = new KVCollectionList();
            List<AssociationEntity> associationEntities = igniteCacheAble.getHashValue(Constant.RELATION_ENTITY_PRE + sourceTwinCode, preEntityCode);
            if (null != associationEntities) {
                // 兼容老数据
                DigitalTwinEntity parentOrgEntity = digitalTwinEntityMapper.queryEntityByCode(ThreadLocalUtil.getEntityCode());
                // 设置实体与组织关系
                if (digitalTwin != null) {
                    if (parentOrgEntity != null && StrUtil.isNotEmpty(parentOrgEntity.getOrganizationId())) {
                        DigitalTwin orgDigitalTwin;
                        if (StringUtils.equals(Constant.ORGANIZATION, digitalTwin.getCode())) {
                            orgDigitalTwin = digitalTwin;
                        } else {
                            orgDigitalTwin = DigitalTwinManager.getInstance().getEntity(Constant.ORGANIZATION);
                        }
                        String[] orgIds = parentOrgEntity.getOrganizationId().split(",");
                        for (String orgId : orgIds) {
                            if (StrUtil.isBlank(orgId)) {
                                continue;
                            }
                            DigitalTwinEntity pOrgEntity = digitalTwinEntityMapper.selectById(orgId);
                            if (pOrgEntity == null) {
                                log.error("getRelationEntityCode[{}]组织实体不存在", orgId);
                                continue;
                            }
                            // 判断 REF_entity_belong_org 关系中是否存在 pOrgEntity.getEntityCode() 组织实体
                            boolean isExistEntityCode = isExistEntityCode(Constant.REF_entity_belong_org, associationEntities, pOrgEntity.getEntityCode());
                            if (!isExistEntityCode) {
                                log.info("getRelationEntityCode REF_entity_belong_org  digitalTwin={}, param={}", digitalTwin.getCode(), Constant.ORGANIZATION + ", " + pOrgEntity.getEntityCode());
                                digitalTwin.setRelationEntityCode(Constant.REF_entity_belong_org, Constant.ORGANIZATION, pOrgEntity.getEntityCode());
                            }
                            List<AssociationEntity> orgAssociationEntities = igniteCacheAble.getHashValue(Constant.RELATION_ENTITY_PRE + Constant.ORGANIZATION, pOrgEntity.getEntityCode());
                            // 判断 REF_org_include_entity 关系中是否存在 preEntityCode 元素实体
                            boolean isExistOrgEntityCode = isExistEntityCode(Constant.REF_org_include_entity, orgAssociationEntities, preEntityCode);
                            if (!isExistOrgEntityCode) {
                                //设置上级组织与新建实体的包含关系
                                LocalStoreInfo newStoreInfo = LocalStoreInfo.builder()
                                        .abilityCode(ThreadLocalUtil.getAbilityCode())
                                        .twinCode(Constant.ORGANIZATION)
                                        .entityCode(pOrgEntity.getEntityCode())
                                        .entityDataId(pOrgEntity.getEntityCode())
                                        .build();
                                try (DigitalEntityReserver ignored = new DigitalEntityReserver(newStoreInfo)) {
                                    // 设置当前本体实体关联本体实体code
                                    log.info("getRelationEntityCode REF_org_include_entity  digitalTwin={}, param={}", orgDigitalTwin.getCode(), digitalTwin.getCode() + ", " + preEntityCode);
                                    orgDigitalTwin.setRelationEntityCode(Constant.REF_org_include_entity, digitalTwin.getCode(), preEntityCode);
                                }
                            }
                        }
                        // 再获取一次
                        associationEntities = igniteCacheAble.getHashValue(Constant.RELATION_ENTITY_PRE + sourceTwinCode, preEntityCode);
                    }
                }
                log.info("getRelationEntityCode[{}] cost {} ms", sourceTwinCode, stopwatch.elapsed(TimeUnit.MILLISECONDS)); // 获取经过的毫秒数

                associationEntities.stream().filter(entityRelation -> {
                    if (CollUtil.isNotEmpty(relationCodes)) {
                        return relationCodes.contains(entityRelation.getRelationCode());
                    }
                    return true;
                }).forEach(entityRelation -> buildAssociationKvCollection(entityRelation, kvCollections, targetTwinCode, recursive, includeDeleted, stopwatch));
                dataSet.setData(kvCollections);
            }
            log.info("getRelationEntityCode[{}]-finish cost {} ms", sourceTwinCode, stopwatch.elapsed(TimeUnit.MILLISECONDS)); // 获取经过的毫秒数
            return dataSet;
        } catch (Exception e) {
            log.error("Set twin relationship error !", e);

            throw StatusCodeException.error(StatusCode.E_BAD_REQUEST, String.format("Set twin relationship error. Error reason is [%s]", e.getMessage()));
        }
    }

    /**
     * 判断关系中是否存在某个实体
     *
     * @param associationEntities
     * @param entityCode
     * @return
     */
    private static boolean isExistEntityCode(String relationCode, List<AssociationEntity> associationEntities, String entityCode) {
        boolean isExistEntityCode = false;
        if (associationEntities == null) {
            return isExistEntityCode;
        }
        for (AssociationEntity associationEntity : associationEntities) {
            if (relationCode.equals(associationEntity.getRelationCode())) {
                for (AssociationEntity.RelatedEntity relatedEntity : associationEntity.getRelatedEntities()) {
                    if (entityCode.equals(relatedEntity.getRelationEntityCode())) {
                        isExistEntityCode = true;
                        break;
                    }
                }
            }
        }
        return isExistEntityCode;
    }

    private static void buildAssociationKvCollection(AssociationEntity associationEntity, KVCollectionList kvCollections, String targetTwinCode, Boolean recursive, Boolean includeDeleted, Stopwatch stopwatch) {

        if (targetTwinCode == null || targetTwinCode.isEmpty()) {
            targetTwinCode = associationEntity.getRelationTwinCode();
        }
        if (recursive == null) {
            recursive = false;
        }
        if (includeDeleted == null) {
            includeDeleted = false;
        }
        log.info("buildAssociationKvCollection targetTwinCode={}, recursive={}, includeDeleted={}", targetTwinCode, recursive, includeDeleted);
        List<AssociationEntity.RelatedEntity> filterEntityList = new ArrayList<>();
        // 过滤出目标本体
        for (AssociationEntity.RelatedEntity relatedEntity : associationEntity.getRelatedEntities()) {
            String twinCode = null;
            DigitalTwinEntity entity = digitalTwinEntityMapper.queryEntityByCode(relatedEntity.getRelationEntityCode());
            if (entity != null) {
                twinCode = entity.getTwinCode();
                relatedEntity.setRelationEntityId(entity.getId());
                relatedEntity.setRelationTwinId(entity.getTwinId());
            } else {
                BuilderTwinning builderTwinning = builderTwinningMapper.selectById(relatedEntity.getRelationTwinId());
                if (builderTwinning != null) {
                    twinCode = builderTwinning.getCode();
                }
            }
            if (StrUtil.isEmpty(twinCode)) {
                continue;
            }
            relatedEntity.setRelationTwinCode(twinCode);
            if (targetTwinCode.equals(twinCode)) {
                filterEntityList.add(relatedEntity);
            }
        }
        log.info("getRelationEntityCode[{}]-1 cost {} ms", associationEntity.getRelationCode(), stopwatch.elapsed(TimeUnit.MILLISECONDS)); // 获取经过的毫秒数
        if (!filterEntityList.isEmpty()) {
            if (recursive) {
                try {
                    // 过滤出目标本体的所有关联本体
                    findRelatedLineagesTwinEntity(associationEntity.getRelatedEntities(), filterEntityList, targetTwinCode, includeDeleted);
                } catch (Exception e) {
                    log.error("findRelatedLineagesTwinEntity error !", e);
                    throw StatusCodeException.error(StatusCode.E_BAD_REQUEST, String.format("findRelatedLineagesTwinEntity error [%s]", e.getMessage()));
                }
            }
        }
        log.info("getRelationEntityCode[{}]-2 cost {} ms", associationEntity.getRelationCode(), stopwatch.elapsed(TimeUnit.MILLISECONDS)); // 获取经过的毫秒数
        log.info("filterEntityList: {}", JSONUtil.toJsonStr(filterEntityList));
        KVCollection kvCollection = new KVCollection();
        kvCollection.put("relationCode", new BasicString(associationEntity.getRelationCode()));
        kvCollection.put("relationName", new BasicString(associationEntity.getRelationName()));
        kvCollection.put("abilityCode", new BasicString(associationEntity.getAbilityCode()));
        kvCollection.put("twinCode", new BasicString(associationEntity.getTwinCode()));
        kvCollection.put("twinId", new BasicString(associationEntity.getTwinId()));
        kvCollection.put("entityCode", new BasicString(associationEntity.getEntityCode()));
        kvCollection.put("relationAbilityCode", new BasicString(associationEntity.getRelationAbilityCode()));
        kvCollection.put("relationTwinCode", new BasicString(associationEntity.getRelationTwinCode()));
        kvCollection.put("linkType", new BasicString(associationEntity.getLinkType().name()));
        kvCollection.put("relationEntities", new BasicArray<>(!filterEntityList.isEmpty() ? filterEntityList : associationEntity.getRelatedEntities(), DataType.JSON));
        kvCollection.put("entityName", new BasicString(associationEntity.getEntityCode()));
        DigitalTwinEntity entity = digitalTwinEntityMapper.queryEntityByCode(associationEntity.getEntityCode());
        if (entity != null) {
            kvCollection.put("entityName", new BasicString(entity.getEntityName()));
        }

        kvCollections.add(kvCollection);
    }

    public static boolean isNextStep(String twinCode, String entityCode) {
        DigitalTwin digitalTwin = DigitalTwinManager.getInstance().getEntity(twinCode);
        if (null == digitalTwin) {
            log.error("没有当前本体 {}", twinCode);
            return false;
        }
        LocalStoreInfo newStoreInfo = LocalStoreInfo.builder()
                .abilityCode(ThreadLocalUtil.getAbilityCode())
                .twinCode(twinCode)
                .entityCode(entityCode)
                .entityDataId(entityCode)
                .build();
        try (DigitalEntityReserver ignored = new DigitalEntityReserver(newStoreInfo)) {
            DataSet dataSet = digitalTwin.getRelationEntityCode(null, twinCode, true, false);
            if (dataSet != null && dataSet.getRowCount() > 0) {
                IBasicType basicType = dataSet.getData().getFirstRow().get("relationEntities");
                if (basicType != null) {
                    List<AssociationEntity.RelatedEntity> relatedEntityList = (List<AssociationEntity.RelatedEntity>) basicType.getValue();
                    if (CollUtil.isNotEmpty(relatedEntityList)) {
                        return true;
                    }
                }
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return false;
    }

    public static void findRelatedLineagesTwinEntity(List<AssociationEntity.RelatedEntity> relatedEntities, List<AssociationEntity.RelatedEntity> filterEntityList, String parentTwinCode, Boolean includeDeleted) throws Exception {
        for (AssociationEntity.RelatedEntity relatedEntity : relatedEntities) {
            String twinCode = null;
            DigitalTwinEntity entity = digitalTwinEntityMapper.queryEntityByCode(relatedEntity.getRelationEntityCode());
            if (entity != null) {
                twinCode = entity.getTwinCode();
                relatedEntity.setRelationEntityId(entity.getId());
            } else {
                BuilderTwinning builderTwinning = builderTwinningMapper.selectById(relatedEntity.getRelationTwinId());
                if (builderTwinning != null) {
                    twinCode = builderTwinning.getCode();
                }
            }
            if (parentTwinCode.equals(twinCode)) {
                continue;
            }
            relatedEntity.setRelationTwinCode(twinCode);
            // 查询本体的血缘
            List<String> targetEntityLineages = getEntityReferences(twinCode, "lineages");
            // 判断血缘中是否包含上级本体
            if (CollUtil.isNotEmpty(targetEntityLineages) && targetEntityLineages.contains(parentTwinCode)) {
                // 是否返回已删除实体 默认false
                if (!includeDeleted && entity != null) {
                    filterEntityList.add(relatedEntity);
                } else if (includeDeleted) {
                    filterEntityList.add(relatedEntity);
                }
            }

        }
    }

    @Override
    public ModelType getModelType() {
        return ModelType.DigitalTwin;
    }

    @Override
    public void initializeEntity() throws Exception {
        initializeProperties();

        initializeHandlers();

        initializeSubscriptions();

        String twinCodeCacheKey = getTwinCodeCacheKey();
        Integer twinStatus = igniteCacheAble.getHashValue(twinCodeCacheKey, hostAddress);
        if (null == twinStatus) {
            // 目前没有根据本体状态进行处理的业务逻辑
            this.setStatus(DigitalTwinStatus.INITIALIZE.getCode());
            if (!"edge".equals(ymlPropConfig.getIgniteExecuteModel())) {
                igniteCacheAble.addHashValue(twinCodeCacheKey, hostAddress, DigitalTwinStatus.INITIALIZE.getCode());

                log.info("Add twin cache [twinCodeCacheKey={}] [ip={}] [twinStatus={}].",
                        twinCodeCacheKey, hostAddress, DigitalTwinStatus.INITIALIZE.getStatus());
            }
        } else {
            this.setStatus(twinStatus);
        }
    }

    public void startDigitalTwin() {
        /*
         * 缓存使用场景:
         *  1.本体跨节点调用;
         *  2.服务重启时恢复本体;
         *  3.热更新时查找本体所在节点;
         */
        String twinCodeCacheKey = getTwinCodeCacheKey();
        Integer twinStatus = igniteCacheAble.getHashValue(twinCodeCacheKey, hostAddress);
        if (DigitalTwinStatus.INITIALIZE.getCode().equals(twinStatus)) {
            this.setStatus(DigitalTwinStatus.START.getCode());
            igniteCacheAble.addHashValue(twinCodeCacheKey, hostAddress, DigitalTwinStatus.START.getCode());

            log.info("Add twin cache [twinCodeCacheKey={}] [ip={}] [twinStatus={}].",
                    twinCodeCacheKey, hostAddress, DigitalTwinStatus.START.getStatus());

            // 上线事件
            String status = "ONLINE";
            goOnlineAndGoOffline(status);
        } else {

            if ("edge".equals(ymlPropConfig.getIgniteExecuteModel())) {
                twinStatus = DigitalTwinStatus.INITIALIZE.getCode();
            }
            this.setStatus(twinStatus);
        }
    }

    public void stopDigitalTwin() {
        this.setStatus(DigitalTwinStatus.DISABLE.getCode());
        String twinCodeCacheKey = getTwinCodeCacheKey();
        if (!"edge".equals(ymlPropConfig.getIgniteExecuteModel())) {
            igniteCacheAble.addHashValue(twinCodeCacheKey, hostAddress, DigitalTwinStatus.DISABLE.getCode());
        }

        // 下线事件
        String status = "OFFLINE";
        goOnlineAndGoOffline(status);
    }

    public void goOnlineAndGoOffline(String status) {
        try {
            // 下线事件触发
            EventDefinition eventDefinition = getEventDefinition(Constant.DIGITAL_TWIN_ONLINE_OFFLINE_EVENT);
            if (eventDefinition == null) {
                return;
            }
            EventRouter eventRouter = EventRouter.getInstance();
            String cacheKey = eventRouter.getMatchTree().cacheKeyCreate(null, getCode(), Constant.DIGITAL_TWIN_ONLINE_OFFLINE_EVENT);
            Set<UUID> ips = eventRouter.getMatchTree().isEventSubscribe(cacheKey, null);
            if (CollUtil.isEmpty(ips)) {
                return;
            }
            DataSet dataSet = DataSetInstanceFactory.createDataSetFromDataSchema(DataSchemaDefinitionFactory.TWIN_ONLINE_AND_OFFLINE_EVENT);
            KVCollection result = new KVCollection();
            result.put("status", new BasicString(status));
            result.put("triggerTime", new BasicTimestamp(System.currentTimeMillis()));
            dataSet.addRow(result);
            fireEvent(Constant.DIGITAL_TWIN_ONLINE_OFFLINE_EVENT, null, dataSet);
        } catch (Exception e) {
            log.error("Stop digital twin event error", e);
        }
    }

    public void onLineDigitalTwin() {
        this.setStatus(DigitalTwinStatus.START.getCode());
    }

    public void offLineDigitalTwin() {
        this.setStatus(DigitalTwinStatus.DISABLE.getCode());

        String twinCodeCacheKey = getTwinCodeCacheKey();
        boolean removedTwinCodeCacheResult = igniteCacheAble.delKey(twinCodeCacheKey);

        log.warn("Remove Gateway execute service information for use. Key = [{}] hashKey = [{}] execute result = [{}]", twinCodeCacheKey, hostAddress, removedTwinCodeCacheResult);
    }

    @Override
    public void cleanupEntity() throws Exception {
        if (propName2AspectCollection != null && !propName2AspectCollection.isEmpty()) {
            for (BaseAspectModel aspectModel : propName2AspectCollection.values()) {
                aspectModel.cleanupEntity();
            }
        }

        if (null != subscriptionDefinitionMap && !subscriptionDefinitionMap.isEmpty()) {

            for (SubscriptionDefinition subscriptionDefinition : subscriptionDefinitionMap.values()) {

                if (subscriptionDefinition.isEnabled()) {
                    EventRouter.getInstance().cancelSubscribeByTopic(subscriptionDefinition.generateTopic(), this);
                }
            }
        }

        this.clear();
        cleanEventCache();
        this.aspectDefinitionMap = null;
        this.parentName = null;
        this.twinningDefinition = null;
        this.propertyDefinitionMap = null;
        this.propertyBindingDefinitionMap = null;
        this.serviceDefinitionMap = null;
        this.serviceImplementationDefinitionMap = null;
        this.propertyCollection = null;
        this.serviceHandlerCollection = null;
        this.scriptable = null;
        if (DigitalTwinStatus.DISABLE.getCode().equals(this.getStatus())) {
            // 销毁本体时，设置本体状态为DISABLE，这时要删除本体ip缓存;
            // 热更新激活本体时，不删除本体ip缓存
            igniteCacheAble.delKey(getTwinCodeCacheKey());
        }
        log.warn("Removed twin service cache [twinCode={}] completed.", getCode());
    }

    /**
     * 清楚所有事件ignite缓存
     */
    public void cleanEventCache() {
        EventRouter eventRouter = EventRouter.getInstance();
        if (subscriptionDefinitionMap != null) {
            subscriptionDefinitionMap.values().forEach(subDef -> {
                try {
                    String cacheKey = eventRouter.getMatchTree().cacheKeyCreate(null, subDef.getTrigger().getTriggerCode(), subDef.getEventCode());
                    eventRouter.getMatchTree().cleanSubscriber(subDef, cacheKey, this);
                } catch (Exception e) {
                    log.error("cleanEventCache error", e);
                }
            });
        }
    }

    public final void initializeHandlers() {
        try {
            Class<? extends DigitalTwin> clazz = getSkeletonClass(twinningDefinition);

            /* 1.initialize handler*/
            if (null != serviceHandlerCollection) {
                log.warn("DigitalTwin [{}] [{}] handler already initialized.", getCode(), serviceHandlerCollection.size());
            } else {
                serviceHandlerCollection = initializeHandlers(this, clazz, serviceImplementationDefinitionMap);
            }

        } catch (Exception ex) {
            log.error("DigitalTwin [{}] initialize failed.", getCode(), ex);

            throw new RuntimeException(String.format("DigitalTwin [%s] initialize failed.", getCode()));
        }
    }

     protected void initializeSubscriptions() {

        Set<String> subscribedTopics = new HashSet<>();
        try {
            Class<? extends DigitalTwin> clazz = getSkeletonClass(twinningDefinition);
            if (null != eventHandlerCollection) {
                log.warn("DigitalTwin [{}] [{}] event handler already initialized.", getCode(), eventHandlerCollection.size());
                return;
            }

            eventHandlerCollection = new HashMap<>();
            if (CollUtil.isEmpty(subscriptionDefinitionMap)) {
                log.warn("DigitalTwin [{}] none event handler need initialize.", getCode());
                return;
            }

            subscriptionDefinitionMap.values().forEach(subscript -> {
                if (!subscript.isEnabled()) {
                    log.warn("DigitalTwin [{}]'s Subscription[{}] not enabled, initialize will be ignore.", getCode(), subscript.getCode());
                    return;
                }

                try {
                    EventRouter eventRouter = EventRouter.getInstance();

                    IServiceHandler eventHandler = createEventHandler(subscript, null, clazz, objectMapper);
                    SubscriptionDefinition.Trigger trigger = subscript.getTrigger();

                    String topic = eventRouter.generateTopic(trigger.getTriggerCode(), subscript.getEventCode());

                    //在一个本体中，一个订阅者对应一个处理器
                    eventHandlerCollection.put(subscript.getCode(), eventHandler);

                    //在一个本体中，一个事件可能对应多个订阅者
                    List<SubscriptionDefinition> subscriptionDefinitions = eventCodeSubscriptionsCollection.computeIfAbsent(subscript.getTrigger().getTriggerCode() + "#" + subscript.getEventCode(), k -> Lists.newArrayList());
                    subscriptionDefinitions.add(subscript);

                    // 缓存订阅者
                    String cacheKey = eventRouter.getMatchTree().cacheKeyCreate(null, trigger.getTriggerCode(), subscript.getEventCode());
                    eventRouter.getMatchTree().cacheSubscribe(cacheKey, subscript, this);

                    //以本体维度订阅topic,本体收到消息后再分发到各个订阅实体上
                    if (subscribedTopics.add(topic)) {
                        eventRouter.subscribe(topic, this);
                    }
                } catch (Exception e) {
                    log.error("Can't create event handler for DigitalTwin [{}] [errorMsg={}]", getCode(), e.getMessage());

                    throw CommonException.error(String.format("Can't create event handler for DigitalTwin [%s] [errorMsg=%s] ", getCode(), e.getMessage()));
                }
            });
        } catch (Throwable ex) {
            log.error("DigitalTwin [{}] initialize failed.", getCode(), ex);

//            throw new RuntimeException(ex);
            throw new RuntimeException(String.format("DigitalTwin [%s] initialize failed.", getCode()));
        }
    }

    private IServiceHandler getEventHandler(String topic) {
        return eventHandlerCollection.get(topic);
    }

    /**
     * Get the template name of the thing
     *
     * @return template name
     */
    public String getTemplateName() {
        return this.parentName;
    }

    private void setTemplateName(String value) {
        this.parentName = value;
    }

    //    @KLServiceDefinition(name = "GetTemplate", description = "Get template name of the thing")
//    @KLServiceResult(name = "result", description = "template", dataType = "STRING")
    public String getTemplate() {
        return this.parentName;
    }

    /**
     * Get the property value by property name.
     *
     * @param propertyName property name
     * @return The value of the property
     * @throws Exception when the given propertyName is not exists
     */
    public IBasicType getPropertyValue(String propertyName, String aspectPropName) throws Exception {

        return getProperty(propertyName).getTimeValue(aspectPropName).getValue();
    }

    /**
     * Set the property value to a property
     * Attention: the setting will be ignored if the thing is not in the running status
     *
     * @param propertyName  property name to be set
     * @param propertyValue property value to be set
     * @throws Exception when the give propertyName is not exists or propertyValue is invalid
     *                   or it is  a readonly property.
     */
    public void setPropertyValue(String propertyName, String aspectPropName, IBasicType propertyValue) throws Exception {
        setPropertyValue(propertyName, aspectPropName, propertyValue, System.currentTimeMillis());
    }

    /**
     * Set the property value to a property
     * Attention: the setting will be ignored if the thing is not in the running status
     *
     * @param propertyName  property name to be set
     * @param propertyValue property value to be set
     * @param utcMillis     timestamp of property value
     * @throws Exception when the give propertyName is not exists or propertyValue is invalid
     *                   or it is  a readonly property.
     */
    public void setPropertyValue(String propertyName, String aspectPropName, IBasicType propertyValue, long utcMillis) throws Exception {
        DigitalTwinProperty property = getProperties().get(propertyName);

        if (property == null) {
            throw new StatusCodeException(StatusCode.E_NOT_FOUND, String.format("Property [%s] not found in [%s]", propertyName, getCode()));
        }

        if (propertyValue == null || propertyValue.getValue() == null) {
            throw new StatusCodeException(StatusCode.E_BAD_REQUEST, String.format("Property [%s] in [%s] can not set to null", propertyName, getCode()));
        }

        if (AspectType.DATA_TABLE.getName().equals(property.getAspectModel().getCategory())) {
            log.error("The property [{}] is a data table, unusable setPropertyValue", aspectPropName);
            throw new StatusCodeException(StatusCode.E_SERVICE_UNAVAILABLE, String.format("The property [%s] is a data table, unusable setPropertyValue", propertyName));
        }

        TimeValue oldValue = property.getTimeValue(aspectPropName);
        internalSetProperty(property, aspectPropName, propertyValue, utcMillis);

        String allMember = propertyName + "#ALL";
        String memberCode = propertyName + "#" + aspectPropName;
        String eventCode = Constant.DIGITAL_TWIN_PROPERTY_CHANGE_EVENT;
        // 判断值类型，原来可能没有值
        if (null != oldValue.getValue() && oldValue.getValue().getDataType() == propertyValue.getDataType()) {
            // 判断值是否相等
            if (!oldValue.getValue().equals(propertyValue)) {
                // 触发属性值改变事件
                propertyChangeEvent(oldValue, propertyValue, eventCode, memberCode, memberCode, allMember);
            }
        }

        // 属性更新事件触发
        eventCode = Constant.DIGITAL_TWIN_PROPERTY_UPDATE_EVENT;
        propertyChangeEvent(oldValue, propertyValue, eventCode, memberCode, memberCode, allMember);
        // 任意属性值改变事件
        eventCode = Constant.DIGITAL_TWIN_ANY_PROPERTY_EVENT;
        propertyChangeEvent(oldValue, propertyValue, eventCode, memberCode, null);
        //字段类型
        String dataType = propertyValue.getDataType().name();
        /**
         * 更新图数据库实体
         */
        if (!DataType.JSON.name().equals(dataType)) {
            if (ymlPropConfig.getNebulaEnabled()) {
                LambdaQueryWrapper<DigitalTwinEntity> qw = new LambdaQueryWrapper<>();
                DigitalTwinEntity entity = digitalTwinEntityMapper.selectOne(qw);
                // 对齐逻辑 ：只有已审核实体才更新图库
                if(entity.getAudit() == null || entity.getAudit() == 2){
                    List<TwinEntityPropertyDto> propertyList = Lists.newArrayList(
                            TwinEntityPropertyDto.builder()
                                    .propertyCode(propertyName + "·" + aspectPropName)
                                    .propertyDataType(DataType.toNebulaDataType(dataType))
                                    .propertyValue(propertyValue.getStringValue())
                                    .build()
                    );
                    updateTwinEntityIntoGraph(ThreadLocalUtil.getEntityCode(), propertyList);
                }
            }
        }

        /**
         * 更新向量库中实体
         */
        digitalTwinSkeletonService.updateEntityToVectorDB(ThreadLocalUtil.getEntityCode());

    }

    /**
     * 属性改变事件触发
     *
     * @param oldValue
     * @param propertyValue
     */
    private void propertyChangeEvent(TimeValue oldValue, IBasicType propertyValue, String eventCode, String memberCode, String... targetMemberCode) {
        try {
            EventDefinition eventDefinition = getEventDefinition(eventCode);
            if (eventDefinition == null) {
                return;
            }
            EventRouter eventRouter = EventRouter.getInstance();
            String cacheKey = eventRouter.getMatchTree().cacheKeyCreate(null, getCode(), eventCode);

            if (null == targetMemberCode || targetMemberCode.length == 0) {
                sendPropEvent(oldValue, propertyValue, eventCode, memberCode, null, eventRouter, cacheKey);
            } else {
                for (String member : targetMemberCode) {
                    sendPropEvent(oldValue, propertyValue, eventCode, memberCode, member, eventRouter, cacheKey);
                }

            }
        } catch (Exception e) {
            log.error("propertyChangeEvent error: {}", e.getMessage());
        }
    }

    private void sendPropEvent(TimeValue oldValue, IBasicType propertyValue, String eventCode, String memberCode, String targetMemberCOde, EventRouter eventRouter, String cacheKey) throws Exception {
        Set<UUID> ips = eventRouter.getMatchTree().isEventSubscribe(cacheKey, targetMemberCOde);
        if (CollUtil.isEmpty(ips)) {
            return;
        }
        log.info("propertyChangeEvent cacheKey: {},  memberCode: {}", cacheKey, memberCode);
        DataSet dataSet = DataSetInstanceFactory.createDataSetFromDataSchema(DataSchemaDefinitionFactory.PROPERTY_CHANGE_EVENT);
        KVCollection result = new KVCollection();
        result.put("propertyCode", new BasicString(memberCode));
        if (null != oldValue.getValue()) {
            result.put("oldValue", BasicVariant.convertFromObject(oldValue.getValue()));
        } else {
            result.put("oldValue", null);
        }
        result.put("newValue", BasicVariant.convertFromObject(propertyValue));
        // 属性更新事件添加时间戳
        if (Constant.DIGITAL_TWIN_PROPERTY_UPDATE_EVENT.equals(eventCode)) {
            dataSet.getSchema().addFieldDefinition(new FieldDefinition("timestamp", "变化时间", DataType.TIMESTAMP));
            result.put("timestamp", new BasicTimestamp(Instant.now().toEpochMilli()));
        }
        dataSet.addRow(result);
        fireEvent(eventCode, null, dataSet);
        log.info("propertyChangeEvent {} success", memberCode);
    }

    public Map<String, DigitalTwinProperty> getProperties() {
        if (null == propertyCollection) {
            return null;
        }

        return propertyCollection;
    }

    public DigitalTwinProperty internalGetProperty(String propertyName) {
        if (null == propertyCollection) {
            return null;
        }

        return propertyCollection.get(propertyName);
    }

    private DigitalTwinProperty getProperty(String propertyName) {
        return internalGetProperty(propertyName);
    }

    private Object getPropertyValue(String propName, String aspectPropName, DataType type) throws Exception {
        IBasicType stringPrimitive = getPropertyValue(propName, aspectPropName);

        if (stringPrimitive == null) {
            return null;
        }

        try {
            IBasicType<?, ?> basicValue = DataType.convertToPrimitive(stringPrimitive, type);

            return basicValue == null ? null : basicValue.getValue();
        } catch (Exception ex) {
            throw new StatusCodeException(StatusCode.E_DATA_CONVERT, String.format("%s: Get property [%s#%s#%s] error.", StatusCode.E_DATA_CONVERT.getMessage(), getCode(), propName, aspectPropName), ex);
        }
    }

    /**
     * Get the property definition list, include those defined in parent template.
     *
     * @return The collection of the property definitions
     */
    public Map<String, PropertyDefinition> getPropertyDefinitions() {
        return propertyDefinitionMap;
    }

    /**
     * Get the property's definition by property name, include the one defined in parent template.
     *
     * @param propertyName The property name
     * @return Definition of the property
     */
    public PropertyDefinition getPropertyDefinition(String propertyName) {
        DigitalTwinProperty digitalTwinProperty = propertyCollection.get(propertyName);

        if (null == digitalTwinProperty) {
            log.warn("本体: [{}], 属性: [{}] 未找到", getCode(), propertyName);

            return null;
        }

        return digitalTwinProperty.getPropertyDefinition();
    }

    /**
     * Whether the property name is exists, include the existence in parent template.
     *
     * @param propertyName The property name
     * @return true: exists; false: not exists
     */
    @Override
    public boolean hasProperty(String propertyName) {
        //如果是内置属性
        if (innerProperties.contains(propertyName)) {
            return true;
        }

        if (null == propertyCollection) {
            return false;
        }

        return propertyCollection.containsKey(propertyName);
    }

    /**
     * Get the property type of a property, and include the one in parent template.
     *
     * @param propertyName The property name
     * @return The type of the property.
     */
    @Override
    public DataType getPropertyType(String propertyName) {
        if (innerProperties.contains(propertyName)) {
            if ("code".equals(propertyName) || "name".equals(propertyName) ||
                    "description".equals(propertyName) || "parentName".equals(propertyName)) {
                return DataType.STRING;
            }

            if ("lineage".equals(propertyName) || "alias".equals(propertyName)) {
                return DataType.STRING_ARRAY;
            }
            if ("organizationTree".equals(propertyName)) {
                return DataType.ARRAY;
            }
        }

        if (null == propertyCollection) {
            return DataType.NOTHING;
        }

        DigitalTwinProperty prop = propertyCollection.get(propertyName);
        if (null != prop) {
            return DataType.lookup(prop.getPropertyDefinition().getDataType());
        }

        return DataType.NOTHING;
    }

    @Override
    public BaseAspectModel getAspect(String propertyName) throws Exception {
        if (null == propertyCollection) {
            return null;
        }

        DigitalTwinProperty prop = propertyCollection.get(propertyName);
        if (null == prop) {
            return null;
        }

        if (DataType.ASPECT != prop.getDataType()) {
            throw new Exception("Property[" + propertyName + "] in DigitalTwin[" + getCode() + "] is not a AspectModel.");
        }

        return prop.getAspectModel();
    }

    @Override
    public void setAspectValue(String propertyName, DataSet data) throws Exception {
        AspectModel aspectModel = getAspectModel(propertyName);

        if (null != aspectModel) {
            aspectModel.setPropertyValue(data);
        }
    }

    @Override
    public DataSet getAspectValue(String propertyName, String... aspectPropNames) throws Exception {

        AspectModel aspectModel = getAspectModel(propertyName);

        if (null != aspectModel) {
            return aspectModel.getPropertyValues(Sets.newHashSet(aspectPropNames));
        }

        return new DataSet();
    }

    private void rawSetPropertyByJSON(String propName, JSONObject values, JSONPropertyValueParser<JSONObject, String, DataType, Long, TimeValue> parser) throws Exception {
        if (values == null) {

            throw new StatusCodeException(StatusCode.E_BAD_REQUEST, "The parameter [values] is empty");
        }

        Iterator<String> aspectPropNames = values.keys();
        if (aspectPropNames == null || !aspectPropNames.hasNext()) {
            throw new StatusCodeException(StatusCode.E_BAD_REQUEST, "Parse [values] error, check the format please.");
        }

        AspectModel aspectModel = getAspectModel(propName);
        if (null == aspectModel) {

            throw new StatusCodeException(StatusCode.E_BAD_REQUEST, String.format("Property [%s] not founded in [%s]", propName, getCode()));
        }

        Map<String, PropertyDefinition> aspectPropDefMap = aspectModel.getPropertyDefinitions();

        long currentTime = System.currentTimeMillis();
        Map<String, TimeValue> localProperties = new HashMap<>();
        while (aspectPropNames.hasNext()) {
            String aspectPropName = aspectPropNames.next();
            PropertyDefinition aspectPropDef = aspectPropDefMap.get(aspectPropName);
            if (null == aspectPropDef) {

                log.warn("Aspect property [{}] not founded in {}[{}], set value will be ignore.", aspectPropName, getCode(), propName);
                continue;
            }

            if (aspectPropDef.getIsEntityKey()) {

                log.warn("Aspect property [{}] is entity data key in {}[{}], set value will be ignore.", aspectPropName, getCode(), propName);
                continue;
            }

            DataType dataType = DataType.lookup(aspectPropDef.getDataType());

            TimeValue timeValue = parser.apply(values, aspectPropName, dataType, currentTime);
            localProperties.put(aspectPropName, timeValue);
        }

        for (Map.Entry<String, TimeValue> entry : localProperties.entrySet()) {
            TimeValue timeValue = entry.getValue();

            setPropertyValue(propName, entry.getKey(), timeValue.getValue(), timeValue.getTimestamp());
        }

    }

    protected void internalSetProperty(DigitalTwinProperty property, String aspectPropName, IBasicType value, long utcMillis) throws Exception {
        PropertyDefinition definition = property.getPropertyDefinition();
        String propertyName = definition.getCode();
        if (log.isDebugEnabled()) {
            log.debug("Set property. {}#{} = {}", getCode(), propertyName,
                    value == null || value.getValue() == null ? "null" : value.getValue());
        }

        property.setTimeValue(aspectPropName, value, utcMillis);
    }

    public DataSet executeRelationTwinService(String relationTwinCode, String serviceCode, KVCollection params, String relationCode) throws Exception {
        DigitalTwin targetTwin = new DigitalTwin();
        targetTwin.setCode(relationTwinCode);

        try (DigitalEntityReserver reserver = new DigitalEntityReserver(targetTwin, relationCode, serviceCode, params)) {
            return (DataSet) digitalTwinManager.getEntity(getCode()).executeService(serviceCode, params);
        }
    }

    /**
     * 本体实体服务事件
     *
     * @param twinCode
     * @param serviceCode
     * @param params
     * @param result
     */
    public void twinEntityServiceEvent(String twinCode, String serviceCode, DataSet params, DataSet result) {
        try {
            // 本体实体关闭事件触发
            EventDefinition eventDefinition = getEventDefinition(Constant.DIGITAL_TWIN_ENTITY_SERVICE_EVENT);
            if (eventDefinition == null) {
                return;
            }
            EventRouter eventRouter = EventRouter.getInstance();
            String cacheKey = eventRouter.getMatchTree().cacheKeyCreate(null, getCode(), Constant.DIGITAL_TWIN_ENTITY_SERVICE_EVENT);
            Set<UUID> ips = eventRouter.getMatchTree().isEventSubscribe(cacheKey, null);
            if (CollUtil.isEmpty(ips)) {
                return;
            }
            DataSet dataSet = DataSetInstanceFactory.createDataSetFromDataSchema(DataSchemaDefinitionFactory.TWIN_ENTITY_SERVICE_EVENT);
            KVCollection resultMap = new KVCollection();
            resultMap.put("twinCode", new BasicString(twinCode));
            resultMap.put("serviceCode", new BasicString(serviceCode));
            resultMap.put("params", new BasicDataSet(params));
            resultMap.put("result", new BasicDataSet(result));
            dataSet.addRow(resultMap);
            fireEvent(Constant.DIGITAL_TWIN_ENTITY_SERVICE_EVENT, null, dataSet);
        } catch (Exception e) {
            log.error("twinEntityServiceEvent error", e);
        }
    }

    /**
     * Execute by name and parameters.
     *
     * @param serviceCode the name
     * @param params      parameter list
     * @return The result in <code>DataSet</code>
     * @throws Exception the given name not exist or thing is not in start status.
     */
    @Override
    public Object executeService(String serviceCode, KVCollection params) throws Exception {
        //check environment
        boolean intact = ParamsVerifyUtil.verifyIntact(serviceCode);
        if (!intact) {
            throw new StatusCodeException(StatusCode.E_BAD_REQUEST, "Execute environment is not intact[" + ThreadLocalUtil.print() + "]");
        }
        params = getKvCollection(serviceCode, params);

        IServiceHandler handler = serviceHandlerCollection.get(serviceCode);

        if (handler != null) {
            return handler.processService(this, params);
        }

        throw new StatusCodeException(StatusCode.E_NOT_IMPLEMENTED, "No handler defined for "
                + serviceCode + "] on thing [" + getCode() + "]");
    }

    protected KVCollection getKvCollection(String serviceCode, KVCollection params) throws StatusCodeException {
        ServiceDefinition serviceDefinition = getServiceDefinition(serviceCode);

        if (log.isDebugEnabled()) {
            StringBuilder sb = new StringBuilder();
            if (params != null) {

                Set<String> paramSet = params.keySet();
                for (String param : paramSet) {
                    sb.append(param).append("=").append(params.getStringValue(param)).append("; ");
                }
            }

            log.debug("[{}] Process start: {}({})", getCode(), serviceCode, params == null ? "NULL..." : sb.toString());
        }

        if (null == serviceDefinition) {
            throw new StatusCodeException(StatusCode.E_NOT_IMPLEMENTED,
                    "DigitalTwin [" + getCode() + "] does not implement [" + serviceCode + "]");
        }

        if (params == null) {
            params = new KVCollection();
        }

        for (FieldDefinition parameter : serviceDefinition.getParameters()) {
            if (!params.containsKey(parameter.getCode())) {
                IBasicType<?, ?> defaultValue = parameter.getDefaultValue();

                if (defaultValue != null) {
                    params.put(parameter.getCode(), defaultValue);
                }
            }
        }
        return params;
    }

    /**
     * Get the definition by name, include the one defined in parent template.
     *
     * @param serviceCode The name
     * @return Definition of the service
     */
    @Override
    public ServiceDefinition getServiceDefinition(String serviceCode) {
        if (null != serviceDefinitionMap) {
            return serviceDefinitionMap.get(serviceCode);
        }

        return null;
    }

    public IServiceHandler getServiceHandler(String serviceCode) {
        if (null == serviceHandlerCollection) {

            throw new RuntimeException("DigitalTwin[" + getCode() + "] handler not initialize.");
        }

        return serviceHandlerCollection.get(serviceCode);
    }

    @Override
    public IBasicType getPropertyValue(String propertyName) throws Exception {
        String entityCode = ThreadLocalUtil.getEntityCode();
        String baseInfoCacheKey = Constant.ENTITY_BASE_INFO_PRE + entityCode;

        if (null == igniteCacheAble.getHashEntries(baseInfoCacheKey)) {
            Map<String, Object> baseInfo = getBaseInfo(entityCode, twinningDefinition.getEntityReferences().getLineages());
            igniteCacheAble.put(Constant.ENTITY_BASE_INFO_PRE + entityCode, baseInfo);
        }

        if ("code".equals(propertyName)) {
            return new BasicString(igniteCacheAble.getHashValue(baseInfoCacheKey, "code"));
        } else if ("name".equals(propertyName)) {
            return new BasicString(igniteCacheAble.getHashValue(baseInfoCacheKey, "name"));
        } else if ("description".equals(propertyName)) {
            return new BasicString(igniteCacheAble.getHashValue(baseInfoCacheKey, "description"));
        } else if ("lineage".equals(propertyName)) {
            return new BasicArray(igniteCacheAble.getHashValue(baseInfoCacheKey, "lineage"), DataType.STRING_ARRAY);
        } else if ("organizationTree".equals(propertyName)) {
            DigitalTwinEntity digitalTwinEntity = digitalTwinEntityMapper.queryEntityByCode(entityCode);
            List<List<String>> organizationTree = getOrganizationTree(digitalTwinEntity.getId());
            igniteCacheAble.addHashValue(Constant.ENTITY_BASE_INFO_PRE + entityCode, "organizationTree", organizationTree);
            return new BasicArray(organizationTree, DataType.ARRAY);
        } else if ("parentName".equals(propertyName)) {
            return new BasicString(this.getName());
        } else if("parentCode".equals(propertyName)){
            return new BasicString(this.getCode());
        } else if ("alias".equals(propertyName)) {
            List<DigitalTwinEntityAlias> aliases = aliasMapper.listByCode(entityCode);
            if (null != aliases) {
                List<String> list = aliases.stream().map(DigitalTwinEntityAlias::getAlias).toList();
                igniteCacheAble.addHashValue(Constant.ENTITY_BASE_INFO_PRE + entityCode, "alias", list);
                return new BasicArray(list, DataType.STRING_ARRAY);
            }
            return new BasicArray(new ArrayList(), DataType.STRING_ARRAY);
        }
        log.error("属性[{}]不属于本体内置属性", propertyName);
        return null;
    }

    @Override
    public void setPropertyValue(String propertyName, IBasicType propertyValue) throws Exception {
        String entityCode = ThreadLocalUtil.getEntityCode();
        if (null == propertyValue) {
            log.error("给实体[{}]属性[{}]设置值不能为null", entityCode, propertyName);
            return;
        }
        String baseInfoCacheKey = Constant.ENTITY_BASE_INFO_PRE + entityCode;
        if (null == igniteCacheAble.getHashEntries(baseInfoCacheKey)) {
            Map<String, Object> baseInfo = getBaseInfo(entityCode, twinningDefinition.getEntityReferences().getLineages());
            igniteCacheAble.put(Constant.ENTITY_BASE_INFO_PRE + entityCode, baseInfo);
        }

        if (!"name".equals(propertyName) && !"description".equals(propertyName) && !"alias".equals(propertyName)) {
            log.error("本体内置属性[{}]不允许修改", propertyName);
            throw new StatusCodeException(StatusCode.E_BAD_REQUEST, "本体内置属性[" + propertyName + "]不允许修改");
        }
        if ("name".equals(propertyName)) {
            igniteCacheAble.addHashValue(baseInfoCacheKey, "name", propertyValue.getStringValue());

        }
        if ("description".equals(propertyName)) {
            igniteCacheAble.addHashValue(baseInfoCacheKey, "description", propertyValue.getStringValue());
        }
        if ("alias".equals(propertyName)) {
            if (propertyValue instanceof BasicArray<?> basicArray) {
                List<?> value = basicArray.getValue();

                if (value.isEmpty()) {
                    return;
                }

                igniteCacheAble.addHashValue(baseInfoCacheKey, "alias", value);
                List<DigitalTwinEntityAlias> dbAliases = aliasMapper.listByCode(entityCode);
                if (null != dbAliases && !dbAliases.isEmpty()) {
                    DigitalTwinEntityAlias alias = dbAliases.get(0);

                    // 删掉原来的数据
                    aliasMapper.deleteByEntityId(alias.getEntityId());
                    // 插入新的数据
                    for (Object o : value) {
                        DigitalTwinEntityAlias entityAlias = new DigitalTwinEntityAlias(idWorker.nextId() + "",
                                alias.getEntityId(), entityCode,
                                alias.getEntityName(), o.toString(), new Date(), new Date());
                        aliasMapper.save(entityAlias);
                    }
                    return;
                }

                DigitalTwinEntity dbEntity = digitalTwinEntityMapper.queryEntityByCode(entityCode);
                for (Object o : value) {
                    DigitalTwinEntityAlias entityAlias = new DigitalTwinEntityAlias(idWorker.nextId() + "",
                            dbEntity.getId(), entityCode,
                            dbEntity.getEntityName(), o.toString(), new Date(), new Date());
                    aliasMapper.save(entityAlias);
                }
            }
        }
    }

    public void setPropertyDefinitionMap(Map<String, PropertyDefinition> propertyDefinitionMap) {
        this.propertyDefinitionMap = propertyDefinitionMap;
    }

    public void setPropertyDefinitionMap(List<PropertyDefinition> propertyDefinitions) {
        if (null == propertyDefinitions || propertyDefinitions.isEmpty()) {
            return;
        }

        this.propertyDefinitionMap = propertyDefinitions.stream().collect(Collectors.toMap(PropertyDefinition::getCode, p -> p));
    }

    public void setPropertyBindingDefinitionMap(Map<String, PropertyBindingDefinition> propertyBindingDefinitionMap) {
        this.propertyBindingDefinitionMap = propertyBindingDefinitionMap;
    }

    public void setPropertyBindingDefinitionMap(List<PropertyBindingDefinition> bindingDocuments) {
        if (null == bindingDocuments || bindingDocuments.isEmpty()) {
            return;
        }

        this.propertyBindingDefinitionMap = bindingDocuments.stream().collect(Collectors.toMap(PropertyBindingDefinition::getCode, p -> p));
    }

    public void setServiceDefinitionMap(Map<String, ServiceDefinition> serviceDefinitionMap) {
        this.serviceDefinitionMap = serviceDefinitionMap;
    }

    public void setServiceDefinitionMap(List<ServiceDefinition> serviceDefinitions) {
        if (null == serviceDefinitions || serviceDefinitions.isEmpty()) {
            return;
        }

        this.serviceDefinitionMap = serviceDefinitions.stream().collect(Collectors.toMap(ServiceDefinition::getCode, p -> p));
    }

    public void setServiceImplementationDefinitionMap(Map<String, ServiceImplementationDefinition> serviceImplementationDefinitionMap) {
        this.serviceImplementationDefinitionMap = serviceImplementationDefinitionMap;
    }

    public void setServiceImplementationDefinitionMap(List<ServiceImplementationDefinition> serviceImplementationDefinitions) {
        if (null == serviceImplementationDefinitions || serviceImplementationDefinitions.isEmpty()) {
            return;
        }

        this.serviceImplementationDefinitionMap = serviceImplementationDefinitions.stream().collect(Collectors.toMap(ServiceImplementationDefinition::getCode, p -> p));
    }

    public void setSubscriptionDefinitionMap(List<SubscriptionDefinition> subscriptionDefinitions) {
        if (null == subscriptionDefinitions || subscriptionDefinitions.isEmpty()) {
            return;
        }

        this.subscriptionDefinitionMap = subscriptionDefinitions.stream().collect(Collectors.toMap(SubscriptionDefinition::getCode, s -> s));
    }

    public void setSubscriptionDefinitionMap(Map<String, SubscriptionDefinition> subscriptionDefinitionMap) {
        this.subscriptionDefinitionMap = subscriptionDefinitionMap;
    }

    protected void initializeProperties() {
        Map<String, PropertyDefinition> propertyDefinitions = getPropertyDefinitions();
        if (null == propertyDefinitions || propertyDefinitions.isEmpty()) {
            return;
        }

        propertyCollection = new LinkedHashMap<>(propertyDefinitions.size());
        propName2AspectCollection = new LinkedHashMap<>(propertyDefinitions.size());

        if (null != propertyBindingDefinitionMap && !propertyBindingDefinitionMap.isEmpty()) {
            propertyBindingDefinitionMap.forEach((propertyCode, bindingDocument) -> {
                try {
                    String id = null;
                    if (bindingDocument.getAspectId() != null) {
                        id = bindingDocument.getAspectId();
                    } else if (bindingDocument.getDataSchemaId() != null) {
                        id = bindingDocument.getDataSchemaId();
                    } else if (bindingDocument.getDataTableId() != null) {
                        id = bindingDocument.getDataTableId();
                    }

                    if (null == id) {
                        log.warn("本体[{}]属性中AspectId、DataSchemaId、DataTableId不存在", getCode());
                        return;
                    }
                    BaseModelDefinition aspectDefinition = getAspectDefinitionMap(id);
                    if (null == aspectDefinition) {
                        log.warn("无法找到本体[{}]属性[{}]绑定的模型定义", getCode(), id);
                        return;
                    }
                    if (bindingDocument.getDataTableId() != null) {
                        aspectDefinition.setCategory(AspectType.DATA_TABLE.getName());
                    }

                    BaseAspectModel baseAspectModel;
                    if (AspectType.DATA_TABLE.getName().equals(aspectDefinition.getCategory())) {
                        baseAspectModel = DataTableModel.fromDocument((AspectDefinition) aspectDefinition);
                    } else if (AspectType.LLM.getName().equals(aspectDefinition.getCategory())) {
                        if (aspectDefinition.getLlmType().equals(LLMType.CHAT)) {
                            baseAspectModel = ChatModel.fromDocument((AspectDefinition) aspectDefinition);
                        } else {
                            baseAspectModel = LLMModel.fromDocument((AspectDefinition) aspectDefinition);
                        }
                    } else {
                        baseAspectModel = AspectModel.fromDocument((AspectDefinition) aspectDefinition);
                    }
                    baseAspectModel.setCategory(aspectDefinition.getCategory());
                    baseAspectModel.setDigitalTwin(this);
                    baseAspectModel.setDigitalTwinPropertyId(bindingDocument.getId());
                    baseAspectModel.setDigitalTwinPropertyName(propertyCode);

                    if (AspectType.LLM.getName().equals(aspectDefinition.getCategory()) &&
                            baseAspectModel instanceof ChatModel chatModel &&
                            aspectDefinition.getLlmType().equals(LLMType.CHAT)) {
                        chatModel.initialize();
                    } else {
                        baseAspectModel.initializeEntity();
                    }

                    DigitalTwinProperty prop = new DigitalTwinProperty(getCode(), propertyDefinitions.get(propertyCode), bindingDocument, baseAspectModel);
                    propertyCollection.put(propertyCode, prop);
                    propName2AspectCollection.put(propertyCode, baseAspectModel);
                } catch (Exception e) {
                    log.error("Failed to initialize twin properties.", e);

                    throw CommonException.error("Failed to initialize twin properties.");
                }
            });


        }
    }

    public void recordTwinScopeRelation(Scriptable scope) {
        scriptable = scope;
    }

    /**
     * 获取本体实体内置属性值
     *
     * @return
     */
    private DataSet getInnerPropertyValue(String propertyName) throws Exception {
        Object digitalEntityPropValue = igniteCacheAble.getHashValue(getEntityKey(), propertyName);

        if (null == digitalEntityPropValue) {
            throw new StatusCodeException(StatusCode.E_NOT_FOUND, String.format("Property [%s] not found in [%s]", propertyName, getCode()));
        }

        AspectProperty property = JSON.parseObject(JSON.toJSONString(digitalEntityPropValue), AspectProperty.class);

        DataSet dataSet = new DataSet();
        KVCollection values = new KVCollection();
        dataSet.addField(property.getPropertyDefinition());
        values.setValue(propertyName, property.getTimeValue().getValue());
        dataSet.addRow(values);

        return dataSet;
    }

    public AspectModel getAspectModel(String propertyName) {
        DigitalTwinProperty twinProperty = propertyCollection.get(propertyName);

        if (null != twinProperty) {
            if (AspectType.DATA_TABLE.getName().equals(twinProperty.getAspectModel().getCategory())) {
                log.error("The property [{}] is a data table, can not get aspect model.", propertyName);
                return null;
            }
            return (AspectModel) twinProperty.getAspectModel();
        }

        return null;
    }

    public static String getTwinCodeCacheKey(String twinCode) {
        return Constant.DIGITAL_TWIN + twinCode;
    }

    public String getTwinCodeCacheKey() {
        return getTwinCodeCacheKey(getCode());
    }

    /**
     * 获取本体实体往redis存储时的key
     *
     * @return
     */
    private String getEntityKey() {
        return Constant.DIGITAL_TWIN_ENTITY_PRE + getCode() + ":" + ThreadLocalUtil.getEntityCode();
    }

    public BaseModelDefinition getAspectDefinitionMap(String aspectId) {
        if (null == aspectDefinitionMap || aspectDefinitionMap.isEmpty()) {
            return null;
        }

        return aspectDefinitionMap.get(aspectId);
    }

    public void setAspectDefinitionMap(List<BaseModelDefinition> aspectDefinitions) {
        if (null == propertyBindingDefinitionMap || propertyBindingDefinitionMap.isEmpty()) {
            return;
        }
        // 数字模型id
        List<String> bindingAspectIds = propertyBindingDefinitionMap.values().stream()
                .map(PropertyBindingDefinition::getAspectId)
                .filter(Objects::nonNull)
                .toList();
        // 自定义模型id
        List<String> bindingDataSchemaIds = propertyBindingDefinitionMap.values().stream()
                .map(PropertyBindingDefinition::getDataSchemaId)
                .filter(Objects::nonNull)
                .toList();
        // 数据表id
        List<String> bindingDataTableIds = propertyBindingDefinitionMap.values().stream()
                .map(PropertyBindingDefinition::getDataTableId)
                .filter(Objects::nonNull)
                .toList();

        List<String> lackDataIds = aspectDefinitions.stream()
                .filter(Objects::nonNull)
                .map(BaseModelDefinition::getId)
                .filter(id -> !bindingAspectIds.contains(id) && !bindingDataSchemaIds.contains(id) && !bindingDataTableIds.contains(id))
                .toList();

        if (!lackDataIds.isEmpty()) {
            log.error("Missing binding data[ids={}] for the twin[twinCode={}], which is defined as[twinDefinition={}].",
                    getCode(), lackDataIds, twinningDefinition);

            throw CommonException.error(String.format("Missing binding data[ids=%s] for the twin[twinCode=%s].", getCode(), lackDataIds));
        }

        List<BaseModelDefinition> filterNullAspects = aspectDefinitions.stream().filter(Objects::nonNull).toList();
        try {
            this.aspectDefinitionMap = filterNullAspects.stream().collect(Collectors.toMap(BaseModelDefinition::getId, p -> p));
        } catch (Exception e) {
            log.error("Digital twin[twinCode={}] failed to set properties", getCode(), e);

            throw CommonException.error(String.format("Digital twin[twinCode=%s] failed to set properties.", getCode()));
        }
    }

    @NotNull
    private void refreshTwinScope() throws Exception {
        //Refresh the AssociationEntities property in the scope of the current twin.
        //todo 刷新运行环境scope暂时注释 优化方式：一、组织实体不刷新；二、scope只新增或删除具体的关联实体
        //AbstractServiceHandler.addAssociationEntities(getCode(), scriptable);
    }

    protected void setPropertyValues(String propertyName, JSONObject values) throws Exception {
        rawSetPropertyByJSON(propertyName, values, (jsonObject, aspectPropName, dataType, currentTime) -> {
            Object jsonValue = jsonObject.get(aspectPropName);
            if (jsonValue == null) {
                throw new StatusCodeException(StatusCode.E_BAD_REQUEST, String.format("Property [%s] in [%s.%s] can not set to null", aspectPropName, getCode(), propertyName));
            }

            IBasicType localValue = DataType.convertToPrimitive(jsonValue, dataType);
            return new TimeValue(currentTime, localValue);
        });
    }

    @Override
    public void processEvent(DtEvent dtEvent) throws Exception {

        if (null == dtEvent) {

            return;
        }

//        EventRouter eventRouter = EventRouter.getInstance();
        final List<DigitalTwinEntity> twinEntities = digitalTwinEntityMapper.listTwinEntitiesByTwinCode(getCode());
        //同一本体，多个订阅对应同一事件
        List<SubscriptionDefinition> subscriptionDefinitions = eventCodeSubscriptionsCollection.get(dtEvent.getTriggerCode() + "#" + dtEvent.getEventCode());
        for (SubscriptionDefinition subDef : subscriptionDefinitions) {
            //1. 递归订阅者实体集合， 调用订阅处理器
            SubscriptionDefinition.Subscriber subscriber = subDef.getSubscriber();

            List<DigitalTwinEntity> executeTwinEntities = new ArrayList<>();
            if ("STATIC".equals(subscriber.getEntitySetType())) {
                executeTwinEntities = twinEntities.stream()
                        .filter(digitalTwinEntity -> subscriber.getEntitySet().contains(digitalTwinEntity.getEntityCode()))
                        .toList();
            } else if ("ALL".equalsIgnoreCase(subscriber.getEntitySetType())) {
                executeTwinEntities = twinEntities;
            } else {

                // rule时，使用当前本体下所有实体执行entitySet中所有规则编码，符合条件时，进行下一步操作
                for (DigitalTwinEntity twinEntity : twinEntities) {

                    for (String ruleCode : subscriber.getEntitySet()) {
                        ThreadLocalUtil.setLocalStoreInfo(LocalStoreInfo.builder()
                                .entityCode(twinEntity.getEntityCode())
                                .entityDataId(twinEntity.getEntityDataId())
                                .abilityCode(twinEntity.getAbilityCode())
                                .twinCode(twinEntity.getTwinCode())
                                .serviceCode(ruleCode)
                                .build());

                        try {
                            //TODO 获取入参
                            DataSet resultDataSet = (DataSet) this.executeService(ruleCode, new KVCollection());

                            //TODO 获取执行结果
                            if ((boolean) resultDataSet.getFirstRow().getValue("result")) {
                                executeTwinEntities.add(twinEntity);
                            }
                        } catch (Exception e) {
                            log.error("DigitalTwin[" + getCode() + "] handler service[" + ruleCode + "] failed!", e);
                        } finally {
                            ThreadLocalUtil.clear();
                        }
                    }
                }
            }

            //2. 事件源实体是否存在于triggerEntitySet
            SubscriptionDefinition.Trigger trigger = subDef.getTrigger();

            //判断memberCode
            if (verifyMemberCode(dtEvent, subDef, trigger)) {
                log.warn("Event processing was interrupted because the condition was not met. ");
                continue;
            }

            //如果是本体上下线事件，不需要校验trigger中的entitySetType、entitySet
            if (Constant.DIGITAL_TWIN_ONLINE_OFFLINE_EVENT.equals(dtEvent.getEventCode())) {
                executeSubscription(dtEvent, subDef, executeTwinEntities);

                log.warn("Process Event completed.");
                continue;
            }

            if ("ALL".equals(trigger.getEntitySetType())) {

                executeSubscription(dtEvent, subDef, executeTwinEntities);

            } else if ("STATIC".equals(trigger.getEntitySetType())) {

                if (!trigger.getEntitySet().contains(dtEvent.getTriggerEntityCode())) {
                    log.warn("Subscription triggerEntitySet[triggerEntitySet={}] not contain " +
                                    "dtEvent triggerEntityCode[triggerEntityCode={}]. Ignore it.",
                            trigger.getEntitySet(), dtEvent.getTriggerEntityCode());

                    continue;
                }

                executeSubscription(dtEvent, subDef, executeTwinEntities);
            } else if ("RELATION".equals(trigger.getEntitySetType())) {

                List<DigitalTwinEntity> subedEntities = new ArrayList<>();
                String triggerEntityCode = dtEvent.getTriggerEntityCode();
                String triggerRelationCode = trigger.getEntityRelationCode();
                for (DigitalTwinEntity entity : executeTwinEntities) {

                    LocalStoreInfo newStoreInfo = LocalStoreInfo.builder()
                            .abilityCode(dtEvent.getAbilityCode())
                            .twinCode(getCode())
                            .entityCode(entity.getEntityCode())
                            .entityDataId(entity.getEntityDataId())
                            .build();

                    try (DigitalEntityReserver ignored = new DigitalEntityReserver(newStoreInfo)) {

                        //判断当前触发事件实体是否在订阅者关系编码集中
                        DataSet relationEntityDataSet = getRelationEntityCode(getCode(), Lists.newArrayList(triggerRelationCode), null, null, null, null);

                        KVCollection firstRow = relationEntityDataSet.getFirstRow();
                        if (null != firstRow) {
                            IBasicType relationBasicTypes = firstRow.get("relationEntities");

                            if (null != relationBasicTypes) {
                                List<AssociationEntity.RelatedEntity> relatedEntities = (List<AssociationEntity.RelatedEntity>) relationBasicTypes.getValue();

                                for (AssociationEntity.RelatedEntity relationEntity : relatedEntities) {
                                    if (relationEntity.getRelationEntityCode().equals(triggerEntityCode)) {

                                        subedEntities.add(entity);
                                        break;
                                    }
                                }
                            }
                        }
                    }
                }
                executeSubscription(dtEvent, subDef, subedEntities);
            } else {
                //RULE
                final List<DigitalTwinEntity> triggerTwinEntities = digitalTwinEntityMapper.listTwinEntitiesByTwinCode(trigger.getTriggerCode());

                DigitalTwin triggerTwin = digitalTwinManager.getEntity(trigger.getTriggerCode());
                for (DigitalTwinEntity triggerTwinEntity : triggerTwinEntities) {

                    for (String ruleCode : trigger.getEntitySet()) {
                        ThreadLocalUtil.setLocalStoreInfo(LocalStoreInfo.builder()
                                .entityCode(triggerTwinEntity.getEntityCode())
                                .entityDataId(triggerTwinEntity.getEntityDataId())
                                .abilityCode(triggerTwinEntity.getAbilityCode())
                                .twinCode(triggerTwinEntity.getTwinCode()).build());

                        try {
                            //TODO 获取入参
                            DataSet resultDataSet = (DataSet) triggerTwin.executeService(ruleCode, new KVCollection());

                            //TODO 获取执行结果
                            if ((boolean) resultDataSet.getFirstRow().getValue("result")) {
                                executeSubscription(dtEvent, subDef, executeTwinEntities);
                            }
                        } catch (Exception e) {
                            log.error("DigitalTwin[" + getCode() + "] handler service[" + ruleCode + "] failed!", e);
                        } finally {
                            ThreadLocalUtil.clear();
                        }
                    }
                }

            }

            // 处理完订阅者逻辑后，清除缓存
            //String cacheKey = eventRouter.getMatchTree().cacheKeyCreate(null, subDef.getTrigger().getTriggerCode(), subDef.getEventCode());
            //eventRouter.getMatchTree().cleanSubscriber(subDef, cacheKey);
        }

        log.info("Process Event completed.");
    }

    private boolean verifyMemberCode(DtEvent dtEvent, SubscriptionDefinition subDef, SubscriptionDefinition.Trigger trigger) {
        if (StrUtil.isNotBlank(trigger.getMemberCode())) {
            EventDefinition eventDefinition = this.getEventDefinition(subDef.getEventCode());
            if (null == eventDefinition || OriginType.UserDef.equals(eventDefinition.getOriginType())) {
                log.error("Twin [twinCode={}] eventDefinition[eventCode={}] is null or event type is userDef." +
                        "Please check the program.", getCode(), subDef.getEventCode());

                return true;
//                throw CommonException.error(String.format("Twin [twinCode=%s] eventDefinition[eventCode=%s] is null or event type is userDef." +
//                        "Please check the program.", getCode(), subDef.getEventCode()));
            }

            EventType eventType = eventDefinition.getEventType();
            KVCollection firstRow = dtEvent.getEventData().getFirstRow();
            switch (eventType) {
                case PROPERTY -> {
                    if (!"ALL".equals(trigger.getEntitySetType())) {
                        if (!firstRow.containsKey("propertyCode") || !trigger.getMemberCode().equals(firstRow.getStringValue("propertyCode"))) {
                            log(dtEvent, subDef, trigger);
                            return true;
                        }
                    }
                }
                case RELATION -> {
                    if (!firstRow.containsKey("relationCode") || !trigger.getMemberCode().equals(firstRow.getStringValue("relationCode"))) {
                        log(dtEvent, subDef, trigger);
                        return true;
                    }
                }
                case SERVICE -> {
                    if (!firstRow.containsKey("serviceCode") || !trigger.getMemberCode().equals(firstRow.getStringValue("serviceCode"))) {
                        log(dtEvent, subDef, trigger);
                        return true;
                    }
                }
                case DIGITAL_TWIN, ENTITY -> {
                    if (!firstRow.containsKey("status") || !trigger.getMemberCode().equals(firstRow.getStringValue("status"))) {
                        log(dtEvent, subDef, trigger);
                        return true;
                    }
                }
            }
        }

        return false;
    }

    private void log(DtEvent dtEvent, SubscriptionDefinition subDef, SubscriptionDefinition.Trigger trigger) {
        log.warn("Twin [twinCode={}] [subscribeCode={}] received eventData[{}] not contains [memberCode={}]. Ignore it.",
                getCode(), subDef.getCode(), dtEvent.getEventData(), trigger.getMemberCode());
    }

    private void executeSubscription(DtEvent dtEvent, SubscriptionDefinition subDef, List<DigitalTwinEntity> executeTwinEntities) {
        if (null == dtEvent.getAbilityCode()) {
            //TODO 兼容实体生命周期事件，abilityCode不能从线程中获取
            dtEvent.setAbilityCode(digitalTwinEntityMapper.queryEntityByCode(dtEvent.getTriggerEntityCode()).getAbilityCode());
        }

        boolean async = subDef.isAsync();
        if (!async) {
            try {
                executeEventHandler(dtEvent, subDef, executeTwinEntities);
            } catch (Exception e) {
                log.error("Event handler failed!", e);
            }
        } else {
            poolExecutor.execute(() -> {
                try {
                    executeEventHandler(dtEvent, subDef, executeTwinEntities);
                } catch (Exception e) {
                    log.error("Event handler failed!", e);
                }
            });
        }
    }

    private void executeEventHandler(DtEvent dtEvent, SubscriptionDefinition subDef, List<DigitalTwinEntity> executeTwinEntities) {
        for (DigitalTwinEntity twinEntity : executeTwinEntities) {
            if (!Constant.DIGITAL_TWIN_ONLINE_OFFLINE_EVENT.equals(dtEvent.getEventCode()) && !dtEvent.getAbilityCode().equals(twinEntity.getAbilityCode())) {
                log.warn("Event [{}] not belong to current subscription abilityCode [{}].", dtEvent.getAbilityCode(), twinEntity.getAbilityCode());

                continue;
            }

            ThreadLocalUtil.setLocalStoreInfo(LocalStoreInfo.builder()
                    .entityCode(twinEntity.getEntityCode())
                    .entityDataId(twinEntity.getEntityDataId())
                    .abilityCode(twinEntity.getAbilityCode())
                    .twinCode(getCode())
                    .serviceCode(subDef.getCode())
                    .build());

            IServiceHandler eventHandler = eventHandlerCollection.get(subDef.getCode());
            try {
                MDC.put("traceId", UUID.randomUUID().toString());
                MDC.put("ip", LOCAL_HOST_IPV4);
                DataSet resultDataSet = (DataSet) eventHandler.processService(this, dtEvent.getPayload());
            } catch (Exception e) {
                log.error("DigitalTwin[" + getCode() + "] handler Event[" + dtEvent.getEventCode() + "] failed!", e);
            } finally {
                ThreadLocalUtil.clear();
                MDC.clear();
            }
        }
    }

    @Override
    public Map<String, SubscriptionDefinition> getSubscriptionDefinitions() {
        return subscriptionDefinitionMap;
    }

    @Override
    public Map<String, EventDefinition> getEventDefinitions() {
        return option(DigitalTwinOption.EVENT_DEFINITION_MAP);
    }

    @Override
    public EventDefinition getEventDefinition(String eventCode) {
        Map<String, EventDefinition> eventDefinitionMap = getEventDefinitions();
        if (eventDefinitionMap == null) {

            return null;
        }
        return eventDefinitionMap.get(eventCode);
    }


    @KLServiceDefinition(code = "getConfigurationData", name = "获取当前本体实体的配置内容", category = CategoryType.CONFIG, description = "获取当前本体实体的配置内容")
    @KLServiceResult(code = "result", name = "配置内容", description = "当前本体实体的配置内容", dataType = "ARRAY")
    @Override
    public BasicArray<ConfigurationTableDataSet> getConfigurationData() throws Exception {
        String entityCode = ThreadLocalUtil.getEntityCode();
        DigitalTwinEntityConfig configuration = entityConfigMapper.getByEntityCode(entityCode);
        if (configuration == null) {
            return getConfigurationTableDefinition();
        }
        String settingInfo = configuration.getConfigInfo();
        if (settingInfo == null) {
            return getConfigurationTableDefinition();
        }
        // 变更标识
        DataSchemaDefinition ds;
        List<ConfigurationTableDataSet> configs = new ArrayList<>();
        JSONObject jsonObject = new JSONObject(settingInfo);
        Collection<ConfigurationTableDefinition> values = configurationTableDefinitionMap.values();
        List<ConfigurationTableDefinition> sortedValues = values.stream()
                .sorted(Comparator.comparing(ConfigurationTableDefinition::getOrder))
                .toList();
        for (ConfigurationTableDefinition definition : sortedValues) {
            ConfigurationTableDataSet config = new ConfigurationTableDataSet();
            config.setCode(definition.getCode()).setName(definition.getName()).setDescription(definition.getDescription())
                    .setHidden(definition.getHidden()).setMultiRow(definition.getMultiRow()).setOrder(definition.getOrder()).setType(definition.getType());
            // 添加Schema字段定义
            ds = new DataSchemaDefinition();
            Map<String, FieldDefinition> fieldMap = new HashMap<>();
            List<FieldDefinition> fieldDefinitionList = definition.getItems().stream()
                    .sorted(Comparator.comparing(FieldDefinition::getOrder))
                    .toList();
            for (FieldDefinition field : fieldDefinitionList) {
                ds.addFieldDefinition(field);
                fieldMap.put(field.getCode(), field);
            }
            config.setSchema(ds);
            // 添加数据行
            if (jsonObject.keySet().contains(definition.getCode())) {
                JSONArray itemJson = jsonObject.getJSONArray(definition.getCode());
                for (int i = 0; i < itemJson.length(); i++) {
                    JSONObject item = itemJson.getJSONObject(i);
                    KVCollection result = new KVCollection();
                    for (Iterator<String> field = item.keys(); field.hasNext(); ) {
                        String fieldCode = field.next();
                        if (fieldMap.get(fieldCode) == null) {
                            continue;
                        }
                        result.put(fieldCode, DataType.convertToPrimitive(item.get(fieldCode), fieldMap.get(fieldCode).getDataType()));
                    }
                    config.addRow(result);
                }
            }
            configs.add(config);
        }

        return BasicArray.convertFromObject(configs, DataType.DATASET, ConfigurationTableDataSet.class);
    }

    public BasicArray<ConfigurationTableDataSet> getConfigurationTableDefinition() throws Exception {
        if(configurationTableDefinitionMap == null || configurationTableDefinitionMap.isEmpty()){
            return null;
        }
        DataSchemaDefinition ds;
        List<ConfigurationTableDataSet> configs = new ArrayList<>();
        List<ConfigurationTableDefinition> definitions = configurationTableDefinitionMap.values().stream().sorted(Comparator.comparingInt(ConfigurationTableDefinition::getOrder)).toList();
        for(ConfigurationTableDefinition definition : definitions){
            ConfigurationTableDataSet config = new ConfigurationTableDataSet();
            config.setCode(definition.getCode()).setName(definition.getName()).setDescription(definition.getDescription())
                    .setHidden(definition.getHidden()).setMultiRow(definition.getMultiRow()).setOrder(definition.getOrder()).setType(definition.getType());
            // 添加Schema字段定义
            ds = new DataSchemaDefinition();
            for (FieldDefinition field : definition.getItems()) {
                ds.addFieldDefinition(field);
            }
            config.setSchema(ds);
            configs.add(config);
        }
        return BasicArray.convertFromObject(configs, DataType.DATASET, ConfigurationTableDataSet.class);
    }

    @KLServiceDefinition(code = "setConfigurationData", name = "设置当前本体实体的配置", category = CategoryType.CONFIG, description = "设置当前本体实体的配置")
    @KLServiceResult(code = "result", name = "执行结果", description = "设置当前本体实体的配置内容", dataType = "NOTHING")
    @Override
    public void setConfigurationData(@KLServiceParameter(code = "configs", name = "实体配置信息", description = "实体配置信息", dataType = "STRING", extraInfos = {"isRequired:true"}) String configs) {
        DigitalTwinEntityConfig configuration = entityConfigMapper.getByEntityCode(ThreadLocalUtil.getEntityCode());
        DateTime dateTime = DateTime.now();
        if (configuration == null) {
            DigitalTwinEntity entity = digitalTwinEntityMapper.queryEntityByCode(ThreadLocalUtil.getEntityCode());
            if (entity == null) {
                throw new StatusCodeException(StatusCode.E_NOT_FOUND, "实体不存在");
            }
            configuration = new DigitalTwinEntityConfig();
            configuration.setId(idWorker.nextId() + "").setEntityId(entity.getId()).setEntityCode(entity.getEntityCode())
                    .setConfigInfo(configs).setCreateTime(dateTime).setUpdateTime(dateTime);
            entityConfigMapper.insert(configuration);
            return;
        }
        configuration.setConfigInfo(configs).setUpdateTime(dateTime);
        entityConfigMapper.updateById(configuration);
    }

    private interface JSONPropertyValueParser<T1, T2, T3, T4, R> {
        R apply(T1 t1, T2 t2, T3 t3, T4 t4) throws Exception;
    }

    @KLServiceDefinition(code = "getParent", name = "获取本地编码", category = CategoryType.META, description = "获取父节点")
    @KLServiceResult(code = "result", name = "获取本地编码", description = "获取本地编码", dataType = "STRING")
    public String getParent() throws Exception {
        return getCode();
    }

    /**
     * 获取本体实体的实体血缘
     *
     * @param twinCode 本体编码
     * @return 本体实体的实体血缘
     * @throws Exception
     */
    public static List<String> getEntityReferences(String twinCode, String key) throws Exception {
        String targetTwinDoc = igniteCacheAble.getString(twinCode);
        if (null == targetTwinDoc || targetTwinDoc.isEmpty()) {
            throw StatusCodeException.error(StatusCode.E_BAD_REQUEST, String.format("Relation twin[%s] definition not existed. Please check it.", twinCode));
        }
        Map<String, Object> targetTwinDocMap = objectMapper.readValue(targetTwinDoc, new TypeReference<>() {
        });
        Map<String, Object> value = objectMapper.convertValue(targetTwinDocMap.get("twin"), new TypeReference<>() {
        });
        Map<String, Object> entityReferences = (Map<String, Object>) value.get("entityReferences");
        return (List<String>) entityReferences.get(key);
    }

    //================================================Entity relation operation START=========================================//
    @KLServiceDefinition(code = "setRelationEntityCode", name = "给当前本体实体设置关联的本体实体", category = CategoryType.RELATION, description = "给当前本体实体设置关联的本体实体")
    @KLServiceResult(code = "result", name = "设置结果", description = "设置成功时返回true", dataType = "BOOLEAN")
    public Boolean setRelationEntityCode(
            @KLServiceParameter(code = "relationCode", name = "关系编码", description = "关系编码", dataType = "STRING", extraInfos = {"isRequired:true"}) String relationCode,
            @KLServiceParameter(code = "relationTwinCode", name = "关联本体编码", description = "关联本体编码", dataType = "STRING", extraInfos = {"isRequired:false"}) String relationTwinCode,
            @KLServiceParameter(code = "relationEntityCode", name = "关联实体编码", description = "关联实体编码", dataType = "STRING", extraInfos = {"isRequired:true"}) String relationEntityCode
    ) {
        log.info("setRelationEntityCode twinCode={}, relationCode={}, relationTwinCode={}, relationEntityCode={}", getCode(), relationCode, relationTwinCode, relationEntityCode);
        try {

            //校验要设置的关联实体是否存在
            DigitalTwinEntity dbRelationTwinEntity = digitalTwinEntityMapper.queryEntityByCode(relationEntityCode);
            if (null == dbRelationTwinEntity) {
                //                log.error("Relation twin entity [{}] not existed. Please check it.", relationEntityCode);

                throw StatusCodeException.error(StatusCode.E_BAD_REQUEST, String.format("Relation twin entity [%s] not existed. Please check it.", relationEntityCode));
            }

            //获取目标实体血缘
            List<String> targetEntityLineages = null;
            String targetEntityLineagePath = dbRelationTwinEntity.getLineagesPath();
            String realTargetTwinCode = dbRelationTwinEntity.getTwinCode();
            if (null == targetEntityLineagePath || targetEntityLineagePath.isEmpty()) {
                targetEntityLineages = getEntityReferences(realTargetTwinCode, "lineages");
            }

            if (StringUtils.isBlank(targetEntityLineagePath) && (null == targetEntityLineages || targetEntityLineages.isEmpty())) {

                throw StatusCodeException.error(StatusCode.E_BAD_REQUEST, String.format("Er.....! Relation twin[%s]'s lineage not existed. check it please.", realTargetTwinCode));
            }

            //校验参数中目标本体和目标实体的血缘关系
            if (null != relationTwinCode && !StringUtils.equals(relationTwinCode, realTargetTwinCode)) {

                if (StringUtils.isNotBlank(targetEntityLineagePath)) {

                    if (!StringUtils.contains(targetEntityLineagePath, "/" + relationTwinCode)) {

                        throw StatusCodeException.error(StatusCode.E_BAD_REQUEST, String.format("Relation entity[%s]'s lineage[%s] not contains twin code[%s]. check it please.", relationEntityCode, targetEntityLineagePath, relationTwinCode));
                    }
                } else if (!targetEntityLineages.contains(relationTwinCode)) {

                    throw StatusCodeException.error(StatusCode.E_BAD_REQUEST, String.format("Relation entity[%s]'s lineage %s not contains twin code[%s]. check it please.", relationEntityCode, targetEntityLineages, relationTwinCode));
                }
            }

            AtomicReference<String> parentTargetTwinCode = new AtomicReference<>();
            //校验当前本体是否有这个关系
            final List<String> telas = targetEntityLineages;
            Optional<RelationshipDefinition> any = getTwinningDefinition().getEntityReferences().getReferences()
                    .stream()
                    .filter(relationshipDefinition -> {

                        if (!StringUtils.equals(relationCode, relationshipDefinition.getCode())) {

                            return false;
                        }

                        String targetTwinCode = relationshipDefinition.getModelCode();
                        parentTargetTwinCode.set(targetTwinCode);
                        log.info("setRelationEntityCode relationCode={}, targetEntityLineagePath={}, targetTwinCode={}", relationCode, targetEntityLineagePath, targetTwinCode);
                        if (StringUtils.contains(targetEntityLineagePath, "/" + targetTwinCode)) {
                            return true;
                        }

                        if (null != telas && telas.contains(targetTwinCode)) {
                            log.info("setRelationEntityCode telas={}, targetTwinCode={}", telas, targetTwinCode);
                            return true;
                        }

                        return false;
                    }).findAny();
            if (any.isEmpty()) {
                throw CommonException.error(String.format("Digital twin doesn't have twinCode=%s, [relationCode=%s] relationship. " +
                        "Please set this relationship first.", getCode(), relationCode));
            }

            RelationshipDefinition relationshipDefinition = any.get();


            String relationCacheKey = Constant.RELATION_ENTITY_PRE + getCode();

            // 老关系信息
            DataSet oldDataSet = DataSetInstanceFactory.createDataSetFromDataSchema(DataSchemaDefinitionFactory.TWIN_ENTITY_RELATION_INFO);

            List<AssociationEntity> entityRelationsCache = igniteCacheAble.getHashValue(relationCacheKey, ThreadLocalUtil.getEntityCode());

            List<AssociationEntity.RelatedEntity> relatedEntities = Lists.newArrayList(AssociationEntity.RelatedEntity.builder()
                    .relationEntityId(dbRelationTwinEntity.getId())
                    .relationEntityCode(relationEntityCode)
                    .relationEntityName(dbRelationTwinEntity.getEntityName())
                    .relationTwinId(dbRelationTwinEntity.getTwinId())
                    .build());
            if (null != entityRelationsCache) {

                //如果已经缓存，无论是什么类型关系，先将缓存删掉
                entityRelationsCache.removeIf(entityRelation -> {

                    if (relationCode.equals(entityRelation.getRelationCode())) {
                        List<AssociationEntity.RelatedEntity> originRelationEntities = entityRelation.getRelatedEntities();

                        // 要取老关系信息
                        KVCollection result = new KVCollection();
                        result.put("relationCode", new BasicString(relationCode));
                        result.put("relationTwinCode", new BasicString(entityRelation.getRelationTwinCode()));
                        // 添加关系实体Code
                        List<String> list = originRelationEntities.stream().map(AssociationEntity.RelatedEntity::getRelationEntityCode).collect(Collectors.toList());
                        result.put("relationEntityCode", new BasicArray<>(list, DataType.STRING_ARRAY));
                        oldDataSet.addRow(result);

                        //如果新关系是1-N，将之前关联的实体都重新放回去
                        if (LinkType.O2M.equals(relationshipDefinition.getLinkType())) {

                            originRelationEntities.removeIf(originEntity -> relationEntityCode.equals(originEntity.getRelationEntityCode()));

                            relatedEntities.addAll(originRelationEntities);
                        }

                        return true;
                    }

                    return false;
                });
            } else {
                entityRelationsCache = Lists.newArrayList();
            }

            AssociationEntity newAssociationEntity = AssociationEntity.builder()
                    .relationCode(relationCode)
                    .relationName(relationshipDefinition.getName())
                    .abilityCode(getAbilityCode())
                    .twinCode(getCode())
                    .twinId(getId())
                    .relationTwinCode(parentTargetTwinCode.get())
                    .relationAbilityCode(dbRelationTwinEntity.getAbilityCode())
                    .entityCode(ThreadLocalUtil.getEntityCode())
                    .entityName(dbRelationTwinEntity.getEntityName())
                    .linkType(relationshipDefinition.getLinkType())
                    .relatedEntities(relatedEntities)
                    .build();

            entityRelationsCache.add(newAssociationEntity);


            // 新关系信息
            DataSet newDataSet = DataSetInstanceFactory.createDataSetFromDataSchema(DataSchemaDefinitionFactory.TWIN_ENTITY_RELATION_INFO);
            // 要取老关系信息
            KVCollection result = new KVCollection();
            result.put("relationCode", new BasicString(relationCode));
            result.put("relationTwinCode", new BasicString(relationTwinCode));
            // 添加关系实体Code
            List<String> list = relatedEntities.stream().map(AssociationEntity.RelatedEntity::getRelationEntityCode).collect(Collectors.toList());
            result.put("relationEntityCode", new BasicArray<>(list, DataType.STRING_ARRAY));
            newDataSet.addRow(result);

            /*
             * Key：twinCode
             * HashKey：entityCode
             * HashValue：entityRelationList [relationCode不同，relatedEntities不同]
             */
            igniteCacheAble.addHashValue(relationCacheKey, ThreadLocalUtil.getEntityCode(), entityRelationsCache);

            refreshTwinScope();

            // 关系变化事件
            relationEntityCodeEvent(relationCode, oldDataSet, newDataSet);

            //写Nebula图数据库
            if (ymlPropConfig.getNebulaEnabled()) {
                LinkType linkType = relationshipDefinition.getLinkType();

                List<TwinEntityRelaPropDto> propDtoArrayList = Lists.newArrayList(
                        TwinEntityRelaPropDto.builder()
                                .entityRelaPropCode("relationCode")
                                .entityRelaPropValue(relationCode).build(),
                        TwinEntityRelaPropDto.builder()
                                .entityRelaPropCode("linkType")
                                .entityRelaPropValue(linkType.name()).build());

                if (LinkType.O2M == linkType) {
                    //如果一对多的关系，直接写入图数据库
                    saveEntityRelationIntoGraph(relationCode, relationTwinCode, relationEntityCode, propDtoArrayList);
                } else if (LinkType.O2O == linkType) {
                    //删除实体关系
                    removeEntityRelationFromGraph(relationCode, relationTwinCode, relationEntityCode);
                    saveEntityRelationIntoGraph(relationCode, relationTwinCode, relationEntityCode, propDtoArrayList);
                } else {
                    log.warn("不支持关系类型[linkType={}].", linkType);
                }
                /**
                 * 添加【知识图谱】的元素实体时,向知识图谱关系表中插入实体关系数据,表名：knowledge_【组织实体code】
                 * 在平台上添加元素实体关系时不往图数据库添加关系，图谱的关系和平台是隔离的，往图谱添加关系时用下面接口
                 * http://IP:8000/kl-dt-gateway/instanceTwin/insertKnowledgeGraphEdgeData
                 */
                //insertKnowledgeGraphEdge(getAbilityCode(), relationCode, relationEntityCode, relationshipDefinition, linkType);


                    /*try {
                        DataSet relatedEntityDataSet = getRelaEntitiesFromGraph(Lists.newArrayList(relationCode));
                        //如果保存了该关联实体，则删掉该关联实体
                        if (!relatedEntityDataSet.getData().isEmpty()) {
                            for (KVCollection kvCollection : relatedEntityDataSet.getData()) {
                                String nebulaRelationEntityCode = kvCollection.getStringValue("relationEntityCode");

                                if (relationEntityCode.equals(nebulaRelationEntityCode)) {
                                    //删除实体关系
                                    removeEntityRelationFromGraph(relationCode, relationTwinCode, relationEntityCode);

                                    break;
                                }
                            }
                        }

                        saveEntityRelationIntoGraph(relationCode, relationTwinCode, relationEntityCode, propDtoArrayList);
                    } catch (Exception e) {
                        log.error("Add entity relation to nebula graph failed, relationCode:{}, relationTwinCode:{}, relationEntityCode:{}", relationCode, relationTwinCode, relationEntityCode, e);
                    }*/

            }
            return true;
        } catch (Exception e) {
            log.error("Set twin relationship error !", e);

//            throw StatusCodeException.error(StatusCode.E_BAD_REQUEST, String.format("Set twin relationship error. [errorMsg=%s]", e.getMessage()));
            throw new RuntimeException(e);
        }
    }

    /**
     * 向知识图谱关系表中插入实体关系数据,表名：knowledge_【实体code】
     *
     * @param abilityCode
     * @param relationCode
     * @param relationEntityCode
     * @param relationshipDefinition
     * @param linkType
     */
    private void insertKnowledgeGraphEdge(String abilityCode, String relationCode, String relationEntityCode, RelationshipDefinition relationshipDefinition, LinkType linkType) {
        try {
            //新建元素实体时默认和组织实体创建的“包含”、“属于”关系不入知识图谱
            if(StrUtil.containsAny(relationCode, "REF_entity_belong_org", "REF_org_include_entity")){
                log.info("【知识图谱】本体的组织新建元素实体时不自动创建“包含”、“属于”关系");
                return;
            }

            //关系源实体code
            String sourceEntityCode = ThreadLocalUtil.getEntityCode();

            log.info("KnowledgeGraph-insertKnowledgeGraphEdge-abilityCode={},源实体code={}", abilityCode, sourceEntityCode);
            DigitalTwinEntity sourceEntity = digitalTwinEntityMapper.getEntityByAbilityCodeAndEntityCode(abilityCode, sourceEntityCode);
            //实体类型 1-组织实体;2-孪生体实体;
            Integer entityType = sourceEntity.getEntityType();

            //当前实体的上级组织实体code
            String organizationCode;
            //当前实体的上级组织实体
            DigitalTwinEntity organizationEntity = null;
            //添加组织实体时：sourceEntityCode是当前添加的实体的上一级
            if (entityType == 1){
                organizationCode = sourceEntity.getEntityCode();
                log.info("KnowledgeGraph-添加组织实体的关系-上级组织实体={}", JSON.toJSON(sourceEntity));
                //如果是在【知识图谱】本体下给实体添加关系,需要特殊处理,将实体加到tag表:knowledge_【组织实体code】
                if(StringUtils.equalsIgnoreCase(sourceEntity.getTwinCode(), "KnowledgeGraph")){
                    saveEntityRelationToNebula(organizationCode, relationEntityCode, relationCode, relationshipDefinition, linkType);
                }
            }
            /**
             * 下面代码先注掉，在平台上添加元素实体关系时不往图数据库添加关系，图谱的关系和平台是隔离的，往图谱添加关系时用下面接口
             * http://IP:8000/kl-dt-gateway/instanceTwin/insertKnowledgeGraphEdgeData
             */
            /*else if(entityType == 2){
                //添加元素实体,sourceEntityCode是当前添加的实体
                organizationCode = sourceEntity.getOrganizationCode();
                //organizationCode多个时是,分隔
                if (StrUtil.isEmpty(organizationCode)){
                    log.info("当前元素实体的上级组织实体code为空,当前实体code={},组织code={}", sourceEntity.getEntityCode(), organizationCode);
                    return;
                }
                //多个组织code是用逗号分隔
                String[] organizationCodeArray = organizationCode.split(",");
                for (String orgCode : organizationCodeArray) {
                    //当前实体的组织实体详情
                    organizationEntity = digitalTwinEntityMapper.getEntityByAbilityCodeAndEntityCode(abilityCode, orgCode);
                    //如果是在【知识图谱】本体下给实体添加关系,需要特殊处理,将实体加到tag表:knowledge_【组织实体code】
                    if(organizationEntity != null && StringUtils.equalsIgnoreCase(organizationEntity.getTwinCode(), "KnowledgeGraph")){
                        log.info("KnowledgeGraph-添加元素实体的关系-上级组织实体={}", JSON.toJSON(organizationEntity));
                        saveEntityRelationToNebula(organizationCode, relationEntityCode, relationCode, relationshipDefinition, linkType);
                    }
                }
            }*/
        } catch (Exception e) {
            log.error("insertKnowledgeGraphEdge异常,e={}", e);
        }

    }

    /**
     * 向知识图谱关系表中插入实体关系数据,表名：knowledge_【实体code】
     *
     * @param organizationCode 组织实体code
     * @param relationEntityCode 要关联的实体code
     * @param relationCode 关系编码
     * @param relationshipDefinition 关系定义
     * @param linkType 链接类型：一对一(O2O)/一对多(O2M)
     */
    private void saveEntityRelationToNebula(String organizationCode, String relationEntityCode, String relationCode, RelationshipDefinition relationshipDefinition, LinkType linkType) {
        //一对一时先删除实体关系
        if (LinkType.O2O == linkType) {
            KnowledgeGraphEdgeDataDeleteDto knowledgeGraphEdgeDataDeleteDto = KnowledgeGraphEdgeDataDeleteDto.builder()
                    .abilityCode(ymlPropConfig.getNebulaAbilityCenterCode())
                    .graphEntityCode(organizationCode)
                    .entityCode(ThreadLocalUtil.getEntityCode())
                    .relaEntityCode(relationEntityCode)
                    .build();
            log.info("KnowledgeGraph-deleteKnowledgeGraphEdgeData,入参={}", JSON.toJSON(knowledgeGraphEdgeDataDeleteDto));
            graphDBOperations.deleteKnowledgeGraphEdgeData(knowledgeGraphEdgeDataDeleteDto);
        }

        //关联属性
        List<TwinEntityRelaPropDto> relaPropList = Lists.newArrayList(
                TwinEntityRelaPropDto.builder()
                        .entityRelaPropCode("relationCode")
                        .entityRelaPropValue(relationCode).build(),
                TwinEntityRelaPropDto.builder()
                        .entityRelaPropCode("relationName")
                        .entityRelaPropValue(relationshipDefinition.getName()).build(),
                TwinEntityRelaPropDto.builder()
                        .entityRelaPropCode("linkType")
                        .entityRelaPropValue(linkType.name()).build());

        //TODO 其它关联属性从【知识图谱】本体配置中取,加到relaPropList中

        KnowledgeGraphEdgeDataInsertDto knowledgeGraphEdgeDataInsertDto = KnowledgeGraphEdgeDataInsertDto.builder()
                .abilityCode(ymlPropConfig.getNebulaAbilityCenterCode())
                .graphEntityCode(organizationCode)
                .entityCode(ThreadLocalUtil.getEntityCode())
                .relaEntityCode(relationEntityCode)
                .relaPropList(relaPropList)
                .build();
        log.info("KnowledgeGraph-insertKnowledgeGraphEdgeData,入参={}", JSON.toJSON(knowledgeGraphEdgeDataInsertDto));
        graphDBOperations.insertKnowledgeGraphEdgeData(knowledgeGraphEdgeDataInsertDto);
    }

    /**
     * 关系实体Code事件
     *
     * @param relationCode
     * @param oldDataSet
     * @param newDataSet
     */
    public void relationEntityCodeEvent(String relationCode, DataSet oldDataSet, DataSet newDataSet) {
        try {
            // 本体实体关闭事件触发
            EventDefinition eventDefinition = getEventDefinition(Constant.DIGITAL_TWIN_RELATION_CHANGE_EVENT);
            if (eventDefinition == null) {
                return;
            }
            EventRouter eventRouter = EventRouter.getInstance();
            String cacheKey = eventRouter.getMatchTree().cacheKeyCreate(null, getCode(), Constant.DIGITAL_TWIN_RELATION_CHANGE_EVENT);
            Set<UUID> ips = eventRouter.getMatchTree().isEventSubscribe(cacheKey, null);
            if (CollUtil.isEmpty(ips)) {
                return;
            }
            DataSet dataSet = DataSetInstanceFactory.createDataSetFromDataSchema(DataSchemaDefinitionFactory.TWIN_ENTITY_RELATION_EVENT);
            KVCollection result = new KVCollection();
            result.put("relationCode", new BasicString(relationCode));
            result.put("oldRelation", new BasicDataSet(oldDataSet));
            result.put("newRelation", new BasicDataSet(newDataSet));
            dataSet.addRow(result);
            fireEvent(Constant.DIGITAL_TWIN_RELATION_CHANGE_EVENT, null, dataSet);
        } catch (Exception e) {
            log.error("Stop digital twin event error", e);
        }
    }

    @KLServiceDefinition(code = "removeRelationEntityCode", name = "删除当前本体实体关联本体实体", category = CategoryType.RELATION, description = "删除当前本体实体关联本体实体")
    @KLServiceResult(code = "result", name = "操作结果", description = "操作结果", dataType = "NOTHING")
    public void removeRelationEntityCode(
            @KLServiceParameter(code = "relationCode", name = "关系编码", description = "关系编码", dataType = "STRING", extraInfos = {"isRequired:true"}) String
                    relationCode,
            @KLServiceParameter(code = "relationEntityCode", name = "关联实体编码", description = "关联实体编码", dataType = "STRING", extraInfos = {"isRequired:true"}) String
                    relationEntityCode
    ) throws Exception {
        try {
            String relationCacheKey = Constant.RELATION_ENTITY_PRE + getCode();
            List<AssociationEntity> associations = igniteCacheAble.getHashValue(relationCacheKey, ThreadLocalUtil.getEntityCode());
            if (null == associations) {
                log.error("Relation code [{}] relation code [{}] not existed. Please check it.", relationCode, relationEntityCode);

                throw StatusCodeException.error(StatusCode.E_BAD_REQUEST,
                        String.format("Relation code [%s] relation code [%s] not existed. Please check it.", relationCode, relationEntityCode));
            }

            List<AssociationEntity> currentEntityRelation = associations.stream().filter(association -> relationCode.equals(association.getRelationCode())).toList();
            if (currentEntityRelation.isEmpty()) {
                log.error("Will remove [relationCode={}] not existed.", relationCode);

                throw CommonException.error(String.format("Will remove [relationCode=%s] not existed.", relationCode));
            }

            //取出HashValue，找到对应的关系对象，将入参中的关联实体编码从该对象关联实体集中移除
            AtomicReference<String> relationTwinCodeAtomic = new AtomicReference<>();
            associations.stream().filter(association -> relationCode.equals(association.getRelationCode()))
                    .findAny()
                    .ifPresent(association -> {

                        relationTwinCodeAtomic.set(association.getRelationTwinCode());
                        association.getRelatedEntities().removeIf(relatedEntity -> relationEntityCode.equals(relatedEntity.getRelationEntityCode()));

                        if (association.getRelatedEntities().isEmpty()) {
                            associations.remove(association);
                        }
                    });

            if (associations.isEmpty()) {
                igniteCacheAble.hashDel(relationCacheKey, ThreadLocalUtil.getEntityCode());
            } else {
                igniteCacheAble.addHashValue(relationCacheKey, ThreadLocalUtil.getEntityCode(), associations);
            }

            if (ymlPropConfig.getNebulaEnabled()) {
                removeEntityRelationFromGraph(relationCode, relationTwinCodeAtomic.get(), relationEntityCode);
            }

            refreshTwinScope();
        } catch (Exception e) {
            log.error("Remove twin entity relationship error!", e);

            throw StatusCodeException.error(StatusCode.E_BAD_REQUEST, String.format("Remove twin entity relationship error [errorMsg=%s]", e.getMessage()));
        }
    }

    @KLServiceDefinition(code = "getRelationEntityCode", name = "获取当前本体实体关联本体实体信息", category = CategoryType.RELATION, description = "获取当前本体实体关联本体实体信息")
    @KLServiceResult(code = "result", name = "结果", description = "结果", dataType = "DATASET")
    public DataSet getRelationEntityCode(
            @KLServiceParameter(code = "relationCode", name = "关系编码,多个以逗号分割", description = "关系编码,多个以逗号分割", dataType = "STRING", extraInfos = {"isRequired:false"}) String relationCode,
            @KLServiceParameter(code = "targetTwinCode", name = "目标本体code", description = "目标本体code(默认是关系定义的目标本体) ", dataType = "STRING", extraInfos = {"isRequired:false"}) String targetTwinCode,
            @KLServiceParameter(code = "recursive", name = "关是否递归返回下位本体实体", description = "关是否递归返回下位本体实体", dataType = "Boolean", extraInfos = {"isRequired:false"}) Boolean recursive,
            @KLServiceParameter(code = "includeDeleted", name = "是否返回已删除实体", description = "是否返回已删除实体", dataType = "Boolean", extraInfos = {"isRequired:false"}) Boolean includeDeleted
    ) throws Exception {
        List<String> relationCodes = null;
        if (null != relationCode) {
            if (relationCode.contains(",")) {
                relationCodes = Arrays.asList(relationCode.split(","));
            } else {
                relationCodes = Lists.newArrayList(relationCode);
            }
        }
        return getRelationEntityCode(getCode(), relationCodes, targetTwinCode, recursive, includeDeleted, this);
    }

    @KLServiceDefinition(code = "saveEntityRelationIntoGraph", name = "设置本体关系时,向图数据库Edge Type中新增一条数据", description = "设置本体关系时,向图数据库Edge Type中新增一条数据", category = CategoryType.RELATION)
    @KLServiceResult(code = "result", name = "操作结果", description = "操作结果", dataType = "NOTHING")
    public void saveEntityRelationIntoGraph(
            @KLServiceParameter(code = "relationCode", name = "关系编码", description = "关系编码", dataType = "STRING", extraInfos = {"isRequired:true"}) String relationCode,
            @KLServiceParameter(code = "relationTwinCode", name = "关联本体编码", description = "关联本体编码", dataType = "STRING", extraInfos = {"isRequired:true"}) String relationTwinCode,
            @KLServiceParameter(code = "relationEntityCode", name = "关联的实体编码", description = "关联的实体编码", dataType = "STRING", extraInfos = {"isRequired:true"}) String relationEntityCode,
            @KLServiceParameter(code = "relaPropList", name = "关系属性列表", description = "关系属性列表", dataType = "Json_Array", extraInfos = {"isRequired:true"}) List<TwinEntityRelaPropDto> relaPropList
    ) {
        TwinEntityRelaDataInsertDto relaDataInsertDto = TwinEntityRelaDataInsertDto.builder()
                .abilityCode(ymlPropConfig.getNebulaAbilityCenterCode())
                .twinCode(getCode())
                .relaTwinCode(relationTwinCode)
                .twinRelationCode(relationCode)
                .entityCode(ThreadLocalUtil.getEntityCode())
                .relaEntityCode(relationEntityCode)
                .relaPropList(relaPropList)
                .build();

        graphDBOperations.insertTwinEntityRelaData(relaDataInsertDto);
    }

    @KLServiceDefinition(code = "removeEntityRelationFromGraph", name = "删除本体实体关联实体时,从图数据库Edge Type中删除对应数据", description = "删除本体实体关联实体时,从图数据库Edge Type中删除对应数据", category = CategoryType.RELATION)
    @KLServiceResult(code = "result", name = "操作结果", description = "操作结果", dataType = "NOTHING")
    public void removeEntityRelationFromGraph(
            @KLServiceParameter(code = "relationCode", name = "关系编码", description = "关系编码", dataType = "STRING", extraInfos = {"isRequired:true"}) String relationCode,
            @KLServiceParameter(code = "relationTwinCode", name = "关联本体编码", description = "关联本体编码", dataType = "STRING", extraInfos = {"isRequired:true"}) String relationTwinCode,
            @KLServiceParameter(code = "relationEntityCode", name = "关联的实体编码", description = "关联的实体编码", dataType = "STRING", extraInfos = {"isRequired:true"}) String relationEntityCode
    ) {
        //Delete entity relation from nebula graph
        TwinEntityRelaDataDeleteDto relaDataDeleteDto = TwinEntityRelaDataDeleteDto.builder()
                .abilityCode(ymlPropConfig.getNebulaAbilityCenterCode())
                .twinCode(getCode())
                .relaTwinCode(relationTwinCode)
                .entityCode(ThreadLocalUtil.getEntityCode())
                .relaEntityCode(relationEntityCode)
                .twinRelationCode(relationCode)
                .build();

        graphDBOperations.deleteTwinEntityRelaData(relaDataDeleteDto);

        try {
            //如果删的是【知识图谱】本体的实体的关系,则删除知识图谱实体关系
            //查询当前实体信息
            DigitalTwinEntity currentEntityInfo = digitalTwinEntityMapper.getEntityByAbilityCodeAndEntityCode(getAbilityCode(), ThreadLocalUtil.getEntityCode());
            //一个实体属于多个组织时是,分隔
            String organizationId = currentEntityInfo.getOrganizationId();
            if(StrUtil.isEmpty(organizationId)){
                log.info("KnowledgeGraph-实体:{}的父组织实体不存在", ThreadLocalUtil.getEntityCode());
                return;
            }
            String[] orgIds = organizationId.split(",");
            for (String orgId : orgIds) {
                //当前实体所属的组织实体信息
                DigitalTwinEntity parentOrganizationEntity = digitalTwinEntityMapper.getById(orgId);
                log.info("KnowledgeGraph-实体:{}的父组织实体dbParentOrganizationEntity={}", ThreadLocalUtil.getEntityCode(), JSON.toJSON(parentOrganizationEntity));
                if(StringUtils.equals(parentOrganizationEntity.getTwinCode(), "KnowledgeGraph")){
                    KnowledgeGraphEdgeDataDeleteDto knowledgeGraphEdgeDataDeleteDto = KnowledgeGraphEdgeDataDeleteDto.builder()
                            .abilityCode(ymlPropConfig.getNebulaAbilityCenterCode())
                            .graphEntityCode(parentOrganizationEntity.getEntityCode())
                            .entityCode(ThreadLocalUtil.getEntityCode())
                            .relaEntityCode(relationEntityCode)
                            .rank("0")
                            .build();
                    log.info("KnowledgeGraph-deleteKnowledgeGraphEdgeData,入参={}", JSON.toJSON(knowledgeGraphEdgeDataDeleteDto));
                    graphDBOperations.deleteKnowledgeGraphEdgeData(knowledgeGraphEdgeDataDeleteDto);
                }
            }
        } catch (Exception e) {
            log.error("KnowledgeGraph-deleteKnowledgeGraphEdgeData,异常={}", e);
        }
    }

    @KLServiceDefinition(code = "getRelCodeByRelTwinCodeAndRelName", name = "根据关联本体code和关系名称获取关系code", description = "根据关联本体code和关系名称获取关系code", category = CategoryType.RELATION)
    @KLServiceResult(code = "result", name = "结果", description = "结果", dataType = "DATASET")
    public DataSet getRelCodeByRelTwinCodeAndRelName(
            @KLServiceParameter(code = "relationTwinCode", name = "关联本体code", description = "关联本体code", dataType = "STRING", extraInfos = {"isRequired:true"}) String relationTwinCode,
            @KLServiceParameter(code = "relationName", name = "关系名称", description = "关系名称", dataType = "STRING", extraInfos = {"isRequired:true"}) String relationName
    ) throws Exception {
        DataSet dataSet = new DataSet(new DataSchemaDefinition(Lists.newArrayList(new FieldDefinition("relationCode", "关系编码", "关系编码", DataType.STRING))));

        Optional<String> optional = getTwinningDefinition().getEntityReferences().getReferences().stream()
                .filter(relationshipDefinition -> relationTwinCode.equals(relationshipDefinition.getModelCode()) && relationshipDefinition.getName().contains(relationName))
                .map(RelationshipDefinition::getCode)
                .findAny();

        if (optional.isPresent()) {
            KVCollection kvCollection = new KVCollection();
            kvCollection.put("relationCode", new BasicString(optional.get()));
            dataSet.addRow(kvCollection);

            return dataSet;
        }

        return null;
    }
    //================================================Entity relation operation END=======================================//

    //================================================Entity operation START=============================================//

    @KLServiceDefinition(code = "addTwinEntity", name = "生成本体实体", description = "生成本体实体", category = CategoryType.ENTITY)
    @KLServiceResult(code = "result", name = "生成本体实体结果", description = "生成本体实体成功时返回true", dataType = "BOOLEAN")
    public Boolean addTwinEntity(
            @KLServiceParameter(code = "entityCode", name = "实体编码", description = "实体编码", dataType = "STRING", extraInfos = {"isRequired:true"}) String
                    entityCode,
            @KLServiceParameter(code = "description", name = "描述", description = "描述", dataType = "STRING", extraInfos = {"isRequired:false"}) String
                    description,
            @KLServiceParameter(code = "entityDataId", name = "entityDataId", description = "实体唯一标识", dataType = "STRING", extraInfos = {"isRequired:false"}) String
                    entityDataId,
            @KLServiceParameter(code = "entityName", name = "实体名称", description = "实体名称", dataType = "STRING", extraInfos = {"isRequired:true"}) String
                    entityName,
            @KLServiceParameter(code = "organizationId", name = "组织id", description = "组织id", dataType = "STRING", extraInfos = {"isRequired:false"}) String
                    organizationId,
            @KLServiceParameter(code = "abilityCode", name = "能力code", description = "能力code", dataType = "STRING", extraInfos = {"isRequired:false"}) String
                    abilityCode,
            @KLServiceParameter(code = "entityType", name = "实体类型 1-组织实体;2-元素实体;3-管理中心实体;4-融合实体;", description = "实体类型 1-组织实体;2-元素实体;3-管理中心实体;4-融合实体;5-实体对齐数据",
                    dataType = "INT", extraInfos = {"isRequired:false", "defaultValue:2"}) Integer entityType,
            @KLServiceParameter(code = "relationCode", name = "关系code", description = "关系code", dataType = "STRING", extraInfos = {"isRequired:false"}) String
                    relationCode,
            @KLServiceParameter(code = "relationName", name = "关系名称", description = "关系名称", dataType = "STRING", extraInfos = {"isRequired:false"}) String
                    relationName,
            @KLServiceParameter(code = "entityId", name = "实体id", description = "实体唯一id", dataType = "STRING", extraInfos = {"isRequired:false"}) String
                    entityId,
            @KLServiceParameter(code = "twinName", name = "本体名称", description = "本体名称", dataType = "STRING", extraInfos = {"isRequired:false"}) String
                    twinName,
            @KLServiceParameter(code = "generateType", name = "生成方式: 1-数据驱动生成; 2-用户页面添加;", description = "生成方式: 1-数据驱动生成; 2-用户页面添加; ",
                    dataType = "INT", extraInfos = {"isRequired:false", "defaultValue:1"}) Integer generateType,
            @KLServiceParameter(code = "primaryEntityCode", name = "主实体code", description = "主实体code", dataType = "STRING", extraInfos = {"isRequired:false"}) String
                    primaryEntityCode,
            @KLServiceParameter(code = "secondaryEntityCode", name = "副实体code", description = "副实体code", dataType = "STRING", extraInfos = {"isRequired:false"}) String
                    secondaryEntityCode,
            @KLServiceParameter(code = "userId", name = "用户id", description = "用户id", dataType = "STRING", extraInfos = {"isRequired:false"}) String
                    userId,
            @KLServiceParameter(code = "userName", name = "用户名称", description = "用户名称", dataType = "STRING", extraInfos = {"isRequired:false"}) String
                    userName
    ) throws Exception {
        if (!ThreadLocalUtil.isDigitalTwinInfoIntact()) {

            throw new StatusCodeException(StatusCode.E_BAD_REQUEST, "Execute environment is not intact[" + ThreadLocalUtil.print() + "] when add digital entity.");
        }
        if (StringUtils.isBlank(entityCode) || StringUtils.isBlank(entityName)) {

            throw StatusCodeException.error(StatusCode.E_BAD_REQUEST, "Params[entityCode, entityName, entityDataId] can't be null or empty!");
        }

        assert (StringUtils.equals(getCode(), ThreadLocalUtil.getTwinCode())) : "Add digital twin environment los control";

        if (hasTwinEntity(entityCode)) {

            log.warn("EntityCode [{}] already exist!", entityCode);

            throw StatusCodeException.error(StatusCode.E_BAD_REQUEST, "EntityCode already exist!");
        }

        LocalStoreInfo newStoreInfo = LocalStoreInfo.builder()
                .abilityCode(abilityCode != null ? abilityCode : ThreadLocalUtil.getAbilityCode())
                .twinCode(getCode())
                .entityCode(entityCode)
                /* TODO: 实体数据id 在新的产品设计中 将弃用  暂时使用twinCode代替*/
                .entityDataId(entityCode)
                .build();

        try (DigitalEntityReserver ignored = new DigitalEntityReserver(newStoreInfo)) {
            if (propertyCollection != null && !propertyCollection.isEmpty()) {
                Set<Map.Entry<String, DigitalTwinProperty>> entries = propertyCollection.entrySet();
                for (Map.Entry<String, DigitalTwinProperty> entry : entries) {
                    DigitalTwinProperty twinProperty = entry.getValue();
                    if (!AspectType.DATA_TABLE.getName().equals(twinProperty.getAspectModel().getCategory())) {
//                        ((AspectModel) twinProperty.getAspectModel()).initBuildInProperties();
                        twinProperty.getAspectModel().initializeProperties();
                    }
                }
            }

            StringBuilder lineagesPathBuilder = new StringBuilder();
            List<String> lineages = getTwinningDefinition().getEntityReferences().getLineages();
            lineages.forEach(lineage -> {
                lineagesPathBuilder.append("/").append(lineage);
            });
            lineagesPathBuilder.append("/");
            //脚本生成的实体id - 数字系统实体id
            igniteCacheAble.addValue(Constant.ENTITY_MAPPING_PRE + entityCode, entityCode);
            igniteCacheAble.addSetValue(Constant.DIGITAL_TWIN_ENTITY_CODE, entityCode);

            if (StrUtil.isEmpty(entityId)) {
                entityId = UUID.randomUUID().toString();
            }
            if (StrUtil.isEmpty(abilityCode)) {
                abilityCode = ThreadLocalUtil.getAbilityCode();
            }
            if (StrUtil.isEmpty(twinName)) {
                twinName = getName();
            }
            if (generateType == null) {
                generateType = 1;
            }

            DigitalTwinEntity organizationEntity = null;
            if (StrUtil.isNotEmpty(organizationId)) {
                organizationEntity = digitalTwinEntityMapper.getById(organizationId);
            }

            DateTime dateTime = DateUtil.date();
            DigitalTwinEntity digitalTwinEntity = DigitalTwinEntity.builder()
                    .id(entityId)
                    .entityCode(entityCode)
                    .entityName(entityName)
                    .twinId(getId())
                    .twinCode(getCode())
                    .twinName(twinName)
                    .abilityCode(abilityCode)
                    .entityDataId(getCode())
                    .generateType(generateType)
                    .createTime(dateTime)
                    .updateTime(dateTime)
                    .description(description)
                    .organizationId(organizationId)
                    .organizationCode(organizationEntity != null ? organizationEntity.getEntityCode() : null)
                    // 如果是实体对齐 audit默认未审核
                    .entityType(entityType == 5 ? 2 : entityType)
                    .audit(entityType == 5 ? 1 : null)
                    .lineagesPath(lineagesPathBuilder.toString())
                    .build();
            if (StrUtil.isNotEmpty(userId)) {
                digitalTwinEntity.setUserId(userId);
            }
            if (StrUtil.isNotEmpty(userName)) {
                digitalTwinEntity.setUserName(userName);
            }
            beforeCreateEntity(digitalTwinEntity);
            digitalTwinEntityMapper.save(digitalTwinEntity);

            // 融合实体入库
            if (4 == entityType) {
                DigitalTwinMixEntity digitalTwinEntityMix = DigitalTwinMixEntity.builder()
                        .id(entityId)
                        .mixEntityCode(entityCode)
                        .primaryEntityCode(primaryEntityCode)
                        .secondaryEntityCode(secondaryEntityCode)
                        .createTime(dateTime)
                        .updateTime(dateTime).build();

                digitalTwinMixEntityMapper.save(digitalTwinEntityMix);
            }

            if (entityType != 3) {
                Integer eType = entityType == 5 ? 2 : entityType;
                if (StrUtil.isNotEmpty(organizationId)) {
                    String[] organizationIds = organizationId.split(",");
                    for (String id : organizationIds) {
                        if (id == null || id.trim().isEmpty()) {
                            continue;
                        }
                        saveEntityRelation(entityId, entityCode, entityName, eType, id, abilityCode, dateTime, relationCode, relationName, userId);
                    }
                } else {
                    // organizationId为null 说明该实体为根节点组织实体
                    saveEntityRelation(entityId, entityCode, entityName, eType, organizationId, abilityCode, dateTime, relationCode, relationName, userId);
                }
                // 实体code：实体基本信息（编码、名称、描述、组织树、血缘链）
                Map<String, Object> baseInfo = getBaseInfo(entityCode, lineages);
                igniteCacheAble.put(Constant.ENTITY_BASE_INFO_PRE + entityCode, baseInfo);
            }
            // 实体创建事件
            twinEntityLifeCycleEvent(getCode(), entityCode, "CREATE");
            afterCreateEntity(digitalTwinEntity);
            if(entityType != 5){
                /**
                 * 实体入图数据库
                 */
                saveEntityToGraphDB(abilityCode, entityCode, entityType);
                /**
                 * 实体入向量库
                 */
                digitalTwinSkeletonService.saveEntityToVectorDB(digitalTwinEntity);
            }
            log.info("Add twin entity completed [DigitalTwinEntity = {}].", objectMapper.writeValueAsString(digitalTwinEntity));
        }

        return Boolean.TRUE;
    }

    /**
     * 实体入图数据库
     *
     * @param abilityCode
     * @param entityCode
     * @param entityType
     * @throws Exception
     */
    public void saveEntityToGraphDB(String abilityCode, String entityCode, Integer entityType) throws Exception {
        if (ymlPropConfig.getNebulaEnabled()) {
            List<TwinEntityPropertyDto> propertyList = Lists.newArrayList();
            for (String innerProperty : innerProperties) {
                propertyList.add(TwinEntityPropertyDto.builder()
                        .propertyCode(innerProperty)
                        .propertyValue(getPropertyValue(innerProperty).getStringValue())
                        .build());
            }
            //保存实体到图数据库
            saveOrUpdateTwinEntityIntoGraph(ThreadLocalUtil.getEntityCode(), propertyList);

            /**
             * 创建知识图谱组织实体时,创建edge表,表名knowledge_【组织实体code】
             *
             * 知识图谱的EDGE表智平台的关系表不一样，单独维护了一套,故此处加了判断
             */
            //添加的是组织实体 且 所属本体是知识图谱时，同时在图数据库中创建edge表
            if(StringUtils.equals(getCode(), "KnowledgeGraph") && entityType == 1){
                //添加知识图谱组织实体
                this.addKnowledgeGraphOrgEntity(abilityCode, entityCode);
            }
        }
    }

    public void afterCreateEntity(DigitalTwinEntity entity) {
        log.info("[后] 实体创建后的动作执行！ twinCode: {}, entityCode: {} ", entity.getTwinCode(), entity.getEntityCode());
    }

    public void beforeCreateEntity(DigitalTwinEntity entity) {
        log.info("[前] 实体创建前的动作执行！ twinCode: {}, entityCode: {} ", entity.getTwinCode(), entity.getEntityCode());
    }

    /**
     * 添加知识图谱组织实体
     * @param entityCode
     * @param abilityCode
     * @throws JsonProcessingException
     */
    private void addKnowledgeGraphOrgEntity(String abilityCode, String entityCode) throws JsonProcessingException {
        try {
            List<TwinEntityRelaPropDto> relaPropList = new ArrayList<>();
            /*********************************从配置中取EDGE字段-START**************************************/
            //通过知识图谱组织实体code取配置
            DigitalTwinEntityConfig configuration = configMapper.getByEntityCode("ENTITY_KnowledgeGraph");
            // 如果configuration为null，则直接创建新的配置
            if (configuration != null && StringUtils.isNotEmpty(configuration.getConfigInfo())) {
                JSONObject settingInfo = new JSONObject(configuration.getConfigInfo());
                if (settingInfo.has("KGNebulaEdgeSchema") && !settingInfo.getJSONArray("KGNebulaEdgeSchema").isEmpty()) {
                    JSONArray dataArray = settingInfo.getJSONArray("KGNebulaEdgeSchema");
                    for(int i = 0; i < dataArray.length(); i++){
                        JSONObject data = dataArray.getJSONObject( i);
                        String propertyCode = data.getString("propertyCode");
                        String propertyName = data.getString("propertyName");
                        String dataType = data.getString("dataType");
                        String allowNull = data.getString("allowNull");
                        relaPropList.add(TwinEntityRelaPropDto.builder()
                                .entityRelaPropCode(propertyCode)
                                .entityRelaPropName(propertyName)
                                .build());
                    }
                }
            }
            /*********************************从配置中取EDGE字段-END**************************************/


            //创建知识图谱的EDGE表,表名:knowledge_【组织实体code】
            KnowledgeGraphEdgeCreateDto knowledgeGraphEdgeCreateDto = KnowledgeGraphEdgeCreateDto.builder()
                    .abilityCode(abilityCode)
                    .organizationEntityCode(entityCode)
                    .relaPropList(relaPropList).build();
            log.info("knowledgeGraph-addKnowledgeGraphOrgEntity-添加知识图谱组织实体-入参={}",objectMapper.writeValueAsString(knowledgeGraphEdgeCreateDto));
            graphDBOperations.createKnowledgeGraphEdge(knowledgeGraphEdgeCreateDto);
        } catch (Exception e) {
            log.error("knowledgeGraph-addKnowledgeGraphOrgEntity-添加知识图谱组织实体-异常={}",e);
        }
    }

    @NotNull
    private Map<String, Object> getBaseInfo(String entityCode, List<String> lineages) {
        DigitalTwinEntity digitalTwinEntity = digitalTwinEntityMapper.queryEntityByCode(entityCode);

        Map<String, Object> baseInfo = new HashMap<>();
        baseInfo.put("code", entityCode);
        baseInfo.put("name", digitalTwinEntity.getEntityName());
        baseInfo.put("description", digitalTwinEntity.getDescription());
        baseInfo.put("organizationTree", getOrganizationTree(digitalTwinEntity.getId()));
        baseInfo.put("abilityCode", digitalTwinEntity.getAbilityCode());
        baseInfo.put("lineage", lineages);

        List<DigitalTwinEntityAlias> aliases = aliasMapper.listByCode(entityCode);
        if (null != aliases) {
            baseInfo.put("alias", aliases.stream().map(DigitalTwinEntityAlias::getAlias).toList());
        }
        return baseInfo;
    }

    private List<List<String>> getOrganizationTree(String entityId) {
        List<List<String>> result = new ArrayList<>();
        // 获取当前实体所属组织信息集合（可能有多个）
        List<DigitalTwinEntityRelation> entityRelations = entityRelationMapper.getEntityByAbilityCodeAndEntityId(ThreadLocalUtil.getAbilityCode(), 2, entityId);
        if (CollUtil.isNotEmpty(entityRelations)) {

            for (DigitalTwinEntityRelation entityRelation : entityRelations) {
                List<String> orgCodes = new ArrayList<>();
                fillOrgCodes(entityRelation, orgCodes);

                if (!orgCodes.isEmpty()) {
                    Collections.reverse(orgCodes);
                    result.add(orgCodes);
                }
            }
        }

        return result;
    }

    private void fillOrgCodes(DigitalTwinEntityRelation entityRelation, List<String> orgCodes) {
        // 处理组织设置为空的情况
        if (entityRelation.getOrganizationId() == null || entityRelation.getOrganizationId().isEmpty()) {
            return;
        }

        // 根据组织id获取组织信息（只有一个）
        DigitalTwinEntityRelation orgRelation = entityRelationMapper.selectOne(Wrappers.lambdaQuery(DigitalTwinEntityRelation.class)
                .eq(DigitalTwinEntityRelation::getAbilityCode, ThreadLocalUtil.getAbilityCode())
                .eq(DigitalTwinEntityRelation::getEntityType, 1)
                .eq(DigitalTwinEntityRelation::getEntityId, entityRelation.getOrganizationId())
        );
        // 组织code添加进去
        orgCodes.add(orgRelation.getEntityCode());
        if (orgRelation.getOrganizationId() != null && !orgRelation.getOrganizationId().isEmpty()) {
            // 递归获取当前组织所属组织信息集合
            DigitalTwinEntityRelation orgRelation2 = entityRelationMapper.selectOne(Wrappers.lambdaQuery(DigitalTwinEntityRelation.class)
                    .eq(DigitalTwinEntityRelation::getAbilityCode, ThreadLocalUtil.getAbilityCode())
                    .eq(DigitalTwinEntityRelation::getEntityType, 1)
                    .eq(DigitalTwinEntityRelation::getEntityId, entityRelation.getOrganizationId())
            );
            fillOrgCodes(orgRelation2, orgCodes);
        }

    }

    public void saveEntityRelation(String entityId, String entityCode, String entityName, Integer
            entityType, String organizationId,
                                   String abilityCode, Date dateTime, String relationCode, String relationName, String userId) {
        DigitalTwinEntityRelation entityRelation = entityRelationMapper.getEntityRelation(entityCode, abilityCode, organizationId);
        if (entityRelation == null) {
            entityRelation = new DigitalTwinEntityRelation();
            entityRelation.setId(idWorker.nextId() + "")
                    .setEntityId(entityId)
                    .setEntityCode(entityCode)
                    .setEntityName(entityName)
                    .setEntityType(entityType)
                    .setTwinCode(getCode())
                    .setTwinId(getId())
                    .setTwinName(getName())
                    .setManageCenterFlag(0)
                    .setAbilityCode(abilityCode)
                    .setOrganizationId(organizationId)
                    .setRelationCode(relationCode)
                    .setRelationName(relationName)
                    .setCreateTime(dateTime)
                    .setUpdateTime(dateTime);
            if (StrUtil.isNotEmpty(userId)) {
                entityRelation.setUserId(userId);
            }
            entityRelationMapper.save(entityRelation);
        } else {
            log.warn("实体关系数据已存在 entityRelation = " + entityRelation);
        }
    }

    /**
     * 实体创建事件
     *
     * @param twinCode
     * @param entityCode
     * @param status
     */
    public void twinEntityLifeCycleEvent(String twinCode, String entityCode, String status) {
        try {
            // 下线事件触发
            EventDefinition eventDefinition = getEventDefinition(Constant.DIGITAL_TWIN_ENTITY_LIFE_CYCLE_EVENT);
            if (eventDefinition == null) {
                return;
            }
            EventRouter eventRouter = EventRouter.getInstance();
            String cacheKey = eventRouter.getMatchTree().cacheKeyCreate(null, getCode(), Constant.DIGITAL_TWIN_ENTITY_LIFE_CYCLE_EVENT);
            Set<UUID> ips = eventRouter.getMatchTree().isEventSubscribe(cacheKey, null);
            if (CollUtil.isEmpty(ips)) {
                return;
            }
            DataSet dataSet = DataSetInstanceFactory.createDataSetFromDataSchema(DataSchemaDefinitionFactory.TWIN_ENTITY_LIFE_CYCLE_EVENT);
            KVCollection result = new KVCollection();
            result.put("twinCode", new BasicString(twinCode));
            result.put("entityCode", new BasicString(entityCode));
            result.put("status", new BasicString(status));
            dataSet.addRow(result);
            fireEvent(Constant.DIGITAL_TWIN_ENTITY_LIFE_CYCLE_EVENT, null, dataSet);
        } catch (Exception e) {
            log.error("Stop digital twin event error", e);
        }
    }

    /**
     * 结果中删除 属性编码#字段编码 值
     *
     * @param dataSet
     */
    private static void reducePropField(DataSet dataSet) {
        List<Map.Entry<String, IBasicType>> collect = dataSet.getFirstRow().entrySet().stream()
                .filter(stringIBasicTypeEntry -> stringIBasicTypeEntry.getValue() instanceof BasicDataSet)
                .toList();

        for (Map.Entry<String, IBasicType> entry : collect) {

            String propCode = entry.getKey();
            DataSet aspectValue = ((BasicDataSet) entry.getValue()).getValue();

            List<FieldDefinition> fields = aspectValue.getSchema().getFields();
            if (fields.isEmpty()) {
                return;
            }

            for (FieldDefinition field : fields) {
                try {
                    dataSet.removeField(propCode + "#" + field.getCode());
                } catch (Exception e) {
                    log.error("Failed to delete header data", e);
                }
            }
        }
    }

    /**
     * 结果中增加 属性编码#字段编码 值
     *
     * @param dataSet
     * @return
     */
    private static void fillPropField(DataSet dataSet) {
        List<Map.Entry<String, IBasicType>> collect = dataSet.getFirstRow().entrySet().stream()
                .filter(stringIBasicTypeEntry -> stringIBasicTypeEntry.getValue() instanceof BasicDataSet)
                .toList();

        for (Map.Entry<String, IBasicType> entry : collect) {

            String propCode = entry.getKey();
            DataSet aspectValue = ((BasicDataSet) entry.getValue()).getValue();

            List<FieldDefinition> fields = aspectValue.getSchema().getFields();
            if (fields.isEmpty()) {
                return;
            }

            for (FieldDefinition field : fields) {
                try {
                    dataSet.addField(new FieldDefinition(propCode + "#" + field.getCode(), field.getName(), field.getDescription(), field.getDataType()));
                } catch (Exception e) {
                    log.error("Failed to delete header data", e);
                }
            }
        }

        for (KVCollection kvCollection : dataSet.getData()) {

            for (Map.Entry<String, IBasicType> entry : kvCollection.entrySet()) {

                String propCode = entry.getKey();
                IBasicType value = entry.getValue();
                if (!(value instanceof BasicDataSet)) {
                    continue;
                }
                DataSet aspectValue = ((BasicDataSet) entry.getValue()).getValue();

                List<FieldDefinition> fields = aspectValue.getSchema().getFields();
                if (fields.isEmpty()) {
                    continue;
                }

                KVCollection aspectFirstRow = aspectValue.getData().getFirstRow();
                if (null == aspectFirstRow || aspectFirstRow.isEmpty()) {
                    continue;
                }

                for (Map.Entry<String, IBasicType> aspectFirstRowEntry : aspectFirstRow.entrySet()) {
                    kvCollection.put(propCode + "#" + aspectFirstRowEntry.getKey(), aspectFirstRowEntry.getValue());
                }
            }
        }
    }

    /**
     * 将结果处理成 属性编码#字段编码
     *
     * @param firstRow
     * @return
     */
    private static DataSet getPropFieldDataSet(KVCollection firstRow) {
        List<FieldDefinition> fieldDefinitions = new ArrayList<>();
        KVCollection kvCollection = new KVCollection();
        for (Map.Entry<String, IBasicType> firstRowEntry : firstRow.entrySet()) {

            String propCode = firstRowEntry.getKey();
            DataSet aspectValue = ((BasicDataSet) firstRowEntry.getValue()).getValue();

            List<FieldDefinition> fields = aspectValue.getSchema().getFields();
            if (fields.isEmpty()) {
                continue;
            }

            for (FieldDefinition field : fields) {
                fieldDefinitions.add(new FieldDefinition(propCode + "#" + field.getCode(), field.getName(), field.getDescription(), field.getDataType()));
            }

            KVCollection aspectFirstRow = aspectValue.getData().getFirstRow();
            if (null == aspectFirstRow || aspectFirstRow.isEmpty()) {
                continue;
            }

            for (Map.Entry<String, IBasicType> aspectFirstRowEntry : aspectFirstRow.entrySet()) {
                kvCollection.put(propCode + "#" + aspectFirstRowEntry.getKey(), aspectFirstRowEntry.getValue());
            }
        }

        DataSet filterDataSet = new DataSet();
        filterDataSet.setSchema(new DataSchemaDefinition(fieldDefinitions));
        filterDataSet.addRow(kvCollection);
        return filterDataSet;
    }

    private Result getResult(String abilityCode, String organizationCode, String filter, Boolean recursive) {
        // 将字符串转换为IFilter对象
        FilterCollection filterCollection = null;
        String filterPropCodes = null;
        Set<String> propCodes = new HashSet<>();
        if (null != filter && !filter.isEmpty()) {
            JSONObject jsonObject = JSONUtilities.readJSON(filter);
            filterCollection = parseFilter(jsonObject, filterCollection, propCodes);
        }

        if (!propCodes.isEmpty()) {
            filterPropCodes = String.join(",", propCodes);
        }
        // 判断当前本体 是否有过滤条件上的属性
        List<PropertyDefinition> propertyDefinitions = getTwinningDefinition().getProperties()
                .stream()
                .filter(propertyDefinition -> {
                    if (!propCodes.isEmpty()) {
                        return propCodes.contains(propertyDefinition.getCode());
                    }
                    return true;
                }).toList();
        if (propertyDefinitions.isEmpty()) {
            log.info("当前本体={}, 没有以上属性={}", this.getCode(), filterPropCodes);
            return null;
        }

        TwinEntityQuery twinEntityQuery = new TwinEntityQuery();
        twinEntityQuery.setAbilityCode(abilityCode);
        if (null != recursive && recursive) {
            // 如果递归查找，则根据血缘链字段查找
            twinEntityQuery.setLineagesPath(this.getCode());
        } else {
            // 如果非递归查找，按照本体编码查找
            twinEntityQuery.setTwinCode(this.getCode());
        }
//        twinEntityQuery.setEntityType(2);
        twinEntityQuery.setOrganizationCode(organizationCode);

        List<DigitalTwinEntity> entityList = digitalTwinEntityMapper.getDigitalTwinEntityList(twinEntityQuery);
        return new Result(entityList, filterCollection, filterPropCodes);
    }

    public FilterCollection parseFilter(JSONObject jsonObject, FilterCollection
            filterCollection, Set<String> propCodes) {
        if (!jsonObject.has("filters") || !jsonObject.has("type")) {
            log.error("Specify the query attribute face and specify the filter criteria.");
            throw CommonException.error("Specify the query attribute face and specify the filter criteria.");
        }

        String conditionType = jsonObject.getString("type");

        if ("AND".equalsIgnoreCase(conditionType)) {
            filterCollection = new AndFilterCollection();
        } else if ("OR".equalsIgnoreCase(conditionType)) {
            filterCollection = new OrFilterCollection();
        }
        if (null == filterCollection) {
            throw CommonException.error("Filtering inter-condition relationships should only be and or OR.");
        }
        JSONArray filters = jsonObject.getJSONArray("filters");
        if (!filters.isEmpty()) {
            JSONObject filterJsonObject;
            String filterType;
            String fieldName;
            RangeFilter rangeFilter;
            for (Object filterObj : filters) {

                filterJsonObject = JSONUtilities.readJSON(filterObj.toString());

                if (filterJsonObject.has("filters")) {
                    FilterCollection fc = parseFilter(filterJsonObject, null, propCodes);
                    filterCollection.addFilter(fc);
                    continue;
                } else if (!filterJsonObject.has("type") || !filterJsonObject.has("fieldName")) {
                    log.error("Specify the filter criteria type or fieldName.");
                    throw CommonException.error("Specify the filter criteria type or fieldName.");
                }
                filterType = filterJsonObject.getString("type");
                fieldName = filterJsonObject.getString("fieldName");
                String[] fieldNameArray = fieldName.split("#");
                if (fieldNameArray.length <= 1) {
                    log.error("propCode#fieldName={} format error", fieldName);
                    throw CommonException.error("propCode#fieldName=" + fieldName + " format error");
                }
                propCodes.add(fieldNameArray[0]);

                switch (filterType) {
                    case "LT":
                        if (filterJsonObject.has("caseSensitive")) {
                            rangeFilter = new RangeFilter(fieldName, RangeFilter.Type.LT, filterJsonObject.get("value"), filterJsonObject.getBoolean("caseSensitive"));
                        } else {
                            rangeFilter = new RangeFilter(fieldName, RangeFilter.Type.LT, filterJsonObject.get("value"));
                        }

                        filterCollection.addFilter(rangeFilter);
                        break;
                    case "LE":
                        if (filterJsonObject.has("caseSensitive")) {
                            rangeFilter = new RangeFilter(fieldName, RangeFilter.Type.LE, filterJsonObject.get("value"), filterJsonObject.getBoolean("caseSensitive"));
                        } else {
                            rangeFilter = new RangeFilter(fieldName, RangeFilter.Type.LE, filterJsonObject.get("value"));
                        }

                        filterCollection.addFilter(rangeFilter);
                        break;
                    case "EQ":
                        if (filterJsonObject.has("caseSensitive")) {
                            rangeFilter = new RangeFilter(fieldName, RangeFilter.Type.EQ, filterJsonObject.get("value"), filterJsonObject.getBoolean("caseSensitive"));
                        } else {
                            rangeFilter = new RangeFilter(fieldName, RangeFilter.Type.EQ, filterJsonObject.get("value"));
                        }

                        filterCollection.addFilter(rangeFilter);
                        break;
                    case "GE":
                        if (filterJsonObject.has("caseSensitive")) {
                            rangeFilter = new RangeFilter(fieldName, RangeFilter.Type.GE, filterJsonObject.get("value"), filterJsonObject.getBoolean("caseSensitive"));
                        } else {
                            rangeFilter = new RangeFilter(fieldName, RangeFilter.Type.GE, filterJsonObject.get("value"));
                        }

                        filterCollection.addFilter(rangeFilter);
                        break;
                    case "GT":
                        if (filterJsonObject.has("caseSensitive")) {
                            rangeFilter = new RangeFilter(fieldName, RangeFilter.Type.GT, filterJsonObject.get("value"), filterJsonObject.getBoolean("caseSensitive"));
                        } else {
                            rangeFilter = new RangeFilter(fieldName, RangeFilter.Type.GT, filterJsonObject.get("value"));
                        }

                        filterCollection.addFilter(rangeFilter);
                        break;
                    case "NE":
                        if (filterJsonObject.has("caseSensitive")) {
                            rangeFilter = new RangeFilter(fieldName, RangeFilter.Type.NE, filterJsonObject.get("value"), filterJsonObject.getBoolean("caseSensitive"));
                        } else {
                            rangeFilter = new RangeFilter(fieldName, RangeFilter.Type.NE, filterJsonObject.get("value"));
                        }

                        filterCollection.addFilter(rangeFilter);
                        break;
                    case "LIKE":
                        LikeFilter likeFilter = new LikeFilter(fieldName, "%" + filterJsonObject.get("value") + "%", true, true, false);
                        filterCollection.addFilter(likeFilter);
                        break;
                    case "IN":
                        if (!filterJsonObject.has("values") || !filterJsonObject.has("inclusive")) {
                            log.error("Missing data set or inclusive.");

                            throw CommonException.error("Missing data set or inclusive.");
                        }
                        if (filterJsonObject.has("caseSensitive")) {
                            filterCollection.addFilter(new SetFilter(fieldName, filterJsonObject.getJSONArray("values").toList(),
                                    filterJsonObject.getBoolean("inclusive"), filterJsonObject.getBoolean("caseSensitive")));
                        } else {
                            filterCollection.addFilter(new SetFilter(fieldName, filterJsonObject.getJSONArray("values").toList(),
                                    filterJsonObject.getBoolean("inclusive")));
                        }
                        break;
                }
            }
        }
        return filterCollection;
    }

    private record Result(List<DigitalTwinEntity> entityList, FilterCollection filterCollection,
                          String filterPropCodes) {
    }


    @KLServiceDefinition(code = "editTwinEntity", name = "编辑本体实体", description = "编辑本体实体", category = CategoryType.ENTITY)
    @KLServiceResult(code = "result", name = "编辑结果", description = "编辑成功时返回true", dataType = "BOOLEAN")
    public Boolean editTwinEntity(
            @KLServiceParameter(code = "entityCode", name = "实体编码", description = "实体编码", dataType = "STRING", extraInfos = {"isRequired:true"}) String entityCode,
            @KLServiceParameter(code = "id", name = "id", description = "id", dataType = "STRING", extraInfos = {"isRequired:true"}) String id,
            @KLServiceParameter(code = "description", name = "描述", description = "描述", dataType = "STRING", extraInfos = {"isRequired:true"}) String description,
            @KLServiceParameter(code = "entityName", name = "实体名称", description = "实体名称", dataType = "STRING", extraInfos = {"isRequired:true"}) String entityName
    ) throws Exception {
        if (!igniteCacheAble.isMember(Constant.DIGITAL_TWIN_ENTITY_CODE, entityCode)) {
            log.warn("EntityCode [{}] not exist in Redis !", entityCode);

            throw StatusCodeException.error(StatusCode.E_BAD_REQUEST, String.format("EntityCode [%s] not exist in Redis !", entityCode));
        }

        DigitalTwinEntity digitalTwinEntity = DigitalTwinEntity.builder().id(id).entityName(entityName).description(description).build();

        digitalTwinEntityMapper.update(digitalTwinEntity);

        return Boolean.TRUE;
    }

    @KLServiceDefinition(code = "hasTwinEntity", name = "本体实体是否已存在", description = "本体实体是否已存在", category = CategoryType.ENTITY)
    @KLServiceResult(code = "result", name = "判断结果", description = "实体存在时返回true", dataType = "BOOLEAN")
    public Boolean hasTwinEntity(
            @KLServiceParameter(code = "entityCode", name = "实体编码", description = "实体编码", dataType = "STRING", extraInfos = {"isRequired:true"}) String entityCode
    ) {
        if (null == entityCode || StringUtils.isBlank(entityCode)) {

            return false;
        }

        if (igniteCacheAble.isMember(Constant.DIGITAL_TWIN_ENTITY_CODE, entityCode)) {

            return true;
        }

        return null != digitalTwinEntityMapper.queryEntityByCode(entityCode);
    }

    @KLServiceDefinition(code = "saveOrUpdateTwinEntityIntoGraph", name = "生成本体实体时,向图数据库TAG中新增一条数据", description = "生成本体实体时,向图数据库TAG中新增一条数据", category = CategoryType.RELATION)
    @KLServiceResult(code = "result", name = "操作结果", description = "操作结果", dataType = "NOTHING")
    public void saveOrUpdateTwinEntityIntoGraph(
            @KLServiceParameter(code = "entityCode", name = "实体编码", description = "实体编码", dataType = "STRING", extraInfos = {"isRequired:true"}) String entityCode,
            @KLServiceParameter(code = "propertyList", name = "属性集合", description = "属性集合", dataType = "JSON_ARRAY", extraInfos = {"isRequired:true"}) List<TwinEntityPropertyDto> propertyList
    ) throws Exception {
        DigitalTwinEntity twinEntity = digitalTwinEntityMapper.queryEntityByCode(entityCode);

        List<TwinEntityPropertyDto> propList = Lists.newArrayList();
        for (Object propertyDtoJSON : propertyList) {
            TwinEntityPropertyDto twinEntityPropertyDto;
            if (!(propertyDtoJSON instanceof TwinEntityPropertyDto)) {
                twinEntityPropertyDto = objectMapper.readValue(propertyDtoJSON.toString(), TwinEntityPropertyDto.class);
            } else {
                twinEntityPropertyDto = (TwinEntityPropertyDto) propertyDtoJSON;
            }

            propList.add(TwinEntityPropertyDto.builder()
                    .propertyCode(twinEntityPropertyDto.getPropertyCode())
                    .propertyValue(twinEntityPropertyDto.getPropertyValue())
                    .build());
        }
        TwinEntityDataInsertUpdateDto entityDataInsertDto = TwinEntityDataInsertUpdateDto.builder()
                .abilityCode(ymlPropConfig.getNebulaAbilityCenterCode())
                .twinCode(getCode())
                .entityId(twinEntity.getId())//实体id
                .entityCode(entityCode)
                .entityName(twinEntity != null ? twinEntity.getEntityName() : "")
                .propertyList(propList).build();

        graphDBOperations.insertTwinEntityData(entityDataInsertDto);
    }

    @KLServiceDefinition(code = "updateTwinEntityIntoGraph", name = "设置属性值时,更新TAG中点数据", description = "设置属性值时,更新TAG中点数据", category = CategoryType.RELATION)
    @KLServiceResult(code = "result", name = "操作结果", description = "操作结果", dataType = "NOTHING")
    public void updateTwinEntityIntoGraph(
            @KLServiceParameter(code = "entityCode", name = "实体编码", description = "实体编码", dataType = "STRING", extraInfos = {"isRequired:true"}) String entityCode,
            @KLServiceParameter(code = "propertyList", name = "属性集合", description = "属性集合", dataType = "JSON_ARRAY", extraInfos = {"isRequired:true"}) List<TwinEntityPropertyDto> propertyList
    ) throws Exception {
        DigitalTwinEntity twinEntity = digitalTwinEntityMapper.queryEntityByCode(entityCode);

        List<TwinEntityPropertyDto> propList = Lists.newArrayList();
        for (Object propertyDtoJSON : propertyList) {
            TwinEntityPropertyDto twinEntityPropertyDto;
            if (!(propertyDtoJSON instanceof TwinEntityPropertyDto)) {
                twinEntityPropertyDto = objectMapper.readValue(propertyDtoJSON.toString(), TwinEntityPropertyDto.class);
            } else {
                twinEntityPropertyDto = (TwinEntityPropertyDto) propertyDtoJSON;
            }

            propList.add(TwinEntityPropertyDto.builder()
                    .propertyCode(twinEntityPropertyDto.getPropertyCode())
                    .propertyDataType(twinEntityPropertyDto.getPropertyDataType())
                    .propertyValue(twinEntityPropertyDto.getPropertyValue())
                    .build());
        }
        TwinEntityDataInsertUpdateDto entityDataInsertDto = TwinEntityDataInsertUpdateDto.builder()
                .abilityCode(abilityCode)
                .twinCode(getCode())
                .entityCode(entityCode)
                .entityName(twinEntity != null ? twinEntity.getEntityName() : "")
                .propertyList(propList).build();

        graphDBOperations.updateTwinEntityData(entityDataInsertDto);
    }

    @KLServiceDefinition(code = "removeTwinEntityFromGraph", name = "删除本体实体时,从图数据库TAG中删除对应数据", description = "删除本体实体时,从图数据库TAG中删除对应数据", category = CategoryType.RELATION)
    @KLServiceResult(code = "result", name = "删除结果", description = "删除结果", dataType = "NOTHING")
    public void removeTwinEntityFromGraph(
            @KLServiceParameter(code = "", name = "entityCode", description = "实体code", dataType = "STRING", extraInfos = {"isRequired:true"}) String entityCode
    ) throws Exception {

    }

    @KLServiceDefinition(code = "getRelaEntitiesFromGraph", name = "查询所有关联实体信息", description = "查询所有关联实体信息", category = CategoryType.RELATION)
    @KLServiceResult(code = "result", name = "查询结果", description = "查询结果", dataType = "DATASET")
    public DataSet getRelaEntitiesFromGraph(
            @KLServiceParameter(code = "relationCodes", name = "关系编码集", description = "关系编码集",
                    dataType = "String_Array", extraInfos = {"isRequired:true"}) List<String> relationCodes
    ) throws Exception {
        TwinEntityRelaDataQueryDto relaDataQueryDto = TwinEntityRelaDataQueryDto.builder()
                .abilityCode(ymlPropConfig.getNebulaAbilityCenterCode())
                .twinCode(getCode())
                .entityCode(ThreadLocalUtil.getEntityCode())
                .twinRelationCodeList(relationCodes)
                .build();

        Response response = graphDBOperations.getRelaEntitys(relaDataQueryDto);
        if (Response.COMMON_FAILED == Convert.toInt(response.getCode())) {
//            log.error("Obtain entity data from nebula graph error [errorMsg={}].", responseMap.get("message"));

            throw CommonException.error(response.getMessage());
        }

        List<FieldDefinition> fieldDefinitions = Lists.newArrayList(
                new FieldDefinition("relationEntityCode", "关联实体编码", "关联实体编码", DataType.STRING),
                new FieldDefinition("relationEntityName", "关联实体名称", "关联实体名称", DataType.STRING),
                new FieldDefinition("relationTwinCode", "关联本体编码", "关联本体编码", DataType.STRING)
        );

        List<Map<String, Object>> dataList = objectMapper.convertValue(response.getData(), new TypeReference<>() {
        });

        DataSet dataSet;
        if (CollUtil.isNotEmpty(dataList)) {

            KVCollectionList kvCollections = new KVCollectionList();
            KVCollection kvCollection;
            for (Map<String, Object> map : dataList) {

                String relaTwinCode = String.valueOf(map.get("relaTwinCode"));
                DigitalTwin digitalTwin = digitalTwinManager.getEntity(relaTwinCode);
                if (null == digitalTwin) {
//                    log.error("Cannot obtain Related [RelaTwinCode={}].", relationCodes);

                    throw CommonException.error(String.format("Cannot obtain Related [RelaTwinCode=%s].", relaTwinCode));
                }
                kvCollection = new KVCollection();
                kvCollection.put("relationEntityCode", new BasicString(String.valueOf(map.get("entityCode"))));
                kvCollection.put("relationEntityName", new BasicString(String.valueOf(map.get("entityName"))));
                kvCollection.put("relationTwinCode", new BasicString(String.valueOf(map.get("relaTwinCode"))));
                map.entrySet().removeIf(stringObjectEntry -> Lists.newArrayList("entityCode", "entityName", "relaTwinCode").contains(stringObjectEntry.getKey()));
                for (Map.Entry<String, Object> dataEntry : map.entrySet()) {

                    String key = dataEntry.getKey();
                    Object value = dataEntry.getValue();

                    DataType propertyType = digitalTwin.getPropertyType(key);
                    fieldDefinitions.add(new FieldDefinition(key, propertyType));
                    kvCollection.put(key, DataType.convertToPrimitive(value, propertyType));
                }

                kvCollections.add(kvCollection);
            }

            dataSet = new DataSet(new DataSchemaDefinition(fieldDefinitions));
            dataSet.setData(kvCollections);
        } else {
            dataSet = new DataSet(new DataSchemaDefinition(fieldDefinitions));
        }

        return dataSet;
    }
    //================================================Entity operation END====================================================//

    //================================================Property values operation START=========================================//

    /**
     * Set value and timestamp for a property. The value of any data type can be set through string value.
     *
     * @param value property value's in <code>DataSet</code> format
     * @throws Exception the give property is not exist or internal error
     */
    @KLServiceDefinition(code = "SetPropertyValue", name = "给属性设置当前值和时间戳", description = "给属性设置当前值和时间戳", category = CategoryType.ASPECT)
    @KLServiceResult(code = "result", name = "设置结果", description = "设置结果", dataType = "NOTHING")
    public void setPropertyValue(
            @KLServiceParameter(code = "propertyName", name = "本体属性名称", description = "本体属性名称", dataType = "STRING", extraInfos = {"isRequired:true"}) String propertyName,
            @KLServiceParameter(code = "aspectPropName", name = "数字模型字段名称", description = "数字模型字段名称", dataType = "STRING", extraInfos = {"isRequired:true"}) String aspectPropName,
            @KLServiceParameter(code = "value", name = "属性值", description = "属性值", dataType = "STRING", extraInfos = {"isRequired:true"}) String value,
            @KLServiceParameter(code = "timestamp", name = "时间戳", description = "时间戳（单位毫秒）", dataType = "TIMESTAMP") Long timestamp
    ) throws Exception {
        if (StringUtils.isBlank(propertyName)) {
            throw new StatusCodeException(StatusCode.E_BAD_REQUEST, "Parameter \"propertyName\" + must be set.");
        }

        PropertyDefinition definition = getPropertyDefinition(propertyName);
        if (definition == null) {
            throw new StatusCodeException(StatusCode.E_NOT_FOUND, String.format("Property [%s] not found in [%s]", propertyName, getCode()));
        }

        long currentTime;
        if (timestamp == null) {
            currentTime = System.currentTimeMillis();
        } else {
            currentTime = timestamp;
        }

        IBasicType defValue = null;

        if (null != value) {
            String dataType = propName2AspectCollection.get(propertyName).getPropertyDefinition(aspectPropName).getDataType();
            defValue = DataType.convertToPrimitive(value, DataType.lookup(dataType));
        }

        setPropertyValue(propertyName, aspectPropName, defValue, currentTime);
    }

    @KLServiceDefinition(code = "setPropertyValues", name = "给本体某个属性的多个数字模型字段赋值", description = "给本体某个属性的多个数字模型字段赋值", category = CategoryType.ASPECT)
    public void setPropertyValues(
            @KLServiceParameter(code = "propertyName", name = "本体属性", description = "本体属性", dataType = "STRING", extraInfos = {"isRequired:true"}) String propertyName,
            @KLServiceParameter(code = "aspectPropValues", name = "数字模型字段", description = SET_ASPECT_PROP_VALUES_DESC, dataType = "JSON", extraInfos = {"isRequired:true"}) JSONObject values,
            @KLServiceParameter(code = "entityCode", name = "本体实体编码", description = "本体实体编码", dataType = "STRING", extraInfos = {"isRequired:false"}) String entityCode
    ) throws Exception {
        boolean chgToOtherEntity = StringUtils.isNotBlank(entityCode);
        if (chgToOtherEntity && !hasTwinEntity(entityCode)) {

            log.warn("EntityCode [{}] doesn't exist!", entityCode);

            throw StatusCodeException.error(StatusCode.E_BAD_REQUEST, "EntityCode doesn't exist!");
        }

        if (chgToOtherEntity) {
            String entityDataId = igniteCacheAble.getString(Constant.ENTITY_MAPPING_PRE + entityCode);
            assert StringUtils.isNotBlank(entityDataId) : "Entity data id is lost.";

            LocalStoreInfo newStoreInfo = ThreadLocalUtil.getLocalStoreInfo().clone();
            newStoreInfo.setEntityCode(entityCode);
            newStoreInfo.setEntityDataId(entityDataId);

            try (DigitalEntityReserver reserver = new DigitalEntityReserver(newStoreInfo)) {

                setPropertyValues(propertyName, values);
            }
        } else {
            setPropertyValues(propertyName, values);
        }
    }

    @KLServiceDefinition(code = "getIntPropertyValue", name = "获取本体某个属性上,数字模型int类型的字段值", description = "获取本体某个属性上,数字模型int类型的字段值", category = CategoryType.ASPECT)
    @KLServiceResult(code = "result", name = "数字模型字段int值", description = "数字模型字段int值", dataType = "INT")
    public Integer getIntPropertyValue(
            @KLServiceParameter(code = "prop", name = "prop", description = "本体属性名称", dataType = "STRING", extraInfos = {"isRequired:true"}) String prop,
            @KLServiceParameter(code = "aspect", name = "aspect", description = "数字模型属性名称", dataType = "STRING", extraInfos = {"isRequired:true"}) String aspect
    ) throws Exception {
        return ((BasicInteger) getPropertyValue(prop, aspect)).getValue();
    }

    @KLServiceDefinition(code = "getDouPropertyValue", name = "获取本体某个属性上,数字模型double类型的字段值", description = "获取本体某个属性上,数字模型double类型的字段值", category = CategoryType.ASPECT)
    @KLServiceResult(code = "result", name = "数字模型字段double值", description = "数字模型字段double值", dataType = "DOUBLE")
    public Double getDouPropertyValue(
            @KLServiceParameter(code = "aspect", name = "aspect", description = "数字模型属性名称", dataType = "STRING", extraInfos = {"isRequired:true"}) String aspect,
            @KLServiceParameter(code = "prop", name = "prop", description = "本体属性名称", dataType = "STRING", extraInfos = {"isRequired:true"}) String prop
    ) throws Exception {
        return ((BasicDouble) getPropertyValue(prop, aspect)).getValue();
    }

    @KLServiceDefinition(code = "getFloPropertyValue", name = "获取本体某个属性上,数字模型float类型的字段值", description = "获取本体某个属性上,数字模型float类型的字段值", category = CategoryType.ASPECT)
    @KLServiceResult(code = "result", name = "数字模型字段float值", description = "数字模型字段float值", dataType = "FLOAT")
    public Float getFloPropertyValue(
            @KLServiceParameter(code = "prop", name = "prop", description = "本体属性名称", dataType = "STRING", extraInfos = {"isRequired:true"}) String prop,
            @KLServiceParameter(code = "aspect", name = "aspect", description = "数字模型属性名称", dataType = "STRING", extraInfos = {"isRequired:true"}) String aspect
    ) throws Exception {
        return ((BasicFloat) getPropertyValue(prop, aspect)).getValue();
    }

    @KLServiceDefinition(code = "getAspectPropertiesValueHis", name = "获取本体某个属性上,数字模型某些字段某个时间段内的历史值", description = "获取本体某个属性上,数字模型某些字段某个时间段内的历史值", category = CategoryType.ASPECT)
    @KLServiceResult(code = "result", name = "本体某个属性上,数字模型某些字段某个时间段内的历史值", description = "本体某个属性上,数字模型某些字段某个时间段内的历史值", dataType = "DATASET")
    public DataSet getAspectPropertiesValueHis(
            @KLServiceParameter(code = "twinPropCode", name = "本体属性编码", description = "本体属性编码",
                    dataType = "STRING", extraInfos = {"isRequired:true"}) String twinPropCode,
            @KLServiceParameter(code = "aspectPropertyCodes", name = "数字模型属性code,多个以英文逗号隔开", description = "数字模型属性code,多个以英文逗号隔开,为空时返回所有数字模型字段值",
                    dataType = "STRING") String aspectPropertyCodes,
            @KLServiceParameter(code = "start", name = "起始时间(时间的时间戳(秒))", description = "起始时间(时间的时间戳(秒))",
                    dataType = "LONG", extraInfos = {"isRequired:true"}) Long start,
            @KLServiceParameter(code = "end", name = "结束时间(时间的时间戳(秒))", description = "结束时间(时间的时间戳(秒))",
                    dataType = "LONG", extraInfos = {"isRequired:true"}) Long end,
            @KLServiceParameter(code = "msResolution", name = "是否毫秒，非必填，默认false", description = "是否毫秒，非必填，默认false",
                    dataType = "BOOLEAN", extraInfos = {"isRequired:false"}) Boolean msResolution,
            @KLServiceParameter(code = "aggregator", name = "计算函数", description = "<avg|max|min|mult|sum|count|dev|median|ret|exp:(a+b+c)/3.0>，默认ret(数据原值数组)",
                    dataType = "STRING", extraInfos = {"isRequired:false"}) String aggregator,
            @KLServiceParameter(code = "interval", name = "降频采点时间间隔", description = "降频采点时间间隔",
                    dataType = "STRING", extraInfos = {"isRequired:false"}) String interval,
            @KLServiceParameter(code = "aggregate", name = "降频采样聚合方法", description = "降频采样聚合方法",
                    dataType = "STRING", extraInfos = {"isRequired:false"}) String aggregate,
            @KLServiceParameter(code = "fillPolicy", name = "降频采样缺少的值补齐的方法", description = "降频采样缺少的值补齐的方法",
                    dataType = "STRING", extraInfos = {"isRequired:false"}) String fillPolicy,
            @KLServiceParameter(code = "type", name = "过滤器的类型", description = "过滤器的类型",
                    dataType = "STRING", extraInfos = {"isRequired:false"}) String type,
            @KLServiceParameter(code = "tagk", name = "指定过滤的key", description = "指定过滤的key",
                    dataType = "STRING", extraInfos = {"isRequired:false"}) String tagk,
            @KLServiceParameter(code = "filter", name = "和type相对应", description = "和type相对应",
                    dataType = "STRING", extraInfos = {"isRequired:false"}) String filter,
            @KLServiceParameter(code = "groupBy", name = "", description = "",
                    dataType = "BOOLEAN", extraInfos = {"isRequired:false"}) Boolean groupBy
    ) throws Exception {
        if (!propName2AspectCollection.containsKey(twinPropCode)) {
            log.error("Twin [{}] not contain property [{}].", getCode(), twinPropCode);

            throw StatusCodeException.error(StatusCode.E_BAD_REQUEST, String.format("Twin [%s] not contain property [%s].", getCode(), twinPropCode));
        }

        TSDBCommonQueryDto tsdbCommonQueryDto = TSDBCommonQueryDto.builder()
                .start(start)
                .end(end)
                .msResolution(msResolution)
                .aggregator(aggregator)
                .interval(interval)
                .aggregate(aggregate)
                .fillPolicy(fillPolicy)
                .type(type)
                .tagk(tagk)
                .filter(filter)
                .groupBy(groupBy)
                .abilityCode(ThreadLocalUtil.getAbilityCode())
                .entityCode(ThreadLocalUtil.getEntityCode())
                .build();

        TSDBSingleAspectQueryDto tsdbSingleAspectQueryDto = BeanUtil.copyProperties(tsdbCommonQueryDto, TSDBSingleAspectQueryDto.class);
        tsdbSingleAspectQueryDto.setTwinPropCode(twinPropCode);
        BaseAspectModel baseAspectModel = propName2AspectCollection.get(twinPropCode);
        if ("数据表".equals(baseAspectModel.getBaseModelDef().getCategory())) {
            throw new RuntimeException("数据表模型暂不支持");
        }
        AspectModel aspectModel = (AspectModel) baseAspectModel;
        return aspectModel.getAspectPropertiesValueHis(aspectPropertyCodes, tsdbSingleAspectQueryDto);
    }

    @KLServiceDefinition(code = "getPropertiesValueHis", name = "获取本体所有属性,关联的数字模型所有字段某个时间段内的历史值",
            description = "获取本体所有属性,关联的数字模型所有字段某个时间段内的历史值", category = CategoryType.ASPECT)
    @KLServiceResult(code = "result", name = "result", description = "本体所有属性关联的数字模型所有字段某个时间段内的历史值", dataType = "DATASET")
    public DataSet getPropertiesValueHis(
            @KLServiceParameter(code = "start", name = "起始时间(时间的时间戳(秒))", description = "起始时间(时间的时间戳(秒))",
                    dataType = "LONG", extraInfos = {"isRequired:true"}) Long start,
            @KLServiceParameter(code = "end", name = "结束时间(时间的时间戳(秒))", description = "结束时间(时间的时间戳(秒))",
                    dataType = "LONG", extraInfos = {"isRequired:true"}) Long end,
            @KLServiceParameter(code = "msResolution", name = "是否毫秒，非必填，默认false", description = "是否毫秒，非必填，默认false",
                    dataType = "BOOLEAN", extraInfos = {"isRequired:false"}) Boolean msResolution,
            @KLServiceParameter(code = "aggregator", name = "计算函数", description = "<avg|max|min|mult|sum|count|dev|median|ret|exp:(a+b+c)/3.0>，默认ret(数据原值数组)",
                    dataType = "STRING", extraInfos = {"isRequired:false"}) String aggregator,
            @KLServiceParameter(code = "interval", name = "降频采点时间间隔", description = "降频采点时间间隔",
                    dataType = "STRING", extraInfos = {"isRequired:false"}) String interval,
            @KLServiceParameter(code = "aggregate", name = "降频采样聚合方法", description = "降频采样聚合方法",
                    dataType = "STRING", extraInfos = {"isRequired:false"}) String aggregate,
            @KLServiceParameter(code = "fillPolicy", name = "降频采样缺少的值补齐的方法", description = "降频采样缺少的值补齐的方法",
                    dataType = "STRING", extraInfos = {"isRequired:false"}) String fillPolicy,
            @KLServiceParameter(code = "type", name = "过滤器的类型", description = "过滤器的类型",
                    dataType = "STRING", extraInfos = {"isRequired:false"}) String type,
            @KLServiceParameter(code = "tagk", name = "指定过滤的key", description = "指定过滤的key",
                    dataType = "STRING", extraInfos = {"isRequired:false"}) String tagk,
            @KLServiceParameter(code = "filter", name = "和type相对应", description = "和type相对应",
                    dataType = "STRING", extraInfos = {"isRequired:false"}) String filter,
            @KLServiceParameter(code = "groupBy", name = "结束时间(时间的时间戳(秒))", description = "结束时间(时间的时间戳(秒))",
                    dataType = "BOOLEAN", extraInfos = {"isRequired:false"}) Boolean groupBy
    ) throws Exception {
        TSDBCommonQueryDto tsdbCommonQueryDto = TSDBCommonQueryDto.builder()
                .start(start)
                .end(end)
                .msResolution(msResolution)
                .aggregator(aggregator)
                .interval(interval)
                .aggregate(aggregate)
                .fillPolicy(fillPolicy)
                .type(type)
                .tagk(tagk)
                .filter(filter)
                .groupBy(groupBy)
                .abilityCode(ThreadLocalUtil.getAbilityCode())
                .entityCode(ThreadLocalUtil.getEntityCode())
                .build();

        TSDBMultiAspectQueryDto tsdbMultiAspectQueryDto = BeanUtil.copyProperties(tsdbCommonQueryDto, TSDBMultiAspectQueryDto.class);

        Map<String, Map<String, PropertyDefinition>> propCodesAapectFieldsMap = Maps.newHashMap();
        for (Map.Entry<String, BaseAspectModel> aspectModelEntry : propName2AspectCollection.entrySet()) {
            String propCode = aspectModelEntry.getKey();
            BaseAspectModel aspectModel = aspectModelEntry.getValue();
            if ("数据表".equals(aspectModel.getBaseModelDef().getCategory())) {
                continue;
            }
            propCodesAapectFieldsMap.put(propCode, aspectModel.getPropertyDefinitions());
        }

        tsdbMultiAspectQueryDto.setPropCodesAapectFieldsMap(propCodesAapectFieldsMap);

        return tsdbPersistence.get(tsdbMultiAspectQueryDto);
    }

    @KLServiceDefinition(code = "getAspectValues", name = "获取本体某个属性上,数字模型多个字段值", description = "获取本体某个属性上,数字模型多个字段值", category = CategoryType.ASPECT)
    @KLServiceResult(code = "result", name = "本体某个属性上,数字模型多个属性值", description = "本体某个属性上,数字模型多个属性值", dataType = "DATASET")
    public DataSet getAspectValues(
            @KLServiceParameter(code = "propertyName", name = "本体属性名称", description = "本体属性名称", dataType = "STRING", extraInfos = {"isRequired:true"}) String propertyName,
            @KLServiceParameter(code = "aspectPropertyNames", name = "数字模型字段名称", description = "数字模型字段名称,多个时用英文逗号','分隔;为空时将返回数字模型所有属性的当前值", dataType = "STRING", extraInfos = {}) String aspectPropertyNames
    ) throws Exception {
        if (StringUtils.isBlank(propertyName)) {
            throw new StatusCodeException(StatusCode.E_BAD_REQUEST, "Argument[" + propertyName + "] can't be null or empty.");
        }

        if (innerProperties.contains(propertyName)) {
            return getInnerPropertyValue(propertyName);
        }

        DigitalTwinProperty twinProperty = getProperty(propertyName);
        if (null == twinProperty) {

            throw new StatusCodeException(StatusCode.E_BAD_REQUEST, String.format("Property [%s] not found in DigitalTwin[%s]", propertyName, getCode()));
        }

        if (DataType.ASPECT != twinProperty.getDataType()) {
            throw new StatusCodeException(StatusCode.E_BAD_REQUEST, String.format("Property [%s] is not a DigitalModel in DigitalTwin[%s]", propertyName, getCode()));
        }

        if (AspectType.DATA_TABLE.getName().equals(twinProperty.getAspectModel().getCategory())) {
            log.error("The property [{}] is a data table, unusable getAspectValues", propertyName);
            return null;
        }

        return ((AspectModel) twinProperty.getAspectModel()).getMultiPropertyValue(aspectPropertyNames);
    }

    @KLServiceDefinition(code = "getAllValues", name = "获取实体所有非时序属性上,数字模型所有字段值", description = "获取实体所有非时序属性上,数字模型所有字段值", category = CategoryType.ASPECT)
    @KLServiceResult(code = "result", name = "实体所有非时序属性上,数字模型所有字段值", description = "实体所有非时序属性上,数字模型所有字段值", dataType = "DATASET")
    public DataSet getAllValues() throws Exception {
        //Set schema
        List<FieldDefinition> fieldDefinitions = Lists.newArrayList();
        Set<String> propertyCodes = propName2AspectCollection.keySet();
        if (CollUtil.isNotEmpty(propertyCodes)) {

            for (String propertyCode : propertyCodes) {
                PropertyDefinition propertyDefinition = propertyDefinitionMap.get(propertyCode);

                //展示非时序属性
                /*if (propertyDefinition.getIsLogged()) {
                    continue;
                }*/
                String id;
                BaseAspectModel baseAspectModel = propName2AspectCollection.get(propertyCode);
                if ("数据表".equals(baseAspectModel.getBaseModelDef().getCategory())) {
                    id = propertyBindingDefinitionMap.get(propertyCode).getAspectId();
                } else {
                    id = propertyDefinition.getId();
                }

                FieldDefinition fieldDefinition = new FieldDefinition(id, propertyCode, propertyDefinition.getName(), propertyDefinition.getDescription(), DataType.DATASET);
                fieldDefinition.setExtraInfos(new TreeMap<>() {
                    {
                        put("category", propName2AspectCollection.get(propertyCode).getCategory());
                    }
                });
                fieldDefinitions.add(fieldDefinition);
            }
        }

        DataSchemaDefinition dataSchemaDefinition = new DataSchemaDefinition(fieldDefinitions);
        DataSet result = new DataSet(dataSchemaDefinition);

        //Add data
        KVCollection kvCollection = new KVCollection();
        if (CollUtil.isNotEmpty(propertyCodes)) {

            for (Map.Entry<String, BaseAspectModel> aspectModelEntry : propName2AspectCollection.entrySet()) {

                PropertyDefinition propertyDefinition = propertyDefinitionMap.get(aspectModelEntry.getKey());

                //展示非时序属性
                if (propertyDefinition.getIsLogged()) {
                    continue;
                }

                String propertyCode = aspectModelEntry.getKey();
                BaseAspectModel baseAspectModel = aspectModelEntry.getValue();
                if ("数据表".equals(baseAspectModel.getBaseModelDef().getCategory())) {
                    continue;
                }
                AspectModel aspectModel = (AspectModel) baseAspectModel;
                kvCollection.put(propertyCode, new BasicDataSet(aspectModel.getMultiPropertyValue(null)));
            }
        }

        result.addRow(kvCollection);

        return result;
    }

    @KLServiceDefinition(code = "filter", name = "根据本体各属性面字段当前值，筛选过滤实体", category = CategoryType.ENTITY)
    @KLServiceResult(code = "result", name = "过滤结果", dataType = "DATASET")
    public DataSet filter(
            @KLServiceParameter(code = "abilityCode", name = "能力中心编码", dataType = "STRING",
                    extraInfos = {"isRequired:true"}) String abilityCode,
            @KLServiceParameter(code = "organizationCode", name = "组织编码", dataType = "STRING",
                    extraInfos = {"isRequired:false"}) String organizationCode,
            @KLServiceParameter(code = "selectPropCodes", name = "筛选条件", description = "属性编码字符串数组", dataType = "STRING_ARRAY",
                    extraInfos = {"isRequired:false"}) List<String> selectPropCodes,
            @KLServiceParameter(code = "filter", name = "过滤条件", description = "过滤条件", dataType = "STRING",
                    extraInfos = {"isRequired:false"}) String filter,
            @KLServiceParameter(code = "sortCondition", name = "排序条件", description = "构建排序条件，组织成JSON_ARRAY格式，每一个JSON对象是一个排序条件，" +
                    "JSON属性code值为排序字段，ascending为true时为升序，为false时为降序，多个条件按照顺序排列,例如 [{\"code\":\"createTime\",\"ascending\":false}]", dataType = "JSON_ARRAY",
                    extraInfos = {"isRequired:false"}) List<JSONObject> sortCondition,
            @KLServiceParameter(code = "maxResultCount", name = "最大返回数量", description = "整型，必须，默认及最大值10000", dataType = "INT",
                    extraInfos = {"isRequired:true", "defaultValue:10000"}) Integer maxResultCount,
            @KLServiceParameter(code = "notLimitCount", name = "是否限制查询数量", description = "是否限制查询数量", dataType = "BOOLEAN",
                    extraInfos = {"isRequired:false"}) Boolean notLimitCount,
            @KLServiceParameter(code = "fillExtraInfo", name = "是否添加额外信息", description = "是否添加本体code，实体code，实体id信息", dataType = "BOOLEAN",
                    extraInfos = {"isRequired:false"}) Boolean fillExtraInfo,
            @KLServiceParameter(code = "recursive", name = "是否递归返回下位本体实体(默认false)", description = "是否递归返回下位本体实体(默认false)", dataType = "BOOLEAN",
                    extraInfos = {"isRequired:false"}) Boolean recursive) throws RuntimeException {

        log.info("filter============== abilityCode:{},organizationCode:{},selectPropCodes:{},filter:{},sortCondition:{},maxResultCount:{},notLimitCount:{},fillExtraInfo:{},recursive:{}",
                abilityCode, organizationCode, selectPropCodes, filter, sortCondition, maxResultCount, notLimitCount, fillExtraInfo, recursive);

        // 如果为null 或者 不限制数量
        if (null == notLimitCount || notLimitCount) {
            if (maxResultCount > 10000) {
                maxResultCount = 10000;
            }
        }

        // 查询符合条件的实体集合
        Result result = getResult(abilityCode, organizationCode, filter, recursive);
        if (result == null) {
            return new DataSet();
        }

        DataSet dataSet = new DataSet();
        List<PropertyDefinition> propertyDefinitions = getTwinningDefinition().getProperties()
                .stream()
                .filter(propertyDefinition -> {
                    if (null != selectPropCodes && !selectPropCodes.isEmpty()) {
                        return selectPropCodes.contains(propertyDefinition.getCode());
                    }
                    return true;
                }).toList();

        List<FieldDefinition> fileDefinitions = new ArrayList<>(propertyDefinitions);
        // 是否添加额外信息
        if (null != fillExtraInfo && fillExtraInfo) {
            fileDefinitions.add(new FieldDefinition("twinCode", "本体编码", "本体编码", DataType.STRING));
            fileDefinitions.add(new FieldDefinition("entityCode", "实体编码", "实体编码", DataType.STRING));
            fileDefinitions.add(new FieldDefinition("entityId", "实体id", "实体id", DataType.STRING));
        }

        DataSchemaDefinition schema = new DataSchemaDefinition(fileDefinitions);
        dataSet.setSchema(schema);

        LocalStoreInfo localStoreInfo = LocalStoreInfo.builder()
                .abilityCode(abilityCode)
                .twinCode(this.getCode()).build();
        for (DigitalTwinEntity entity : result.entityList()) {
            localStoreInfo.setEntityCode(entity.getEntityCode());
            localStoreInfo.setEntityDataId(entity.getEntityCode());

            try (DigitalEntityReserver ignore = new DigitalEntityReserver(localStoreInfo)) {
                DataSet allValues = getAllValues();
                // 将结果处理成 属性编码#字段编码 格式
                if (allValues.getData().isEmpty()) {
                    continue;
                }
                DataSet filterDataSet = getPropFieldDataSet(Objects.requireNonNull(allValues.getData().getFirstRow()));

                if (null != result.filterCollection()) {
                    filterDataSet.filterRows(result.filterCollection());
                }
                // 符合条件，添加到返回结果集
                if (!filterDataSet.getData().isEmpty()) {
                    if (null != fillExtraInfo && fillExtraInfo) {
                        KVCollection collection = allValues.getFirstRow();
                        collection.put("twinCode", new BasicString(entity.getTwinCode()));
                        collection.put("entityCode", new BasicString(entity.getEntityCode()));
                        collection.put("entityId", new BasicString(entity.getId()));
                        dataSet.addRow(collection);
                        continue;
                    }
                    dataSet.addRow(allValues.getFirstRow());
                }

                if (dataSet.getRowCount() >= maxResultCount) {
                    break;
                }
            } catch (Exception e) {
                log.error("Filtering failure.", e);
                throw new StatusCodeException(StatusCode.E_INTERNAL_ERROR, "Filtering failure.", e);
            }
        }

        // 排序
        if (null != sortCondition && !sortCondition.isEmpty() && !dataSet.getData().isEmpty()) {

            SortCollection sortCollection = new SortCollection();
            for (JSONObject jsonObject : sortCondition) {
                // propCode#fieldCode
                String sortFiled = jsonObject.optString("code");
                boolean ascending = jsonObject.optBoolean("ascending");

                if (!sortFiled.contains("#")) {
                    log.error("排序字段格式错误：{}", sortFiled);
                    continue;
                }
                String propCode = sortFiled.split("#")[0];

                if (dataSet.getSchema().getFields().stream().noneMatch(fieldDefinition -> fieldDefinition.getCode().equals(propCode))) {
                    log.error("排序字段不存在：{}", sortFiled);
                    continue;
                }

                sortCollection.addSort(new GenericSorter(sortFiled, ascending));
            }

            fillPropField(dataSet);

            dataSet.sortRows(sortCollection);

            reducePropField(dataSet);
        }

        return dataSet;
    }

    @KLServiceDefinition(code = "count", name = "根据本体各属性面字段当前值，统计符合过滤条件的实体数量", category = CategoryType.ENTITY)
    @KLServiceResult(code = "result", name = "过滤结果", dataType = "INT")
    public Integer count(
            @KLServiceParameter(code = "abilityCode", name = "能力中心编码", dataType = "STRING",
                    extraInfos = {"isRequired:true"}) String abilityCode,
            @KLServiceParameter(code = "organizationCode", name = "组织编码", dataType = "STRING",
                    extraInfos = {"isRequired:false"}) String organizationCode,
            @KLServiceParameter(code = "filter", name = "过滤条件", description = "过滤条件", dataType = "STRING",
                    extraInfos = {"isRequired:false"}) String filter,
            @KLServiceParameter(code = "recursive", name = "是否递归返回下位本体实体(默认false)", description = "是否递归返回下位本体实体(默认false)", dataType = "BOOLEAN",
                    extraInfos = {"isRequired:false"}) Boolean recursive) {
        Result result = getResult(abilityCode, organizationCode, filter, recursive);
        if (result == null) {
            return 0;
        }
        if (null == result.filterPropCodes) {
            return result.entityList.size();
        }

        int count = 0;
        DataSet filterDataSet;
        LocalStoreInfo localStoreInfo = LocalStoreInfo.builder()
                .abilityCode(abilityCode)
                .twinCode(this.getCode()).build();
        for (DigitalTwinEntity entity : result.entityList()) {
            localStoreInfo.setEntityCode(entity.getEntityCode());
            localStoreInfo.setEntityDataId(entity.getEntityCode());

            try (DigitalEntityReserver ignore = new DigitalEntityReserver(localStoreInfo)) {

                if (null != result.filterPropCodes()) {
                    DataSet allValues = getAllValues();

                    // 将结果处理成 属性编码#字段编码 格式
                    if (allValues.getData().isEmpty()) {
                        continue;
                    }

                    List<FieldDefinition> fieldDefinitions = new ArrayList<>();
                    KVCollection kvCollection = new KVCollection();
                    KVCollection firstRow = allValues.getData().getFirstRow();
                    for (Map.Entry<String, IBasicType> firstRowEntry : firstRow.entrySet()) {

                        String propCode = firstRowEntry.getKey();
                        DataSet aspectValue = ((BasicDataSet) firstRowEntry.getValue()).getValue();

                        List<FieldDefinition> fields = aspectValue.getSchema().getFields();
                        if (fields.isEmpty()) {
                            continue;
                        }

                        for (FieldDefinition field : fields) {
                            fieldDefinitions.add(new FieldDefinition(propCode + "#" + field.getCode(), field.getName(), field.getDescription(), field.getDataType()));
                        }

                        KVCollection aspectFirstRow = aspectValue.getData().getFirstRow();
                        if (null == aspectFirstRow || aspectFirstRow.isEmpty()) {
                            continue;
                        }

                        for (Map.Entry<String, IBasicType> aspectFirstRowEntry : aspectFirstRow.entrySet()) {
                            kvCollection.put(propCode + "#" + aspectFirstRowEntry.getKey(), aspectFirstRowEntry.getValue());
                        }
                    }

                    filterDataSet = new DataSet();
                    filterDataSet.setSchema(new DataSchemaDefinition(fieldDefinitions));
                    filterDataSet.addRow(kvCollection);
                    filterDataSet.filterRows(result.filterCollection());

                    // 符合条件，添加到返回结果集
                    if (!filterDataSet.getData().isEmpty()) {
                        count++;
                    }
                }
            } catch (Exception e) {
                log.error("Filtering failure.", e);

                count = 0;
            }
        }

        return count;
    }

    // ================================================数据表=========================================//
    @KLServiceDefinition(code = "dataQueryList", name = "数据查询", description = "数据表查询", category = CategoryType.TABLE)
    @KLServiceResult(code = "result", name = "数据列表", description = "数据列表", dataType = "Json_Array")
    public JSONArray dataQueryList(
            @KLServiceParameter(code = "pageNumber", name = "当前页数", description = "table page number，default 1.", dataType = "INT", extraInfos = {"defaultValue:0", "isRequired:true"}) Integer
                    pageNumber,
            @KLServiceParameter(code = "pageSize", name = "每页条数", description = "pagination size，default 500. max size is 10000.", dataType = "INT", extraInfos = {"defaultValue:500", "isRequired:true"}) Integer
                    pageSize,
            @KLServiceParameter(code = "whereData", name = "查询条件", description = "查询条件", dataType = "JSON", extraInfos = {"isRequired:false"}) JSONObject
                    whereData,
            @KLServiceParameter(code = "propCode", name = "本体属性code", description = "本体属性code", dataType = "String", extraInfos = {"isRequired:false"}) String
                    propCode
    ) throws Exception {
        JSONArray array = new JSONArray();
        if (propCode != null && !propCode.isEmpty()) {
            BaseAspectModel baseAspectModel = propName2AspectCollection.get(propCode);
            if (baseAspectModel == null) {
                throw CommonException.error(String.format("Twin[twinCode=%s] not found DataTableModel[propCode=%s]", getCode(), propCode));
            }
            JSONObject jsonObject = ((DataTableModel) baseAspectModel).dataQuery(pageNumber, pageSize, whereData);
            if (jsonObject != null) {
                array.put(jsonObject);
            }
        } else {
            for (Map.Entry<String, BaseAspectModel> aspectModelEntry : propName2AspectCollection.entrySet()) {
                BaseAspectModel baseAspectModel = aspectModelEntry.getValue();
                if (!"数据表".equals(baseAspectModel.getBaseModelDef().getCategory())) {
                    continue;
                }
                DataTableModel aspectModel = (DataTableModel) baseAspectModel;
                JSONObject jsonObject = aspectModel.dataQuery(pageNumber, pageSize, whereData);
                if (jsonObject == null) {
                    continue;
                }
                array.put(jsonObject);
            }
        }
        return array;
    }

    @KLServiceDefinition(code = "addDataTable", name = "数据表添加数据", description = "数据表添加数据", category = CategoryType.TABLE)
    @KLServiceResult(code = "result", name = "返回结果", description = "true: 成功，false: 失败", dataType = "Boolean")
    public Boolean addDataTable(
            @KLServiceParameter(code = "propCode", name = "本体属性code", description = "本体属性code", dataType = "String", extraInfos = {"isRequired:true"}) String propCode,
            @KLServiceParameter(code = "dataJson", name = "数据", description = "数据", dataType = "JSON_ARRAY", extraInfos = {"isRequired:true"}) List<JSONObject> dataJson
    ) throws Exception {
        BaseAspectModel dataTableModel = propName2AspectCollection.get(propCode);
        if (dataTableModel == null) {
            throw CommonException.error(String.format("Twin[twinCode=%s] not found DataTableModel[propCode=%s]", getCode(), propCode));
        }
        if (!"数据表".equals(dataTableModel.getBaseModelDef().getCategory())) {
            throw CommonException.error(String.format("Twin[twinCode=%s] this Model[propCode=%s] not DataTableModel", getCode(), propCode));
        }
        return ((DataTableModel) dataTableModel).addOrUpdateData(dataJson);
    }

    @KLServiceDefinition(code = "dataTableDelete", name = "删除数据", description = "删除数据", category = CategoryType.TABLE)
    @KLServiceResult(code = "result", name = "返回结果", description = "true: 成功，false: 失败", dataType = "Boolean")
    public Boolean dataTableDelete(
            @KLServiceParameter(code = "propCode", name = "本体属性code", description = "本体属性code", dataType = "String", extraInfos = {"isRequired:true"}) String propCode,
            @KLServiceParameter(code = "field", name = "数据表字段", description = "数据表字段", dataType = "String", extraInfos = {"isRequired:true"}) String field,
            @KLServiceParameter(code = "value", name = "字段值", description = "字段值", dataType = "String", extraInfos = {"isRequired:true"}) String value
    ) throws Exception {
        BaseAspectModel dataTableModel = propName2AspectCollection.get(propCode);
        if (dataTableModel == null) {
            throw CommonException.error(String.format("Twin[twinCode=%s] not found DataTableModel[propCode=%s]", getCode(), propCode));
        }
        if (!"数据表".equals(dataTableModel.getBaseModelDef().getCategory())) {
            throw CommonException.error(String.format("Twin[twinCode=%s] this Model[propCode=%s] not DataTableModel", getCode(), propCode));
        }
        return ((DataTableModel) dataTableModel).dataTableDelete(field, value);
    }

    @KLServiceDefinition(code = "dataDetails", name = "数据详情", description = "数据详情", category = CategoryType.TABLE)
    @KLServiceResult(code = "result", name = "返回结果", description = "key:value", dataType = "JSON")
    public JSONObject dataDetails(
            @KLServiceParameter(code = "propCode", name = "本体属性code", description = "本体属性code", dataType = "String", extraInfos = {"isRequired:true"}) String propCode,
            @KLServiceParameter(code = "id", name = "数据表id", description = "数据表id", dataType = "String", extraInfos = {"isRequired:true"}) String id
    ) throws Exception {
        BaseAspectModel dataTableModel = propName2AspectCollection.get(propCode);
        if (dataTableModel == null) {
            throw CommonException.error(String.format("Twin[twinCode=%s] not found DataTableModel[propCode=%s]", getCode(), propCode));
        }
        if (!"数据表".equals(dataTableModel.getBaseModelDef().getCategory())) {
            throw CommonException.error(String.format("Twin[twinCode=%s] this Model[propCode=%s] not DataTableModel", getCode(), propCode));
        }
        return ((DataTableModel) dataTableModel).dataDetails(id);
    }

    @KLServiceDefinition(code = "dataDetailsByKeyValue", name = "数据详情", description = "数据详情", category = CategoryType.TABLE)
    @KLServiceResult(code = "result", name = "返回结果", description = "key:value", dataType = "JSON")
    public JSONObject dataDetailsByKeyValue(
            @KLServiceParameter(code = "propCode", name = "本体属性code", description = "本体属性code", dataType = "String", extraInfos = {"isRequired:true"}) String propCode,
            @KLServiceParameter(code = "field", name = "数据表字段", description = "数据表字段", dataType = "String", extraInfos = {"isRequired:true"}) String field,
            @KLServiceParameter(code = "value", name = "字段值", description = "字段值", dataType = "String", extraInfos = {"isRequired:true"}) String value
    ) throws Exception {
        BaseAspectModel dataTableModel = propName2AspectCollection.get(propCode);
        if (dataTableModel == null) {
            throw CommonException.error(String.format("Twin[twinCode=%s] not found DataTableModel[propCode=%s]", getCode(), propCode));
        }
        if (!"数据表".equals(dataTableModel.getBaseModelDef().getCategory())) {
            throw CommonException.error(String.format("Twin[twinCode=%s] this Model[propCode=%s] not DataTableModel", getCode(), propCode));
        }
        return ((DataTableModel) dataTableModel).dataDetails(field, value);
    }

    public void deleteTableByEntityCode(String abilityCode, String entityCode) {
        if (propName2AspectCollection == null || propName2AspectCollection.isEmpty()) {
            return;
        }
        for (Map.Entry<String, BaseAspectModel> aspectModelEntry : propName2AspectCollection.entrySet()) {
            BaseAspectModel baseAspectModel = aspectModelEntry.getValue();
            if (!"数据表".equals(baseAspectModel.getBaseModelDef().getCategory())) {
                continue;
            }
            DataTableModel aspectModel = (DataTableModel) baseAspectModel;
            aspectModel.deleteTableByEntityCode(abilityCode, getCode(), entityCode);
        }
    }

    public void deleteDataTable(String propCodes) {
        if (StrUtil.isEmpty(propCodes) || propName2AspectCollection == null) {
            if (propName2AspectCollection == null) {
                log.error("==========================本体属性为空！========================");
            }
            return;
        }
        String[] array = propCodes.split(",");
        for (String propCode : array) {
            BaseAspectModel baseAspectModel = propName2AspectCollection.get(propCode);
            if (baseAspectModel == null) {
                throw CommonException.error(String.format("Twin[twinCode=%s] not found DataTableModel[propCode=%s]", getCode(), propCode));
            }
            DataTableModel aspectModel = (DataTableModel) baseAspectModel;
            aspectModel.deleteTable();
//            propName2AspectCollection.remove(propCode);
//            propertyCollection.remove(propCode);
//            propertyBindingDefinitionMap.remove(propCode);
        }
    }

    //================================================Property values operation END=========================================//

    //================================================Event operation START=========================================//
    @KLServiceDefinition(code = "fireEvent", name = "发送事件", description = "发送事件", category = CategoryType.EVENT)
    @KLServiceResult(code = "result", name = "发送事件", description = "发送事件", dataType = "NOTHING")
    @Override
    public void fireEvent(
            @KLServiceParameter(code = "eventCode", name = "事件编码", description = "事件编码", dataType = "STRING", extraInfos = {"isRequired:true"}) String eventCode,
            @KLServiceParameter(code = "dateTime", name = "事件发生事件", description = "事件发生事件", dataType = "DATETIME", extraInfos = {"isRequired:false"}) DateTime dateTime,
            @KLServiceParameter(code = "dataSet", name = "事件数据", description = "事件数据", dataType = "DATASET", extraInfos = {"isRequired:true"}) DataSet dataSet
    ) throws Exception {
        EventDefinition eventDefinition = getEventDefinition(eventCode);

        if (eventDefinition == null) {
            log.error("Twin[twinCode={}] undefined event[eventCode={}] definition.", getCode(), eventCode);
            throw CommonException.error(String.format("Twin[twinCode=%s] undefined event[eventCode=%s] definition.", getCode(), eventCode));
        }

        String entityCode = null;
        KVCollection firstRow = dataSet.getFirstRow();
        if (!firstRow.isEmpty() && firstRow.containsKey("entityCode")) {
            //兼容实体生命周期事件，entityCode不能从线程中获取
            entityCode = firstRow.getStringValue("entityCode");
        }

        DataSet eventData = DataSet.fromFieldDefinitions(eventDefinition.getFields(), dataSet);
        DtEvent dtEvent = DtEvent.builder()
                .abilityCode(ThreadLocalUtil.getAbilityCode())
                .triggerCode(getCode())
                .triggerEntityCode(entityCode != null ? entityCode : ThreadLocalUtil.getEntityCode())
                .eventCode(eventDefinition.getCode())
                .sessionId(ThreadLocalUtil.getSessionId())
                .eventTime(DateTime.now())
                .eventData(eventData)
                .sourceEntityCode(entityCode != null ? entityCode : ThreadLocalUtil.getEntityCode())
                .sourceType(getModelType())
                .build();
        String cacheKey = EventRouter.getInstance().getMatchTree().cacheKeyCreate(null, getCode(), eventCode);
        EventRouter.getInstance().sendEvent(cacheKey, dtEvent);
    }

    @KLServiceDefinition(code = "fireEventNoEventCode", name = "发送事件(不带事件code)", description = "发送事件(不带事件code)", category = CategoryType.EVENT)
    @KLServiceResult(code = "result", name = "结果", description = "结果", dataType = "NOTHING")
    @Override
    public void fireEventNoEventCode(
            @KLServiceParameter(code = "dataSet", name = "事件数据", description = "事件数据", dataType = "DATASET", extraInfos = {"isRequired:true"}) DataSet dataSet
    ) throws Exception {
        String entityCode = null;
        KVCollection firstRow = dataSet.getFirstRow();
        if (!firstRow.isEmpty() && firstRow.containsKey("entityCode")) {
            //兼容实体生命周期事件，entityCode不能从线程中获取
            entityCode = firstRow.getStringValue("entityCode");
        }

        DtEvent dtEvent = DtEvent.builder()
                .abilityCode(ThreadLocalUtil.getAbilityCode())
                .triggerCode(getCode())
                .triggerEntityCode(entityCode != null ? entityCode : ThreadLocalUtil.getEntityCode())
                .eventCode(null)
                .sessionId(ThreadLocalUtil.getSessionId())
                .eventTime(DateTime.now())
                .eventData(dataSet)
                .sourceEntityCode(entityCode != null ? entityCode : ThreadLocalUtil.getEntityCode())
                .sourceType(getModelType())
                .build();
        String cacheKey = EventRouter.getInstance().getMatchTree().cacheKeyCreate(null, getCode(), null);
        log.info("fireEventNoEventCode cacheKey={}, dtEvent={}", cacheKey, JSON.toJSON(dtEvent));
        EventRouter.getInstance().sendEvent(cacheKey, dtEvent);
    }
    //================================================Event operation END=========================================//
}
