package com.zb.kl.kldtskeleton.skeleton;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.google.common.collect.Lists;
import com.zb.kl.kldtcommons.common.Constant;
import com.zb.kl.kldtcommons.common.exceptions.CommonException;
import com.zb.kl.kldtcommons.entity.DigitalTwinEntity;
import com.zb.kl.kldtmetadata.metadata.DataSchemaDefinition;
import com.zb.kl.kldtmetadata.metadata.EventDefinition;
import com.zb.kl.kldtmetadata.metadata.FieldDefinition;
import com.zb.kl.kldtmetadata.metadata.TwinningDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.*;
import com.zb.kl.kldtmetadata.types.*;
import com.zb.kl.kldtmetadata.types.basictypes.BasicInteger;
import com.zb.kl.kldtmetadata.types.basictypes.BasicString;
import com.zb.kl.kldtmetadata.types.collections.KVCollection;
import com.zb.kl.kldtmetadata.utils.DataSchemaDefinitionFactory;
import com.zb.kl.kldtmetadata.utils.DataSetInstanceFactory;
import com.zb.kl.kldtmetadata.utils.EntityUtilities;
import com.zb.kl.kldtskeleton.config.YmlPropConfig;
import com.zb.kl.kldtskeleton.eventrouting.EventRouter;
import com.zb.kl.kldtskeleton.managers.BaseManager;
import com.zb.kl.kldtskeleton.managers.DigitalTwinManager;
import com.zb.kl.kldtskeleton.managers.ResourceManager;
import com.zb.kl.kldtskeleton.mapper.DigitalTwinEntityMapper;
import com.zb.kl.kldtskeleton.utils.IgniteCacheAble;
import com.zb.kl.kldtskeleton.utils.SpringContextUtil;
import com.zb.kl.kldtskeleton.utils.ThreadLocalUtil;
import com.zb.kl.kldtskeleton.utils.tree.Nodes;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

import static com.zb.kl.kldtskeleton.utils.tree.CompleteTreeUtils.*;

@Slf4j
@KLEventDefinitions(events = {
        @KLEventDefinition(code = Constant.ORGANIZATION_SUBENTITY_CHANGED_EVENT, name = "组织下位实体变化事件", description = "组织（直接）下位实体新增或删除时，该事件将被主动触发",
        category = EventCategory.EVENT,originType = OriginType.Builtin, eventType = EventType.ENTITY,
        fields = {
                @KLFieldDefinition(code = "twinCode", name = "本体编码", dataType = "STRING", description = "新增或删除实体的本体编码", ordinal = 1),
                @KLFieldDefinition(code = "entityCode", name = "实体编码", dataType = "STRING", description = "新增或删除实体的编码", ordinal = 2),
                @KLFieldDefinition(code = "operator", name = "动作类型", dataType = "STRING", description = "ADD:创建，REMOVE:销毁", ordinal = 3),
        })
})
@KLRelationDefinitions(relations = {
        @KLRelationDefinition(id = Constant.REF_org_include_entity, code = Constant.REF_org_include_entity, name = "包含", description = "组织包含某些实体", linkType = LinkType.O2M,
                modelId = "DigitalTwin", modelCode = "DigitalTwin", modelName = "对象", modelType = ModelType.DigitalTwin,
                memberName = "组织包含某些实体", memberType = MemberType.Relation, relationshipType = RelationshipType.ASSOCIATION, sourceCode = "DT_organization", sourceType = OriginType.Builtin),
})
@KLDigitalTwin(id = "a2c8d521d473471ba2aece630b8e9845", name = "组织", code = "DT_organization", description = "组织孪生体")
public class OrganizationModel extends DigitalTwin {

    private static final DigitalTwinEntityMapper digitalTwinEntityMapper = SpringContextUtil.getBean(DigitalTwinEntityMapper.class);

    private static final ObjectMapper objectMapper;

    private static final IgniteCacheAble igniteCacheAble;

    static {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        igniteCacheAble = SpringContextUtil.getBean(IgniteCacheAble.class);
    }


