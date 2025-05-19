package com.zb.kl.kldtcommons.entity.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @date 2025/4/11 10:53
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class Plan {
    private String planId;
    private String title;
    private List<String> steps;
    private List<PlanStepStatus> stepStatuses;
    private List<String> stepNotes;
}
