package com.vandenheste.klikr.update;

import android.content.Context;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.etek.bluetoothlib.util.KLog;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;

/* JADX INFO: loaded from: classes.dex */
public class FileVersionManager {
    private Context ctx;
    private final String fileName = "version.json";
    public String path;

    public FileVersionManager(Context ctx) {
        this.ctx = ctx;
        this.path = ctx.getFilesDir().getPath() + "/version.json";
    }

    public void checkFileAvailable() {
        File file = new File(this.path);
        try {
            if (!file.getParentFile().exists()) {
                file.getParentFile().mkdirs();
            }
            if (!file.exists()) {
                file.createNewFile();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public JSONObject getVersions() {
        JSONObject object = null;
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
                    object = JSON.parseObject(sb.toString());
                    KLog.d("firmversion = " + object.toString());
                    return object;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            return object;
        }
    }

    public void writeToFile(JSONObject object) {
        try {
            String content = JSON.toJSONString(object);
            FileOutputStream fos = new FileOutputStream(this.path);
            fos.write(content.getBytes("UTF-8"));
            fos.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
