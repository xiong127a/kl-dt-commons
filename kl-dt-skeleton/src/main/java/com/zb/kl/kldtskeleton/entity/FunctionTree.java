package com.zb.kl.kldtskeleton.entity;

import lombok.Builder;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 功能树
 * 表：SOFTWARE_PROP_FUNCTIONTREE_DTB_PROP_FUNCTIONTREE_SOFTWARE
 **/
@Builder
@Data
public class FunctionTree implements Serializable {
    @Serial
    private static final long serialVersionUID = -2227740564676618706L;

    private String Attr_pid;
    private String Attr_functionId;
    private String Attr_name;
    //类型:1-点击文字;2-点击图片
    private String Attr_functionType;
    private String Attr_functionalPath;
    private String Attr_description;
    private String Attr_icon;
    private String Attr_picture;
    private String Attr_content;
    private String Attr_task_id;
    //是否是叶子节点:1-是;0-否
    private String Attr_leaf_flag;
}
