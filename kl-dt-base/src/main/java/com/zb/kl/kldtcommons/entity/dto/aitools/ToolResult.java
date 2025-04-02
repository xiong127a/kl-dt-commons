package com.zb.kl.kldtcommons.entity.dto.aitools;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 工具返回结果
 * @param <T>
 */
public abstract class ToolResult<T> {
    public static final Logger LOGGER = LoggerFactory.getLogger(ToolResult.class);

    private T output;

    private String error;

    private String system;

    public T getOutput() {
        return output;
    }

    public void setOutput(T output) {
        this.output = output;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public String getSystem() {
        return system;
    }

    public void setSystem(String system) {
        this.system = system;
    }

    public String formatResult() {
        if (error != null && !error.isEmpty()) {
            return "Error: " + error;
        }
        return output.toString();
    }

}