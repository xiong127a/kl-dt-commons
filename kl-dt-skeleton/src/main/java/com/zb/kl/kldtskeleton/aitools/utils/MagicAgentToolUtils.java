package com.zb.kl.kldtskeleton.aitools.utils;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
            JSONObject requestBody = new JSONObject();
            String url = "http://localhost:5000/api/execute/" + request.get("toolId");

            //动态组装参数,toolId不需要了，在URL中使用，去除toolId的剩下的都是参数
            request.remove("toolId");

            // 创建一个List来存储Map
            List<Map<String, String>> paramsList = new ArrayList<>();

            // 遍历parmsJsonObj中的key和value
            for (String key : request.keySet()) {
                String value = request.getString(key);
                Map<String, String> param = new HashMap<>();
                param.put("par", key);
                param.put("val", value);
                paramsList.add(param);
            }

            // 将paramsList结构:[{"par":"param_3230cb5a","val":"2025-04-21.txt","name":"选择的文件","action":"mouse","dsc":"选择的文件"},{"par":"param_c80a28eb","val":"1323@12.com","name":"收件人邮箱","action":"key","dsc":"收件人邮箱"}]
            requestBody.put("parms", JSON.toJSONString(paramsList));

            // 发送POST请求并设置请求体
            LOG.info("调用invokeMagicAgentToolEnhanced入参为:{}", requestBody.toString());
            HttpResponse response = null;
            try {
                response = HttpUtil.createPost(url)
                                              .body(requestBody.toString(), "application/json")
                                              .execute();
            } catch (Exception e) {
                LOG.error("调用invokeMagicAgentToolEnhanced异常,e={}", e);
                return false;
            }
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

