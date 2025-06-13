/*
package com.zb.kl.kldtskeleton.skeleton.agent;

import com.alibaba.fastjson.JSON;
import com.zb.kl.kldtmetadata.a2a.domain.entity.AgentCapabilities;
import com.zb.kl.kldtmetadata.a2a.domain.entity.AgentCard;
import com.zb.kl.kldtmetadata.a2a.domain.entity.AgentSkill;
import com.zb.kl.kldtmetadata.metadata.annotations.KLDigitalTwin;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceParameter;
import io.modelcontextprotocol.spec.McpSchema;
import lombok.AccessLevel;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

*/
/**
 * BrowserUseAgent智能体
 *
 *//*

@Slf4j
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
@KLDigitalTwin(code = "BrowserUseAgent", name = "BrowserUseAgent", description = "BrowserUseAgent")
public class BrowserUseAgent extends ToolAgent {

    static final String NAME = "BrowserUseAgent";
    static final String DESCRIPTION = """
            与网页浏览器交互，执行各种操作，如导航、元素交互、内容提取和标签页管理。搜索类优先考虑此工具。
            支持的操作包括：
            - 'navigate'：访问特定URL，默认使用https://baidu.com
            - 'click'：按索引点击元素
            - 'input_text'：在元素中输入文本，对于百度(Baidu)，输入框的索引是
            - 'key_enter'：按回车键
            - 'screenshot'：捕获屏幕截图
            - 'get_html'：获取当前页面的HTML内容(不支持url参数)
            - 'get_text'：获取当前页面文本内容(不支持url参数)
            - 'execute_js'：执行JavaScript代码
            - 'scroll'：滚动页面
            - 'switch_tab'：切换到特定标签页
            - 'new_tab'：打开新标签页
            - 'close_tab'：关闭当前标签页
            - 'refresh'：刷新当前页面
            - 'get_element_position'：通过关键词获取元素的位置坐标(x,y)
            - 'move_to_and_click'：移动到指定的绝对位置(x,y)并点击
            """;

    public AgentCard getAgentCard() {
        AgentCapabilities capabilities = new AgentCapabilities();
        AgentSkill skill = AgentSkill.builder()
                .id(NAME)
                .name(NAME)
                .description(DESCRIPTION)
                .tags(List.of("与网页浏览器交互"))
                .examples(Collections.singletonList("打开https://baidu.com搜索北京天气"))
                .inputModes(Collections.singletonList("text"))
                .outputModes(Collections.singletonList("text"))
                .build();
        AgentCard agentCard = new AgentCard();
        agentCard.setName(NAME);
        agentCard.setDescription(DESCRIPTION);
        agentCard.setUrl("http://127.0.0.1:7667/kunlun/dt/api/entity/BrowserUseAgent/Services/【方法名】");
        agentCard.setVersion("1.0.0");
        agentCard.setCapabilities(capabilities);
        agentCard.setSkills(Collections.singletonList(skill));
        return agentCard;
    }

    @Override
    public McpSchema.ListToolsResult listTools(
            @KLServiceParameter(code = "entityCode", name = "entityCode", dataType = "STRING", extraInfos = {"isRequired: true"}) String entityCode,
            @KLServiceParameter(code = "userId", name = "userId", dataType = "STRING") String userId
    ) {
        List<McpSchema.Tool> allToolsList = new ArrayList<>();

        // 查询上级的工具列表
        McpSchema.ListToolsResult superListTools = super.listTools(entityCode, null);
        if (superListTools != null) {
            allToolsList.addAll(superListTools.tools());
        }

        // 工具 name 和 description
        String toolName = NAME;
        String toolDescription = DESCRIPTION;

        // 直接从 JSON 构建 properties
        String propertieJson = "{\n" +
                "    \"type\": \"object\",\n" +
                "    \"properties\": {\n" +
                "        \"action\": {\n" +
                "            \"type\": \"string\",\n" +
                "            \"enum\": [\n" +
                "                \"navigate\",\n" +
                "                \"click\",\n" +
                "                \"input_text\",\n" +
                "                \"key_enter\",\n" +
                "                \"screenshot\",\n" +
                "                \"get_html\",\n" +
                "                \"get_text\",\n" +
                "                \"execute_js\",\n" +
                "                \"scroll\",\n" +
                "                \"switch_tab\",\n" +
                "                \"new_tab\",\n" +
                "                \"close_tab\",\n" +
                "                \"refresh\",\n" +
                "                \"get_element_position\",\n" +
                "                \"move_to_and_click\"\n" +
                "            ],\n" +
                "            \"description\": \"The browser action to perform\"\n" +
                "        },\n" +
                "        \"url\": {\n" +
                "            \"type\": \"string\",\n" +
                "            \"description\": \"URL for 'navigate' or 'new_tab' actions , don't support get_text and get_html\"\n" +
                "        },\n" +
                "        \"index\": {\n" +
                "            \"type\": \"integer\",\n" +
                "            \"description\": \"Element index for 'click' or 'input_text' actions\"\n" +
                "        },\n" +
                "        \"text\": {\n" +
                "            \"type\": \"string\",\n" +
                "            \"description\": \"Text for 'input_text' action\"\n" +
                "        },\n" +
                "        \"script\": {\n" +
                "            \"type\": \"string\",\n" +
                "            \"description\": \"JavaScript code for 'execute_js' action\"\n" +
                "        },\n" +
                "        \"scroll_amount\": {\n" +
                "            \"type\": \"integer\",\n" +
                "            \"description\": \"Pixels to scroll (positive for down, negative for up) for 'scroll' action\"\n" +
                "        },\n" +
                "        \"tab_id\": {\n" +
                "            \"type\": \"integer\",\n" +
                "            \"description\": \"Tab ID for 'switch_tab' action\"\n" +
                "        },\n" +
                "        \"element_name\": {\n" +
                "            \"type\": \"string\",\n" +
                "            \"description\": \"Element name for 'get_element_position' action\"\n" +
                "        },\n" +
                "        \"position_x\": {\n" +
                "            \"type\": \"integer\",\n" +
                "            \"description\": \"X coordinate for 'move_to_and_click' action\"\n" +
                "        },\n" +
                "        \"position_y\": {\n" +
                "            \"type\": \"integer\",\n" +
                "            \"description\": \"Y coordinate for 'move_to_and_click' action\"\n" +
                "        }\n" +
                "    },\n" +
                "    \"required\": [\n" +
                "        \"action\"\n" +
                "    ],\n" +
                "    \"dependencies\": {\n" +
                "        \"navigate\": [\n" +
                "            \"url\"\n" +
                "        ],\n" +
                "        \"click\": [\n" +
                "            \"index\"\n" +
                "        ],\n" +
                "        \"input_text\": [\n" +
                "            \"index\",\n" +
                "            \"text\"\n" +
                "        ],\n" +
                "        \"key_enter\": [\n" +
                "            \"index\"\n" +
                "        ],\n" +
                "        \"execute_js\": [\n" +
                "            \"script\"\n" +
                "        ],\n" +
                "        \"switch_tab\": [\n" +
                "            \"tab_id\"\n" +
                "        ],\n" +
                "        \"new_tab\": [\n" +
                "            \"url\"\n" +
                "        ],\n" +
                "        \"scroll\": [\n" +
                "            \"scroll_amount\"\n" +
                "        ],\n" +
                "        \"get_element_position\": [\n" +
                "            \"element_name\"\n" +
                "        ],\n" +
                "        \"move_to_and_click\": [\n" +
                "            \"position_x\",\n" +
                "            \"position_y\"\n" +
                "        ]\n" +
                "    }\n" +
                "}";
        //所需参数
        Map<String, Object> properties = JSON.parseObject(propertieJson, Map.class);
        List<String> required = Collections.singletonList("action");
        McpSchema.JsonSchema inputSchema = new McpSchema.JsonSchema("object", properties, required, true);

        // 创建 MCP Tool 对象并加入列表
        McpSchema.Tool tool = new McpSchema.Tool(toolName, toolDescription, inputSchema);
        allToolsList.add(tool);

        // 返回 ListToolsResult
        return new McpSchema.ListToolsResult(allToolsList, null);
    }

    */
