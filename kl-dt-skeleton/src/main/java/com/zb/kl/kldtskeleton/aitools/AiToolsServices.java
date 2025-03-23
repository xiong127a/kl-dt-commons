package com.zb.kl.kldtskeleton.aitools;


import com.zb.kl.kldtcommons.utils.response.Response;
import com.zb.kl.kldtmetadata.metadata.annotations.KLAiToolDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLAiTools;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceParameter;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceResult;
import com.zb.kl.kldtskeleton.aitools.utils.*;
import com.zb.kl.kldtskeleton.skeleton.AiToolsModel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * AI 工具类
 */
@KLAiTools(name = "aiTools", description = "AI 工具类")
public class AiToolsServices extends AiToolsModel {

    private static final Logger LOG = LoggerFactory.getLogger(AiToolsServices.class);

    /**
     * magic agent录屏回放工具（阿山智能体）执行接口
     * @param id 录屏文件id
     * @return
     * @throws Exception
     */
    @KLAiToolDefinition(code = "magicAgentTool", name = "鼠标、键盘操作录屏回放执行工具", serviceType = "1", visibleFlag = false, description = "将本地电脑上录制的鼠标和键盘的操作进行回放执行")
    @KLServiceResult(code = "result", name = "执行结果:true or false", description = "true", dataType = "BOOLEAN")
    public Boolean magicAgentTool(
            @KLServiceParameter(code = "url", name = "调用地址,如：http://localhost:5000/api/execute", description = "调用录屏回放url地址", dataType = "STRING", extraInfos = {"isRequired: false"}) final String url,
            @KLServiceParameter(code = "toolId", name = "录屏文件工具id", description = "17", dataType = "STRING") final String id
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
    @KLAiToolDefinition(code = "browserUse", name = "browserUse工具", serviceType = "1", description = "Open, browse, and use web browsers.If you open a local HTML file, you must provide the absolute path to the file", parameters = "{\"properties\":{\"browserUseUrl\":{\"type\":\"string\",\"description\":\"browserUseUrl服务地址如:http://localhost:5001/browserUse\"},\"apiKey\":{\"type\":\"string\",\"description\":\"browserUseUrl服务方法,启动:run;停止:stop\"\"enum\":\"run\",\"stop\"]},\"baseUrl\":{\"type\":\"string\",\"description\":\"大模型地址,如：http://192.168.20.67:3000/v1\"},\"model\":{\"type\":\"string\",\"description\":\"模型名称,如：deepseek-r1-distill-qwen\"},\"task\":{\"type\":\"string\",\"description\":\"任务：去12306官网，帮我订一张今天北京到天津的车票\"}},\"required\":[\"baseUrl\",\"model\",\"task\"]}")
    @KLServiceResult(code = "result", name = "执行结果,json字符串", description = "执行结果,json字符串", dataType = "STRING")
    public String browserUse(
            @KLServiceParameter(code = "browserUseUrl", name = "browserUseUrl服务地址", description = "如:http://localhost:5001/browserUse", dataType = "STRING", extraInfos = {"isRequired: true"}) final String browserUseUrl,
            @KLServiceParameter(code = "browserUseMethod", name = "browserUseUrl服务方法,如:run", description = "执行-run;停止-stop", dataType = "STRING", extraInfos = {"isRequired: true"}) final String browserUseMethod,
            @KLServiceParameter(code = "apiKey", name = "大模型密钥", description = "大模型密钥,如:sk-f11Yuhk0kymwzVBy15Ba991b77A343B684744c4d775e0d95", dataType = "STRING") final String apiKey,
            @KLServiceParameter(code = "baseUrl", name = "大模型地址", description = "大模型地址,如:http://192.168.20.67:3000/v1", dataType = "STRING", extraInfos = {"isRequired: true"}) final String baseUrl,
            @KLServiceParameter(code = "model", name = "模型名称", description = "模型名称,如：deepseek-r1-distill-qwen", dataType = "STRING", extraInfos = {"isRequired: true"}) final String model,
            @KLServiceParameter(code = "task", name = "任务", description = "去12306官网，帮我订一张今天北京到天津的车票", dataType = "STRING", extraInfos = {"isRequired: true"}) final String task
    ) throws Exception {
        return BrowserUseUtils.invokeBrowserUse(browserUseUrl, browserUseMethod, apiKey, baseUrl, model, task);
    }

    /**
     * 调用browser use工具
     * @param content
     * @param filePath
     * @param mode
     * @return
     * @throws Exception
     */
    @KLAiToolDefinition(code = "fileSaver", name = "文件内容保存工具", serviceType = "1", description = "Save content to a local file at a specified path.\n" +
            "Use this tool when you need to save text, code, or generated content to a file on the local filesystem.\n" +
            "The tool accepts content and a file path, and saves the content to that location.",
            parameters = "{\"type\":\"object\",\"properties\":{\"content\":{\"type\":\"string\",\"description\":\"(required) The content to save to the file.\",},\"file_path\":{\"type\":\"string\",\"description\":\"(required) The path where the file should be saved, including filename and extension.\",},\"mode\":{\"type\":\"string\",\"description\":\"(optional) The file opening mode. Default is 'w' for write. Use 'a' for append.\",\"enum\":[\"w\",\"a\"],\"default\":\"w\",},}")
    @KLServiceResult(code = "Response", name = "状态和消息", description = "{\"code\":100000,\"message\":\"成功\"}", dataType = "JSON")
    public Response fileSaver(
            @KLServiceParameter(code = "content", name = "文件内容", description = "如：这是为您生成的一份旅游指南", dataType = "STRING", extraInfos = {"isRequired: true"}) final String content,
            @KLServiceParameter(code = "filePath", name = "文件路径", description = "如：D:\\files\\summary.txt", dataType = "STRING", extraInfos = {"isRequired: true"}) final String filePath,
            @KLServiceParameter(code = "mode", name = "写入模式:w-从文件开头写入;a-数据将追加到文件末尾", description = "如：w", dataType = "STRING", extraInfos = {"isRequired: true"}) final String mode
    ) throws Exception {
        return FileSaverUtils.executeFileSaverUtils(content, filePath, mode);
    }

    @KLAiToolDefinition(code = "baiduSearch", name = "百度搜索引擎", serviceType = "1", description = "Execute a Web search on wwww.baidu.com and return a list of url、title、abstract",
            parameters = "{\"code\":100000,\"message\":\"成功\"}{\"type\":\"object\",\"properties\":{\"searchContent\":{\"type\":\"string\",\"description\":\"(required) The search content\",}}}")
    @KLServiceResult(code = "result", name = "状态和消息", description = "", dataType = "STRING")
    public Response baiduSearch(
            @KLServiceParameter(code = "searchContent", name = "搜索内容", description = "查一下小米集团2024年财报分析相关的文章", dataType = "STRING", extraInfos = {"isRequired: true"}) final String searchContent
    ) throws Exception {
        return BaiduSearchUtils.executeBaiduSearch(searchContent);
    }

    /**
     * terminate工具
     * @param status
     * @return
     * @throws Exception
     */
    @KLAiToolDefinition(code = "terminate", name = "terminate工具", serviceType = "3", description = "End the current interaction when the task is complete or when you need additional information from the user. Use this tool to signal that you've finished addressing the user's request or need clarification before proceeding further.", parameters = "{\"type\":\"object\",\"properties\":{\"status\":{\"type\":\"string\",\"description\":\"Thefinishstatusoftheinteraction.\",\"enum\":[\"success\",\"failure\"]}},\"required\":[\"status\"]}")
    @KLServiceResult(code = "result", name = "执行结果:true or false", description = "true", dataType = "STRING")
    public String terminate(
            @KLServiceParameter(code = "status", name = "状态", description = "状态：成功-success", dataType = "STRING", extraInfos = {"isRequired: true"}) final String status
    ) throws Exception {
        return TerminateUtils.invokeTerminate(status);
    }

}
