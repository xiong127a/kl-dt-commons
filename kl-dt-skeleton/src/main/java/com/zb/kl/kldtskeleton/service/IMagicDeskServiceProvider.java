package com.zb.kl.kldtskeleton.service;

import com.zb.kl.kldtmetadata.types.basictypes.APIResponse;
import org.json.JSONObject;

/**
 * @date 2025/6/14 14:31
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
public interface IMagicDeskServiceProvider {
    APIResponse<JSONObject> invokeMagicDesk(String method, JSONObject request);
}
