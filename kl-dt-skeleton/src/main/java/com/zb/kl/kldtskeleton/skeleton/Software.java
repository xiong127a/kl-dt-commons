package com.zb.kl.kldtskeleton.skeleton;

import cn.hutool.core.date.StopWatch;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import com.zb.kl.kldtcommons.entity.MagicAgentTaskTools;
import com.zb.kl.kldtmetadata.metadata.annotations.KLDigitalTwin;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceParameter;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceResult;
import com.zb.kl.kldtmetadata.types.basictypes.APIResponse;
import com.zb.kl.kldtppp.entity.dto.FunctionTreeDto;
import com.zb.kl.kldtppp.tsdb.TSDBPersistence;
import com.zb.kl.kldtskeleton.common.PageInfo;
import com.zb.kl.kldtskeleton.config.YmlPropConfig;
import com.zb.kl.kldtskeleton.resource.utils.HttpUtilities;
import com.zb.kl.kldtskeleton.service.IMagicDeskServiceProvider;
import com.zb.kl.kldtskeleton.skeleton.agent.toolservice.IMagicAgentUserToolsService;
import com.zb.kl.kldtskeleton.skeleton.service.IMagicAgentTaskToolsService;
import com.zb.kl.kldtskeleton.utils.SpringContextUtil;
import com.zb.kl.kldtskeleton.utils.ThreadLocalUtil;
import com.zb.kl.kldtskeleton.utils.ThreadPoolUtil;
import lombok.AccessLevel;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;

import java.util.*;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * @date 2025/6/9 17:55
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
@Slf4j
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
@KLDigitalTwin(code = "Software", name = "软件", description = "软件")
public class Software extends DigitalTwin implements IMagicDeskServiceProvider {

    private static final TSDBPersistence tsdbPersistence = SpringContextUtil.getBean(TSDBPersistence.class);
    private static final IMagicAgentUserToolsService magicAgentUserToolsService = SpringContextUtil.getBean(IMagicAgentUserToolsService.class);
    private static final IMagicAgentTaskToolsService magicAgentTaskToolsService = SpringContextUtil.getBean(IMagicAgentTaskToolsService.class);
    // 在类中定义一个线程池
    private final ThreadPoolExecutor poolExecutor = ThreadPoolUtil.createThreadPool("Software");
    private final Map<String, Future<?>> taskMap = new HashMap<>();

    @KLServiceDefinition(code = "findTasksPageByEntiyCodeAndUserId", name = "通过实体code和用户id查询任务列表，分页", description = "通过实体code和用户id查询任务列表，分页")
    @KLServiceResult(code = "result", name = "", description = "true", dataType = "APIResponse")
    public APIResponse<PageInfo<MagicAgentTaskTools>> findTasksPageByEntiyCodeAndUserId(
            @KLServiceParameter(code = "entityCode", name = "entityCode", dataType = "STRING", extraInfos = {"isRequired: true"}) String entityCode,
            @KLServiceParameter(code = "userId", name = "userId", dataType = "STRING", extraInfos = {"isRequired: true"}) String userId,
            @KLServiceParameter(code = "pageNo", name = "pageNo", dataType = "LONG", extraInfos = {"isRequired: true"}) Long pageNo,
            @KLServiceParameter(code = "pageSize", name = "pageSize", dataType = "LONG", extraInfos = {"isRequired: true"}) Long pageSize
    ) throws Exception {
        log.info("MagicAgent.findToolsPageByEntiyCodeAndUserId入参为:entityCode={},userId={},pageNo={},pageSize={}", entityCode, userId, pageNo, pageSize);
        return APIResponse.success(magicAgentTaskToolsService.findTasksPageByEntiyCodeAndUserId(entityCode, userId, pageNo, pageSize));
    }

