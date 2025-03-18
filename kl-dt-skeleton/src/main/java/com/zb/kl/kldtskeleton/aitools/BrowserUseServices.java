package com.zb.kl.kldtskeleton.aitools;


import com.zb.kl.kldtmetadata.metadata.annotations.*;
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
     * 调用webbrowser use工具
     * @param type 参数类型
     * @param properties 参数描述
     * @returnp j
     * @throws Exception
     */
    @KLAiToolDefinition(code = "webBrowserUse", name = "webBrowserUse", description = "Browser-use is a tool that enables AI agents to interact with and control web browsers, facilitating automated tasks and enhancing accessibility for AI-driven applications.")
    @KLServiceResult(code = "result", name = "result", description = "Cookies", dataType = "STRING")
    public String invokeWebBrowserUse(
            @KLServiceParameter(code = "type", name = "type", description = "data type", dataType = "STRING") final String type,
            @KLServiceParameter(code = "properties", name = "properties", description = "parameter desc", dataType = "STRING") final String properties
    ) throws Exception {
        return "执行webbrowser use异常";
    }

}
