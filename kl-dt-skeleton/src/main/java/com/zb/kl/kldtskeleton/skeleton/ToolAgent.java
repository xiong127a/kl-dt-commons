package com.zb.kl.kldtskeleton.skeleton;

import com.zb.kl.kldtskeleton.llm.tool.ToolCall;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Map;

/**
 * 工具智能体
 */
@Slf4j
@Getter
@Setter
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ToolAgent extends AIAgent{

    private String name = "toolcall";
    private String description = "an agent that can execute tool calls";
    private String system_prompt;
    //private ToolCollection available_tools; // 默认添加CreateChatCompletion和Terminate
    private String tool_choices = "auto"; // 可选值为：none、auto、required
    private List<String> special_tool_names; // 默认["Terminate"]
    private List<ToolCall> tool_calls;
    private int max_steps = 30; // 默认 30
    private int current_step; // 默认 0

    /**
     * 规划
     * @return
     */
    public boolean think() {
        return false;
    }

    /**
     * 执行
     * @return
     */
    public String act() {
        return null;
    }

    /**
     * 执行工具命令
     * @param command
     * @return
     */
    public String execute_tool(ToolCall command) {
        return null;
    }

    /**
     * 根据工具定义生成工具
     * @param definition
     * @return
     */
    /*public BaseTool generateTool(ToolDefinition definition) {
        return null;
    }*/

    /**
     * 处理特殊工具
     * @param name
     * @param result
     * @param otherArgs
     */
    private void _handle_special_tool(String name, Object result, Map<String, Object> otherArgs) {

    }

    /**
     * 判断是否为特殊工具
     * @param name
     * @return
     */
    private boolean _is_special_tool(String name) {
        return false;
    }

    /**
     * 判断是否应该结束执行
     * @param args
     * @return
     */
    private static boolean _should_finish_execution(Map<String, Object> args) {
        return false;
    }
}