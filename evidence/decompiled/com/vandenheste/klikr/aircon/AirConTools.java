package com.vandenheste.klikr.aircon;

import android.util.Log;
import com.facebook.appevents.AppEventsConstants;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class AirConTools {
    public static final int DAIKIN1 = 100;
    public static final int DAIKIN3 = 101;
    public static final int DAIKIN6 = 102;

    public static String getTemperature(int airType, int temp) {
        switch (airType) {
            case 100:
                int temperature = ((temp - 16) * 2) + 14;
                String tempStr = Integer.toHexString(temperature).toUpperCase();
                return tempStr;
            case 101:
                int temperature2 = ((temp - 16) * 2) + 32;
                String tempStr2 = Integer.toHexString(temperature2).toUpperCase();
                return tempStr2;
            case 102:
                int temperature3 = ((temp - 16) * 2) + 14;
                String tempStr3 = Integer.toHexString(temperature3).toUpperCase();
                return tempStr3;
            default:
                return null;
        }
    }

    public static String getTotalCmd(int airType, String[] power, String[] mode, String temp, String wind, String swing) {
        StringBuffer sb = new StringBuffer();
        switch (airType) {
            case 100:
                String[] crc = getCrc(airType, power, mode, temp, wind, swing);
                sb.append(">irda M38000 B14,27,1,14,65,1 P186,76 L011DA27F00D000F P14,760,186,76 L011DA2701D3");
                sb.append(mode[0]);
                sb.append(power[0]);
                sb.append(swing);
                sb.append("00");
                sb.append(" L000");
                sb.append(temp);
                sb.append(AppEventsConstants.EVENT_PARAM_VALUE_NO);
                sb.append(wind);
                sb.append("00");
                sb.append(crc[0]);
                sb.append(" P14\r\n");
                break;
            case 101:
                String[] crc2 = getCrc(airType, power, mode, temp, wind, swing);
                sb.append(">irda M38000 B18,21,1,18,50,1 P133,65 L011DA27F000000002 P18,1102,133,65 L011DA270000");
                sb.append(mode[0]);
                sb.append(power[0]);
                sb.append(temp);
                sb.append("00");
                sb.append(" L0");
                sb.append(wind);
                sb.append(swing);
                sb.append("000000000000C0");
                sb.append(" L00000");
                sb.append(crc2[0]);
                sb.append(" P18\r\n");
                break;
            case 102:
                String[] crc3 = getCrc(airType, power, mode, temp, wind, swing);
                sb.append(">irda M38000 B14,27,1,14,65,1 P186,76 L011DA171804001E P14,1140,186,76 L011DA171800");
                sb.append(mode[0]);
                sb.append(power[0]);
                sb.append(mode[1]);
                sb.append(power[1]);
                sb.append(" L00000");
                sb.append(temp);
                sb.append(wind);
                sb.append(swing);
                sb.append("0020");
                sb.append(crc3[0]);
                sb.append(" P14\r\n");
                break;
        }
        Log.d("air", sb.toString());
        return sb.toString();
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    private static String[] getCrc(int airType, String[] power, String[] mode, String temp, String wind, String swing) {
        String[] str = null;
        switch (airType) {
            case 100:
                str = new String[1];
                String comb = "11DA2701D3" + mode[0] + power[0] + swing + "0000" + temp + AppEventsConstants.EVENT_PARAM_VALUE_NO + wind + "00";
                byte cc = 0;
                for (byte b : StringTools.hexString2Byte(comb)) {
                    cc = (byte) (b + cc);
                }
                String crc1 = Integer.toHexString(cc & 255).toUpperCase();
                if (crc1.length() == 1) {
                    crc1 = AppEventsConstants.EVENT_PARAM_VALUE_NO + crc1;
                }
                str[0] = crc1;
                return str;
            case 101:
                str = new String[1];
                String comb2 = "11DA270000" + mode[0] + power[0] + temp + "00" + wind + swing + "000000000000C00000";
                byte cc2 = 0;
                for (byte b2 : StringTools.hexString2Byte(comb2)) {
                    cc2 = (byte) (b2 + cc2);
                }
                String crc12 = Integer.toHexString(cc2 & 255).toUpperCase();
                if (crc12.length() == 1) {
                    crc12 = AppEventsConstants.EVENT_PARAM_VALUE_NO + crc12;
                }
                str[0] = crc12;
                return str;
            case 102:
                str = new String[1];
                String comb3 = "11DA171800" + mode[0] + power[0] + mode[1] + power[1] + "0000" + temp + wind + swing + "0000";
                byte[] crc = StringTools.hexString2Byte(comb3);
                byte cc3 = 0;
                for (byte b3 : crc) {
                    cc3 = (byte) (b3 + cc3);
                }
                String crc13 = Integer.toHexString(cc3 & 255).toUpperCase();
                if (crc13.length() == 1) {
                    crc13 = AppEventsConstants.EVENT_PARAM_VALUE_NO + crc13;
                }
                str[0] = crc13;
                return str;
            default:
                return str;
        }
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    public static String[] getPower(int airType, int powerType) {
        String[] powerCmd = null;
        switch (airType) {
            case 100:
                powerCmd = new String[1];
                powerCmd[0] = powerType == 0 ? AppEventsConstants.EVENT_PARAM_VALUE_NO : AppEventsConstants.EVENT_PARAM_VALUE_YES;
                return powerCmd;
            case 101:
                powerCmd = new String[1];
                powerCmd[0] = powerType == 0 ? AppEventsConstants.EVENT_PARAM_VALUE_NO : AppEventsConstants.EVENT_PARAM_VALUE_YES;
                return powerCmd;
            case 102:
                powerCmd = new String[2];
                powerCmd[0] = powerType == 0 ? "00" : "04";
                powerCmd[1] = powerType == 0 ? AppEventsConstants.EVENT_PARAM_VALUE_NO : AppEventsConstants.EVENT_PARAM_VALUE_YES;
                return powerCmd;
            default:
                return powerCmd;
        }
    }

    public static List<AirconMode> getMode(int airType) {
        switch (airType) {
            case 100:
                List<AirconMode> list = new ArrayList<>();
                list.add(createMode(0, "AUTO", new String[]{AppEventsConstants.EVENT_PARAM_VALUE_YES}));
                list.add(createMode(1, "COOL", new String[]{"3"}));
                list.add(createMode(2, "DRY", new String[]{"2"}));
                list.add(createMode(3, "FAN", new String[]{"6"}));
                list.add(createMode(4, "HEAT", new String[]{"4"}));
                return list;
            case 101:
                List<AirconMode> list2 = new ArrayList<>();
                list2.add(createMode(0, "AUTO", new String[]{AppEventsConstants.EVENT_PARAM_VALUE_NO}));
                list2.add(createMode(1, "COOL", new String[]{"3"}));
                list2.add(createMode(2, "DRY", new String[]{"2"}));
                list2.add(createMode(3, "FAN", new String[]{"6"}));
                list2.add(createMode(4, "HEAT", new String[]{"4"}));
                return list2;
            case 102:
                List<AirconMode> list3 = new ArrayList<>();
                list3.add(createMode(0, "AUTO", new String[]{"73", "3"}));
                list3.add(createMode(1, "COOL", new String[]{"23", "2"}));
                list3.add(createMode(2, "DRY", new String[]{"23", "7"}));
                list3.add(createMode(3, "FAN", new String[]{"63", AppEventsConstants.EVENT_PARAM_VALUE_NO}));
                list3.add(createMode(4, "HEAT", new String[]{"73", AppEventsConstants.EVENT_PARAM_VALUE_YES}));
                return list3;
            default:
                return null;
        }
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    public static List<AirconWind> getWind(int airType) {
        List<AirconWind> list = new ArrayList<>();
        switch (airType) {
            case 100:
                list.add(createWind(1, "LOW", "3"));
                list.add(createWind(2, "MID", "5"));
                list.add(createWind(3, "HIGH", "7"));
                list.add(createWind(0, "AUTO", "A"));
                return list;
            case 101:
                list.add(createWind(1, "LOW", "3"));
                list.add(createWind(2, "MID", "5"));
                list.add(createWind(3, "HIGH", "7"));
                list.add(createWind(0, "AUTO", "A"));
                return list;
            case 102:
                list.add(createWind(1, "LOW", AppEventsConstants.EVENT_PARAM_VALUE_YES));
                list.add(createWind(0, "AUTO", "3"));
                return list;
            default:
                return list;
        }
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    public static List<AirconSwing> getSwing(int airType) {
        List<AirconSwing> list = new ArrayList<>();
        switch (airType) {
            case 100:
                list.add(createSwing(0, "AUTO", "F1"));
                list.add(createSwing(1, "MAN", "01"));
                return list;
            case 101:
                list.add(createSwing(0, "AUTO", "A"));
                list.add(createSwing(1, "MAN", "3"));
                return list;
            case 102:
                list.add(createSwing(0, "AUTO", "5"));
                list.add(createSwing(1, "MAN", "6"));
                return list;
            default:
                return list;
        }
    }

    public static AirconMode createMode(int id, String name, String[] cmd) {
        AirconMode airconMode = new AirconMode();
        airconMode.id = id;
        airconMode.name = name;
        airconMode.cmd = cmd;
        return airconMode;
    }

    public static AirconWind createWind(int id, String name, String cmd) {
        AirconWind airconWind = new AirconWind();
        airconWind.id = id;
        airconWind.name = name;
        airconWind.cmd = cmd;
        return airconWind;
    }

    public static AirconSwing createSwing(int id, String name, String cmd) {
        AirconSwing airconSwing = new AirconSwing();
        airconSwing.id = id;
        airconSwing.name = name;
        airconSwing.cmd = cmd;
        return airconSwing;
    }
}
