package com.zb.kl.kldtcommons.utils;

import cn.hutool.core.net.url.UrlBuilder;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.Method;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletRequest;
import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;

/**
 * @author: guo hao
 * @date: 2024/2/27 11:05
 * @description: from Kai·Li not Hao·Guo
 */
public class HttpClient {

    private Map<String, String> token = new HashMap<String, String>();

    public HttpClient() {
        super();
    }

    public HttpClient(Map<String, String> token) {
        this.token = token;
    }

    public static String getParamString(HttpServletRequest request) {
        StringBuffer sb = new StringBuffer("&_=" + System.currentTimeMillis());
        Enumeration<String> paramNames = request.getParameterNames();
        while (paramNames.hasMoreElements()) {
            String paramName = paramNames.nextElement();
            String[] paramValues = request.getParameterValues(paramName);
            if (paramValues.length == 1) {
                String paramValue = paramValues[0];
                if (paramValue.length() != 0) {
                    sb.append("&" + paramName + "=" + paramValue);
                }
            }
        }
        return sb.toString();
    }

    public static JSONObject getParamMap(HttpServletRequest request) {
        JSONObject map = new JSONObject();
        Enumeration<String> paramNames = request.getParameterNames();
        while (paramNames.hasMoreElements()) {
            String paramName = paramNames.nextElement();
            String[] paramValues = request.getParameterValues(paramName);
            if (paramValues.length == 1) {
                String paramValue = paramValues[0];
                if (paramValue.length() != 0) {
                    map.put(paramName, paramValue);
                }
            }
        }
        map.putAll(getParamJSON(request));
        return map;
    }

    public static JSONObject getParamJSON(HttpServletRequest request) {
        JSONObject map = new JSONObject();
        try {
            BufferedReader rd = new BufferedReader(new InputStreamReader(request.getInputStream(), StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            String inputStr;
            while (((inputStr = rd.readLine()) != null)) {
                sb.append(inputStr);
            }
            map = JSON.parseObject(sb.toString());
        } catch (Exception e) {
            e.printStackTrace();
        }

        return map;
    }


    private void addToken(HttpRequest httpRequest) {
        // 4. 设置请求头z主要是tolken
        if (token != null && token.size() > 0) {
            for (String key : token.keySet()) {
                httpRequest.header(key, token.get(key), false);
            }
        }

    }

    private String doExcuteHttp(UrlBuilder url, Method method, Map<String, Object> paramsMap, boolean formflag) {
        // 1. 创建HttpRequest对象 - 指定好 url 地址
        HttpRequest httpRequest = new HttpRequest(url);
        // 2. 设置请求方式
        httpRequest.setMethod(method);
        //3.设置token
        addToken(httpRequest);
        // 4. 设置请求参数   前后端约定通过json格式传递参数，此时就不能用form方法了，改用它提供的body方法
        if (paramsMap != null && paramsMap.size() > 0) {
            if (formflag) {
                //可通过 form表单方法 设置
                httpRequest.form(paramsMap);
            } else {
                String paramsJson = JSON.toJSONString(paramsMap);
                httpRequest.body(paramsJson);// 需要转成json字符串
            }

        }
        // 5. 执行请求，得到http响应类
        HttpResponse execute = httpRequest.execute();
        // 6. 解析这个http响应类，可以获取到响应主体、cookie、是否请求成功等信息
        return execute.body();   // 获取响应主体
    }

    public String delete(String url){
        return doExcuteHttp(UrlBuilder.of(url), Method.DELETE, null, false);
    }

    public String put(String url, Map<String, Object> paramsMap, boolean formFlag){
        return doExcuteHttp(UrlBuilder.of(url), Method.PUT, paramsMap, formFlag);
    }

    /**
     * 发送post请求
     */
    public String post(String url, Map<String, Object> paramsMap, boolean formFlag) {
        return doExcuteHttp(UrlBuilder.of(url), Method.POST, paramsMap, formFlag);
    }

    /**
     * 发送post请求，参数用map接收form表单方式
     */
    public String postForm(String url, Map<String, Object> paramsMap) {
        return post(url, paramsMap, true);
    }

    /**
     * 发送post请求，参数用map接收JSON方式--常用
     */
    public String postJSON(String url, Map<String, Object> paramsMap) {
        return post(url, paramsMap, false);
    }

    /**
     * 发送post请求，文件上传
     */
    public String postFile(String url, File file, String filekey) {
        Map<String, Object> paramsMap = new HashMap<String, Object>();
        paramsMap.put(filekey, file);
        return post(url, paramsMap, true);
    }

    /**
     * 发送get请求
     */
    public String get(String url, Map<String, Object> paramsMap) {
        return doExcuteHttp(UrlBuilder.of(url), Method.GET, paramsMap, false);
    }

    /**
     * 发送get请求
     */
    public String get(String url) {
        return get(url, null);
    }

    /**
     * MultipartFile转file
     *
     * @param multipartFile
     * @return
     */
    public static File multiToFile(MultipartFile multipartFile) {
        // 获取文件名
        String fileName = multipartFile.getOriginalFilename();
        if (StrUtil.isEmpty(fileName)) {
            return null;
        }
        int index = fileName.lastIndexOf(".");
        // 文件名称
        String name = fileName.substring(0, index);
        // 获取文件后缀
        String prefix = fileName.substring(index);
        // 若须要防止生成的临时文件重复,能够在文件名后添加随机码
        try {
            File file = File.createTempFile(name, prefix);
            multipartFile.transferTo(file);
            return file;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
