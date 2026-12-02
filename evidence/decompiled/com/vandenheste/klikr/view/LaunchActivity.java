package com.vandenheste.klikr.view;

import android.content.Intent;
import android.content.res.AssetManager;
import android.text.TextUtils;
import android.util.DisplayMetrics;
import android.util.Log;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.RelativeLayout;
import com.alibaba.fastjson.JSON;
import com.etek.bluetoothlib.util.KLog;
import com.facebook.GraphResponse;
import com.parse.ParseException;
import com.parse.ParseObject;
import com.parse.ParseUser;
import com.parse.SaveCallback;
import com.vandenheste.klikr.R;
import com.vandenheste.klikr.bean.CountryInfo;
import com.vandenheste.klikr.bean.LearningBean;
import com.vandenheste.klikr.db.MyDbUtils;
import com.vandenheste.klikr.utils.BackgroundTools;
import com.vandenheste.klikr.utils.NetworkUtils;
import com.vandenheste.klikr.utils.PreferenceUtils;
import com.vandenheste.klikr.utils.constant.Constant;
import com.vandenheste.klikr.utils.parsetask.HttpUtils;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Locale;
import org.apache.commons.cli.HelpFormatter;

/* JADX INFO: loaded from: classes.dex */
public class LaunchActivity extends BaseActivity2 {
    private RelativeLayout rl_content;

    @Override // com.vandenheste.klikr.view.BaseActivity2
    public void initView() {
        fullWindow();
        setContentView(R.layout.activity_launch);
        this.rl_content = (RelativeLayout) find(R.id.rl_content);
        new Thread(new Runnable() { // from class: com.vandenheste.klikr.view.LaunchActivity.1
            @Override // java.lang.Runnable
            public void run() {
                LaunchActivity.this.initData();
            }
        }).start();
        BackgroundTools.transDark(this.rl_content);
        screenUtils();
        System.out.println("ss = " + getResources().getConfiguration().locale.getCountry());
        String s = Locale.getDefault().toString();
        System.out.println("s = " + s);
    }

    public class Test {
        public String cmd;
        public String icon;
        public int key_code;
        public String name;

        public Test() {
        }

        public void copy(LearningBean temp) {
            this.key_code = temp.key_code;
            this.name = temp.key_name;
            this.cmd = temp.study_cmd;
            this.icon = temp.study_icon;
        }
    }

