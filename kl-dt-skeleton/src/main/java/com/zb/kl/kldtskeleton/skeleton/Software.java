package com.zb.kl.kldtskeleton.skeleton;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.zb.kl.kldtmetadata.metadata.annotations.KLDigitalTwin;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceParameter;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceResult;
import com.zb.kl.kldtmetadata.types.basictypes.APIResponse;
import com.zb.kl.kldtppp.entity.dto.FunctionTreeDto;
import com.zb.kl.kldtppp.tsdb.TSDBPersistence;
import com.zb.kl.kldtskeleton.skeleton.agent.toolservice.IMagicAgentUserToolsService;
import com.zb.kl.kldtskeleton.utils.SpringContextUtil;
import com.zb.kl.kldtskeleton.utils.ThreadLocalUtil;
import lombok.AccessLevel;
import lombok.experimental.Accessors;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;

import com.fasterxml.jackson.annotation.JsonPropertyOrder;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @date 2025/6/9 17:55
 * @author chenghuikang
 * @version 1.0
 * @description
 **/
@Slf4j
@Accessors(chain = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
@KLDigitalTwin(code = "Software", name = "软件", description = "软件")
public class Software extends DigitalTwin {

    private static final TSDBPersistence tsdbPersistence = SpringContextUtil.getBean(TSDBPersistence.class);
    private static final IMagicAgentUserToolsService magicAgentUserToolsService = SpringContextUtil.getBean(IMagicAgentUserToolsService.class);

    /**
     * 根据log日志生成功能树
     * @param entityCode
     * @param logPath 录制生成的log日志路径: C:\\Program Files\\NorinDigitalTechnology\\MagicAgent\\magicAgent\\logs\\events14.log
     */
    @KLServiceDefinition(code = "generateFunctionTree", name = "生成功能树", description = "生成功能树")
    @KLServiceResult(code = "result", name = "任务执行结果", description = "任务执行结果", dataType = "BOOLEAN")
    public Boolean generateFunctionTree(
            @KLServiceParameter(code = "entityCode", name = "entityCode", dataType = "STRING", extraInfos = {"isRequired: true"}) String entityCode,
            @KLServiceParameter(code = "logPath", name = "logPath", dataType = "STRING", extraInfos = {"isRequired: true"}) String logPath){
        try {
            //先从时序库中查是否有旧树,有的话算法需要合并树,生成新树
            JSONObject oldTreeObj = this.getFunctionTree(entityCode);
            String oldTree = CollUtil.isNotEmpty(oldTreeObj) ? String.valueOf(oldTreeObj.getJSONArray("data")) : "[]";

            //TODO 将日志上传到minio,算法自己下载

            /**
             * 调用算法(覃祥坤)接口生成功能树
             */
            String url = null;
            String requestBody = null;
            HttpResponse response = null;
            try {
                url = "http://192.168.18.79:8135/zb_log_merge/";
                //logPath需要将/转义为//
                requestBody = String.format("{\"log_list\":[\"%s\"],\"old_tree\":%s}", logPath.replace("\\", "\\\\"), oldTree);
                HttpRequest httpRequest = HttpUtil.createPost(url)
                        .header("Content-Type", "application/json")
                        .body(requestBody);
                response = httpRequest.execute();
            } catch (Exception e) {
                log.error("调用算法接口失败,url:{},requestBody:{},response:{}", url, requestBody, response);
                return false;
            }

            if (response.getStatus() != 200){
                log.error("调用算法接口失败,url:{},requestBody:{},response:{}", url, requestBody, response);
                return false;
            }

            // 获取响应内容
            String responseStr = response.body();

            // 前后有双引号时删除
            responseStr = responseStr.replaceAll("^\"|\"$", "");

            /**
             * 出参为多个log日志的解析结果
             * responseStr为{"data":[{"logfile":"C:\\Program Files\\NorinDigitalTechnology\\MagicAgent\\magicAgent\\logs\\events16.log","paths":[[[{"hwnd":0.0,"softName":"Explorer.EXE","position":[0.0,0.0,1.0,1.0],"className":"Progman","winName":"Program Manager","type":"software","timestamp":1748482538.364413,"id":0,"tag":1}],[{"type":"mouseEvent","timestamp":1748482538.364413,"id":1,"x":0.321875,"y":0.33240740740740743,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"single","cont":"events16.log-\待\补\充-0","tag":1},{"type":"mouseEvent","timestamp":1748482538.9481962,"id":3,"x":0.29583333333333334,"y":0.3592592592592593,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"single","cont":"events16.log-\待\补\充-1","tag":1},{"type":"mouseEvent","timestamp":1748482540.2678738,"id":5,"x":0.025,"y":0.1259259259259259,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"double","cont":"\阿\里\邮\箱","tag":1}]],[[{"hwnd":0.0,"softName":"AliMail.exe","position":[-0.004166666666666667,-0.007407407407407408,1.0041666666666667,0.9703703703703703],"className":"Chrome_WidgetWin_1","winName":"\阿\里\邮\箱","type":"software","timestamp":1748482614.2038682,"id":89,"tag":90}],[{"type":"mouseEvent","timestamp":1748482614.2038682,"id":90,"x":0.028645833333333332,"y":0.9324074074074075,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"single","cont":null,"tag":90},{"type":"mouseEvent","timestamp":1748482619.4279163,"id":92,"x":0.215625,"y":0.18055555555555555,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"single","cont":"\发\送","tag":90}]],[[{"hwnd":0.0,"softName":"Explorer.EXE","position":[0.0,0.0,1.0,1.0],"className":"Progman","winName":"Program Manager","type":"software","timestamp":1748482586.076187,"id":77,"tag":78}],[{"type":"mouseEvent","timestamp":1748482586.076187,"id":78,"x":0.34791666666666665,"y":0.36018518518518516,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"single","cont":"events16.log-\待\补\充-7","tag":78},{"type":"mouseEvent","timestamp":1748482589.9881423,"id":80,"x":0.022916666666666665,"y":0.21574074074074073,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"double","cont":"\回\收\站","tag":78},{"type":"mouseEvent","timestamp":1748482595.0033252,"id":82,"x":0.16302083333333334,"y":0.6851851851851852,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"single","cont":"host.txt","tag":78},{"type":"mouseEvent","timestamp":1748482603.8602183,"id":85,"x":0.5463541666666667,"y":0.5685185185185185,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"single","cont":"\是","tag":78},{"type":"mouseEvent","timestamp":1748482607.4602377,"id":87,"x":0.9875,"y":0.012962962962962963,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"single","cont":"\关\闭","tag":78},{"type":"mouseEvent","timestamp":1748482610.700112,"id":88,"x":0.025,"y":0.1287037037037037,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"double","cont":"\阿\里\邮\箱","tag":78}]],[[{"hwnd":0.0,"softName":"AliMail.exe","position":[-0.004166666666666667,-0.007407407407407408,1.0041666666666667,0.9703703703703703],"className":"Chrome_WidgetWin_1","winName":"\阿\里\邮\箱","type":"software","timestamp":1748482544.6276956,"id":6,"tag":7}],[{"type":"mouseEvent","timestamp":1748482544.6276956,"id":7,"x":0.19635416666666666,"y":0.05925925925925926,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"single","cont":"events16.log-\待\补\充-2","tag":7},{"type":"mouseEvent","timestamp":1748482545.9321609,"id":9,"x":0.06510416666666667,"y":0.1037037037037037,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"single","cont":"\写\邮\件","tag":7},{"type":"mouseEvent","timestamp":1748482548.2837207,"id":11,"x":0.09375,"y":0.1037037037037037,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"single","cont":"\收\件\人\输\入\框","tag":7},{"type":"mouseEvent","timestamp":1748482556.492652,"id":34,"x":0.11145833333333334,"y":0.09722222222222222,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"single","cont":"events16.log-\待\补\充-3","tag":7},{"type":"mouseEvent","timestamp":1748482557.9155805,"id":36,"x":0.0671875,"y":0.13518518518518519,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"single","cont":"events16.log-\待\补\充-4","tag":7},{"type":"mouseEvent","timestamp":1748482561.2836108,"id":38,"x":0.046875,"y":0.34444444444444444,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"single","cont":"events16.log-\待\补\充-5","tag":7},{"type":"mouseEvent","timestamp":1748482562.2280207,"id":40,"x":0.08854166666666667,"y":0.17592592592592593,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"single","cont":"\主\题\输\入\框","tag":7},{"type":"mouseEvent","timestamp":1748482569.6918845,"id":59,"x":0.1109375,"y":0.35462962962962963,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"single","cont":"\内\容\输\入\框","tag":7},{"type":"mouseEvent","timestamp":1748482585.1157146,"id":76,"x":0.9541666666666667,"y":0.020370370370370372,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"single","cont":"events16.log-\待\补\充-6","tag":7}]]]},{"logfile":"C:\\Program Files\\NorinDigitalTechnology\\MagicAgent\\magicAgent\\logs\\events15.log","paths":[[[{"x":0.016666666666666666,"y":0.12407407407407407,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"double","cont":"\阿\里\邮\箱","type":"mouseEvent","timestamp":1748423795.3751278,"id":0,"tag":0}],[]],[[{"type":"software","timestamp":1748423798.8319223,"id":1,"hwnd":0.0,"softName":"AliMail.exe","position":[-0.004166666666666667,-0.007407407407407408,1.0041666666666667,0.9703703703703703],"className":"Chrome_WidgetWin_1","winName":"\阿\里\邮\箱","tag":2}],[{"x":0.109375,"y":0.10277777777777777,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"single","cont":"\写\邮\件","type":"mouseEvent","timestamp":1748423798.8319223,"id":2,"tag":2},{"x":0.1859375,"y":0.09351851851851851,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"single","cont":"events15.log-\待\补\充-0","type":"mouseEvent","timestamp":1748423808.103801,"id":29,"tag":2},{"x":0.06302083333333333,"y":0.18425925925925926,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"single","cont":"\主\题\输\入\框","type":"mouseEvent","timestamp":1748423809.3589463,"id":31,"tag":2},{"x":0.08645833333333333,"y":0.22777777777777777,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"single","cont":"\添\加\附\件","type":"mouseEvent","timestamp":1748423826.6554704,"id":64,"tag":2},{"x":0.049479166666666664,"y":0.38981481481481484,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"single","cont":"\账\号\密\码.txt","type":"mouseEvent","timestamp":1748423828.679623,"id":66,"tag":2},{"x":0.11510416666666666,"y":0.4074074074074074,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"double","cont":"\账\号\密\码.txt","type":"mouseEvent","timestamp":1748423830.0960317,"id":68,"tag":2},{"x":0.18697916666666667,"y":0.28703703703703703,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"double","cont":"events15.log-\待\补\充-1","type":"mouseEvent","timestamp":1748423833.5201116,"id":70,"tag":2},{"x":0.1421875,"y":0.4444444444444444,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"single","cont":"\内\容\输\入\框","type":"mouseEvent","timestamp":1748423835.0232904,"id":72,"tag":2},{"x":0.128125,"y":0.4361111111111111,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"single","cont":"\发\送","type":"mouseEvent","timestamp":1748423843.0877962,"id":95,"tag":2},{"x":0.03229166666666667,"y":0.9268518518518518,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"single","cont":"events15.log-\待\补\充-2","type":"mouseEvent","timestamp":1748423844.6242921,"id":97,"tag":2}]]]}]}
             */
            JSONObject responseObj = JSON.parseObject(responseStr);
            if (responseObj != null && responseObj.containsKey("data")) {
                JSONArray dataArray = responseObj.getJSONArray("data");

                // 构建树结构
                List<Map<String, Object>> treeList = new ArrayList<>();

                for (int i = 0; i < dataArray.size(); i++) {
                    JSONObject data = dataArray.getJSONObject(i);
                    if (data == null || !data.containsKey("paths")) {
                        continue;
                    }

                    /**
                     * pathsJsonArray=[{"software":[{"hwnd":0.0,"softName":"Explorer.EXE","position":[0.0,0.0,1.0,1.0],"className":"Progman","winName":"Program Manager","type":"software","timestamp":1748482538.364413,"id":0,"tag":1}],"path":[{"type":"mouseEvent","timestamp":1748482540.2678738,"id":5,"x":0.025,"y":0.1259259259259259,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"double","cont":"阿里邮箱","tag":1},{"type":"mouseEvent","timestamp":1748482589.9881423,"id":80,"x":0.022916666666666665,"y":0.21574074074074073,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"double","cont":"回收站","tag":78},{"type":"mouseEvent","timestamp":1748482595.0033252,"id":82,"x":0.16302083333333334,"y":0.6851851851851852,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"single","cont":"host.txt","tag":78},{"type":"mouseEvent","timestamp":1748482603.8602183,"id":85,"x":0.5463541666666667,"y":0.5685185185185185,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"single","cont":"是","tag":78},{"type":"mouseEvent","timestamp":1748482607.4602377,"id":87,"x":0.9875,"y":0.012962962962962963,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"single","cont":"关闭","tag":78},{"type":"mouseEvent","timestamp":1748482610.700112,"id":88,"x":0.025,"y":0.1287037037037037,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"double","cont":"阿里邮箱","tag":78}]},{"software":[{"hwnd":0.0,"softName":"Explorer.EXE","position":[-0.004166666666666667,-0.007407407407407408,1.0041666666666667,0.9703703703703703],"className":"CabinetWClass","winName":"回收站","type":"software","timestamp":1748482595.0033252,"id":81,"tag":78}],"path":[{"type":"mouseEvent","timestamp":1748482589.9881423,"id":80,"x":0.022916666666666665,"y":0.21574074074074073,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"double","cont":"回收站","tag":78},{"type":"mouseEvent","timestamp":1748482595.0033252,"id":82,"x":0.16302083333333334,"y":0.6851851851851852,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"single","cont":"host.txt","tag":78},{"type":"mouseEvent","timestamp":1748482603.8602183,"id":85,"x":0.5463541666666667,"y":0.5685185185185185,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"single","cont":"是","tag":78},{"type":"mouseEvent","timestamp":1748482607.4602377,"id":87,"x":0.9875,"y":0.012962962962962963,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"single","cont":"关闭","tag":78},{"type":"mouseEvent","timestamp":1748482610.700112,"id":88,"x":0.025,"y":0.1287037037037037,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"double","cont":"阿里邮箱","tag":78}]},{"software":[{"hwnd":0.0,"softName":"Explorer.EXE","position":[0.37083333333333335,0.36018518518518516,0.6291666666666667,0.6018518518518519],"className":"#32770","winName":"删除文件","type":"software","timestamp":1748482603.8602183,"id":84,"tag":78}],"path":[{"type":"mouseEvent","timestamp":1748482589.9881423,"id":80,"x":0.022916666666666665,"y":0.21574074074074073,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"double","cont":"回收站","tag":78},{"type":"mouseEvent","timestamp":1748482595.0033252,"id":82,"x":0.16302083333333334,"y":0.6851851851851852,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"single","cont":"host.txt","tag":78},{"type":"mouseEvent","timestamp":1748482603.8602183,"id":85,"x":0.5463541666666667,"y":0.5685185185185185,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"single","cont":"是","tag":78},{"type":"mouseEvent","timestamp":1748482607.4602377,"id":87,"x":0.9875,"y":0.012962962962962963,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"single","cont":"关闭","tag":78},{"type":"mouseEvent","timestamp":1748482610.700112,"id":88,"x":0.025,"y":0.1287037037037037,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"double","cont":"阿里邮箱","tag":78}]},{"software":[{"hwnd":0.0,"softName":"Explorer.EXE","position":[0.0,0.0,1.0,1.0],"className":"Progman","winName":"Program Manager","type":"software","timestamp":1748482538.364413,"id":0,"tag":1}],"path":[{"type":"mouseEvent","timestamp":1748482540.2678738,"id":5,"x":0.025,"y":0.1259259259259259,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"double","cont":"阿里邮箱","tag":1},{"type":"mouseEvent","timestamp":1748482589.9881423,"id":80,"x":0.022916666666666665,"y":0.21574074074074073,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"double","cont":"回收站","tag":78},{"type":"mouseEvent","timestamp":1748482595.0033252,"id":82,"x":0.16302083333333334,"y":0.6851851851851852,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"single","cont":"host.txt","tag":78},{"type":"mouseEvent","timestamp":1748482603.8602183,"id":85,"x":0.5463541666666667,"y":0.5685185185185185,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"single","cont":"是","tag":78},{"type":"mouseEvent","timestamp":1748482607.4602377,"id":87,"x":0.9875,"y":0.012962962962962963,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"single","cont":"关闭","tag":78},{"type":"mouseEvent","timestamp":1748482610.700112,"id":88,"x":0.025,"y":0.1287037037037037,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"double","cont":"阿里邮箱","tag":78}]},{"software":[{"hwnd":0.0,"softName":"AliMail.exe","position":[-0.004166666666666667,-0.007407407407407408,1.0041666666666667,0.9703703703703703],"className":"Chrome_WidgetWin_1","winName":"阿里邮箱","type":"software","timestamp":1748482544.6276956,"id":6,"tag":7}],"path":[{"type":"mouseEvent","timestamp":1748482545.9321609,"id":9,"x":0.06510416666666667,"y":0.1037037037037037,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"single","cont":"写邮件","tag":7},{"type":"mouseEvent","timestamp":1748482548.2837207,"id":11,"x":0.09375,"y":0.1037037037037037,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"single","cont":"收件人输入框","tag":7},{"type":"mouseEvent","timestamp":1748482562.2280207,"id":40,"x":0.08854166666666667,"y":0.17592592592592593,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"single","cont":"主题输入框","tag":7},{"type":"mouseEvent","timestamp":1748482569.6918845,"id":59,"x":0.1109375,"y":0.35462962962962963,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"single","cont":"内容输入框","tag":7},{"type":"mouseEvent","timestamp":1748482619.4279163,"id":92,"x":0.215625,"y":0.18055555555555555,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"single","cont":"发送","tag":90}]},{"software":[{"hwnd":0.0,"softName":"Explorer.EXE","position":[-0.004166666666666667,-0.007407407407407408,1.0041666666666667,0.9703703703703703],"className":"CabinetWClass","winName":"回收站","type":"software","timestamp":1748482595.0033252,"id":81,"tag":78}],"path":[{"type":"mouseEvent","timestamp":1748482589.9881423,"id":80,"x":0.022916666666666665,"y":0.21574074074074073,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"double","cont":"回收站","tag":78},{"type":"mouseEvent","timestamp":1748482595.0033252,"id":82,"x":0.16302083333333334,"y":0.6851851851851852,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"single","cont":"host.txt","tag":78},{"type":"mouseEvent","timestamp":1748482603.8602183,"id":85,"x":0.5463541666666667,"y":0.5685185185185185,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"single","cont":"是","tag":78},{"type":"mouseEvent","timestamp":1748482607.4602377,"id":87,"x":0.9875,"y":0.012962962962962963,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"single","cont":"关闭","tag":78},{"type":"mouseEvent","timestamp":1748482610.700112,"id":88,"x":0.025,"y":0.1287037037037037,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"double","cont":"阿里邮箱","tag":78}]},{"software":[{"hwnd":0.0,"softName":"Explorer.EXE","position":[0.37083333333333335,0.36018518518518516,0.6291666666666667,0.6018518518518519],"className":"#32770","winName":"删除文件","type":"software","timestamp":1748482603.8602183,"id":84,"tag":78}],"path":[{"type":"mouseEvent","timestamp":1748482589.9881423,"id":80,"x":0.022916666666666665,"y":0.21574074074074073,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"double","cont":"回收站","tag":78},{"type":"mouseEvent","timestamp":1748482595.0033252,"id":82,"x":0.16302083333333334,"y":0.6851851851851852,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"single","cont":"host.txt","tag":78},{"type":"mouseEvent","timestamp":1748482603.8602183,"id":85,"x":0.5463541666666667,"y":0.5685185185185185,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"single","cont":"是","tag":78},{"type":"mouseEvent","timestamp":1748482607.4602377,"id":87,"x":0.9875,"y":0.012962962962962963,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"single","cont":"关闭","tag":78},{"type":"mouseEvent","timestamp":1748482610.700112,"id":88,"x":0.025,"y":0.1287037037037037,"scrollNum":0.0,"button":"Button.left","action":"released","clickType":"double","cont":"阿里邮箱","tag":78}]}]
                     */
                    JSONArray pathsJsonArray = data.getJSONArray("paths");

                    // 遍历 pathsJsonArray
                    for (int j = 0; j < pathsJsonArray.size(); j++) {
                        JSONObject pathsElement = pathsJsonArray.getJSONObject(j);

                        JSONArray softwareJsonArray = pathsElement.getJSONArray("software");
                        JSONObject softwareJsonObject = (JSONObject) softwareJsonArray.get(0);

                        //如果没有软件名的直接过滤掉
                        if (!softwareJsonObject.containsKey("winName")){
                            continue;
                        }

                        // 创建根节点
                        Map<String, Object> rootNode = new HashMap<>();
                        rootNode.put("id", softwareJsonObject.getInteger("id"));
                        rootNode.put("pid", 0); // 根节点的父ID为0
                        rootNode.put("label", softwareJsonObject.getString("winName"));
                        //坐标位置:"position":[-0.004166666666666667,-0.007407407407407408,1.0041666666666667,0.9703703703703703]
                        rootNode.put("position", softwareJsonObject.getString("position"));
                        rootNode.put("children", new ArrayList<>());

                        // 获取软件操作步骤（子节点）
                        JSONArray softwareStepJsonArray = pathsElement.getJSONArray("path");
                        // 创建子节点并添加到根节点的 children 列表中
                        List<Map<String, Object>> childrenList = new ArrayList<>();
                        for (int k = 0; k < softwareStepJsonArray.size(); k++) {
                            JSONObject stepJsonObject = softwareStepJsonArray.getJSONObject(k);
                            Map<String, Object> childNode = new HashMap<>();
                            childNode.put("id", stepJsonObject.getInteger("id"));
                            childNode.put("pid", stepJsonObject.get("id")); // 子节点的父ID为软件的ID
                            childNode.put("label", stepJsonObject.getString("cont"));
                            childNode.put("type", stepJsonObject.get("type"));
                            childNode.put("x", stepJsonObject.get("x"));
                            childNode.put("y", stepJsonObject.get("y"));
                            childNode.put("scrollNum", stepJsonObject.get("scrollNum"));
                            childNode.put("button", stepJsonObject.get("button"));
                            childNode.put("action", stepJsonObject.get("action"));
                            childNode.put("clickType", stepJsonObject.get("clickType"));
                            //键盘输入内容,不是标记的参数
                            if (StrUtil.isNotEmpty(stepJsonObject.getString("keyEvent_input"))){
                                childNode.put("keyEvent_input", stepJsonObject.get("keyEvent_input"));
                            }
                            childNode.put("timestamp", stepJsonObject.get("timestamp"));
                            childrenList.add(childNode);
                        }

                        rootNode.put("children", childrenList);
                        treeList.add(rootNode);
                    }
                }

                /**
                 * 前端要的功能树结构如下
                 * [{"children":[{"button":"Button.left","x":0.0921875,"y":0.10185185185185185,"action":"released","pid":6,"id":6,"label":"写邮件","type":"mouseEvent","clickType":"single","scrollNum":0.0,"timestamp":1748420544.196681},{"button":"Button.left","x":0.0921875,"y":0.17962962962962965,"action":"released","pid":33,"id":33,"label":"收件人输入框","type":"mouseEvent","clickType":"single","scrollNum":0.0,"timestamp":1748420560.1814533},{"button":"Button.left","x":0.10104166666666667,"y":0.4111111111111111,"action":"released","pid":50,"id":50,"label":"内容输入框","type":"mouseEvent","clickType":"single","scrollNum":0.0,"timestamp":1748420569.6604572},{"button":"Button.left","x":0.10104166666666667,"y":0.4111111111111111,"action":"released","pid":59,"id":59,"label":"发送按钮","type":"mouseEvent","clickType":"single","scrollNum":0.0,"timestamp":1748420572.436713}],"pid":0,"id":1,"label":"阿里邮箱","position":"[-0.004166666666666667,-0.007407407407407408,1.0041666666666667,0.9703703703703703]"}]
                 */
                String functionTree = JSON.toJSONString(treeList);

                // TODO 入时序库
                try {
                    tsdbPersistence.saveFunctionTree(FunctionTreeDto.builder()
                            .entityCode(ThreadLocalUtil.getEntityCode())
                            .logResult(responseStr)
                            .treeJson(functionTree)
                            .millis(System.currentTimeMillis()).build());
                } catch (Exception e) {
                    log.error("The entity[entityCode={}] failed to save time series data.",
                            ThreadLocalUtil.getEntityCode());
                }
            }
        } catch (Exception e) {
            log.error("generateFunctionTree entityCode={},logPath={} error={}", entityCode, logPath, e);
        }

        return true;
    }

    /**
     * 查询功能树
     * @param entityCode
     * @return
     */
    @KLServiceDefinition(code = "getFunctionTree", name = "查询功能树", description = "查询功能树")
    @KLServiceResult(code = "result", name = "功能树", description = "功能树", dataType = "JSON")
    public JSONObject getFunctionTree(
            @KLServiceParameter(code = "entityCode", name = "会话id", description = "会话id", dataType = "STRING", extraInfos = {"isRequired:true"}) String entityCode) {
        //TODO 从时序库中根据实体code查询功能树
        JSONObject jsonObject = new JSONObject();
        // TODO 入时序库
        try {
            FunctionTreeDto functionTreeDto = tsdbPersistence.getFunctionTree(entityCode);
        } catch (Exception e) {
            log.error("The entity[entityCode={}] failed to save time series data.",
                    ThreadLocalUtil.getEntityCode());
        }
        return jsonObject;
    }

    /**
     * 调用MagicAgent服务的入口方法,包含:开始录制、暂停录制、设置参数、恢复录制、停止录制
     * @param method
     * @param jsonParam
     * @return
     */
    @KLServiceDefinition(code = "invokeMagicDesk", name = "调用MagicDesk服务的入口方法", description = "调用MagicDesk服务的入口方法,包含:开始录制、暂停录制、设置参数、恢复录制、停止录制")
    @KLServiceResult(code = "result", name = "", description = "true", dataType = "APIResponse")
    public APIResponse<org.json.JSONObject> invokeMagicDesk(
            @KLServiceParameter(code = "method", name = "method", dataType = "STRING", extraInfos = {"isRequired: true"}) String method,
            @KLServiceParameter(code = "jsonParam", name = "jsonParam", dataType = "JSON", extraInfos = {"isRequired:false"},
                    description = "{\"action\":\"key\",\"name\":\"输入SQL\",\"par\":\"input\",\"val\":\"SELECT * from m_dict\",\"dsc\":\"输入要执行的SQL\",\"timestamp\":\"2025-03-29T02:11:05.407Z\"}")
            org.json.JSONObject jsonParam) {
        log.info("Software.invokeMagicDesk的请求参数为:method={},jsonParam={}", method, jsonParam);
        APIResponse<org.json.JSONObject> jsonObjectAPIResponse = magicAgentUserToolsService.invokeMagicDesk(method, jsonParam);
        return jsonObjectAPIResponse;
    }

}