    /**
     * 判断本体是否是组织
     * @param twinCode
     * @return
     */
    public boolean isOrganization(String twinCode){
        boolean flag = false;
        try{
            String value = igniteCacheAble.getString(Convert.toStr(twinCode));
            if (null != value) {
                Map<String, Object> map = objectMapper.readValue(value, new TypeReference<>() {
                });
                TwinningDefinition twinningDefinition = objectMapper.convertValue(map.get("twin"), TwinningDefinition.class);
                flag = EntityUtilities.isOrganization(twinningDefinition);
            }

        }catch (Exception e){
            log.error("从缓存中获取组织信息失败，本体的编码为：[twinCode={}]", twinCode, e);
            throw CommonException.error(String.format("从缓存中获取组织信息失败，本体的编码为：[twinCode={}]", twinCode), e);
        }
        return flag;
    }

    /**
     * 获取组织机构树的实体code
     * @return
     */
    public String getOrgTreeEntityCode(){
        String entityCode="";
        List<DigitalTwinEntity> list = digitalTwinEntityMapper.getParentEntityCodeByEntityCodeAndAbilityCode(ThreadLocalUtil.getEntityCode(), ThreadLocalUtil.getAbilityCode(), 2);
        log.info("获取实体对象的集合为：{}", JSONObject.toJSONString(list));
        if(CollectionUtils.isEmpty(list)){
            return entityCode;
        }
        DigitalTwinEntity twinEntity = list.get(0);
        if(ObjectUtil.isEmpty(twinEntity)){
            return entityCode;
        }
        entityCode=twinEntity.getEntityCode();
        return entityCode;
    }


    /**
     * 获取组织机构树的集合
     *
     * @return
     */
    private Nodes getOranizationTreeList() {
        Nodes nodes = new Nodes();
        String abilityCode = ThreadLocalUtil.getAbilityCode();  //获取能力中心编码
        if (StrUtil.isBlank(abilityCode)) {
            return nodes;
        }
        List<DigitalTwinEntity> list = digitalTwinEntityMapper.selectList(Wrappers.lambdaQuery(DigitalTwinEntity.class).eq(DigitalTwinEntity::getEntityType, 1).eq(DigitalTwinEntity::getAbilityCode, abilityCode));
        log.info("获取组织机构树的数据：{}", JSONObject.toJSONString(list));
        if (CollectionUtils.isEmpty(list)) {
            return nodes;
        }
        List<Nodes> organization = list.stream().map(v -> {
            Nodes node = Nodes.builder()
                    .id(v.getId())
                    .parentId(v.getOrganizationId())
                    .name(v.getEntityName())
                    .code(v.getEntityCode())
                    .type("organization")
                    .build();
            return node;
        }).collect(Collectors.toList());


        nodes = buildTree(organization, null);
        return nodes;
    }


    /**
     * 实体创建/删除事件
     * @param twinCode
     * @param entityCode
     * @param operator
     */
    public void twinEntityAddOrRemoveEvent(String twinCode, String entityCode, String operator) {
        try {
            // 下线事件触发
            EventDefinition eventDefinition = getEventDefinition(Constant.ORGANIZATION_SUBENTITY_CHANGED_EVENT);
            if(eventDefinition==null){
                return;
            }
            EventRouter eventRouter = EventRouter.getInstance();
            String cacheKey=eventRouter.getMatchTree().cacheKeyCreate(null, getCode(), Constant.ORGANIZATION_SUBENTITY_CHANGED_EVENT);

            Set<UUID> ips = eventRouter.getMatchTree().isEventSubscribe(cacheKey, null);

            if(CollUtil.isEmpty(ips)){
                return;
            }

            DataSet dataSet = DataSetInstanceFactory.createDataSetFromDataSchema(DataSchemaDefinitionFactory.TWIN_ENTITY_ADD_OR_REMOVE_EVENT);
            KVCollection result=new KVCollection();
            result.put("twinCode", new BasicString(twinCode));
            result.put("entityCode", new BasicString(entityCode));
            result.put("operator", new BasicString(operator));
            dataSet.addRow(result);
            fireEvent(Constant.ORGANIZATION_SUBENTITY_CHANGED_EVENT,null,dataSet);
        } catch (Exception e) {
            log.error("Stop digital twin entity event error", e);
        }
    }