    private void ccc() {
        final long start = System.currentTimeMillis();
        final ArrayList<ParseObject> objectList = new ArrayList<>();
        String a = "";
        for (int i = 0; i < 100; i++) {
            a = a + "asdfghjkl";
        }
        for (int i2 = 0; i2 < 100; i2++) {
            ParseObject object = new ParseObject("TestObject");
            object.put("foo", i2 + " - " + a);
            objectList.add(object);
        }
        ParseObject.saveAllInBackground(objectList, new SaveCallback() { // from class: com.vandenheste.klikr.view.LaunchActivity.2
            @Override // com.parse.ParseCallback1
            public void done(ParseException e) {
                KLog.d(e + " - done = " + (System.currentTimeMillis() - start));
                for (int i3 = 0; i3 < 100; i3++) {
                    String objectId = ((ParseObject) objectList.get(i3)).getObjectId();
                    KLog.d("objectId = " + objectId);
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void initData() {
        if (!NetworkUtils.isNetworkConnected(this)) {
            getLocalInfo();
        } else {
            getNetworkInfo();
        }
    }

    private void getLocalInfo() {
        String country = Locale.getDefault().getCountry().toLowerCase();
        String displayCountry = Locale.getDefault().getDisplayCountry(Locale.ENGLISH);
        KLog.d("country = " + country);
        KLog.d("displayCountry = " + displayCountry);
        PreferenceUtils.saveCountryName(getApplicationContext(), displayCountry);
        PreferenceUtils.saveCountryCode(getApplicationContext(), country);
        boolean isLogin = PreferenceUtils.getIsLogin(getApplicationContext());
        if (!isLogin) {
            if (country.contains("us")) {
                PreferenceUtils.saveTemperatureUnit(getApplicationContext(), 0);
            } else {
                PreferenceUtils.saveTemperatureUnit(getApplicationContext(), 1);
            }
        }
    }

    private void getNetworkInfo() {
        String result = HttpUtils.sendGet(Constant.COUNTRY_API);
        if (!TextUtils.isEmpty(result)) {
            try {
                CountryInfo info = (CountryInfo) JSON.parseObject(result, CountryInfo.class);
                if (info != null) {
                    if (info.status != null && info.status.equalsIgnoreCase(GraphResponse.SUCCESS_KEY)) {
                        String code = info.countryCode.toLowerCase();
                        PreferenceUtils.saveCountryCode(getApplicationContext(), code);
                        PreferenceUtils.saveCountryName(getApplicationContext(), info.country);
                        KLog.d("country = " + code);
                        KLog.d("displayCountry = " + info.country);
                        boolean isLogin = PreferenceUtils.getIsLogin(getApplicationContext());
                        if (!isLogin) {
                            if (code.contains("us")) {
                                PreferenceUtils.saveTemperatureUnit(getApplicationContext(), 0);
                            } else {
                                PreferenceUtils.saveTemperatureUnit(getApplicationContext(), 1);
                            }
                        }
                    } else {
                        getLocalInfo();
                    }
                }
                return;
            } catch (Exception e) {
                e.printStackTrace();
                return;
            }
        }
        getLocalInfo();
    }

    private void screenUtils() {
        DisplayMetrics metric = new DisplayMetrics();
        getWindowManager().getDefaultDisplay().getMetrics(metric);
        PreferenceUtils.saveScreenInfo(this, metric.heightPixels, metric.widthPixels, metric.density);
        int widthPixels = metric.widthPixels;
        int heightPixels = metric.heightPixels;
        float density = metric.density;
        KLog.d(widthPixels + HelpFormatter.DEFAULT_OPT_PREFIX + heightPixels);
        KLog.d("density = " + density);
    }

    @Override // com.vandenheste.klikr.view.BaseActivity2
    public void initListener() {
        CopyAndLoadDB();
    }

    @Override // com.vandenheste.klikr.view.BaseActivity2
    public void initAdatper() {
        Animation animation = AnimationUtils.loadAnimation(this, R.anim.launch);
        animation.setAnimationListener(new Animation.AnimationListener() { // from class: com.vandenheste.klikr.view.LaunchActivity.3
            @Override // android.view.animation.Animation.AnimationListener
            public void onAnimationStart(Animation arg0) {
            }

            @Override // android.view.animation.Animation.AnimationListener
            public void onAnimationRepeat(Animation arg0) {
            }

            @Override // android.view.animation.Animation.AnimationListener
            public void onAnimationEnd(Animation arg0) {
                String sessionToken = null;
                String emailAddr = PreferenceUtils.getEmailAddr(LaunchActivity.this);
                KLog.d("emailAddr = " + emailAddr);
                if (ParseUser.getCurrentUser() != null) {
                    sessionToken = ParseUser.getCurrentUser().getSessionToken();
                    KLog.d("sessionToken = " + sessionToken);
                }
                if (!TextUtils.isEmpty(sessionToken) || !TextUtils.isEmpty(emailAddr)) {
                    Intent intent = new Intent(LaunchActivity.this, (Class<?>) HomeActivity.class);
                    LaunchActivity.this.startActivity(intent);
                    LaunchActivity.this.finish();
                } else {
                    Intent intent2 = new Intent(LaunchActivity.this, (Class<?>) MainActivity.class);
                    LaunchActivity.this.startActivity(intent2);
                    LaunchActivity.this.finish();
                }
            }
        });
        this.rl_content.startAnimation(animation);
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View arg0) {
    }

    @Override // com.vandenheste.klikr.view.BaseActivity2
    public void initPresenter() {
    }

    @Override // com.vandenheste.klikr.view.BaseActivity2
    public void initActionBar() {
    }

    private void copyAssets() {
        AssetManager assetManager = getAssets();
        try {
            InputStream in = assetManager.open("klikr.mp4");
            File fold = getDatabasePath("remote");
            if (!fold.exists()) {
                fold.mkdirs();
            }
            File outFile = new File(getDatabasePath("remote"), "klikr.mp4");
            if (outFile.exists()) {
                long length = outFile.length();
                Log.d("System.out", "outFile = " + length);
                return;
            }
            OutputStream out = new FileOutputStream(outFile);
            try {
                copyFile(in, out);
                in.close();
                out.flush();
                out.close();
            } catch (IOException e) {
                e = e;
                Log.e("tag", "Failed to copy asset file: klikr.mp4", e);
            }
        } catch (IOException e2) {
            e = e2;
        }
    }

    private void CopyAndLoadDB() {
        AssetManager assetManager = getAssets();
        try {
            File dir = new File("data/data/" + getPackageName() + "/databases");
            if (!dir.exists() || !dir.isDirectory()) {
                dir.mkdir();
            }
            File file = new File(dir, "remote.db");
            if (!file.exists()) {
                InputStream is = assetManager.open("klikr.mp4");
                FileOutputStream fos = new FileOutputStream(file);
                byte[] buffer = new byte[1024];
                while (true) {
                    int count = is.read(buffer);
                    if (count != -1) {
                        fos.write(buffer, 0, count);
                    } else {
                        fos.close();
                        is.close();
                        return;
                    }
                }
            } else {
                String version = MyDbUtils.getVersion(this);
                int ver = Integer.parseInt(version.replace(".", ""));
                KLog.d("ver = " + ver);
                if (101 > ver) {
                    MyDbUtils.updateDBData(this, ver);
                    MyDbUtils.updateVersion(Constant.DB_VER_STR, this);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void copyFile(InputStream in, OutputStream out) throws IOException {
        byte[] buffer = new byte[1024];
        while (true) {
            int read = in.read(buffer);
            if (read != -1) {
                out.write(buffer, 0, read);
            } else {
                return;
            }
        }
    }

    @Override // android.app.Activity, android.view.Window.Callback
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
    }
}
