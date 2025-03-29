package com.zb.kl.kldtskeleton.aitools.utils;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 录屏回放工具（阿山智能体）
 */
public final class MagicAgentToolUtils {

    private static final Logger LOG = LoggerFactory.getLogger(MagicAgentToolUtils.class);

    private MagicAgentToolUtils() {
    }

    /**
     * 调用山哥录屏回放方法
     */
    public static Boolean invokeMagicAgentTool(String url, String id) {
        try {
            LOG.info("invokeMagicAgentTool url={}, id={}", url, id);
            if (StrUtil.isEmpty(url)) {
                url = "http://localhost:5000/api/execute/" + id;
            }
            HttpResponse response = HttpUtil.createPost(url).execute();
            if (response.isOk()) {
                String result = response.body();
                System.out.println(result);
            } else {
                String errorMessage = response.body();
                LOG.error("MagicAgentTool执行失败,errorMessage={}", errorMessage);
                return false;
            }
        } catch (Exception e) {
            LOG.error("invokeMagicAgentTool执行异常,e={}", e);
            return false;
        }
        return true;
    }

    /**
     * 调用山哥录屏回放方法-增强版(带参数)
     */
    /*public static Boolean invokeMagicAgentToolEnhanced(String url, String id, JSONObject parms) {
        try {
            LOG.info("invokeMagicAgentToolEnhanced url={}, id={}", url, id);
            if (StrUtil.isEmpty(url)) {
                url = "http://localhost:5000/api/execute";
            }
            // 创建请求参数
            JSONObject requestBody = new JSONObject();
            requestBody.put("id", id);
            requestBody.put("parms", parms);
            
            // 发送POST请求并设置请求体
            HttpResponse response = HttpUtil.createPost(url)
                                          .body(requestBody.toString(), "application/json")
                                          .execute();
            if (response.isOk()) {
                String result = response.body();
                System.out.println(result);
            } else {
                String errorMessage = response.body();
                LOG.error("magicAgentToolEnhanced执行失败,errorMessage={}", errorMessage);
                return false;
            }
        } catch (Exception e) {
            LOG.error("magicAgentToolEnhanced执行异常,e={}", e);
            return false;
        }
        return true;
    }*/


    /**
     *
     *
     * @param request,格式：{parms={"toolId":"36","input":"select * from m_dict","click":"kl_dt_models"}}
     * @return
     */
    public static Boolean invokeMagicAgentToolEnhanced(JSONObject request) {
        try {
            // 创建请求参数
            JSONObject parmsJsonObj = request.getJSONObject("parms");
            JSONObject requestBody = new JSONObject();
            String url = "http://localhost:5000/api/execute/" + parmsJsonObj.get("toolId");
            requestBody.put("parms", parmsJsonObj.remove("toolId").toString());

            // 发送POST请求并设置请求体
            LOG.info("调用invokeMagicAgentToolEnhanced入参为:{}", requestBody.toString());
            HttpResponse response = HttpUtil.createPost(url)
                                          .body(requestBody.toString(), "application/json")
                                          .execute();
            if (response.isOk()) {
                String result = response.body();
                System.out.println(result);
            } else {
                String errorMessage = response.body();
                LOG.error("magicAgentToolEnhanced执行失败,errorMessage={}", errorMessage);
                return false;
            }
        } catch (Exception e) {
            LOG.error("magicAgentToolEnhanced执行异常,e={}", e);
            return false;
        }
        return true;
    }

    public static void main(String[] args) {
        invokeMagicAgentTool(null, "24");
    }

}