    /**
     * 根据log日志生成功能树-自己用,直接通过minio上log地址生成树,跳过录制过程
     * @param entityCode
     * @param logPath 录制生成的log日志minio地址,如:http://192.168.5.224/digital-twin-multimedia/C609D63BC62847069AEA9CD4C03F663C.log?X-Amz-Algorithm=AWS4-HMAC-SHA256&X-Amz-Credential=root%2F20250611%2Fus-east-1%2Fs3%2Faws4_request&X-Amz-Date=20250611T064658Z&X-Amz-Expires=604800&X-Amz-SignedHeaders=host&X-Amz-Signature=751c2bd700dbfb2b57371cfdd0196564df46b9a81d5bc7401b032fb63deff663
     */
    @KLServiceDefinition(code = "generateFunctionTree", name = "生成功能树", description = "生成功能树")
    @KLServiceResult(code = "result", name = "任务执行结果", description = "任务执行结果", dataType = "BOOLEAN")
    public APIResponse<String> generateFunctionTree(
            @KLServiceParameter(code = "entityCode", name = "entityCode", dataType = "STRING", extraInfos = {"isRequired: true"}) String entityCode,
            @KLServiceParameter(code = "logPath", name = "logPath", dataType = "STRING", extraInfos = {"isRequired: true"}) String logPath,
            @KLServiceParameter(code = "userId", name = "userId", dataType = "STRING") String userId,
            @KLServiceParameter(code = "softwareName", name = "softwareName", dataType = "STRING") String softwareName,
            @KLServiceParameter(code = "softwareDesc", name = "softwareDesc", dataType = "STRING") String softwareDesc,
            @KLServiceParameter(code = "taskId", name = "taskId", dataType = "STRING", extraInfos = {"isRequired: false"}) String taskId){
        log.info("Software.generateFunctionTree入参为:entityCode={},logPath={}, userId={}, softwareName={}, softwareDesc={}", entityCode, logPath, userId, softwareName, softwareDesc, taskId);
        return magicAgentTaskToolsService.generateFunctionTree(ThreadLocalUtil.getAbilityCode(), entityCode, logPath, taskId, userId, softwareName, softwareDesc);
    }

    @KLServiceDefinition(code = "checkTaskName", name = "校验任务名是否重复", description = "校验任务名是否重复")
    @KLServiceResult(code = "result", name = "", description = "true", dataType = "APIResponse")
    public APIResponse<Boolean> checkTaskName(
            @KLServiceParameter(code = "entityCode", name = "entityCode", dataType = "STRING", extraInfos = {"isRequired: true"}) String entityCode,
            @KLServiceParameter(code = "taskName", name = "taskName", dataType = "STRING", extraInfos = {"isRequired: true"}) String taskName
    ) throws Exception {
        log.info("checkToolExistsByEntityCodeAndToolName入参为:entityCode={},toolName={}", entityCode, taskName);
        return APIResponse.success(magicAgentTaskToolsService.checkTaskExistsByEntityCodeAndTaskName(entityCode, taskName));
    }

