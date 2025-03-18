package com.zb.kl.kldtskeleton.skeleton;

import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceDefinition;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceParameter;
import com.zb.kl.kldtmetadata.metadata.annotations.KLServiceResult;
import com.zb.kl.kldtskeleton.entity.AgentState;
import lombok.extern.slf4j.Slf4j;
import reactor.core.publisher.Flux;

/**
 * @date 2025/3/18 10:35
 * @author chenghuikang
 * @version 1.0
 * @description
 **/

@Slf4j
public class AIAgent extends DigitalTwin {

    private String systemPrompt;
    private String nextStepPrompt;


    private boolean think() {
        return false;
    }

    private String act() {
        // 根据记忆判断规划迭代是否生成了工具调用信息


        return null;
    }

    private boolean isStuck() {
        return false;
    }

    @KLServiceDefinition(code = "executeTask", name = "回复用户提问", description = "回复用户提问")
    @KLServiceResult(code = "result", name = "任务执行结果", description = "任务执行结果", dataType = "STREAM")
    public Flux<String> executeTask(@KLServiceParameter(code = "task", name = "用户问题", description = "用户问题", dataType = "STRING", extraInfos = {"isRequired:true"}) String task) {
        log.info("执行任务:{}", task);

        try {
//            if (AgentState.IDLE.getCode().equals(getStatus())){
//                return Flux.just("智能体状态非空闲，请稍后再试");
//            }

            // 将用户提问保存至记忆（user）

            Integer currentStep = 0;

            AgentState currentState = AgentState.RUNNING;
            while (currentStep < 20 && currentState != AgentState.FINISHED){

                currentStep++;

                if (think()){
                    act();
                }

            }

        } catch (Exception e) {
            log.error("执行任务失败:{}", e.getMessage());
        }


        return null;
    }


}