    @KLServiceDefinition(code = "getParentOrgEntityPath", name = "获取当前组织实体的上位组织实体路径", description = "获取当前组织实体的上位组织实体路径（从根节点一直追踪到当前节点）")
    @KLServiceResult(code = "result", name = "result", description = "获取当前组织实体的上位组织实体路径（从根节点一直追踪到当前节点）", dataType = "STRING")
    public String getParentOrgEntityPath() throws Exception {
        String entityCode = getOrgTreeEntityCode();  //获取实体的编码
        if (StrUtil.isBlank(entityCode)) {
            return null;
        }
        Nodes nodes = getOranizationTreeList();
        List<Nodes> list = getPathToRoot(findFirstNode(nodes, node -> node.getCode().equals(entityCode)), nodes);
        JSONArray jsonArray = new JSONArray();
        list.forEach(v -> {
            Map<String, Object> map = new HashMap<>();
            BeanUtil.copyProperties(v, map);
            map.remove("children");
            jsonArray.add(map);
        });
        return JSONObject.toJSONString(jsonArray);
    }

    @KLServiceDefinition(code = "getSubOrganizations", name = "获取当前组织的直接下位组织", description = "获取当前组织实体的直接下位组织实体集合(不做递归)")
    @KLServiceResult(code = "result", name = "result", description = "获取当前组织实体的直接下位组织实体code集合(不做递归)", dataType = "DataSet")
    public DataSet getSubOrganizations() throws Exception {
        String entityCode = getOrgTreeEntityCode();  //获取实体的编码
        if (StrUtil.isBlank(entityCode)) {
            return null;
        }
        Nodes nodes = getOranizationTreeList();
        List<Nodes> list = getDirectChildren(findFirstNode(nodes, node -> node.getCode().equals(entityCode)));
        JSONArray jsonArray = new JSONArray();
        List<FieldDefinition> fieldDefinitions = Lists.newArrayList();
        fieldDefinitions.add(new FieldDefinition("id", "孪生体实体id", DataType.STRING));
        fieldDefinitions.add(new FieldDefinition("parentId", "孪生体实体父级id", DataType.STRING));
        fieldDefinitions.add(new FieldDefinition("name", "孪生体实体名称", DataType.STRING));
        fieldDefinitions.add(new FieldDefinition("code", "孪生体实体编码", DataType.STRING));
        fieldDefinitions.add(new FieldDefinition("type", "分类", DataType.STRING));
        DataSchemaDefinition dataSchemaDefinition = new DataSchemaDefinition(fieldDefinitions);
        DataSet result = new DataSet(dataSchemaDefinition);
        list.forEach(v -> {
            Map<String, String> map = new HashMap<>();
            BeanUtil.copyProperties(v, map);
            map.remove("children");

            KVCollection kvCollection = new KVCollection();
            kvCollection.put("id",new BasicString(map.get("id")));
            kvCollection.put("parentId",new BasicString(map.get("parentId")));
            kvCollection.put("name",new BasicString(map.get("name")));
            kvCollection.put("code",new BasicString(map.get("code")));
            kvCollection.put("type",new BasicString(map.get("type")));
            result.addRow(kvCollection);
//            jsonArray.add(map);
        });
        return result;
    }

    @KLServiceDefinition(code = "getParentOrganization", name = "获取上位组织实体编码", description = "获取当前组织实体的父（上位）组织实体code")
    @KLServiceResult(code = "result", name = "result", description = "获取当前组织实体的父（上位）组织实体code；无上级组织时返回null", dataType = "STRING")
    public String getParentOrganization() throws Exception {
        String entityCode = getOrgTreeEntityCode();  //获取实体的编码
        if (StrUtil.isBlank(entityCode)) {
            return null;
        }
        Nodes nodes = getOranizationTreeList();
        Nodes directParent = getDirectParent(findFirstNode(nodes, node -> node.getCode().equals(entityCode)), nodes);
        Map<String, Object> map = new HashMap<>();
        BeanUtil.copyProperties(directParent, map);
        map.remove("children");
        return JSONObject.toJSONString(map);
    }

