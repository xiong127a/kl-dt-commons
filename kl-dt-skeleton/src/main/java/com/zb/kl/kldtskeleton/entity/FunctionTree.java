package com.zb.kl.kldtskeleton.entity;

import lombok.Builder;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.Date;

/**
 * 功能树
 **/
@Builder
@Data
public class FunctionTree implements Serializable {
    @Serial
    private static final long serialVersionUID = -2227740564676618706L;

    private String Attr_pid;
    private String Attr_functionId;
    private String Attr_name;
    private String Attr_functionType;
    private String Attr_functionalPath;
    private String Attr_description;
    private String Attr_icon;
    private String Attr_picture;
    private String Attr_content;

    private Date createTime;
    private Date updateTime;
}