/**
     *
     * @param toolCode
     * @param params
     * @return
     *//*

    @Override
    public McpSchema.CallToolResult executeTool(
            @KLServiceParameter(code = "entityCode", name = "entityCode", dataType = "STRING", extraInfos = {"isRequired: true"}) String entityCode,
            @KLServiceParameter(code = "toolCode", name = "toolCode", dataType = "STRING", extraInfos = {"isRequired: true"}) String toolCode,
            @KLServiceParameter(code = "params", name = "params", dataType = "MAP") Map<String, Object> params
//            ,@KLServiceParameter(code = "mcpCode", name = "mcpCode", dataType = "STRING", extraInfos = {"isRequired: true"}) String mcpCode
    ) {
        McpSchema.CallToolResult result;
        try {
            //调用当前工具
            if ("BrowserUseAgent".equalsIgnoreCase(toolCode)) {

            } else {
                //调用上级工具
                return super.executeTool(entityCode, toolCode, params);
            }

        } catch (Exception e) {
            log.error("BrowserUseAgent.executeTool执行异常,e={}", e);
            throw new RuntimeException(e);
        }
        return new McpSchema.CallToolResult("执行失败", true);
    }

    */
/*public McpSchema.CallToolResult run(String toolInput) {
        log.info("BrowserUseTool toolInput:" + toolInput);

        // 直接将JSON字符串解析为BrowserRequestVO对象
        BrowserRequestVO requestVO = JSON.parseObject(toolInput, BrowserRequestVO.class);

        // 从RequestVO中获取参数
        String action = requestVO.getAction();
        try {
            if (action == null) {
                return new ToolExecuteResult("Action parameter is required");
            }
            switch (action) {
                case "navigate": {
                    return new NavigateAction(this).execute(requestVO);
                }
                case "click": {
                    return new ClickByElementAction(this).execute(requestVO);
                }
                case "input_text": {
                    return new InputTextAction(this).execute(requestVO);
                }
                case "key_enter": {
                    return new KeyEnterAction(this).execute(requestVO);
                }
                case "screenshot": {
                    return new ScreenShotAction(this).execute(requestVO);
                }
                case "get_html": {
                    return new GetHtmlAction(this).execute(requestVO);
                }
                case "get_text": {
                    return new GetTextAction(this).execute(requestVO);
                }
                case "execute_js": {
                    return new ExecuteJsAction(this).execute(requestVO);
                }
                case "scroll": {
                    return new ScrollAction(this).execute(requestVO);
                }
                case "new_tab": {
                    return new NewTabAction(this).execute(requestVO);
                }
                case "close_tab": {
                    return new CloseTabAction(this).execute(requestVO);
                }
                case "switch_tab": {
                    return new SwitchTabAction(this).execute(requestVO);
                }
                case "refresh": {
                    return new RefreshAction(this).execute(requestVO);
                }
                case "get_element_position": {
                    return new GetElementPositionByNameAction(this).execute(requestVO);
                }
                case "move_to_and_click": {
                    return new MoveToAndClickAction(this).execute(requestVO);
                }
                default:
                    return new ToolExecuteResult("Unknown action: " + action);
            }
        }
        catch (Exception e) {
            log.error("Browser action '" + action + "' failed", e);
            return new ToolExecuteResult("Browser action '" + action + "' failed: " + e.getMessage());
        }
    }*//*


}
*/
