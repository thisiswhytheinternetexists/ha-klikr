package com.etek.bluetoothlib.util;

import android.text.TextUtils;
import android.util.Log;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class KLog {
    private static final int A = 6;
    private static final int D = 2;
    private static final String DEFAULT_MESSAGE = "execute";
    private static final int E = 5;
    private static final int I = 3;
    private static final int JSON = 7;
    private static final int JSON_INDENT = 4;
    private static final int V = 1;
    private static final int W = 4;
    private static boolean IS_SHOW_LOG = true;
    private static final String LINE_SEPARATOR = System.getProperty("line.separator");

    public static void init(boolean isShowLog) {
        IS_SHOW_LOG = isShowLog;
    }

    public static void v() {
        printLog(1, null, DEFAULT_MESSAGE);
    }

    public static void v(String msg) {
        printLog(1, null, msg);
    }

    public static void v(String tag, String msg) {
        printLog(1, tag, msg);
    }

    public static void d() {
        printLog(2, null, DEFAULT_MESSAGE);
    }

    public static void d(String msg) {
        printLog(2, null, msg);
    }

    public static void d(String tag, String msg) {
        printLog(2, tag, msg);
    }

    public static void i() {
        printLog(3, null, DEFAULT_MESSAGE);
    }

    public static void i(String msg) {
        printLog(3, null, msg);
    }

    public static void i(String tag, String msg) {
        printLog(3, tag, msg);
    }

    public static void w() {
        printLog(4, null, DEFAULT_MESSAGE);
    }

    public static void w(String msg) {
        printLog(4, null, msg);
    }

    public static void w(String tag, String msg) {
        printLog(4, tag, msg);
    }

    public static void e() {
        printLog(5, null, DEFAULT_MESSAGE);
    }

    public static void e(String msg) {
        printLog(5, null, msg);
    }

    public static void e(String tag, String msg) {
        printLog(5, tag, msg);
    }

    public static void a() {
        printLog(6, null, DEFAULT_MESSAGE);
    }

    public static void a(String msg) {
        printLog(6, null, msg);
    }

    public static void a(String tag, String msg) {
        printLog(6, tag, msg);
    }

    public static void json(String jsonFormat) {
        printLog(7, null, jsonFormat);
    }

    public static void json(String tag, String jsonFormat) {
        printLog(7, tag, jsonFormat);
    }

    private static void printLog(int type, String tagStr, String msg) {
        String msg2 = msg.replaceAll("\r\n", "\n");
        if (IS_SHOW_LOG) {
            StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
            String className = stackTrace[4].getFileName();
            String methodName = stackTrace[4].getMethodName();
            int lineNumber = stackTrace[4].getLineNumber();
            String tag = tagStr == null ? className : tagStr;
            String methodName2 = methodName.substring(0, 1).toUpperCase() + methodName.substring(1);
            StringBuilder stringBuilder = new StringBuilder();
            stringBuilder.append("[ (").append(className).append(":").append(lineNumber).append(")#").append(methodName2).append(" ] ");
            if (msg2 != null && type != 7) {
                stringBuilder.append(msg2);
            }
            String logStr = stringBuilder.toString();
            switch (type) {
                case 1:
                    Log.v(tag, logStr);
                    break;
                case 2:
                    Log.d(tag, logStr);
                    break;
                case 3:
                    Log.i(tag, logStr);
                    break;
                case 4:
                    Log.w(tag, logStr);
                    break;
                case 5:
                    Log.e(tag, logStr);
                    break;
                case 6:
                    Log.wtf(tag, logStr);
                    break;
                case 7:
                    if (TextUtils.isEmpty(msg2)) {
                        Log.d(tag, "Empty or Null json content");
                    } else {
                        String message = null;
                        try {
                            if (msg2.startsWith("{")) {
                                JSONObject jsonObject = new JSONObject(msg2);
                                message = jsonObject.toString(4);
                            } else if (msg2.startsWith("[")) {
                                JSONArray jsonArray = new JSONArray(msg2);
                                message = jsonArray.toString(4);
                            }
                            printLine(tag, true);
                            String[] lines = (logStr + LINE_SEPARATOR + message).split(LINE_SEPARATOR);
                            StringBuilder jsonContent = new StringBuilder();
                            for (String line : lines) {
                                jsonContent.append("║ ").append(line).append(LINE_SEPARATOR);
                            }
                            Log.d(tag, jsonContent.toString());
                            printLine(tag, false);
                        } catch (JSONException e) {
                            e(tag, e.getCause().getMessage() + "\n" + msg2);
                            return;
                        }
                    }
                    break;
            }
        }
    }

    private static void printLine(String tag, boolean isTop) {
        if (isTop) {
            Log.d(tag, "╔═══════════════════════════════════════════════════════════════════════════════════════");
        } else {
            Log.d(tag, "╚═══════════════════════════════════════════════════════════════════════════════════════");
        }
    }
}