    /**
     * 对操作进行分解
     * @param entityCode
     */
    @KLServiceDefinition(code = "saveTask", name = "对log日志进行分解", description = "对log日志进行分解")
    @KLServiceResult(code = "result", name = "任务执行结果", description = "任务执行结果", dataType = "APIResponse")
    public APIResponse<String> saveTask(
            @KLServiceParameter(code = "entityCode", name = "entityCode", dataType = "STRING", extraInfos = {"isRequired: true"}) String entityCode,
            @KLServiceParameter(code = "userId", name = "userId", dataType = "STRING") String userId,
            @KLServiceParameter(code = "softwareName", name = "softwareName", dataType = "STRING") String softwareName,
            @KLServiceParameter(code = "softwareDesc", name = "softwareDesc", dataType = "STRING") String softwareDesc,
            @KLServiceParameter(code = "id", name = "id", description = "表id,重新时才有", dataType = "STRING", extraInfos = {"isRequired: false"}) String id,
            @KLServiceParameter(code = "jsonParam", name = "jsonParam", dataType = "JSON", extraInfos = {"isRequired:false"},
                    description = "{\"action\":\"key\",\"name\":\"输入SQL\",\"par\":\"input\",\"val\":\"SELECT * from m_dict\",\"dsc\":\"输入要执行的SQL\",\"timestamp\":\"2025-03-29T02:11:05.407Z\"}")
            org.json.JSONObject jsonParam) {
        try {
            String abilityCode = ThreadLocalUtil.getAbilityCode();

            //调用山哥工具保存录制结果
            String method = "saveRecord";
            //jsonParam格式：{"userId":"222","category":"组合场景","name":"测试_0514","description":"测试_0514"}
            APIResponse<org.json.JSONObject> invokeMagicDeskResponse = magicAgentUserToolsService.invokeMagicDesk(method, jsonParam, null);
            if (invokeMagicDeskResponse.getCode() != APIResponse.success().getCode()){
                return APIResponse.failure(-1, "调用MagicAgent保存工具失败");
            }

            //response格式:{"category":"Ppt","description":"06170946_1.0_\u672c\u5730_3","filename":"logs/events3.log","filepath":"D:\\NorinWorkspace\\AIAgent\\GoldMineDemo_client\\logs\\events3.log","id":3,"name":"06170946_1.0_\u672c\u5730_3","params":"[]"}
            org.json.JSONObject response = invokeMagicDeskResponse.getData();
            MagicAgentTaskTools magicAgentTaskTools = new MagicAgentTaskTools();
            //有id时说明是重录,没有时是新增
            if (StrUtil.isNotEmpty(id)){
                magicAgentTaskTools.setId(id);
            }else{
                magicAgentTaskTools.setId(IdUtil.fastSimpleUUID());
            }
            magicAgentTaskTools.setEntityCode(entityCode);
            magicAgentTaskTools.setUserId(userId);
            magicAgentTaskTools.setToolId(String.valueOf(response.get("id")));
            magicAgentTaskTools.setToolName(response.getString("name"));
            magicAgentTaskTools.setToolDesc(response.getString("description"));
            magicAgentTaskTools.setToolParms(response.getString("params"));
            magicAgentTaskTools.setToolCategory(response.getString("category"));
            magicAgentTaskTools.setCreateTime(new Date());
            magicAgentTaskTools.setUpdateTime(new Date());
            magicAgentTaskTools.setServiceType("1");
            magicAgentTaskTools.setToolState("1");//新建时为启用
            magicAgentTaskTools.setTaskState("1");//任务状态:1-分解中;2-已完成;3-失败
            magicAgentTaskTools.setFilePath(response.getString("filepath"));

            APIResponse taskResponse;
            taskResponse = magicAgentTaskToolsService.saveOrUpdateTask(magicAgentTaskTools, id);

            if (taskResponse.getCode() != APIResponse.success().getCode()){
                return taskResponse;
            }
            //上传后的minio文件路径
            String minioFilePath = String.valueOf(taskResponse.getData());
            magicAgentTaskTools.setMinioFilePath(minioFilePath);

            // 提交功能树解析任务到线程池，并保存
            String threadId = IdUtil.fastSimpleUUID(); // 生成唯一任务ID
            Future<?> future = poolExecutor.submit(() -> {
                StopWatch stopWatch = new StopWatch();
                stopWatch.start();
                try {
                    // 解析生成功能树
                    String taskId = magicAgentTaskTools.getId();
                    APIResponse generateFunctionTreeRes = magicAgentTaskToolsService.generateFunctionTree(abilityCode, entityCode, minioFilePath, taskId, userId, softwareName, softwareDesc);
                    //更新时间即为完成时间
                    magicAgentTaskTools.setUpdateTime(new Date());
                    if (generateFunctionTreeRes.getCode() != APIResponse.success().getCode()) {
                        // 处理异常情况
                        log.error("生成功能树失败,原因={}", generateFunctionTreeRes.getMessage());
                        // 更新 task_status 字段为 3-失败,result为异常信息
                        magicAgentTaskTools.setResult(generateFunctionTreeRes.getMessage());
                        magicAgentTaskTools.setTaskState("3");
                    } else {
                        // 更新 task_status 字段为 2-已完成,result为生成的树
                        magicAgentTaskTools.setResult(String.valueOf(generateFunctionTreeRes.getData()));
                        magicAgentTaskTools.setTaskState("2");
                    }
                    //更新表状态
                    magicAgentTaskToolsService.updateTaskById(magicAgentTaskTools);
                } catch (Exception e) {
                    log.error("解析生成功能树时发生异常", e);
                    // 更新 task_status 字段为 3-失败
                    magicAgentTaskTools.setTaskState("3");
                    magicAgentTaskTools.setResult("解析发生异常，原因：" + e.toString());
                    magicAgentTaskToolsService.updateTaskById(magicAgentTaskTools);
                } finally {
                    stopWatch.stop();
                    log.info("[entityCode={}]解析生成功能树-任务执行完成，耗时：{}ms", entityCode, stopWatch.getTotalTimeMillis());
                    //删除任务缓存
                    taskMap.remove(threadId);
                }
            });

            //保存任务ID和Future临时缓存
            taskMap.put(threadId, future);

            //更新数据库中的线程id,用于任务取消
            magicAgentTaskTools.setThreadId(threadId);
            magicAgentTaskToolsService.updateTaskById(magicAgentTaskTools);

        }catch (Exception e){
            return APIResponse.failure(-1, String.format("saveTask异常,e=%s", e));
        }
        return APIResponse.success("保存任务成功！");
    }

