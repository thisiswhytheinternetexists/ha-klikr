package com.vandenheste.klikr.utils;

import com.alibaba.fastjson.JSON;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/* JADX INFO: loaded from: classes.dex */
public class MyStrUtils {
    public static boolean isEmail(String email) {
        if (email == null || "".equals(email)) {
            return false;
        }
        Pattern p = Pattern.compile("\\w+([-+.]\\w+)*@\\w+([-.]\\w+)*\\.\\w+([-.]\\w+)*");
        Matcher m = p.matcher(email);
        return m.matches();
    }

    public static String getTime() {
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);
        Date curDate = new Date(System.currentTimeMillis());
        String time = formatter.format(curDate);
        return time;
    }

    public static int compareTime(String before, String now) {
        try {
            SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);
            Date date = formatter.parse(before);
            Date date2 = formatter.parse(now);
            if (date.getTime() < date2.getTime()) {
                return 1;
            }
            return date.getTime() > date2.getTime() ? 2 : 3;
        } catch (ParseException e) {
            e.printStackTrace();
            return 3;
        }
    }

    public static String[] getBrands() {
        String[] brands = {"SAMSUNG", "LG", "SONY", "PANASONIC", "UPBRIGHT", "VIZIO", "TCL", "TOSHIBA", "PHILLIPS", "MITSUBISHI", "SANYO", "JENSEN", "SHARP", "\u200aDISPLAYS2GO", "T-POWER", "EPTECH"};
        return brands;
    }

    public static String stringFilter(String str) {
        String str2 = str.replaceAll("【", "[").replaceAll("】", "]").replaceAll("！", "!").replaceAll("：", ":");
        Pattern p = Pattern.compile("[『』]");
        Matcher m = p.matcher(str2);
        return m.replaceAll("").trim();
    }

    public static String createLocalCode(Object object, String args) {
        return object != null ? (System.currentTimeMillis() + args + object.hashCode()).replaceAll(" ", "") : (System.currentTimeMillis() + args).replaceAll(" ", "");
    }

    public static String toJsonString(Object object) {
        if (object == null) {
            return null;
        }
        try {
            String str = JSON.toJSONString(object);
            return str;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public static <T> T toJsonObject(String str, Class<T> cls) {
        try {
            return (T) JSON.parseObject(str, cls);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}
