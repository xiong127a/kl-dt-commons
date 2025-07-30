package com.zb.kl.kldtskeleton.managers;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.zb.kl.kldtcommons.entity.ZeebeServiceTaskResult;
import com.zb.kl.kldtcommons.utils.response.Response;
import com.zb.kl.kldtskeleton.mapper.ZeebeServiceTaskResultMapper;
import com.zb.kl.kldtskeleton.utils.IgniteCacheAble;
import io.camunda.zeebe.client.api.response.ActivatedJob;
import io.camunda.zeebe.client.api.worker.JobClient;
import io.camunda.zeebe.client.api.worker.JobHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * @Author: wyt
 * @CreateTime: 2025-07-17  14:26
 * @Description: TODO
 */
@Slf4j
@Component
public class ServiceTaskWorker extends AbstractServiceTaskWorker implements JobHandler {

    private final ZeebeServiceTaskResultMapper zeebeServiceTaskResultMapper;
    public ServiceTaskWorker(IgniteCacheAble igniteCacheAble, ZeebeServiceTaskResultMapper zeebeServiceTaskResultMapper){
        super(igniteCacheAble);
        this.zeebeServiceTaskResultMapper = zeebeServiceTaskResultMapper;
    }

    @Override
    public void handle(JobClient client, ActivatedJob job) {
        // camunda modeler -> Headers
        Map<String, String> headers = job.getCustomHeaders();
        // camunda modeler -> Inputs
        Map<String, Object> variables = job.getVariablesAsMap();

        System.out.println("headers: " + headers);
        System.out.println("variables: " + variables);
        if(headers == null || headers.isEmpty()){
            client.newFailCommand(job.getKey())
                    .retries(0)
                    .errorMessage("headers is null")
                    .send();
            return;
        }

        String abilityCode = headers.get("abilityCode");
        String entityCode = headers.get("entityCode");
        String serviceCode = headers.get("serviceCode");
        String twinCode = headers.get("twinCode");
        if(StrUtil.isEmpty(abilityCode) || StrUtil.isEmpty(entityCode) || StrUtil.isEmpty(serviceCode) || StrUtil.isEmpty(twinCode)){
            client.newFailCommand(job.getKey())
                    .retries(0)
                    .errorMessage("abilityCode or entityCode or serviceCode or twinCode is null")
                    .send();
            return;
        }
        if(variables == null){
            variables = new HashMap<>();
        }
        variables.put("abilityCode", abilityCode);
        variables.put("entityCode", entityCode);

        // 获取上一个节点的任务结果
        Object preNodeId = variables.get("preNodeId");
        if(preNodeId != null){
            System.out.println("============上一个节点preNodeId【"+ preNodeId +"】=============");
            ZeebeServiceTaskResult taskResult = zeebeServiceTaskResultMapper.selectById(preNodeId.toString());
            variables.put("taskResult", taskResult.getTaskResult());
        }

        try{
            String currNodeId = IdUtil.getSnowflakeNextId()+"";
            Object result = invokeDigitalTwinService(headers, variables);
            if(result instanceof Response resultResponse){
                JSONObject jsonObject = JSONUtil.parseObj(result);
                if(resultResponse.getCode() == Response.COMMON_SUCCESS){
                    result = jsonObject.getByPath("data.data[0].result");
                    if(result != null){
                        log.info("abilityCode={},twinCode={},entityCode={},serviceCode={} result is not null", abilityCode, twinCode, entityCode, serviceCode);
                        Map<String, Object> nextVariables = new HashMap<>();
                        // 最后一个节点，将结果传入最后的end节点
                        Object isLast = variables.get("isLast");
                        if(isLast != null && isLast.equals(true)){
                            nextVariables.put("result",  result);
                        }
                        nextVariables.put("preNodeId", currNodeId);
                        // 通知 Zeebe 引擎，当前 Worker 已成功处理该任务，流程可以继续推进到下一个节点
                        client.newCompleteCommand(job.getKey())
                                // 传入 valid 变量
                                .variables(nextVariables)
                                // 异步发送命令到 Zeebe Broker
                                .send()
                                .join(3000L, TimeUnit.MINUTES);
                    }else{
                        log.info("abilityCode={},twinCode={},entityCode={},serviceCode={} result is null", abilityCode, twinCode, entityCode, serviceCode);
                        client.newCompleteCommand(job.getKey()).send().join();
                    }
                }else{
                    log.info("abilityCode={},twinCode={},entityCode={},serviceCode={} Response is error", abilityCode, twinCode, entityCode, serviceCode);
                    client.newFailCommand(job.getKey())
                            .retries(0)
                            .errorMessage(resultResponse.getMessage())
                            .send();
                }
                // 结果入库
                ZeebeServiceTaskResult taskResult = new ZeebeServiceTaskResult();
                taskResult.setId(currNodeId)
                        .setElementId(job.getElementId())
                        .setProcessInstanceKey(job.getProcessInstanceKey()+"")
                        .setHeaders(job.getCustomHeaders().toString())
                        .setVariables(job.getVariables())
                        .setTaskResult(jsonObject.toString())
                        .setCreateTime(new Date());
                zeebeServiceTaskResultMapper.insert(taskResult);
            }else{
                log.info("abilityCode={},twinCode={},entityCode={},serviceCode={} not is Response Object", abilityCode, twinCode, entityCode, serviceCode);
                // 逻辑暂定
                client.newFailCommand(job.getKey())
                        .retries(0)
                        .errorMessage("其他数据类型")
                        .send();
            }
        }catch (Exception e){
            log.error("处理任务异常：{}", e.getMessage());
            client.newFailCommand(job.getKey())
                    .retries(0)
                    .errorMessage(e.getMessage())
                    .send();
        }
    }


}
