package com.etek.bluetoothlib.util;

import android.util.Log;
import com.etek.bluetoothlib.bluetooth.BLTDeviceCommandConstants;
import com.facebook.appevents.AppEventsConstants;
import java.security.Key;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.crypto.Cipher;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.DESedeKeySpec;

/* JADX INFO: loaded from: classes.dex */
public class StrUtils {
    public static final String EMPTY = "";
    private static final String[] EMPTY_STRING_ARRAY = new String[0];

    public static byte[] hex2byte(String strIn) throws Exception {
        return hex2byte(strIn, 16);
    }

    private static byte[] hex2byte(String strIn, int digital) throws Exception {
        byte[] arrB = strIn.getBytes();
        int iLen = arrB.length;
        byte[] arrOut = new byte[iLen / 2];
        for (int i = 0; i < iLen; i += 2) {
            String strTmp = new String(arrB, i, 2).toUpperCase();
            arrOut[i / 2] = (byte) Integer.parseInt(strTmp, digital);
        }
        return arrOut;
    }

    public static final String match(String text, String firstReg, String secondReg) {
        Pattern p = Pattern.compile(firstReg);
        Matcher m = p.matcher(text);
        if (!m.find()) {
            return null;
        }
        Pattern p2 = Pattern.compile(secondReg);
        Matcher m2 = p2.matcher(m.group(0));
        if (m2.find()) {
            return m2.group(0);
        }
        return null;
    }

    public static final String formatXml(String xmlStr) {
        String str = xmlStr.replace("&amp;", "&");
        return str.replace("&gt;", ">").replace("&lt;", "<");
    }

    public static final String truncat(String text, String start, String end) {
        String tmp = text;
        int index = tmp.indexOf(start);
        if (index != 1) {
            tmp = tmp.substring(start.length() + index);
        }
        int index2 = tmp.indexOf(end);
        return index2 != -1 ? tmp.substring(0, index2) : tmp;
    }

    public static final String match(String text, String regEx, String start, String end) {
        int index2;
        Pattern p = Pattern.compile(regEx);
        Matcher m = p.matcher(text);
        if (!m.find()) {
            return null;
        }
        String tmp = m.group(0);
        if (start != null) {
            int index = tmp.indexOf(start);
            tmp = tmp.substring(start.length() + index);
        }
        return (end == null || (index2 = tmp.indexOf(end)) == -1) ? tmp : tmp.substring(0, index2);
    }

    public static final List<String> matchList(String text, String regEx, String start, String end) {
        int index2;
        List<String> values = new ArrayList<>();
        Pattern p = Pattern.compile(regEx);
        Matcher m = p.matcher(text);
        while (m.find()) {
            String tmp = m.group(0);
            if (start != null) {
                int index = tmp.indexOf(start);
                tmp = tmp.substring(start.length() + index);
            }
            if (end != null && (index2 = tmp.indexOf(end)) != -1) {
                tmp = tmp.substring(0, index2);
            }
            values.add(tmp.trim());
        }
        return values;
    }

    public static String[] split(String str) {
        return split(str, null, -1);
    }

    public static String[] split(String str, char separatorChar) {
        return splitWorker(str, separatorChar, false);
    }

    public static String[] split(String str, String separatorChars) {
        return splitWorker(str, separatorChars, -1, false);
    }

    public static String[] split(String str, String separatorChars, int max) {
        return splitWorker(str, separatorChars, max, false);
    }

    public static String[] splitByWholeSeparator(String str, String separator) {
        return splitByWholeSeparatorWorker(str, separator, -1, false);
    }

    public static String[] splitByWholeSeparator(String str, String separator, int max) {
        return splitByWholeSeparatorWorker(str, separator, max, false);
    }

    public static String[] splitByWholeSeparatorPreserveAllTokens(String str, String separator) {
        return splitByWholeSeparatorWorker(str, separator, -1, true);
    }

    public static String[] splitByWholeSeparatorPreserveAllTokens(String str, String separator, int max) {
        return splitByWholeSeparatorWorker(str, separator, max, true);
    }

