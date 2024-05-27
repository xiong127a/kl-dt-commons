package com.zb.kl.vvl;

import com.zb.kl.kldtcommons.handlers.DroolsServiceHandler;
import com.zb.kl.kldtcommons.handlers.IServiceHandler;
import org.junit.Test;

/**
 * .
 *
 * @author qianyue
 * @since 2024-02-27
 */
public class DroolsTest {

    /**
     * 规则执行器测试
     */
    @Test
    public void testDrools(){
        try {
            //IServiceHandler handler = DroolsServiceHandler.class.newInstance();
            IServiceHandler handler = DroolsServiceHandler.class.getDeclaredConstructor().newInstance();

            handler.processService(null, null);
        } catch (Exception e) {
            System.out.println();
        }
    }


}
