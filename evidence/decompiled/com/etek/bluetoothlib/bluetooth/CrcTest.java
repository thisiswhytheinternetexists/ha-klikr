package com.etek.bluetoothlib.bluetooth;

import com.etek.bluetoothlib.util.KLog;

/* JADX INFO: loaded from: classes.dex */
public class CrcTest {
    private static final String TAG = "CrcTest";

    public static short CRC16_CCITT(byte[] Buffer, int Len, int offset) {
        int i;
        short rest = 0;
        for (int i2 = offset; i2 < Len; i2++) {
            rest = (short) ((Buffer[i2] << 8) ^ rest);
            for (int j = 0; j < 8; j++) {
                if ((Short.MIN_VALUE & rest) != 0) {
                    i = (rest << 1) ^ 4129;
                } else {
                    i = rest << 1;
                }
                rest = (short) i;
            }
        }
        return rest;
    }

    public static byte[] formatGetOtaPack(byte[] buffer, int idx) {
        int length = buffer.length;
        byte[] _data = new byte[20];
        byte[] tmpbuffer = new byte[16];
        for (int i = 0; i < length; i++) {
            tmpbuffer[i] = buffer[i];
        }
        short _crc = CRC16_CCITT(tmpbuffer, 16, 0);
        _data[1] = (byte) ((idx >> 8) & 255);
        _data[0] = (byte) (idx & 255);
        _data[3] = (byte) ((_crc >> 8) & 255);
        _data[2] = (byte) (_crc & 255);
        System.out.print("数据头：");
        printForTest(_data);
        for (int i2 = 0; i2 < 16; i2++) {
            _data[i2 + 4] = tmpbuffer[i2];
        }
        return _data;
    }

    public static byte[] formatGetOtaPack(byte[] buffer, long offset, int length, long dataIdx) {
        byte[] _data = new byte[20];
        byte[] tmpbuffer = new byte[16];
        for (int i = 0; i < 16; i++) {
            if (((long) i) + offset < ((long) length) + offset) {
                tmpbuffer[i] = buffer[((int) offset) + i];
            } else {
                tmpbuffer[i] = 0;
            }
        }
        short _crc = CRC16_CCITT(tmpbuffer, 16, 0);
        _data[1] = (byte) ((dataIdx >> 8) & 255);
        _data[0] = (byte) (255 & dataIdx);
        _data[3] = (byte) ((_crc >> 8) & 255);
        _data[2] = (byte) (_crc & 255);
        System.out.print("数据头：");
        printForTest(_data);
        for (int i2 = 0; i2 < 16; i2++) {
            _data[i2 + 4] = tmpbuffer[i2];
        }
        return _data;
    }

    private static void printForTest(byte[] input) {
        StringBuffer sb = new StringBuffer();
        sb.append("printForTest:");
        for (byte b : input) {
            sb.append(String.format("%02X ", Byte.valueOf(b)));
        }
        logPrintf(sb.toString());
    }

    private static void logPrintf(String msg) {
        KLog.d("CrcTest:" + msg);
    }
}
