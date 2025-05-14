package com.zb.kl.kldtskeleton.skeleton.agent.toolservice;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.kldtcommons.common.exceptions.CommonException;
import com.zb.kl.kldtcommons.entity.MagicAgentUserTools;
import com.zb.kl.kldtcommons.entity.vo.MagicAgentUserToolsVo;
import com.zb.kl.kldtmetadata.metadata.AiToolsDefinition;
import com.zb.kl.kldtmetadata.metadata.ServiceImplementationDefinition;
import com.zb.kl.kldtmetadata.types.basictypes.APIResponse;
import com.zb.kl.kldtmetadata.types.basictypes.ResponseCode;
import com.zb.kl.kldtskeleton.common.PageInfo;
import com.zb.kl.kldtskeleton.mapper.MagicAgentUserToolsMapper;
import com.zb.kl.kldtskeleton.utils.PageUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
                JSONObject respObj = JSON.parseObject(respStr);
                int code = respObj.getIntValue("code");
                if (code == 0) {
                    String dataStr = respObj.getString("data");
                    List<AiToolsDefinition> aiToolsDefinitions = JSON.parseArray(dataStr, AiToolsDefinition.class);
                    if (aiToolsDefinitions != null && !aiToolsDefinitions.isEmpty()) {
                        AiToolsDefinition aiToolsDefinition = aiToolsDefinitions.get(0);
                        for (ServiceImplementationDefinition service : aiToolsDefinition.getServiceImplementations()) {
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
     * @return
     */
    @Override
    public APIResponse<String> invokeMagicDesk(String method, org.json.JSONObject request) {
        Map<String, String> methodUrls = Map.of(
            "startRecord", "http://localhost:5000/api/record/0", //开始录制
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

        APIResponse<String> response;
        //设置参数和保存录制结果时需要传参,其它都是GET请求
        if (method.equalsIgnoreCase("setParm") || method.equalsIgnoreCase("saveRecord")) {
            response = invokeMagicAgentTool(url,HttpMethod.POST, request);
        } else {
            response = invokeMagicAgentTool(url, HttpMethod.GET, null);
        }

        if (ResponseCode.SUCCESS.getCode().equals(response.getCode())) {
            return APIResponse.success("操作成功");
        } else {
            return response;
        }
    }

    /**
     * 调用MagicAgent服务
     * @param url
     * @param httpMethod
     * @param request
     * @return
     */
    private APIResponse<String> invokeMagicAgentTool(String url, HttpMethod httpMethod, org.json.JSONObject request) {
        try {
            log.info("{} url={}, jsonParam={}", httpMethod, url, request);
            HttpResponse response = httpMethod == HttpMethod.GET 
                ? HttpUtil.createGet(url).execute() 
                : HttpUtil.createPost(url).body(request.toString(), "application/json").execute();

            if (response.isOk()) {
                return APIResponse.success();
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