    /**
     * 重录任务
     * @param taskId 任务ID
     * @return 是否取消成功
     */
    @KLServiceDefinition(code = "reSaveTask", name = "重录任务", description = "重录任务")
    @KLServiceResult(code = "result", name = "结果", description = "", dataType = "APIResponse")
    public APIResponse<String> reSaveTask(
            @KLServiceParameter(code = "entityCode", name = "entityCode", dataType = "STRING", extraInfos = {"isRequired: true"}) String entityCode,
            @KLServiceParameter(code = "id", name = "id", dataType = "STRING", extraInfos = {"isRequired: true"}) String id) {
        //重录时将分解中的任务取消,如已分解完则返回失败,只能删除任务再录
        MagicAgentTaskTools magicAgentTaskTools = magicAgentTaskToolsService.getById(id);
        String taskId = magicAgentTaskTools.getThreadId();

        Future<?> future = taskMap.get(taskId);
        if (future == null) {
            //如果线程没有了也直接返回成功
            return APIResponse.success();
        }
        //中断运行中的线程
        boolean cancelled = future.cancel(true);
        if (!cancelled) {
            return APIResponse.failure(-1, "任务取消失败（已经完成或正在结束）");
        }

        //清除已完成/被取消的任务
        taskMap.remove(taskId);
        return APIResponse.success(id);
    }

    /**
     * 取消正在分解功能树的任务
     * @param taskId 任务ID
     * @return 是否取消成功
     */
    @KLServiceDefinition(code = "cancelTask", name = "取消指定的分解任务", description = "取消指定的分解任务")
    @KLServiceResult(code = "result", name = "结果", description = "", dataType = "APIResponse")
    public APIResponse<String> cancelTask(
            @KLServiceParameter(code = "entityCode", name = "entityCode", dataType = "STRING", extraInfos = {"isRequired: true"}) String entityCode,
            @KLServiceParameter(code = "taskId", name = "任务ID", dataType = "STRING", extraInfos = {"isRequired: true"}) String taskId) {
        Future<?> future = taskMap.get(taskId);
        if (future == null) {
            return APIResponse.failure(-1, "任务不存在或已结束");
        }

        boolean cancelled = future.cancel(true); // true 表示中断运行中的线程
        if (cancelled) {
            // 清除已完成/被取消的任务
            taskMap.remove(taskId);
            // 删除已入库的数据
            magicAgentTaskToolsService.deleteDataTables(ThreadLocalUtil.getAbilityCode(), entityCode, taskId);
            return APIResponse.success("任务已成功取消");
        } else {
            return APIResponse.failure(-1, "任务取消失败（已经完成或正在结束）");
        }
        //终止任务成功后删除任务参数表数据

    }

