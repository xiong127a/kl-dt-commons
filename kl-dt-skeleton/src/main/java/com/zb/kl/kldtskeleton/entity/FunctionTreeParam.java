package com.zb.kl.kldtskeleton.entity;

import lombok.Builder;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * 功能树节点参数
 * 表：SOFTWARE_PROP_FUNCTIONPARAM_DTB_PROP_FUNCTIONPARAM_SOFTWARE
 **/
@Builder
@Data
public class FunctionTreeParam implements Serializable {
    @Serial
    private static final long serialVersionUID = -2227740564676618706L;

    private String Attr_task_id;
    private String Attr_functionid;
    private String ATTR_defaultval;
    private String Attr_paramname;
    private String Attr_paramid;
    private String Attr_description;
}
