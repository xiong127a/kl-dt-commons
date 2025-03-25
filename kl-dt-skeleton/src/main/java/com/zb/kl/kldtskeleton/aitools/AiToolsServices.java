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
//    @KLAiToolDefinition(code = "browserUse", name = "browserUse工具", serviceType = "1", description = "打开、浏览和使用网络浏览器,并返回执行结果。如果打开本地HTML文件，则必须提供文件的绝对路径", parameters = "{\"properties\":{\"browserUseUrl\":{\"type\":\"string\",\"description\":\"browserUseUrl服务地址如:http://localhost:5001/browserUse\"},\"apiKey\":{\"type\":\"string\",\"description\":\"browserUseUrl服务方法,启动:run;停止:stop\"\"enum\":\"run\",\"stop\"]},\"baseUrl\":{\"type\":\"string\",\"description\":\"大模型地址,如：http://192.168.20.67:3000/v1\"},\"model\":{\"type\":\"string\",\"description\":\"模型名称,如：deepseek-r1-distill-qwen\"},\"task\":{\"type\":\"string\",\"description\":\"任务：去12306官网，帮我订一张今天北京到天津的车票\"}},\"required\":[\"baseUrl\",\"model\",\"task\"]}")
//    @KLServiceResult(code = "result", name = "执行结果,json字符串", description = "执行结果,json字符串", dataType = "STRING")
//    public String browserUse(
//            @KLServiceParameter(code = "browserUseUrl", name = "browserUseUrl服务地址", description = "如:http://localhost:5001/browserUse", dataType = "STRING", extraInfos = {"isRequired: true"}) final String browserUseUrl,
//            @KLServiceParameter(code = "browserUseMethod", name = "browserUseUrl服务方法,如:run", description = "执行-run;停止-stop", dataType = "STRING", extraInfos = {"isRequired: true"}) final String browserUseMethod,
//            @KLServiceParameter(code = "apiKey", name = "大模型密钥", description = "大模型密钥,如:sk-f11Yuhk0kymwzVBy15Ba991b77A343B684744c4d775e0d95", dataType = "STRING") final String apiKey,
//            @KLServiceParameter(code = "baseUrl", name = "大模型地址", description = "大模型地址,如:http://192.168.20.67:3000/v1", dataType = "STRING", extraInfos = {"isRequired: true"}) final String baseUrl,
//            @KLServiceParameter(code = "model", name = "模型名称", description = "模型名称,如：deepseek-r1-distill-qwen", dataType = "STRING", extraInfos = {"isRequired: true"}) final String model,
//            @KLServiceParameter(code = "task", name = "任务", description = "去12306官网，帮我订一张今天北京到天津的车票", dataType = "STRING", extraInfos = {"isRequired: true"}) final String task
//    ) throws Exception {
//        return BrowserUseUtils.invokeBrowserUse(browserUseUrl, browserUseMethod, apiKey, baseUrl, model, task);
//    }

    public static final String BORWSER_USE_TOOL_DESCRIPTION = """
                  Interact with a web browser to perform various actions such as navigation, element interaction, content extraction, and tab management. Supported actions include:
            - 'navigate': Go to a specific URL
            - 'click': Click an element by index
            - 'input_text': Input text into an element
            - 'screenshot': Capture a screenshot
            - 'get_html': Get page HTML content
            - 'get_text': Get text content of the page
            - 'read_links': Get all links on the page
            - 'execute_js': Execute JavaScript code
            - 'scroll': Scroll the page
            - 'switch_tab': Switch to a specific tab
            - 'new_tab': Open a new tab
            - 'close_tab': Close the current tab
            - 'refresh': Refresh the current page
             """;
    public static final String BORWSER_USE_TOOL_PARAMETERS = """
                  {
                    \"type\": \"object\",
                    \"properties\": {
                        \"action\": {
                          \"type\": \"string\",
                          \"enum\": [
                            \"navigate\",
                            \"click\",
                            \"input_text\",
                            \"screenshot\",
                            \"get_html\",
                            \"get_text\",
                            \"execute_js\",
                            \"scroll\",
                            \"switch_tab\",
                            \"new_tab\",
                            \"close_tab\",
                            \"refresh\",
                          ],
                          \"description\": \"The browser action to perform\",
                        },
                        \"url\": {
                          \"type\": \"string\",
                          \"description\": \"URL for 'navigate' or 'new_tab' actions\",
                        },
                        \"index\": {
                          \"type\": \"integer\",
                          \"description\": \"Element index for 'click' or 'input_text' actions\",
                        },
                        \"text\": {
                          \"type\": \"string\", 
                          \"description\": \"Text for 'input_text' action\"
                        },
                        \"script\": {
                          \"type\": \"string\",
                          \"description\": \"JavaScript code for 'execute_js' action\",
                        },
                        \"scroll_amount\": {
                          \"type\": \"integer\",
                          \"description\": \"Pixels to scroll (positive for down, negative for up) for 'scroll' action\",
                        },
                        \"tab_id\": {
                          \"type\": \"integer\",
                          \"description\": \"Tab ID for 'switch_tab' action\",
                        },
                    },
                    \"required\": [\"action\"],
                    \"dependencies\": {
                      \"navigate\": [\"url\"],
                      \"click\": [\"index\"],
                      \"input_text\": [\"index\", \"text\"],
                      \"execute_js\": [\"script\"],
                      \"switch_tab\": [\"tab_id\"],
                      \"new_tab\": [\"url\"],
                      \"scroll\": [\"scroll_amount\"],
                    },
                  }
            """;

    /**
     * 调用browser use工具
     * @return
     * @throws Exception
     */
    @KLAiToolDefinition(code = "browserUse", name = "browserUse工具", serviceType = "1", description = BORWSER_USE_TOOL_DESCRIPTION, parameters = BORWSER_USE_TOOL_PARAMETERS)
    @KLServiceResult(code = "result", name = "执行结果,json字符串", description = "执行结果,json字符串", dataType = "STRING")
    public String browserUse(
            @KLServiceParameter(code = "action", name = "action", description = "The browser action to perform", dataType = "STRING", extraInfos = {"isRequired: true"}) final String action,
            @KLServiceParameter(code = "url", name = "url", description = "URL for 'navigate' or 'new_tab' actions", dataType = "STRING") final String url,
            @KLServiceParameter(code = "index", name = "index", description = "Element index for 'click' or 'input_text' actions", dataType = "INT") final Integer index,
            @KLServiceParameter(code = "text", name = "text", description = "Text for 'input_text' action", dataType = "STRING") final String text,
            @KLServiceParameter(code = "script", name = "script", description = "JavaScript code for 'execute_js' action", dataType = "STRING") final String script,
            @KLServiceParameter(code = "scroll_amount", name = "scroll_amount", description = "Pixels to scroll (positive for down, negative for up) for 'scroll' action", dataType = "INT") final Integer scrollAmount,
            @KLServiceParameter(code = "tab_id", name = "tab_id", description = "Tab ID for 'switch_tab' action", dataType = "INT") final Integer tabId
    ) throws Exception {
        return BrowserUseToolUtils.invokeBrowserUseTool(action, url, index, text, script, scrollAmount, tabId);
    }

    /**
     * 调用browser use工具
     * @param content
     * @param filePath
     * @param mode
     * @return
     * @throws Exception
     */
    @KLAiToolDefinition(code = "fileSaver", name = "文件内容保存工具", serviceType = "3", description = "FileSaver：在本地保存文件，如txt、py、html等。",
            parameters = "{\"type\":\"object\",\"properties\":{\"content\":{\"type\":\"string\",\"description\":\"(required) The content to save to the file.\"},\"filePath\":{\"type\":\"string\",\"description\":\"(required) The path where the file should be saved, including filename and extension.\"},\"mode\":{\"type\":\"string\",\"description\":\"(optional) The file opening mode. Default is 'w' for write. Use 'a' for append.\",\"enum\":[\"w\",\"a\"],\"default\":\"w\"}}}")
    @KLServiceResult(code = "Response", name = "状态和消息", description = "{\"code\":100000,\"message\":\"成功\"}", dataType = "STRING")
    public Response fileSaver(
            @KLServiceParameter(code = "content", name = "文件内容", description = "如：这是为您生成的一份旅游指南", dataType = "STRING", extraInfos = {"isRequired: true"}) final String content,
            @KLServiceParameter(code = "filePath", name = "文件路径", description = "如：D:\\files\\summary.txt", dataType = "STRING", extraInfos = {"isRequired: true"}) final String filePath,
            @KLServiceParameter(code = "mode", name = "写入模式:w-从文件开头写入;a-数据将追加到文件末尾", description = "如：w", dataType = "STRING", extraInfos = {"isRequired: true"}) final String mode
    ) throws Exception {
        return FileSaverUtils.executeFileSaverUtils(content, filePath, mode);
    }

    @KLAiToolDefinition(code = "baiduSearch", name = "百度搜索引擎", serviceType = "3", description = "Perform a baidu search and return a list of relevant links.\n" +
            "Use this tool when you need to find information on the web, get up-to-date data, or research specific topics.\n" +
            "The tool returns a list of URLs that match the search query.",
            parameters = "{\"type\":\"object\",\"properties\":{\"searchContent\":{\"type\":\"string\",\"description\":\"(required) The search content\"}}}")
    @KLServiceResult(code = "result", name = "状态和消息", description = "", dataType = "STRING")
    public Response baiduSearch(
            @KLServiceParameter(code = "searchContent", name = "搜索内容", description = "查一下小米集团2024年财报分析相关的文章", dataType = "STRING", extraInfos = {"isRequired: true"}) final String searchContent
    ) throws Exception {
        return BaiduSearchUtils.executeBaiduSearch(searchContent);
    }

    @KLAiToolDefinition(code = "pythonExecutor", name = "python代码执行器", serviceType = "3", description = "A tool for executing Python code with timeout and safety restrictions. Executes Python code string. Note: Only print outputs are visible, function return values are not captured. Use print statements to see results.",
            parameters = "{\"type\":\"object\",\"properties\":{\"code\":{\"type\":\"string\",\"description\":\"The Python code to execute.\",},},\"required\":[\"code\"],}")
    @KLServiceResult(code = "result", name = "状态和消息", description = "", dataType = "STRING")
    public Response pythonExecutor(
            @KLServiceParameter(code = "code", name = "python代码", description = "The Python code to execute.", dataType = "STRING", extraInfos = {"isRequired: true"}) final String code
    ) throws Exception {
        return PythonExecuteUtils.execute(code);
    }

    /**
     * terminate工具
     * @param status
     * @return
     * @throws Exception
     */
    @KLAiToolDefinition(code = "terminate", name = "terminate工具", serviceType = "3", description = "当任务完成或需要用户提供额外信息时，结束当前交互。使用此工具表明您已经完成了对用户请求的处理，或者需要在进一步进行之前进行澄清。", parameters = "{\"type\":\"object\",\"properties\":{\"status\":{\"type\":\"string\",\"description\":\"Thefinishstatusoftheinteraction.\",\"enum\":[\"success\",\"failure\"]}},\"required\":[\"status\"]}")
    @KLServiceResult(code = "result", name = "执行结果:true or false", description = "true", dataType = "STRING")
    public String terminate(
            @KLServiceParameter(code = "status", name = "状态", description = "状态：成功-success", dataType = "STRING", extraInfos = {"isRequired: true"}) final String status
    ) throws Exception {
        return TerminateUtils.invokeTerminate(status);
    }

}