    @KLServiceDefinition(code = "deleteTaskById", name = "通过id删除任务", description = "通过id删除任务")
    @KLServiceResult(code = "result", name = "", description = "true", dataType = "APIResponse")
    public APIResponse<String> deleteTaskById(
            @KLServiceParameter(code = "entityCode", name = "entityCode", dataType = "STRING", extraInfos = {"isRequired: true"}) String entityCode,
            @KLServiceParameter(code = "idList", name = "id集合", dataType = "STRING_ARRAY", extraInfos = {"isRequired: true"}) List<String> idList
    ) throws Exception {
        log.info("Software.deleteTaskById入参为:entityCode={},idList={}", entityCode, idList);
        return magicAgentTaskToolsService.deleteTaskByIds(entityCode, idList);
    }

    /**
     * 查询功能树
     * @param entityCode
     * @return
     */
    @KLServiceDefinition(code = "getFunctionTree", name = "查询功能树", description = "查询功能树")
    @KLServiceResult(code = "result", name = "功能树", description = "功能树", dataType = "JSON")
    public JSONObject getFunctionTree(
            @KLServiceParameter(code = "entityCode", name = "会话id", description = "会话id", dataType = "STRING", extraInfos = {"isRequired:true"}) String entityCode) {
        //TODO 从时序库中根据实体code查询功能树
        JSONObject jsonObject = new JSONObject();
        FunctionTreeDto functionTreeDto = null;
        try {
            functionTreeDto = tsdbPersistence.getFunctionTree(entityCode);
        } catch (Exception e) {
            log.error("The entity[entityCode={}] failed to save time series data.",
                    ThreadLocalUtil.getEntityCode());
        }

        // 将 FunctionTreeDto 转换为 FastJSON 的 JSONObject
        if (functionTreeDto != null) {
            jsonObject = JSON.parseObject(functionTreeDto.getTreeJson());
        }

        return jsonObject;
    }

    /**
     * 根据 功能id(functionId) 获取根节点到当前节点的路径,如:阿里邮箱->写邮件->抄送->收件人->主题->你只需要在@后面输入联->发送
     */
    @KLServiceDefinition(code = "getFunctionPath", name = "获取根节点到当前节点的路径", description = "获取根节点到当前节点的路径")
    @KLServiceResult(code = "result", name = "根节点到当前节点的路径", description = "根节点到当前节点的路径", dataType = "APIResponse")
    public APIResponse getFunctionPath(@KLServiceParameter(code = "id", name = "功能id", description = "功能id", dataType = "STRING", extraInfos = {"isRequired:true"}) String id) {
        List<Map<String, Object>> functionPathList = magicAgentTaskToolsService.getFunctionPath(id);
        return APIResponse.success(functionPathList);
    }

    /**
     * 删除节点
     * 更新下一个节点的parentId->删除当前节点->将新树存到时序库
     */
    @KLServiceDefinition(code = "deleteNode", name = "删除节点", description = "删除节点")
    @KLServiceResult(code = "result", name = "删除结果", description = "删除结果", dataType = "APIResponse")
    public APIResponse deleteNode(
            @KLServiceParameter(code = "entityCode", name = "实体code", description = "会话id", dataType = "STRING", extraInfos = {"isRequired:false"}) String entityCode,
            @KLServiceParameter(code = "id", name = "功能id", description = "功能id", dataType = "STRING", extraInfos = {"isRequired:true"}) String id,
            @KLServiceParameter(code = "treeJson", name = "新树json", description = "新树json", dataType = "STRING", extraInfos = {"isRequired:true"}) String treeJson) {

        return magicAgentTaskToolsService.deleteNode(entityCode, id, treeJson);
    }