    @KLServiceDefinition(code = "getSubEntities", name = "获取下位元素实体集合", description = "获取当前组织的下位元素实体（可选参数：孪生体code<默认不指定>、是否递归<默认不做递归>）")
    @KLServiceResult(code = "result", name = "result", description = "获取当前组织的下位元素实体（可选参数：孪生体code<默认不指定>、是否递归<默认不做递归>）", dataType = "DATASET")
    public DataSet getSubEntities(
            @KLServiceParameter(code = "twinCode", name = "twinCode", description = "下位实体的本体编码", dataType = "STRING", extraInfos = {"isRequired:false"}) String twinCode,
            @KLServiceParameter(code = "recursive", name = "recursive", description = "是否递归(默认不做递归)", dataType = "BOOLEAN", extraInfos = {"isRequired:false", "defaultValue:false"}) Boolean recursive
                                     ) throws Exception {
        String entityCode = getOrgTreeEntityCode();  //获取实体的编码
        if (StrUtil.isBlank(entityCode)) {
            return null;
        }
        Nodes nodes = getOranizationTreeList();

        Set<String> idSets=new HashSet<>();
        if(recursive){
            List<Nodes> list = getChildren(findFirstNode(nodes, node -> node.getCode().equals(entityCode)), true);
            list.forEach(v -> {
                Map<String, Object> map = new HashMap<>();
                BeanUtil.copyProperties(v, map);
                map.remove("children");
                String id =(String) map.get("id");
                String parentId = (String) map.get("parentId");
                if(StrUtil.isNotBlank(id)){
                    idSets.add(id);
                }
                if(StrUtil.isNotBlank(parentId)){
                    idSets.add(parentId);
                }
            });
        }else {
            Nodes firstNode = findFirstNode(nodes, node -> node.getCode().equals(entityCode));
            String parentId = firstNode.getParentId();
            if(StrUtil.isNotBlank(parentId)){
                idSets.add(parentId);
            }
        }

        LambdaQueryWrapper<DigitalTwinEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(DigitalTwinEntity::getAbilityCode, ThreadLocalUtil.getAbilityCode());
        if(!CollectionUtils.isEmpty(idSets)){
            queryWrapper.in(DigitalTwinEntity::getOrganizationId, idSets);
        }
        if(StrUtil.isNotBlank(twinCode)){
            queryWrapper.eq(DigitalTwinEntity::getTwinCode, twinCode);
        }
        List<DigitalTwinEntity> resultList = digitalTwinEntityMapper.selectList(queryWrapper);
        List<FieldDefinition> fieldDefinitions = Lists.newArrayList();
        fieldDefinitions.add(new FieldDefinition("id", "孪生体实体id", DataType.STRING));
        fieldDefinitions.add(new FieldDefinition("entityCode", "孪生体实体code", DataType.STRING));
        fieldDefinitions.add(new FieldDefinition("entityName", "孪生体实体名称", DataType.STRING));
        fieldDefinitions.add(new FieldDefinition("description", "孪生体实体描述", DataType.STRING));
        fieldDefinitions.add(new FieldDefinition("organizationId", "组织id", DataType.STRING));
        DataSchemaDefinition dataSchemaDefinition = new DataSchemaDefinition(fieldDefinitions);
        DataSet result = new DataSet(dataSchemaDefinition);
        //Add data
        if(!CollectionUtils.isEmpty(resultList)){
            for(DigitalTwinEntity digitalTwinEntity:resultList){
                KVCollection kvCollection = new KVCollection();
                kvCollection.put("id",new BasicString(digitalTwinEntity.getId()));
                kvCollection.put("entityCode",new BasicString(digitalTwinEntity.getEntityCode()));
                kvCollection.put("entityName",new BasicString(digitalTwinEntity.getEntityName()));
                kvCollection.put("description",new BasicString(digitalTwinEntity.getDescription()));
                kvCollection.put("organizationId",new BasicString(digitalTwinEntity.getOrganizationId()));
                result.addRow(kvCollection);
            }
        }
        return result;

    }

