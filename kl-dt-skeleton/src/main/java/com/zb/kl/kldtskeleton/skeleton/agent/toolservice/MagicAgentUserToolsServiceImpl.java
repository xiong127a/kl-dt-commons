package com.zb.kl.kldtskeleton.skeleton.agent.toolservice;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.kldtcommons.common.exceptions.CommonException;
import com.zb.kl.kldtcommons.entity.MagicAgentUserTools;
import com.zb.kl.kldtcommons.entity.vo.MagicAgentUserToolsVo;
import com.zb.kl.kldtmetadata.metadata.AiToolsDefinition;
import com.zb.kl.kldtmetadata.metadata.AiToolsServiceDefinition;
import com.zb.kl.kldtmetadata.types.basictypes.APIResponse;
import com.zb.kl.kldtskeleton.common.PageInfo;
import com.zb.kl.kldtskeleton.mapper.MagicAgentUserToolsMapper;
import com.zb.kl.kldtskeleton.utils.PageUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class MagicAgentUserToolsServiceImpl extends ServiceImpl<MagicAgentUserToolsMapper, MagicAgentUserTools> implements IMagicAgentUserToolsService {

    private final MagicAgentUserToolsMapper magicAgentUserToolsMapper;

    @Override
    public Boolean checkToolExistsByEntityCodeAndToolName(String entityCode, String toolName) {
        LambdaQueryWrapper<MagicAgentUserTools> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MagicAgentUserTools::getEntityCode, entityCode)
                .eq(MagicAgentUserTools::getToolName, toolName);
        return count(wrapper) > 0;
    }

    @Override
    public APIResponse saveMagicAgentUserTool(MagicAgentUserTools magicAgentUserTools) {
        magicAgentUserTools.setId(UUID.randomUUID().toString());
        magicAgentUserTools.setCreateTime(new Date());
        magicAgentUserTools.setToolState("1");//新建时为启用
        /**
         * 自定义工具的code为空时，自动生成
         * 对于山哥智能体是没有code的，自己生成一个
         */
        String toolCode = null;
        if (StrUtil.isEmpty(magicAgentUserTools.getToolCode())) {
            toolCode = "magicAgentTool_" + UUID.randomUUID();
        }else{
            toolCode = magicAgentUserTools.getToolCode();
        }
        magicAgentUserTools.setToolCode(toolCode);
        if (save(magicAgentUserTools)) {
            return APIResponse.success(toolCode);
        } else {
            return APIResponse.failure(-1, "添加失败！");
        }
    }

    @Override
    public APIResponse deleteMagicAgentUserToolsByToolCodes(List<String> toolCodes) {
        magicAgentUserToolsMapper.deleteByToolCodes(toolCodes);
        return APIResponse.success("删除成功！");
    }

    @Override
    public APIResponse<String> updateMagicAgentUserToolByToolCode(MagicAgentUserTools vo) {
        if (StrUtil.isEmpty(vo.getToolCode())){
            return APIResponse.failure(-1, "toolCode不能为空！");
        }
        magicAgentUserToolsMapper.updateByToolCode(vo);
        return APIResponse.success("更新成功!");
    }

    @Override
    public PageInfo<MagicAgentUserToolsVo> findToolsPageByEntiyCodeAndUserId(String entityCode, String userId, Long pageNo, Long pageSize) {
        LambdaQueryWrapper<MagicAgentUserTools> wrapper = new LambdaQueryWrapper<>();
        // 通过toolCodes、userId查询
        wrapper.eq(MagicAgentUserTools::getEntityCode, entityCode)
               .eq(MagicAgentUserTools::getUserId, userId);

        Page<MagicAgentUserTools> pageResult = this.page(new Page<>(pageNo, pageSize), wrapper);

        // 转换结果为MagicAgentUserToolsVo
        List<MagicAgentUserToolsVo> voList = pageResult.getRecords().stream()
            .map(this::convertToVo)
            .collect(Collectors.toList());

        voList.addAll(getBuiltinTools());

        return PageUtils.getPageList(voList, pageNo, pageSize);
    }

    /**
     * 查询内置工具列表
     * @return
     */
    private List<MagicAgentUserToolsVo> getBuiltinTools() {
        //该接口是边缘端直接调用engine
        String engineIp = "127.0.0.1";
        String url = "http://" + engineIp + ":7667/kunlun/tools/list";
        List<MagicAgentUserToolsVo> retList = new ArrayList<>();
        try {
            String respStr = HttpUtil.get(url);
            if (StrUtil.isNotEmpty(respStr)) {
                com.alibaba.fastjson.JSONObject jsonObject = JSON.parseObject(respStr);
                int code = jsonObject.getInteger("code");
                if (code == 0) {
                    List<AiToolsDefinition> aiToolsDefinitions = JSON.parseArray(jsonObject.getString("data"), AiToolsDefinition.class);
                    if (aiToolsDefinitions != null && !aiToolsDefinitions.isEmpty()) {
                        AiToolsDefinition aiToolsDefinition = aiToolsDefinitions.get(0);
                        for (AiToolsServiceDefinition service : aiToolsDefinition.getAiToolsServices()) {
                            //不可见时跳过
                            if (!service.getVisibleFlag()){
                                continue;
                            }
                            MagicAgentUserToolsVo magicAgentUserTools = new MagicAgentUserToolsVo();
                            magicAgentUserTools.setToolCode(service.getCode());
                            magicAgentUserTools.setToolName(service.getName());
                            magicAgentUserTools.setToolDesc(service.getDescription());
                            magicAgentUserTools.setToolType("1");
                            retList.add(magicAgentUserTools);
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.error("Http url [{}] request engine error. Error reason is [{}].", url, e.getMessage(), e);
            throw CommonException.error(String.format("Http url [%s] request engine error. Error reason is [%s]", url, e.getMessage()), e);
        }
        return retList;
    }

    private MagicAgentUserToolsVo convertToVo(MagicAgentUserTools entity) {
        MagicAgentUserToolsVo vo = new MagicAgentUserToolsVo();
        // 复制基础字段
        vo.setId(entity.getId());
        vo.setUserId(entity.getUserId());
        vo.setCreateTime(entity.getCreateTime());
        vo.setToolType(entity.getToolType());
        vo.setServiceType(entity.getServiceType());
        vo.setToolCode(entity.getToolCode());
        vo.setToolId(entity.getToolId());
        vo.setToolName(entity.getToolName());
        vo.setToolDesc(entity.getToolDesc());
        vo.setToolState(entity.getToolState());
        vo.setToolCategory(entity.getToolCategory());

        // 将toolParms转为List<Map>
        if (StrUtil.isNotEmpty(entity.getToolParms())) {
            try {
                ObjectMapper objectMapper = new ObjectMapper();
                vo.setToolParmsList(objectMapper.readValue(entity.getToolParms(), new TypeReference<>() {}));
            } catch (Exception e) {
                log.error("Failed to parse toolParms: {}", entity.getToolParms(), e);
                vo.setToolParmsList(Collections.emptyList());
            }
        } else {
            vo.setToolParmsList(Collections.emptyList());
        }

        return vo;
    }

    /**
     * 调用MagicDesk服务
     *
     * @param method
     * @param request
     * @param agentType 智能体类型: “run”-执行智能体;“plan”-规划智能体
     *                  因为执行智能体录制时能标记参数,规划智能体生成功能树录制时是自动识别参数,所以录制要区分开，默认为plan
     * @return
     */
    @Override
    public APIResponse<JSONObject> invokeMagicDesk(String method, JSONObject request, String agentType) {
        Map<String, String> methodUrls = Map.of(
            "startRecord", "http://localhost:5000/api/record/" + (agentType != null ? agentType + "/0" : "plan/0"), //开始录制
            "pauseRecord", "http://localhost:5000/api/pauserecord", //暂停录制
            "setParm", "http://localhost:5000/api/setparm", //设置参数
            "recoveryRecord", "http://localhost:5000/api/recoveryrecord", //恢复录制
            "stopRecord", "http://localhost:5000/api/stoprecord", //停止录制
            "saveRecord", "http://localhost:5000/api/agents" //保存录制
        );

        String url = methodUrls.get(method);
        if (url == null) {
            return APIResponse.failure(-1, "方法不存在,请检查入参中method是否正确,目前提供的方法有:" + String.join("|", methodUrls.keySet()));
        }

        APIResponse<JSONObject> response;
        //设置参数和保存录制结果时需要传参,其它都是GET请求
        if (method.equalsIgnoreCase("setParm") || method.equalsIgnoreCase("saveRecord")) {
            response = invokeMagicAgentTool(url, HttpMethod.POST, request);
        } else if (method.equalsIgnoreCase("stopRecord")) {
            response = invokeMagicAgentTool(url, HttpMethod.GET, null);
            try {
                // 前端会在调用停止录制成功后立即启用保存接口，若停止调用的太快可能数据还没入库，导致保存时返回参数为空，此处加个等待避免这种情况
                Thread.sleep(500);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        } else {
            response = invokeMagicAgentTool(url, HttpMethod.GET, null);
        }

        return response;
    }

    /**
     * 执行MagicTool
     * @param toolId
     * @param params
     * @return
     */
    @Override
    public APIResponse<JSONObject> executeMagicTool(String toolId, List<JSONObject> params) {
        //[{"par":"param_3230cb5a","val":"2025-04-21.txt","name":"选择的文件","action":"mouse","dsc":"选择的文件"},{"par":"param_c80a28eb","val":"1323@12.com","name":"收件人邮箱","action":"key","dsc":"收件人邮箱"}]
        String url = "http://localhost:5000/api/execute/" + toolId;
        JSONObject jsonObject = new JSONObject();
        jsonObject.put("parms", JSON.toJSONString(params));
        log.info("执行log日志executeMagicTool-POST url={}, jsonParam={}", url, jsonObject);
        /**
         * 执行时的入参格式
         * {
         * 	"parms": "[{\"par\": \"ck1\", \"val\": \"用户\"}]"
         * }
         */
        return this.invokeMagicAgentTool(url, HttpMethod.POST, jsonObject);
    }

    /**
     * 调用MagicAgent服务
     *
     * @param url
     * @param httpMethod
     * @param request
     * @return
     */
    private APIResponse<JSONObject> invokeMagicAgentTool(String url, HttpMethod httpMethod, JSONObject request) {
        try {
            log.info("{} url={}, jsonParam={}", httpMethod, url, request);
            HttpResponse response = httpMethod == HttpMethod.GET
                    ? HttpUtil.createGet(url).execute()
                    : HttpUtil.createPost(url).body(request.toString(), "application/json").execute();

            log.info("invokeMagicAgentTool-{} url={}, response={}", httpMethod, url, response);

            if (response.isOk()) {
                String body = response.body();
                return APIResponse.success(new JSONObject(body));
            } else {
                String errorMessage = response.body();
                log.error("调用MagicAgent服务失败, errorMessage={}", errorMessage);
                return APIResponse.failure(-1, "调用MagicAgent服务失败:" + errorMessage);
            }
        } catch (Exception e) {
            log.error("调用MagicAgent服务异常, e={}", e);
            return APIResponse.failure(-1, "调用MagicAgent服务异常:" + e);
        }
    }

    /**
     * 执行规则任务
     * @param request
     * [{"menuOrParam":{"软件名称":"中兵数科邮箱"}},{"functionPath":"写邮件\\收件人\\抄送\\主题\\发送","functionParam":"\\收件人\\抄送\\主题\\","menuOrParam": {"抄送": "test@222.com","收件人": "bbb@222.com","主题": "测试主题" } } ]
     * @return
     */
    @Override
    public APIResponse<JSONObject> executePlan(String request) {
        try {
            String url = "http://localhost:5000/soft/main";
            log.info("executePlan url={}, jsonParam={}", url, request);
            HttpResponse response = HttpUtil.createPost(url).body(request, "text/plain").execute();

            log.info("executePlan url={}, request={}, response={}", url, request, response);

            if (response.isOk()) {
                String body = response.body();
                return APIResponse.success(new JSONObject(body));
            } else {
                String errorMessage = response.body();
                log.error("调用MagicAgent服务失败, errorMessage={}", errorMessage);
                return APIResponse.failure(-1, "调用MagicAgent服务失败:" + errorMessage);
            }
        } catch (Exception e) {
            log.error("调用MagicAgent服务异常, e={}", e);
            return APIResponse.failure(-1, "调用MagicAgent服务异常:" + e);
        }
    }

}