    private static String[] splitByWholeSeparatorWorker(String str, String separator, int max, boolean preserveAllTokens) {
        if (str == null) {
            return null;
        }
        int len = str.length();
        if (len == 0) {
            return EMPTY_STRING_ARRAY;
        }
        if (separator == null || "".equals(separator)) {
            return splitWorker(str, null, max, preserveAllTokens);
        }
        int separatorLength = separator.length();
        ArrayList<String> substrings = new ArrayList<>();
        int numberOfSubstrings = 0;
        int beg = 0;
        int end = 0;
        while (end < len) {
            end = str.indexOf(separator, beg);
            if (end > -1) {
                if (end > beg) {
                    numberOfSubstrings++;
                    if (numberOfSubstrings == max) {
                        end = len;
                        substrings.add(str.substring(beg));
                    } else {
                        substrings.add(str.substring(beg, end));
                        beg = end + separatorLength;
                    }
                } else {
                    if (preserveAllTokens) {
                        numberOfSubstrings++;
                        if (numberOfSubstrings == max) {
                            end = len;
                            substrings.add(str.substring(beg));
                        } else {
                            substrings.add("");
                        }
                    }
                    beg = end + separatorLength;
                }
            } else {
                substrings.add(str.substring(beg));
                end = len;
            }
        }
        return (String[]) substrings.toArray(new String[substrings.size()]);
    }

    private static String[] splitWorker(String str, char separatorChar, boolean preserveAllTokens) {
        if (str == null) {
            return null;
        }
        int len = str.length();
        if (len == 0) {
            return EMPTY_STRING_ARRAY;
        }
        List<String> list = new ArrayList<>();
        int i = 0;
        int start = 0;
        boolean match = false;
        boolean lastMatch = false;
        while (i < len) {
            if (str.charAt(i) == separatorChar) {
                if (match || preserveAllTokens) {
                    list.add(str.substring(start, i));
                    match = false;
                    lastMatch = true;
                }
                i++;
                start = i;
            } else {
                lastMatch = false;
                match = true;
                i++;
            }
        }
        if (match || (preserveAllTokens && lastMatch)) {
            list.add(str.substring(start, i));
        }
        return (String[]) list.toArray(new String[list.size()]);
    }

