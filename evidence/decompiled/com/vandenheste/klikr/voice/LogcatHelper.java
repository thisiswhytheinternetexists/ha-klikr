package com.vandenheste.klikr.voice;

import android.content.Context;
import android.os.Environment;
import com.etek.bluetoothlib.util.KLog;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;

/* JADX INFO: loaded from: classes.dex */
public class LogcatHelper {
    private Context ctx;
    private final String fileName = "version.txt";
    public String path = Environment.getExternalStorageDirectory().getPath() + "/test/version.txt";

    public LogcatHelper(Context ctx) {
        this.ctx = ctx;
        KLog.d("path = " + this.path);
    }

    public void checkFileAvailable() {
        File file = new File(this.path);
        try {
            if (!file.getParentFile().exists()) {
                file.getParentFile().mkdirs();
                if (!file.exists()) {
                    file.createNewFile();
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public String getInfo() {
        try {
            InputStreamReader read = new InputStreamReader(new FileInputStream(this.path), "UTF-8");
            BufferedReader bufferedReader = new BufferedReader(read);
            StringBuffer sb = new StringBuffer();
            while (true) {
                String lineTxt = bufferedReader.readLine();
                if (lineTxt != null) {
                    sb.append(lineTxt);
                } else {
                    read.close();
                    return sb.toString();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public void writeToFile(String info) {
        try {
            FileOutputStream fos = new FileOutputStream(this.path);
            fos.write(info.getBytes("UTF-8"));
            fos.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
