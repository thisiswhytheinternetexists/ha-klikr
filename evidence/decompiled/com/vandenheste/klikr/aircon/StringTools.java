package com.vandenheste.klikr.aircon;

/* JADX INFO: loaded from: classes.dex */
public class StringTools {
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
}
