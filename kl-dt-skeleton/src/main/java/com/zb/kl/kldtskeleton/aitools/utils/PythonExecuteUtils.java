package com.zb.kl.kldtskeleton.aitools.utils;

import com.alibaba.fastjson.JSON;
import com.zb.kl.kldtcommons.utils.response.Response;
import org.python.util.PythonInterpreter;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * Python代码执行工具，只支持python2.7语法
 */
public class PythonExecuteUtils {

    //超时时间s
    private static final int DEFAULT_TIMEOUT = 5;

    public static Response execute(String code) {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Future<Response> future = executor.submit(() -> {
            try {
                PythonInterpreter pyInterp = new PythonInterpreter();
                //执行python代码
                pyInterp.exec(code);
                return Response.success("执行成功");
            } catch (Exception e) {
                return Response.failure("执行失败" + e.toString());
            }
        });

        try {
            Response response = future.get(DEFAULT_TIMEOUT, TimeUnit.SECONDS);
            return response;
        } catch (Exception e) {
            return Response.failure("执行失败"+ e.toString());
        } finally {
            executor.shutdownNow();
        }
    }

    public static void main(String[] args) {
        Response result = execute("print('Hello World')");
        System.out.println(JSON.toJSON(result));

        //Response result2 = execute("name='zs'\nprint(f'my name is {name}')");
        //Response result2 = execute("name='zs' print('my name is {}'.format(name))");
        Response result2 = execute("name='zs' \nprint('my name is {}'.format(name))");

        System.out.println(result2);

        /*try(PythonInterpreter pyInterp = new PythonInterpreter()) {
            //执行python代码
            pyInterp.exec("print('Hello Python World!')");
            //执行一个 Python 脚本文件，从当前项目根路径开始
            pyInterp.execfile("test.py");
        }*/

    }
}