    /**
     * 更新功能树
     * 因为用的是时序库,更新即在库中再插入一条新数据,查询时查最新的数据
     * @param entityCode
     * @return
     */
    @KLServiceDefinition(code = "updateFunctionTree", name = "更新功能树", description = "更新功能树")
    @KLServiceResult(code = "result", name = "结果", description = "结果", dataType = "APIResponse")
    public APIResponse updateFunctionTree(
            @KLServiceParameter(code = "entityCode", name = "实体code", description = "会话id", dataType = "STRING", extraInfos = {"isRequired:false"}) String entityCode,
            @KLServiceParameter(code = "treeJson", name = "新树的json", description = "新树的json", dataType = "STRING", extraInfos = {"isRequired:true"}) String treeJson) {
        FunctionTreeDto functionTreeDto = null;
        try {
            functionTreeDto = tsdbPersistence.getFunctionTree(entityCode);
        } catch (Exception e) {
            log.error("The entity[entityCode={}] failed to save time series data.",
                    ThreadLocalUtil.getEntityCode());
        }

        //算法解析的结果
        String logResult = "";
        if (functionTreeDto != null) {
            logResult = functionTreeDto.getLogResult();
        }

        //入时序库
        long timestamp = System.currentTimeMillis() / 1000L; // 当前时间戳
        try {
            tsdbPersistence.saveFunctionTree(FunctionTreeDto.builder()
                    .entityCode(entityCode)
                    .logResult(logResult)
                    .treeJson(treeJson)
                    .millis(timestamp).build());
        } catch (Exception e) {
            log.error("The entity[entityCode={}] failed to save time series data.",
                    ThreadLocalUtil.getEntityCode());
        }

        return APIResponse.success("更新树成功！");
    }

    /**
     * 调用MagicAgent服务的入口方法,包含:开始录制、暂停录制、设置参数、恢复录制、停止录制
     * @param method
     * @param jsonParam
     * @return
     */
    @KLServiceDefinition(code = "saveLeafNodeToVectorDB", name = "将叶子节点保存向量库", description = "将叶子节点保存向量库")
    @KLServiceResult(code = "result", name = "", description = "true", dataType = "APIResponse")
    public APIResponse<org.json.JSONObject> saveLeafNodeToVectorDB(
            @KLServiceParameter(code = "userId", name = "userId", dataType = "STRING", extraInfos = {"isRequired: true"}) String userId,
            @KLServiceParameter(code = "nodeId", name = "nodeId", dataType = "STRING", extraInfos = {"isRequired:true"}) String nodeId) {
        log.info("Software.saveLeafNodeToVectorDB入参为:userId={},nodeId={},nodeDescribe={}", userId, nodeId);
        /**
         * 将叶子节点到根节点的描述接拼起来,中间用；连接，用于RAG召回
         * 如:点击进入写邮件主页面；在抄送栏输入邮箱地址；在收件人栏输入邮箱地址；输入邮件主题为test02；在指定位置输入测试内容test02；点击发送邮件按钮
         */
        String functionPathDesc = magicAgentTaskToolsService.getFunctionPathDesc(nodeId);

        //叶子节点入向量库
        //dataParam格式：{"ability_code":"170601929429123","twin_code":"Software","entity_code":"ENTITY_SOFTWARE_1749728068384123","user_id":"","node_id":"1749728068384123","node_describe":}
        Map<String, Object> insertPramMap = Maps.newHashMap();
        insertPramMap.put("ability_code", ThreadLocalUtil.getAbilityCode());
        insertPramMap.put("twin_code", ThreadLocalUtil.getTwinCode());
        insertPramMap.put("entity_code", ThreadLocalUtil.getEntityCode());
        insertPramMap.put("user_id", userId);
        insertPramMap.put("node_id", nodeId);
        insertPramMap.put("node_describe", functionPathDesc);

        /**
         * 修改向量库中数据
         * http://192.168.6.86:8000/kl-dt-gateway/gateway/15523003548256/twin/DT_shice_1/entity/ENTITY_yinhexi/service/SERV_manticoreSearch
         */
        Map<String, Object> insertMap = Maps.newHashMap();
        insertMap.put("operateType", "6");//6-修改
        insertMap.put("dataParam", insertPramMap);
        String insertUrl = String.format("%s/gateway/%s/twin/Software/entity/%s/service/SERV_manticoreSearch",
                SpringContextUtil.getBean(YmlPropConfig.class).getGatewayUrl(),
                ThreadLocalUtil.getAbilityCode(),
                ThreadLocalUtil.getEntityCode());
        log.info("插入向量库数据开始[url={}, request={}].", insertUrl, insertMap);
        String insertResponseStr = HttpUtilities.postWithTrace(insertUrl, JSON.toJSONString(insertMap));
        log.info("插入向量库数据结束[url={}, response={}].", insertUrl, insertResponseStr);
        return APIResponse.success();
    }

