package com.zb.kl.kldtskeleton.aitools;


import com.zb.kl.kldtmetadata.metadata.annotations.*;
import com.zb.kl.kldtskeleton.aitools.utils.BrowserUseUtils;
import com.zb.kl.kldtskeleton.aitools.utils.MagicAgentToolUtils;
import com.zb.kl.kldtskeleton.aitools.utils.TerminateUtils;
import com.zb.kl.kldtskeleton.skeleton.AiToolsModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * browser use 工具服务
 */
@KLAiTools(name = "BrowserUseServices", description = "browser use services")
public class BrowserUseServices extends AiToolsModel {

    private static final Logger LOG = LoggerFactory.getLogger(BrowserUseServices.class);

    /**
     * magic agent录屏回放工具（阿山智能体）执行接口
     * @param id 录屏文件id
     * @return
     * @throws Exception
     */
    @KLAiToolDefinition(code = "magicAgentTool", name = "magicAgentTool执行接口", serviceType = "1", description = "录屏回放执行工具")
    @KLServiceResult(code = "result", name = "执行结果:true or false", description = "true", dataType = "BOOLEAN")
    public Boolean magicAgentTool(
            @KLServiceParameter(code = "url", name = "调用地址,如：http://localhost:5000/api/execute", description = "调用录屏回放url地址", dataType = "STRING") final String url,
            @KLServiceParameter(code = "id", name = "录屏文件id", description = "17", dataType = "STRING") final String id
    ) throws Exception {
        return MagicAgentToolUtils.invokeMagicAgentTool(url, id);
    }

    /**
     * 调用browser use工具
     * @param apiKey
     * @param baseUrl
     * @param model
     * @param task
     * @return
     * @throws Exception
     */
    @KLAiToolDefinition(code = "browserUse", name = "browserUse工具", serviceType = "1", description = "Browser-use is a tool that enables AI agents to interact with and control web browsers, facilitating automated tasks and enhancing accessibility for AI-driven applications.")
    @KLServiceResult(code = "result", name = "执行结果:true or false", description = "true", dataType = "BOOLEAN")
    public Boolean browserUse(
            @KLServiceParameter(code = "apiKey", name = "大模型密钥", description = "大模型密钥,如：sk-f11Yuhk0kymwzVBy15Ba991b77A343B684744c4d775e0d95", dataType = "STRING") final String apiKey,
            @KLServiceParameter(code = "baseUrl", name = "大模型地址", description = "大模型地址,如：http://192.168.20.67:3000/v1", dataType = "STRING") final String baseUrl,
            @KLServiceParameter(code = "model", name = "模型名称", description = "模型名称,如：deepseek-r1-distill-qwen", dataType = "STRING") final String model,
            @KLServiceParameter(code = "task", name = "任务", description = "任务：去12306官网，帮我订一张今天北京到天津的车票", dataType = "STRING") final String task
    ) throws Exception {
        return BrowserUseUtils.invokeBrowserUse(apiKey, baseUrl, model, task);
    }

    /**
     * terminate工具
     * @param status
     * @return
     * @throws Exception
     */
    @KLAiToolDefinition(code = "terminate", name = "terminate工具", serviceType = "1", description = "Browser-use is a tool that enables AI agents to interact with and control web browsers, facilitating automated tasks and enhancing accessibility for AI-driven applications.")
    @KLServiceResult(code = "result", name = "执行结果:true or false", description = "true", dataType = "STRING")
    public String terminate(
            @KLServiceParameter(code = "status", name = "大模型密钥", description = "状态：成功-success", dataType = "STRING") final String status
    ) throws Exception {
        return TerminateUtils.invokeTerminate(status);
    }

}
