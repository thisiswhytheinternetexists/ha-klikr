package com.vandenheste.klikr.utils;

import com.facebook.appevents.AppEventsConstants;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/* JADX INFO: loaded from: classes.dex */
public class SignUtils {
    public static String getSignature(HashMap<String, String> params, String secret) {
        try {
            Map<String, String> sortedParams = new TreeMap<>(params);
            Set<Map.Entry<String, String>> entrys = sortedParams.entrySet();
            StringBuilder basestring = new StringBuilder();
            for (Map.Entry<String, String> param : entrys) {
                basestring.append(param.getKey()).append("=").append(param.getValue());
            }
            basestring.append(secret);
            try {
                MessageDigest md5 = MessageDigest.getInstance("MD5");
                byte[] bytes = md5.digest(basestring.toString().getBytes("UTF-8"));
                StringBuilder sign = new StringBuilder();
                for (byte b : bytes) {
                    String hex = Integer.toHexString(b & 255);
                    if (hex.length() == 1) {
                        sign.append(AppEventsConstants.EVENT_PARAM_VALUE_NO);
                    }
                    sign.append(hex);
                }
                return sign.toString();
            } catch (GeneralSecurityException ex) {
                throw new IOException(ex);
            }
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
            return null;
        } catch (IOException e2) {
            e2.printStackTrace();
            return null;
        }
    }

    public static String getMD5(String info) {
        try {
            MessageDigest md5 = MessageDigest.getInstance("MD5");
            md5.update(info.getBytes("UTF-8"));
            byte[] encryption = md5.digest();
            StringBuffer strBuf = new StringBuffer();
            for (int i = 0; i < encryption.length; i++) {
                if (Integer.toHexString(encryption[i] & 255).length() == 1) {
                    strBuf.append(AppEventsConstants.EVENT_PARAM_VALUE_NO).append(Integer.toHexString(encryption[i] & 255));
                } else {
                    strBuf.append(Integer.toHexString(encryption[i] & 255));
                }
            }
            return strBuf.toString();
        } catch (UnsupportedEncodingException e) {
            return "";
        } catch (NoSuchAlgorithmException e2) {
            return "";
        }
    }

    private static String getString(byte[] b) {
        StringBuffer sb = new StringBuffer();
        for (byte b2 : b) {
            sb.append((int) b2);
        }
        return sb.toString();
    }
}