    /**
     * 调用MagicAgent服务的入口方法,包含:开始录制、暂停录制、设置参数、恢复录制、停止录制
     * @param method
     * @param jsonParam
     * @return
     */
    @KLServiceDefinition(code = "invokeMagicDesk", name = "调用MagicDesk服务的入口方法", description = "调用MagicDesk服务的入口方法,包含:开始录制、暂停录制、设置参数、恢复录制、停止录制")
    @KLServiceResult(code = "result", name = "", description = "true", dataType = "APIResponse")
    @Override
    public APIResponse<org.json.JSONObject> invokeMagicDesk(
            @KLServiceParameter(code = "method", name = "method", dataType = "STRING", extraInfos = {"isRequired: true"}) String method,
            @KLServiceParameter(code = "jsonParam", name = "jsonParam", dataType = "JSON", extraInfos = {"isRequired:false"},
                    description = "{\"action\":\"key\",\"name\":\"输入SQL\",\"par\":\"input\",\"val\":\"SELECT * from m_dict\",\"dsc\":\"输入要执行的SQL\",\"timestamp\":\"2025-03-29T02:11:05.407Z\"}")
            org.json.JSONObject jsonParam) {
        log.info("Software.invokeMagicDesk的请求参数为:method={},jsonParam={}", method, jsonParam);
        APIResponse<org.json.JSONObject> jsonObjectAPIResponse = magicAgentUserToolsService.invokeMagicDesk(method, jsonParam, "plan");
        return jsonObjectAPIResponse;
    }

    /**
     * 执行MagicTool
     * @param toolId
     * @param params
     * {"toolId":"36","params":[{"par":"param_3230cb5a","val":"2025-04-21.txt","name":"选择的文件","action":"mouse","dsc":"选择的文件"},{"par":"param_c80a28eb","val":"1323@12.com","name":"收件人邮箱","action":"key","dsc":"收件人邮箱"}]}
     * @return
     * @throws Exception
     */
    @KLServiceDefinition(code = "executeMagicTool", name = "执行MagicTool", description = "执行MagicTool")
    @KLServiceResult(code = "result", name = "执行结果:true or false", description = "true", dataType = "BOOLEAN")
    public APIResponse<org.json.JSONObject> executeMagicTool(
            @KLServiceParameter(code = "toolId", name = "toolId", description = "36", dataType = "STRING", extraInfos = {"isRequired: true"}) String toolId,
            @KLServiceParameter(code = "params", name = "执行参数", description = "[{\"par\":\"param_3230cb5a\",\"val\":\"2025-04-21.txt\",\"name\":\"选择的文件\",\"action\":\"mouse\",\"dsc\":\"选择的文件\"},{\"par\":\"param_c80a28eb\",\"val\":\"1323@12.com\",\"name\":\"收件人邮箱\",\"action\":\"key\",\"dsc\":\"收件人邮箱\"}]", dataType = "JSON_ARRAY", extraInfos = {"isRequired: true"}) List<org.json.JSONObject> params
    ) throws Exception {
        return magicAgentUserToolsService.executeMagicTool(toolId, params);
    }

    /**
     * 生成执行参数
     * @param functionIdList
     */
    @KLServiceDefinition(code = "generateExecuteParam", name = "生成规划的执行参数", description = "生成规划的执行参数")
    @KLServiceResult(code = "result", name = "任务执行结果", description = "任务执行结果", dataType = "BOOLEAN")
    public APIResponse<String> generateExecuteParam(
            @KLServiceParameter(code = "functionIdList", name = "叶子节点id集合", dataType = "STRING_ARRAY", extraInfos = {"isRequired: true"}) List<String> functionIdList){
        log.info("Software.generateExecuteParam入参为:functionIdList={}", functionIdList);
        return magicAgentTaskToolsService.generateExecuteParam(ThreadLocalUtil.getAbilityCode(), functionIdList);
    }

}
