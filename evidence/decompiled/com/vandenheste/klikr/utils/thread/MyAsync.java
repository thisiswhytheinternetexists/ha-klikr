package com.vandenheste.klikr.utils.thread;

import android.os.Build;
import com.etek.bluetoothlib.util.KLog;
import com.parse.ParseObject;
import com.parse.ParseUser;
import com.test.crashcatcher.utils.LogCollectorUtility;
import com.vandenheste.klikr.utils.constant.Constant;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.io.Writer;
import rx.Observable;
import rx.Subscriber;
import rx.android.schedulers.AndroidSchedulers;
import rx.functions.Action1;
import rx.schedulers.Schedulers;

/* JADX INFO: loaded from: classes.dex */
public class MyAsync {

    public interface MyTask<T> {
        void background();

        void mainThread();
    }

    public static void start(final MyTask task) {
        Observable.create(new Observable.OnSubscribe<Integer>() { // from class: com.vandenheste.klikr.utils.thread.MyAsync.3
            @Override // rx.functions.Action1
            public void call(Subscriber<? super Integer> subscriber) {
                task.background();
                subscriber.onNext(0);
            }
        }).subscribeOn(Schedulers.io()).observeOn(AndroidSchedulers.mainThread()).subscribe(new Action1<Integer>() { // from class: com.vandenheste.klikr.utils.thread.MyAsync.1
            @Override // rx.functions.Action1
            public void call(Integer integer) {
                task.mainThread();
            }
        }, new Action1<Throwable>() { // from class: com.vandenheste.klikr.utils.thread.MyAsync.2
            @Override // rx.functions.Action1
            public void call(Throwable throwable) {
                KLog.d("Throwable = " + throwable.getMessage());
                MyAsync.uploadError(MyAsync.fomatCrashInfo(throwable));
                task.mainThread();
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static String fomatCrashInfo(Throwable ex) {
        StringBuilder sb = new StringBuilder();
        String logTime = "logTime:" + LogCollectorUtility.getCurrentTime();
        String exception = "exception:" + ex.toString();
        Writer info = new StringWriter();
        PrintWriter printWriter = new PrintWriter(info);
        ex.printStackTrace(printWriter);
        String dump = info.toString();
        String crashMD5 = "crashMD5:" + LogCollectorUtility.getMD5Str(dump);
        String crashDump = "crashDump:{" + dump + "}";
        printWriter.close();
        String OsVer = "OsVer:" + Build.VERSION.RELEASE;
        String vendor = "vendor:" + Build.MANUFACTURER;
        String model = "model:" + Build.MODEL;
        sb.append("&start---").append("\r\n");
        sb.append(logTime).append("\r\n");
        sb.append(OsVer).append("\r\n");
        sb.append(vendor).append("\r\n");
        sb.append(model).append("\r\n");
        sb.append(exception).append("\r\n");
        sb.append(crashMD5).append("\r\n");
        sb.append(crashDump).append("\r\n");
        sb.append("&end---").append("\r\n").append("\r\n").append("\r\n");
        return sb.toString();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void uploadError(String str) {
        ParseObject parseObject = new ParseObject("BugInfo");
        ParseUser currentUser = ParseUser.getCurrentUser();
        if (currentUser != null) {
            parseObject.put("user", currentUser.getEmail());
        } else {
            parseObject.put("user", Constant.APP_VERSION);
        }
        parseObject.put("error", str);
        parseObject.saveEventually();
    }
}
