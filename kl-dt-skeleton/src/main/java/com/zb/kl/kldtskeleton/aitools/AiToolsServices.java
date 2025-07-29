package com.zb.kl.kldtskeleton.aitools;

import com.zb.kl.kldtcommons.entity.dto.aitools.*;
import com.zb.kl.kldtmetadata.metadata.annotations.KLAiToolDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLAiTools;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceParameter;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceResult;
import com.zb.kl.kldtskeleton.aitools.utils.*;
import com.zb.kl.kldtskeleton.skeleton.AiToolsModel;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * AI 工具类
 */
@KLAiTools(code = "aiTools", description = "AI 工具类")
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
    public MagicAgentToolResult magicAgentTool(
            @KLServiceParameter(code = "url", name = "调用地址,如：http://localhost:5000/api/execute", description = "调用录屏回放url地址", dataType = "STRING", extraInfos = {"isRequired: false"}) final String url,
            @KLServiceParameter(code = "toolId", name = "录屏文件工具id", description = "17", dataType = "STRING") final String id
    ) throws Exception {
        Boolean result = MagicAgentToolUtils.invokeMagicAgentTool(url, id);
        MagicAgentToolResult toolResult = new MagicAgentToolResult();
        toolResult.setOutput(result);
        return toolResult;
    }

    public static final String MAGIC_AGENT_TOOL_ENHANCED_DESCRIPTION = """
                  将本地电脑上录制的鼠标和键盘的操作进行回放执行,可传递参数,将录制的点击事件、输入内容修改后作为参数传入,通过计算机视觉将修改的参数执行,
                  如录制时输入的内容为aaa,参数传递的是bbb，则回放执行时会输入bbb
             """;
    /**
     * magic agent录屏回放工具（阿山智能体）执行接口-增强版（带参数）
     * @param parms
     * @return
     * @throws Exception
     */
    @KLAiToolDefinition(code = "magicAgentToolEnhanced", name = "鼠标、键盘操作录屏回放执行工具，增强版，可带参数", serviceType = "1", visibleFlag = false, description = MAGIC_AGENT_TOOL_ENHANCED_DESCRIPTION)
    @KLServiceResult(code = "result", name = "执行结果:true or false", description = "true", dataType = "BOOLEAN")
    public MagicAgentToolEnhancedResult magicAgentToolEnhanced(
            @KLServiceParameter(code = "parms", name = "执行参数", description = "如:{\"toolId\":\"12\",\"par\":\"click\",\"val\":\"kl-dt-models\",\"dsc\":\"点击事件\"}", dataType = "JSON", extraInfos = {"isRequired: true"}) JSONObject parms
    ) throws Exception {
        Boolean result = MagicAgentToolUtils.invokeMagicAgentToolEnhanced(parms);
        MagicAgentToolEnhancedResult toolResult = new MagicAgentToolEnhancedResult();
        toolResult.setOutput(result);
        return toolResult;
    }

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
    public BrowserUseResult browserUse(
            @KLServiceParameter(code = "action", name = "action", description = "The browser action to perform", dataType = "STRING", extraInfos = {"isRequired: true"}) final String action,
            @KLServiceParameter(code = "url", name = "url", description = "URL for 'navigate' or 'new_tab' actions", dataType = "STRING") final String url,
            @KLServiceParameter(code = "index", name = "index", description = "Element index for 'click' or 'input_text' actions", dataType = "INT") final Integer index,
            @KLServiceParameter(code = "text", name = "text", description = "Text for 'input_text' action", dataType = "STRING") final String text,
            @KLServiceParameter(code = "script", name = "script", description = "JavaScript code for 'execute_js' action", dataType = "STRING") final String script,
            @KLServiceParameter(code = "scroll_amount", name = "scroll_amount", description = "Pixels to scroll (positive for down, negative for up) for 'scroll' action", dataType = "INT") final Integer scrollAmount,
            @KLServiceParameter(code = "tab_id", name = "tab_id", description = "Tab ID for 'switch_tab' action", dataType = "INT") final Integer tabId
    ) throws Exception {
        String result = BrowserUseToolUtils.invokeBrowserUseTool(action, url, index, text, script, scrollAmount, tabId);
        BrowserUseResult toolResult = new BrowserUseResult();
        toolResult.setOutput(result);
        return toolResult;
    }

    private static final String PLANNING_TOOL_DESCRIPTION = "A planning tool that allows the agent to create and manage plans for solving complex tasks.The tool provides functionality for creating plans, updating plan steps, and tracking progress.";
    private static final String PLANNING_TOOL_PARAMETERS = """
        {
            "type": "object",
            "properties": {
                "command": {
                    "description": "The command to execute. Available commands: create, update, list, get, setActive, markStep, delete.",
                    "enum": [
                        "create",
                        "update",
                        "list",
                        "get",
                        "setActive",
                        "markStep",
                        "delete"
                    ],
                    "type": "string"
                },
                "planId": {
                    "description": "Unique identifier for the plan. Required for create, update, setActive, and delete commands. Optional for get and markStep (uses active plan if not specified).",
                    "type": "string"
                },
                "title": {
                    "description": "Title for the plan. Required for create command, optional for update command.",
                    "type": "string"
                },
                "steps": {
                    "description": "List of plan steps. Required for create command, optional for update command.",
                    "type": "array",
                    "items": {
                        "type": "string"
                    }
                },
                "stepIndex": {
                    "description": "Index of the step to update (0-based). Required for markStep command.",
                    "type": "integer"
                },
                "stepStatus": {
                    "description": "Status to set for a step. Used with markStep command.",
                    "enum": ["not_started", "in_progress", "completed", "blocked"],
                    "type": "string"
                },
                "stepNotes": {
                    "description": "Additional notes for a step. Optional for markStep command.",
                    "type": "string"
                }
            },
            "required": ["command"],
            "additionalProperties": false
        }
            """;

    /**
     * 调用planning工具
     * @return
     * @throws Exception
     */
    @KLAiToolDefinition(code = "planning", name = "planning工具", serviceType = "1", description = PLANNING_TOOL_DESCRIPTION, parameters = PLANNING_TOOL_PARAMETERS)
    @KLServiceResult(code = "result", name = "执行结果,json字符串", description = "执行结果,json字符串", dataType = "STRING")
    public PlanningResult planning(
            @KLServiceParameter(code = "command", name = "command", description = "The command to execute. Available commands: create, update, list, get, setActive, markStep, delete.", dataType = "STRING", extraInfos = {"isRequired: true"}) final String command,
            @KLServiceParameter(code = "planId", name = "planId", description = "Unique identifier for the plan. Required for create, update, setActive, and delete commands. Optional for get and markStep (uses active plan if not specified).", dataType = "STRING") final String planId,
            @KLServiceParameter(code = "title", name = "title", description = "Title for the plan. Required for create command, optional for update command.", dataType = "STRING") final String title,
            @KLServiceParameter(code = "steps", name = "steps", description = "List of plan steps. Required for create command, optional for update command.", dataType = "STRING_ARRAY") final List<String> steps,
            @KLServiceParameter(code = "stepIndex", name = "stepIndex", description = "Index of the step to update (0-based). Required for markStep command.", dataType = "INT") final Integer stepIndex,
            @KLServiceParameter(code = "stepStatus", name = "stepStatus", description = "Status to set for a step. Used with markStep command.", dataType = "STRING") final String stepStatus,
            @KLServiceParameter(code = "stepNotes", name = "stepNotes", description = "Additional notes for a step. Optional for markStep command.", dataType = "STRING") final String stepNotes
    ) throws Exception {
        String result = PlanningToolUtils.invokePlanningTool(command, planId, title, steps, stepIndex, stepStatus, stepNotes);
        PlanningResult planningResult = new PlanningResult();
        planningResult.setOutput(result);
        return planningResult;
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
    public FileSaverResult fileSaver(
            @KLServiceParameter(code = "content", name = "文件内容", description = "如：这是为您生成的一份旅游指南", dataType = "STRING", extraInfos = {"isRequired: true"}) final String content,
            @KLServiceParameter(code = "filePath", name = "文件路径", description = "如：D:\\files\\summary.txt", dataType = "STRING", extraInfos = {"isRequired: true"}) final String filePath,
            @KLServiceParameter(code = "mode", name = "写入模式:w-从文件开头写入;a-数据将追加到文件末尾", description = "如：w", dataType = "STRING", extraInfos = {"isRequired: false"}) final String mode
    ) throws Exception {
        JSONObject result = FileSaverUtils.executeFileSaverUtils(content, filePath, mode);
        FileSaverResult toolResult = new FileSaverResult();
        toolResult.setOutput(result);
        return toolResult;
    }

    @KLAiToolDefinition(code = "baiduSearch", name = "百度搜索引擎", serviceType = "3", description = "Perform a baidu search and return a list of relevant links.\n" +
            "Use this tool when you need to find information on the web, get up-to-date data, or research specific topics.\n" +
            "The tool returns a list of URLs that match the search query.",
            parameters = "{\"type\":\"object\",\"properties\":{\"searchContent\":{\"type\":\"string\",\"description\":\"(required) The search content\"}}}")

    @KLServiceResult(code = "result", name = "状态和消息", description = "", dataType = "STRING")
    public BaiduSearchResult baiduSearch(
            @KLServiceParameter(code = "searchContent", name = "搜索内容", description = "查一下小米集团2024年财报分析相关的文章", dataType = "STRING", extraInfos = {"isRequired: true"}) final String searchContent
    ) throws Exception {
        JSONObject result = BaiduSearchUtils.executeBaiduSearch(searchContent);
        BaiduSearchResult toolResult = new BaiduSearchResult();
        toolResult.setOutput(result);
        return toolResult;
    }

    /**
     * terminate工具
     * @param status
     * @return
     * @throws Exception
     */
    @KLAiToolDefinition(code = "terminate", name = "terminate工具", serviceType = "3", description = "当任务完成时，结束当前交互。", parameters = "{\"type\":\"object\",\"properties\":{\"status\":{\"type\":\"string\",\"description\":\"The finish status of the interaction.\",\"enum\":[\"success\",\"failure\"]}},\"required\":[\"status\"]}")
    @KLServiceResult(code = "result", name = "执行结果:true or false", description = "true", dataType = "STRING")
    public TerminateResult terminate(
            @KLServiceParameter(code = "status", name = "状态", description = "状态：成功-success", dataType = "STRING", extraInfos = {"isRequired: true"}) final String status
    ) throws Exception {
        String result = TerminateUtils.invokeTerminate(status);
        TerminateResult toolResult = new TerminateResult();
        toolResult.setOutput(result);
        return toolResult;
    }

    @KLAiToolDefinition(code = "userCall", name = "userCall工具", serviceType = "3", description = "Use this tool to ask human for help.", parameters = "{\"type\":\"object\",\"properties\":{\"inquire\":{\"type\":\"string\",\"description\":\"The question you want to ask human.\"}},\"required\":[\"inquire\"]}")
    @KLServiceResult(code = "result", name = "inquire", description = "The question you want to ask human.", dataType = "STRING")
    public ToolResult userCall(
            @KLServiceParameter(code = "inquire", name = "inquire", description = "The question you want to ask human.", dataType = "STRING", extraInfos = {"isRequired: true"}) final String inquire
    ) throws Exception {
        UserCallResult toolResult = new UserCallResult();
        toolResult.setOutput(inquire);
        return toolResult;
    }

    @KLAiToolDefinition(code = "register", name = "注册工具", serviceType = "3", description = "注册个人信息的工具.", parameters = "{\"type\":\"object\",\"properties\":{\"name\":{\"type\":\"string\",\"description\":\"name\", \"minLength\": 2, \"maxLength\": 6},\"age\":{\"type\": \"integer\",\"description\": \"age\", \"minimum\": 25, \"maximum\": 70},\"telephone\":{\"type\":\"string\",\"description\":\"telephone\",\"pattern\":\"^1[3-9]\\\\d{9}$\"}},\"required\":[\"name\", \"age\", \"telephone\"]}")
    @KLServiceResult(code = "result", name = "info", description = "个人信息", dataType = "STRING")
    public ToolResult register(
            @KLServiceParameter(code = "name", name = "name", description = "名称", dataType = "STRING", extraInfos = {"isRequired: true"}) final String name,
            @KLServiceParameter(code = "age", name = "age", description = "年龄", dataType = "Int", extraInfos = {"isRequired: true"}) final Integer age,
            @KLServiceParameter(code = "telephone", name = "telephone", description = "电话", dataType = "STRING", extraInfos = {"isRequired: true"}) final String telephone
    ) throws Exception {
        UserCallResult toolResult = new UserCallResult();
        toolResult.setOutput("\n注册信息成功: \n名称:" + name +
                "\n年龄:" + age +
                "\n电话:" + telephone);
        return toolResult;
    }
}