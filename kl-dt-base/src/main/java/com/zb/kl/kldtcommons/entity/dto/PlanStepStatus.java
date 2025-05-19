package com.zb.kl.kldtcommons.entity.dto;

import lombok.Getter;

import java.util.Arrays;
import java.util.List;

/**
 * @date 2025/4/11 10:49
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@Getter
public enum PlanStepStatus {
    NOT_STARTED("not_started", "[ ]"),
    IN_PROGRESS("in_progress", "[→]"),
    COMPLETED("completed", "[✓]"),
    BLOCKED("blocked", "[!]"),
    ;
    PlanStepStatus(String status, String mark) {
        this.status = status;
        this.mark = mark;
    }

    private final String status;
    private final String mark;

    public static List<PlanStepStatus> getActiveStatuses() {
        // Return a list of values representing active statuses (not started or in progress)
        return Arrays.asList(NOT_STARTED, IN_PROGRESS);
    }

    public static PlanStepStatus fromStatus(String status) {
        for (PlanStepStatus stepStatus : values()) {
            if (stepStatus.status.equals(status)) {
                return stepStatus;
            }
        }
        throw new IllegalArgumentException("Invalid status: " + status);
    }
}
