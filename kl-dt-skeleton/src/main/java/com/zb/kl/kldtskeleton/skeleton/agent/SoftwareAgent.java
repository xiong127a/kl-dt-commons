package com.zb.kl.kldtskeleton.skeleton.agent;

import com.zb.kl.kldtmetadata.metadata.annotations.KLDigitalTwin;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceParameter;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceResult;
import lombok.AccessLevel;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;

/**
 * @date 2025/6/9 10:48
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
@Slf4j
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
@KLDigitalTwin(code = "SoftwareAgent", name = "软件智能体", description = "软件智能体")
public class SoftwareAgent extends AIAgent {

    /**
     * 查询功能树
     * @param sessionId
     * @return
     */
    @KLServiceDefinition(code = "getFunctionTree", name = "查询功能树", description = "查询功能树")
    @KLServiceResult(code = "result", name = "功能树", description = "功能树", dataType = "STRING")
    public String getFunctionTree(
            @KLServiceParameter(code = "entityCode", name = "会话id", description = "会话id", dataType = "STRING", extraInfos = {"isRequired:true"}) String sessionId) {

        return "";
    }



}
