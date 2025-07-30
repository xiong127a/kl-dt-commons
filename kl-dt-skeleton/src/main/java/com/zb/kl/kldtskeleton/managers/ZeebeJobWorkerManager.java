package com.zb.kl.kldtskeleton.managers;

import io.camunda.zeebe.client.ZeebeClient;
import io.camunda.zeebe.client.api.response.Topology;
import io.camunda.zeebe.client.api.worker.JobHandler;
import io.camunda.zeebe.client.api.worker.JobWorker;
import io.camunda.zeebe.spring.client.annotation.value.ZeebeWorkerValue;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.DisposableBean;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @Author: wyt
 * @CreateTime: 2025-07-22  10:01
 * @Description: TODO
 */
@Slf4j
@Component
@Scope("singleton")
public class ZeebeJobWorkerManager implements DisposableBean {

    private static final Map<String, JobWorker> jobWorkerCollection = new ConcurrentHashMap<>();

    /**
     * 添加任务处理者
     * @param zeebeClient zeebeClient
     * @param jobType jobType
     * @param jobHandler jobHandler
     */
    public void addJobWorker(ZeebeClient zeebeClient, String jobType, JobHandler jobHandler){
        // 用于定义任务工作者的基本配置参数。
        ZeebeWorkerValue workerValue = new ZeebeWorkerValue();
        // Camunda 流程引擎会根据 BPMN 文件中定义的 Service Task 的 type 属性来匹配相应的任务工作者。只有当 Service Task 的 type 与任务工作者的 type 相同时，
        // Camunda 才会将该任务分配给这个工作者处理。
        workerValue.setType(jobType);
        // 为任务工作者指定一个业务上可识别的名称，方便管理和调试
        workerValue.setName(jobType);
        workerValue.setTimeout(Duration.ofMinutes(5));
        // 设置该任务工作者最大同时处理的任务数为 3。控制并发度，防止系统过载，适用于资源有限或需要限制吞吐量的场景。
        workerValue.setMaxJobsActive(16);
        workerValue.setEnabled(true);

//        try{
//            Topology topology = zeebeClient.newTopologyRequest().send().join();
//            if (!topology.getBrokers().isEmpty()) {
//                System.out.println(jobType + " Broker 已就绪: " + topology.getBrokers());
//            }
//        }catch (Exception e){
//            System.err.println(jobType + " 检查连接失败: " + e.getMessage());
//        }

//        if(jobWorkerCollection.get(jobType) != null){
//            jobWorkerCollection.get(jobType).close();
//        }

        jobWorkerCollection.put(jobType, zeebeClient.newWorker()
                .jobType(workerValue.getType())
                .handler(jobHandler)
                .name(workerValue.getName())
                .timeout(workerValue.getTimeout())
                .maxJobsActive(workerValue.getMaxJobsActive())
                .pollInterval(Duration.ofMillis(500))
                // 低频任务（<100/秒）, 高频任务（>1000/秒）
                .streamEnabled(false)
                // 调用 .open() 方法后，该 JobWorker 会向 Zeebe 服务端注册，表明自己可以处理指定类型的 Job
                .open());
        log.info("{} JobWorker 注册 zeebeClient", jobType);
    }

    public JobWorker getJobWorker(String jobType) {
        return jobWorkerCollection.get(jobType);
    }

    public void destroy(String jobType) {
        JobWorker jobWorker = jobWorkerCollection.get(jobType);
        if (null != jobWorker) {
            try (jobWorker) {
                log.info("{} JobWorker 关闭", jobType);
            } catch (Exception e) {
                log.error("关闭 JobWorker 异常.", e);
            } finally {
                jobWorkerCollection.remove(jobType);
            }
        }
    }

    /**
     * 销毁所有 JobWorker
     */
    @Override
    public void destroy() {
        for (Map.Entry<String, JobWorker> entry : jobWorkerCollection.entrySet()) {
            JobWorker jobWorker = entry.getValue();
            if (jobWorker != null) {
                try (JobWorker ignored = jobWorker) {
                    log.info("{} JobWorker 关闭", entry.getKey());
                } catch (Exception e) {
                    log.error("关闭 JobWorker 异常.", e);
                }
            }
        }
        jobWorkerCollection.clear();
    }
}
