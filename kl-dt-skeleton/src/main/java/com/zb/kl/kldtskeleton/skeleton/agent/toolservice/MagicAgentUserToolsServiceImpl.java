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
import com.zb.kl.kldtskeleton.common.PageInfo;
import com.zb.kl.kldtskeleton.mapper.MagicAgentUserToolsMapper;
import com.zb.kl.kldtskeleton.utils.PageUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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
        //开始录制
        if ("startRecord".equalsIgnoreCase(method)){
            String url = "http://localhost:5000/api/record/0";
            if (invokeMagicAgentToolGet(url)){
                return APIResponse.success("开始录制");
            }
        }
        //暂停录制
        else if ("pauserecord".equalsIgnoreCase(method)){
            String url = "http://localhost:5000/api/pauserecord";
            if (invokeMagicAgentToolGet(url)){
                return APIResponse.success("暂停录制");
            }
        }
        //设置参数
        else if ("setparm".equalsIgnoreCase(method)){
            String url = "http://localhost:5000/api/setparm";
            invokeMagicAgentToolPost(url, request);
        }
        //恢复录制
        else if ("recoveryrecord".equalsIgnoreCase(method)){
            String url = "http://localhost:5000/api/recoveryrecord";
            if (invokeMagicAgentToolGet(url)){
                return APIResponse.success("恢复录制");
            }
        }
        //停止录制
        else if ("stoprecord".equalsIgnoreCase(method)){
            String url = "http://localhost:5000/api/stoprecord";
            if (invokeMagicAgentToolGet(url)){
                return APIResponse.success("停止录制");
            }
        }else {
            return APIResponse.failure(-1, "方法不存在,请检查入参中method是否正确,目前提供的方法有:startRecord|pauserecord|setparm|recoveryrecord|stoprecord");
        }
        return null;
    }

    public static Boolean invokeMagicAgentToolGet(String url) {
        try {
            log.info("invokeMagicAgentToolGet url={}", url);
            HttpResponse response = HttpUtil.createGet(url).execute();
            if (response.isOk()) {
                String result = response.body();
                log.error("invokeMagicAgentToolGet执完毕,result={}", result);
            } else {
                String errorMessage = response.body();
                log.error("invokeMagicAgentToolGet执行失败,errorMessage={}", errorMessage);
                return false;
            }
        } catch (Exception e) {
            log.error("invokeMagicAgentToolGet执行异常,e={}", e);
            return false;
        }
        return true;
    }

    public static Boolean invokeMagicAgentToolPost(String url, org.json.JSONObject jsonParam) {
        try {
            log.info("invokeMagicAgentToolPost url={}, jsonParam={}", url, jsonParam);
            HttpResponse response = HttpUtil.createPost(url).body(jsonParam.toString(), "application/json").execute();
            if (response.isOk()) {
                String result = response.body();
                System.out.println(result);
            } else {
                String errorMessage = response.body();
                log.error("invokeMagicAgentToolPost执行失败,errorMessage={}", errorMessage);
                return false;
            }
        } catch (Exception e) {
            log.error("invokeMagicAgentToolPost执行异常,e={}", e);
            return false;
        }
        return true;
    }

}