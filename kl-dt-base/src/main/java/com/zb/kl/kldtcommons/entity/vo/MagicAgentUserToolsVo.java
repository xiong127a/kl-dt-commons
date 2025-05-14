package com.zb.kl.kldtcommons.entity.vo;

import com.zb.kl.kldtcommons.entity.MagicAgentUserTools;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.io.Serial;
import java.util.List;
import java.util.Map;

/**
 * magic agent工具
 */
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString
@Data
@SuperBuilder
public class MagicAgentUserToolsVo extends MagicAgentUserTools {
    @Serial
    private static final long serialVersionUID = 6290261401371767659L;

    /**
     * 当前页数
     */
    private Long pageNo;

    /**
     * 当前页数
     */
    private Long pageSize;

    /**
     * 工具参数
     */
    private List<Map<String, Object>> toolParmsList;

}