package com.zb.kl.kldtmetadata.a2a.domain;

/**
 * 
 * @date 2025/4/30 16:06
 * @desc all support methods
 */
public class Method {
    public static String TASKS_GET = "tasks/get";
    public static String MESSAGE_SEND = "message/send";
    public static String TASKS_CANCEL = "tasks/cancel";
    public static String MESSAGE_STREAM = "message/stream";
    public static String TASKS_RESUBSCRIBE = "tasks/resubscribe";
    public static String TASKS_PUSHNOTIFICATION_SET = "tasks/pushNotification/set";
    public static String TASKS_PUSHNOTIFICATION_GET = "tasks/pushNotification/get";

    public static boolean isSse(String method) {
        return Method.MESSAGE_STREAM.equalsIgnoreCase(method) || Method.TASKS_RESUBSCRIBE.equalsIgnoreCase(method);
    }
}