    @KLServiceDefinition(code = "addSubEntity", name = "新增下位组织或元素实体", description = "为当前实体添加下位组织或元素实体")
    @KLServiceResult(code = "result", name = "操作结果", description = "操作结果", dataType = "DataSet")
    public DataSet addSubEntity(
            @KLServiceParameter(code = "newEntityName", name = "实体名称", description = "新增实体名称", dataType = "STRING", extraInfos = {"isRequired:true"}) String newEntityName,
            @KLServiceParameter(code = "newEntityCode", name = "实体编码", description = "新增实体编码", dataType = "STRING", extraInfos = {"isRequired:true"}) String newEntityCode,
            @KLServiceParameter(code = "twinCode", name = "本体code", description = "新增实体的本体code", dataType = "STRING", extraInfos = {"isRequired:true"}) String twinCode,
            @KLServiceParameter(code = "twinName", name = "本体名称", description = "新增实体的本体名称", dataType = "STRING", extraInfos = {"isRequired:true"}) String twinName,
            @KLServiceParameter(code = "description", name = "描述", description = "新增实体的描述信息", dataType = "STRING", extraInfos = {"isRequired:false"}) String description
             ) throws Exception {

        DigitalTwinEntity parentOrgEntity = digitalTwinEntityMapper.queryEntityByCode(ThreadLocalUtil.getEntityCode());
        String orgId="";
        Integer entityType=2;
        if(ObjectUtil.isNotEmpty(parentOrgEntity)){
            orgId=parentOrgEntity.getId();
        }
        boolean organizationFlag = isOrganization(twinCode);
        if(organizationFlag){
            entityType=1;
        }


        KVCollection kvCollection=new KVCollection();
        kvCollection.put("entityName", new BasicString(newEntityName));
        kvCollection.put("entityCode", new BasicString(newEntityCode));
        kvCollection.put("twinCode", new BasicString(twinCode));
        kvCollection.put("twinName", new BasicString(twinName));
        kvCollection.put("organizationId", new BasicString(orgId));
        kvCollection.put("description", new BasicString(description));
        kvCollection.put("abilityCode", new BasicString(ThreadLocalUtil.getAbilityCode()));
        kvCollection.put("entityType", new BasicInteger(entityType));
        kvCollection.put("relationCode", new BasicString("REF_org_include_entity"));
        kvCollection.put("relationName", new BasicString("包含"));
//        kvCollection.put("primaryEntityCode", new BasicString(primaryEntityCode));
//        kvCollection.put("secondaryEntityCode", new BasicString(secondaryEntityCode));
        ResourceModel entityService = ResourceManager.getInstance().getEntity("DigitalTwinEntityService");
        DataSet entity = (DataSet) entityService.executeService("addOrganizationEntity", kvCollection);

        twinEntityAddOrRemoveEvent(twinCode, newEntityCode,"ADD");
        return  entity;
    }
    @KLServiceDefinition(code = "removeSubEntity", name = "删除当前组织实体下位的组织或元素实体", description = "删除当前组织实体的直接下位组织或元素实体")
    @KLServiceResult(code = "result", name = "返回结果", description = "true: 成功，false: 失败", dataType = "Boolean")
    public Boolean removeSubEntity(
            @KLServiceParameter(code = "entityCodes", name = "实体code", description = "实体code，多个以逗号分割", dataType = "STRING", extraInfos = {"isRequired:true"}) String entityCodes
    ) throws Exception {

        ResourceModel resourceModel = ResourceManager.getInstance().getEntity("DigitalTwinEntityService");
        KVCollection kvCollection = new KVCollection();
        kvCollection.put("entityCodes", new BasicString(entityCodes));
        resourceModel.executeService("deleteEntity",kvCollection);
        Boolean result = (Boolean) resourceModel.executeService("deleteEntity",kvCollection);
        twinEntityAddOrRemoveEvent(ThreadLocalUtil.getTwinCode(), entityCodes,"REMOVE");
        return result;
    }

}
