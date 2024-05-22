package com.zb.kl.kldtcommons.handlers;

import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSON;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zb.kl.kldtcommons.entity.dto.RuleObject;
import com.zb.kl.kldtcommons.entity.dto.RuleResult;
import com.zb.kl.kldtcommons.service.IServiceProvider;
import com.zb.kl.kldtcommons.types.DataSet;
import com.zb.kl.kldtcommons.types.collections.KVCollection;
import org.kie.api.definition.KiePackage;
import org.kie.api.definition.type.FactType;
import org.kie.api.runtime.KieContainer;
import org.kie.api.runtime.KieSession;
import org.kie.internal.utils.KieHelper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import static org.kie.api.io.ResourceType.DRL;


/**
 *  Drools 规则处理器
 *
 */
@Component
public class DroolsServiceHandler extends AbstractServiceHandler {
    private static final Logger LOG = LoggerFactory.getLogger(DroolsServiceHandler.class);

    private String droolsContent;

    private String serviceImplName;

    @Resource
    private ApplicationContext applicationContext;
    @Resource
    private ObjectMapper objectMapper;

    @Override
    protected void initializeHandler() {
        /**
         * drools内容，从extraInfos中的code中取
         */
        this.droolsContent = (String) getServiceImpl().getExtraInfos().get("code");

        //TODO 测试
        if (ObjectUtil.isEmpty(droolsContent)){
            droolsContent = "package rules\n" +
                    "\n" +
                    "import java.util.Map\n" +
                    "import java.util.Date\n" +
                    "import org.slf4j.Logger\n" +
                    "import org.slf4j.LoggerFactory\n" +
                    "import com.zb.kl.kldtcommons.entity.dto.RuleObject\n" +
                    "import com.zb.kl.kldtcommons.entity.dto.RuleResult\n" +
                    "import com.zb.kl.kldtcommons.utils.DroolsUtil\n" +
                    "\n" +
                    "declare Param\n" +
                    "    param1: String \n" +
                    "\tparam2: String\n" +
                    "\t\n" +
                    "end\n" +
                    "\n" +
                    "rule rule_name\n" +
                    "    when\n" +
                    "        p: Map()\n" +
                    "        obj: RuleObject()\n" +
                    "        param: Param(obj.params(\"param1\")  == \"111\" && obj.params(\"param2\")  == \"222\")\n" +
                    "        log: Logger()\n" +
                    "        r: RuleResult()\n" +
                    "    then\n" +
                    "        p.clear();\n" +
                    "        p.put(\"code\",\"SUCCESS\");\n" +
                    "\t\tp.put(\"msg\", \"成功\");\n" +
                    "        r.setData(p);\n" +
                    "end";
        }

        this.serviceImplName = getServiceImpl().getName();

    }

    /**
     * 处理逻辑
     * @param serviceProvider
     * @param params
     * @return
     * @throws Exception
     */
    @Override
    protected DataSet internalProcessService(IServiceProvider serviceProvider, KVCollection params) throws Exception {
        /*droolsContent = "package rules\n" +
                "\n" +
                "import java.util.Map\n" +
                "import java.util.Date\n" +
                "import org.slf4j.Logger\n" +
                "import org.slf4j.LoggerFactory\n" +
                "import com.zb.kl.kldtcommons.entity.dto.RuleObject\n" +
                "import com.zb.kl.kldtcommons.entity.dto.RuleResult\n" +
                "import com.zb.kl.kldtcommons.utils.DroolsUtil\n" +
                "\n" +
                "declare Param\n" +
                "    param1: String \n" +
                "\tparam2: String\n" +
                "\t\n" +
                "end\n" +
                "\n" +
                "rule rule_name\n" +
                "    when\n" +
                "        p: Map()\n" +
                "        obj: RuleObject()\n" +
                "        param: Param(obj.params(\"param1\")  == \"111\" && obj.params(\"param2\")  == \"222\")\n" +
                //"        param: Param(param1 == \"111\" && param2 == \"222\")\n" +
                "        log: Logger()\n" +
                "        r: RuleResult()\n" +
                "    then\n" +
                "        p.clear();\n" +
                "        p.put(\"code\",\"SUCCESS\");\n" +
                "\t\tp.put(\"msg\", \"成功\");\n" +
                "        r.setData(p);\n" +
                "end";*/

        try {

            /*if (null == serviceProvider) {
                return null;
                LOG.info("无serviceProvider");
            }*/

            /* execute drools*/
            //将入参中的空串替换成null
            Map<String, Object> paramMap = new HashMap<>();
            //TODO 获取当前孪生体及关联孪生体中属性值
            for (Map.Entry<String, Object> entry : paramMap.entrySet()) {
                if (ObjectUtil.isEmpty(entry.getValue())) {
                    paramMap.replace(entry.getKey(), null);
                }
            }
            // TODO 测试数据
            paramMap.put("weiqifeihangban_CTOT", null);
            paramMap.put("static_last_flight_plan_offTime", null);
            paramMap.put("weiqifeihangban_ETOT_SOBT", "20230522180030");

            //规则执行参数,com.drools.actuator.model.dto.RuleObject
            RuleObject ruleObject = new RuleObject(paramMap);
            Map<String, Object> resMap = new HashMap<>();
            //规则执行结果,注意RuleResult包路径,Drools中用的是com.drools.actuator.model.dto.RuleResult
            RuleResult ruleResult = new RuleResult();
            //生成drools会话
            KieContainer kieContainer = new KieHelper().addContent(droolsContent, DRL).getKieContainer();
            KieSession kieSession = kieContainer.newKieSession();
            try {
                //设置日志和spring容器
                kieSession.insert(LOG);

                //kieSession.insert(applicationContext);
                //根据参数生成动态fact对象
                generateDynamicParam(kieSession, ruleObject);
                //入参
                kieSession.insert(ruleObject);
                kieSession.insert(resMap);//存放出参
                //出参
                kieSession.insert(ruleResult);
                kieSession.fireAllRules();
            } catch(Exception e) {
                LOG.error("规则执行异常,原因={}", e);
            } finally {
                //关闭链接
                kieSession.dispose();
            }
            LOG.info("规则执行结果={}", JSON.toJSON(ruleResult.getData()));
            //规则执行结果为空时直接返回
            if (ruleResult.getData() == null){
                return null;
            }
            // TODO 规则执行出结果时对其属性赋值

        } catch (Exception e) {
            LOG.error("drools执行异常,e={}", e);
            //throw e;
        }
        return null;
    }

    /**
     * 生成动态参数
     *
     * @param session
     * @param ruleObject
     */
    private void generateDynamicParam(KieSession session, RuleObject ruleObject) {

        Collection<KiePackage> packages = session.getKieBase().getKiePackages();
        KiePackage kiePackage = packages.stream().filter(p -> !p.getRules().isEmpty()).findFirst().orElse(null);

        if (kiePackage == null) {
            return;
        }

        Collection<FactType> factTypes = kiePackage.getFactTypes();
        for (FactType factType : factTypes) {
            Object value = JSON.parseObject(JSON.toJSONString(ruleObject.paramMap), factType.getFactClass());
            session.insert(value);
        }
    }

}