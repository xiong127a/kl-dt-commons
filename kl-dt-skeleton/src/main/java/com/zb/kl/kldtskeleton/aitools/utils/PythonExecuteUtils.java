package com.zb.kl.kldtskeleton.aitools.utils;

import org.json.JSONObject;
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

    public static JSONObject execute(String code) {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Future<JSONObject> future = executor.submit(() -> {
            JSONObject jsonObject = new JSONObject();
            try {
                PythonInterpreter pyInterp = new PythonInterpreter();
                //执行python代码
                pyInterp.exec(code);
                jsonObject.put("code",100000);
                jsonObject.put("message","执行成功");
                return jsonObject;
            } catch (Exception e) {
                jsonObject.put("code",200500);
                jsonObject.put("message","执行失败");
                return jsonObject;
            }
        });

        try {
            JSONObject response = future.get(DEFAULT_TIMEOUT, TimeUnit.SECONDS);
            return response;
        } catch (Exception e) {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("code",200500);
            jsonObject.put("message","执行失败");
            return jsonObject;
        } finally {
            executor.shutdownNow();
        }
    }

    public static void main(String[] args) {
        JSONObject result = execute("print('Hello World')");
        System.out.println(result.toString());

        //Response result2 = execute("name='zs'\nprint(f'my name is {name}')");
        //Response result2 = execute("name='zs' print('my name is {}'.format(name))");
        JSONObject result2 = execute("name='zs' \nprint('my name is {}'.format(name))");

        System.out.println(result2);

        /*try(PythonInterpreter pyInterp = new PythonInterpreter()) {
            //执行python代码
            pyInterp.exec("print('Hello Python World!')");
            //执行一个 Python 脚本文件，从当前项目根路径开始
            pyInterp.execfile("test.py");
        }*/

    }
}