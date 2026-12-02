package com.vandenheste.klikr.utils.parsetask;

import com.etek.bluetoothlib.util.KLog;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.Map;

/* JADX INFO: loaded from: classes.dex */
public class HttpUtils {
    private static final String APP_ID = "Rpt2737ONgM6IuDFXIcdRWk63BY81YMxJSNCOWBV";
    private static final String HEADER_APP_ID = "X-Parse-Application-Id";
    private static final String HEADER_REST_API = "X-Parse-REST-API-Key";
    private static final String REST_API_KEY = "vKxFDqLhNa3g0bEl9QVSA5cEk38fxkUYUo1Bonqq";

    public static String sendGet(String uri, HashMap<String, String> map) throws Exception {
        String spec = uri + "?" + getParams(map);
        URL url = new URL(spec);
        HttpURLConnection urlConnection = (HttpURLConnection) url.openConnection();
        urlConnection.setRequestMethod("GET");
        urlConnection.setReadTimeout(10000);
        urlConnection.setConnectTimeout(10000);
        urlConnection.setRequestProperty(HEADER_APP_ID, APP_ID);
        urlConnection.setRequestProperty(HEADER_REST_API, REST_API_KEY);
        if (urlConnection.getResponseCode() == 200) {
            InputStream is = urlConnection.getInputStream();
            ByteArrayOutputStream os = new ByteArrayOutputStream();
            byte[] buffer = new byte[1024];
            while (true) {
                int len = is.read(buffer);
                if (len != -1) {
                    os.write(buffer, 0, len);
                } else {
                    is.close();
                    os.close();
                    String result = new String(os.toByteArray());
                    KLog.d("result = " + result);
                    return result;
                }
            }
        } else {
            KLog.d("------------------链接失败-----------------");
            return null;
        }
    }

    private static String getParams(HashMap<String, String> map) throws UnsupportedEncodingException {
        StringBuilder stringBuilder = new StringBuilder();
        for (Map.Entry<String, String> entry : map.entrySet()) {
            stringBuilder.append(entry.getKey());
            stringBuilder.append("=");
            stringBuilder.append(URLEncoder.encode(entry.getValue(), "UTF-8"));
            stringBuilder.append("&");
        }
        String params = stringBuilder.toString();
        KLog.d("params = " + params);
        return params;
    }

    public static String sendGet(String uri) {
        HttpURLConnection urlConnection;
        try {
            URL url = new URL(uri);
            urlConnection = (HttpURLConnection) url.openConnection();
            urlConnection.setRequestMethod("GET");
            urlConnection.setReadTimeout(10000);
            urlConnection.setConnectTimeout(10000);
            urlConnection.setRequestProperty(HEADER_APP_ID, APP_ID);
            urlConnection.setRequestProperty(HEADER_REST_API, REST_API_KEY);
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (urlConnection.getResponseCode() == 200) {
            InputStream is = urlConnection.getInputStream();
            ByteArrayOutputStream os = new ByteArrayOutputStream();
            byte[] buffer = new byte[1024];
            while (true) {
                int len = is.read(buffer);
                if (len != -1) {
                    os.write(buffer, 0, len);
                } else {
                    is.close();
                    os.close();
                    String result = new String(os.toByteArray());
                    KLog.d("result = " + result);
                    return result;
                }
            }
        } else {
            KLog.d("------------------链接失败-----------------");
            return null;
        }
    }
}