    /* JADX WARN: Removed duplicated region for block: B:40:0x007c  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    private static String[] splitWorker(String str, String separatorChars, int max, boolean preserveAllTokens) {
        int sizePlus1;
        int sizePlus12;
        int sizePlus13;
        int sizePlus14;
        if (str == null) {
            return null;
        }
        int len = str.length();
        if (len == 0) {
            return EMPTY_STRING_ARRAY;
        }
        List<String> list = new ArrayList<>();
        int i = 0;
        int start = 0;
        boolean match = false;
        boolean lastMatch = false;
        if (separatorChars == null) {
            sizePlus1 = 1;
            while (i < len) {
                if (Character.isWhitespace(str.charAt(i))) {
                    if (match || preserveAllTokens) {
                        lastMatch = true;
                        sizePlus14 = sizePlus1 + 1;
                        if (sizePlus1 == max) {
                            i = len;
                            lastMatch = false;
                        }
                        list.add(str.substring(start, i));
                        match = false;
                    } else {
                        sizePlus14 = sizePlus1;
                    }
                    i++;
                    start = i;
                    sizePlus1 = sizePlus14;
                } else {
                    lastMatch = false;
                    match = true;
                    i++;
                }
            }
        } else if (separatorChars.length() != 1) {
            sizePlus1 = 1;
            while (i < len) {
                if (separatorChars.indexOf(str.charAt(i)) >= 0) {
                    if (match || preserveAllTokens) {
                        lastMatch = true;
                        sizePlus12 = sizePlus1 + 1;
                        if (sizePlus1 == max) {
                            i = len;
                            lastMatch = false;
                        }
                        list.add(str.substring(start, i));
                        match = false;
                    } else {
                        sizePlus12 = sizePlus1;
                    }
                    i++;
                    start = i;
                    sizePlus1 = sizePlus12;
                } else {
                    lastMatch = false;
                    match = true;
                    i++;
                }
            }
        } else {
            char sep = separatorChars.charAt(0);
            int sizePlus15 = 1;
            while (i < len) {
                if (str.charAt(i) == sep) {
                    if (match || preserveAllTokens) {
                        lastMatch = true;
                        sizePlus13 = sizePlus15 + 1;
                        if (sizePlus15 == max) {
                            i = len;
                            lastMatch = false;
                        }
                        list.add(str.substring(start, i));
                        match = false;
                    } else {
                        sizePlus13 = sizePlus15;
                    }
                    i++;
                    start = i;
                    sizePlus15 = sizePlus13;
                } else {
                    lastMatch = false;
                    match = true;
                    i++;
                }
            }
            if (!match || (preserveAllTokens && lastMatch)) {
                list.add(str.substring(start, i));
            }
            return (String[]) list.toArray(new String[list.size()]);
        }
        if (!match) {
            list.add(str.substring(start, i));
        }
        return (String[]) list.toArray(new String[list.size()]);
    }

    public static final String md5(String plaintxt) {
        if (plaintxt == null) {
            return null;
        }
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] md5 = md.digest(plaintxt.getBytes());
            return byte2hex(md5);
        } catch (NoSuchAlgorithmException e) {
            return plaintxt;
        }
    }

    public static final String byte2hex(byte[] bArr) {
        int iLen = bArr.length;
        StringBuffer sb = new StringBuffer(iLen * 2);
        for (int i : bArr) {
            while (i < 0) {
                i += 256;
            }
            if (i < 16) {
                sb.append(AppEventsConstants.EVENT_PARAM_VALUE_NO);
            }
            sb.append(Integer.toString(i, 16).toUpperCase());
        }
        return sb.toString();
    }

    public static String des3EncodeECB(String key, String data) throws Exception {
        byte[] keyBytes = new byte[24];
        byte[] bytes = hex2byte(byte2hex(key.getBytes()));
        System.arraycopy(bytes, 0, keyBytes, 0, Math.min(24, bytes.length));
        for (int i = bytes.length; i < keyBytes.length; i++) {
            keyBytes[i] = BLTDeviceCommandConstants.kCommandReadFlashSection;
        }
        return byte2hex(des3EncodeECB(keyBytes, data.getBytes()));
    }

    private static byte[] des3EncodeECB(byte[] key, byte[] data) throws Exception {
        DESedeKeySpec spec = new DESedeKeySpec(key);
        SecretKeyFactory keyfactory = SecretKeyFactory.getInstance("desede");
        Key deskey = keyfactory.generateSecret(spec);
        Cipher cipher = Cipher.getInstance("desede/ECB/PKCS5Padding");
        cipher.init(1, deskey);
        byte[] bOut = cipher.doFinal(data);
        return bOut;
    }

    public static byte[] intToByteArray(int integer) {
        int byteNum = (40 - Integer.numberOfLeadingZeros(integer < 0 ? integer ^ (-1) : integer)) / 8;
        byte[] byteArray = new byte[4];
        for (int n = 0; n < byteNum; n++) {
            byteArray[3 - n] = (byte) (integer >>> (n * 8));
        }
        return byteArray;
    }

    public static byte[] intToByteArray1(int i) {
        byte[] result = {(byte) ((i >> 24) & 255), (byte) ((i >> 16) & 255), (byte) ((i >> 8) & 255), (byte) (i & 255)};
        return result;
    }

    public static int byteArrayToInt(byte[] b, int offset) {
        int value = 0;
        for (int i = 0; i < 4; i++) {
            int shift = (3 - i) * 8;
            value += (b[i + offset] & 255) << shift;
        }
        return value;
    }

    public static int byte2ArrayToInt(byte[] b, int offset) {
        int value = 0;
        for (int i = 0; i < 2; i++) {
            int shift = i * 8;
            value += (b[i + offset] & 255) << shift;
        }
        return value;
    }

    public static int byte2ArrayToIntH(byte[] b, int offset) {
        if (offset + 2 >= b.length) {
            return 0;
        }
        int value = ((b[offset + 0] & 255) << 8) + (b[offset + 1] & 255);
        return value;
    }

    public static byte uniteBytes(byte src0, byte src1) {
        try {
            byte _b0 = Byte.decode("0x" + new String(new byte[]{src0})).byteValue();
            byte _b02 = (byte) (_b0 << 4);
            byte _b1 = Byte.decode("0x" + new String(new byte[]{src1})).byteValue();
            return (byte) (_b02 ^ _b1);
        } catch (Exception ex) {
            ex.printStackTrace();
            return (byte) 0;
        }
    }

    public static byte[] hexString2Byte(String strData) {
        try {
            byte[] ret = new byte[strData.length() / 2];
            byte[] tmp = strData.getBytes();
            for (int i = 0; i < strData.length() / 2; i++) {
                ret[i] = uniteBytes(tmp[i * 2], tmp[(i * 2) + 1]);
            }
            return ret;
        } catch (Exception ex) {
            ex.printStackTrace();
            return new byte[0];
        }
    }

    public static String hexByte2String(byte[] bData) {
        String ret = "";
        for (byte b : bData) {
            try {
                String hex = Integer.toHexString(b & 255);
                if (hex.length() == 1) {
                    hex = '0' + hex;
                }
                ret = ret + hex.toUpperCase();
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
        return ret;
    }

    public static String hexByte2MacString(byte[] bData) {
        String ret = "";
        for (int i = 0; i < bData.length; i++) {
            try {
                String hex = Integer.toHexString(bData[i] & 255);
                if (hex.length() == 1) {
                    hex = '0' + hex;
                }
                if (i == 0) {
                    ret = ret + hex.toUpperCase();
                } else {
                    ret = ret + ':' + hex.toUpperCase();
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
        return ret;
    }

    public static byte[] hexByte2CharByte(byte[] bData) {
        int n;
        byte[] cByte = new byte[bData.length * 2];
        int i = 0;
        int n2 = 0;
        while (i < bData.length) {
            try {
                String hex = Integer.toHexString(bData[i] & 255).toUpperCase();
                if (hex.length() == 1) {
                    int n3 = n2 + 1;
                    try {
                        cByte[n2] = 0;
                        n = n3 + 1;
                        cByte[n3] = hex.getBytes()[0];
                    } catch (Exception e) {
                        ex = e;
                        ex.printStackTrace();
                        return cByte;
                    }
                } else {
                    byte[] _tmpByte = hex.getBytes();
                    int n4 = n2 + 1;
                    cByte[n2] = _tmpByte[0];
                    n = n4 + 1;
                    cByte[n4] = _tmpByte[1];
                }
                i++;
                n2 = n;
            } catch (Exception e2) {
                ex = e2;
            }
        }
        return cByte;
    }

    public static String hexByte2String(byte bData) {
        try {
            String hex = Integer.toHexString(bData & 255);
            if (hex.length() == 1) {
                hex = '0' + hex;
            }
            String ret = "" + hex.toUpperCase();
            return ret;
        } catch (Exception ex) {
            ex.printStackTrace();
            return "";
        }
    }

    public static String intString2HexString(String intString) {
        if (intString == null || intString.length() <= 1) {
            return null;
        }
        byte[] data = new byte[intString.length() / 2];
        int n = 0;
        int i = 0;
        while (i < intString.length() - 1) {
            data[n] = Byte.valueOf(intString.substring(i, i + 2)).byteValue();
            i += 2;
            n++;
        }
        return hexByte2String(data);
    }

    public static boolean isOctNumber(String str) {
        boolean flag = false;
        int n = str.length();
        for (int i = 0; i < n; i++) {
            char c = str.charAt(i);
            if ((c == '9') | (c == '0') | (c == '1') | (c == '2') | (c == '3') | (c == '4') | (c == '5') | (c == '6') | (c == '7') | (c == '8')) {
                flag = true;
            }
        }
        return flag;
    }

    public static boolean isHexNumber(String str) {
        boolean flag = false;
        for (int i = 0; i < str.length(); i++) {
            char cc = str.charAt(i);
            if (cc == '0' || cc == '1' || cc == '2' || cc == '3' || cc == '4' || cc == '5' || cc == '6' || cc == '7' || cc == '8' || cc == '9' || cc == 'A' || cc == 'B' || cc == 'C' || cc == 'D' || cc == 'E' || cc == 'F' || cc == 'a' || cc == 'b' || cc == 'c' || cc == 'c' || cc == 'd' || cc == 'e' || cc == 'f') {
                flag = true;
            }
        }
        return flag;
    }

    public static HashMap<String, String> getHashMapByString(String scheduleContent) {
        if (scheduleContent != null && !scheduleContent.isEmpty()) {
            HashMap<String, String> m = new HashMap<>();
            String[] strs = scheduleContent.split(";");
            for (String str : strs) {
                if (str.split("=").length > 1) {
                    m.put(str.split("=")[0], str.split("=")[1]);
                }
            }
            return m;
        }
        return null;
    }

    public static void printValueTest(String tag, byte[] data) {
        try {
            StringBuffer sb = new StringBuffer();
            for (byte b : data) {
                sb.append(String.format("%02X", Byte.valueOf(b)) + " ");
            }
            Log.d(tag, sb.toString());
        } catch (Exception e) {
            Log.d(tag, "can't print data , data is not valid or null");
        }
    }
}
