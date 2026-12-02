package com.etek.bluetoothlib.bluetooth;

import com.facebook.share.internal.ShareConstants;
import java.util.HashMap;
import java.util.Map;

/* JADX INFO: loaded from: classes.dex */
public class BluetensShell extends TBluetensFormat {
    private static final byte CMD_HEADER = 62;
    private static final byte CMD_TAIL_1 = 13;
    private static final byte CMD_TAIL_2 = 10;
    private static final int LEN_CMD_EXT = 3;
    private static final String[] SHELL_CMD_STR = {"help", ShareConstants.WEB_DIALOG_PARAM_ID, "ver", "hv", "bat", "chng", "ls", "dump", "cat", "cs", "crc", "md5", "ptab", "ftab", "stab", "freq", "puls", UpdateManager.BLE_STATE_STR, "osta", "osto", "ssta", "ota", "intv", "isp", "?", "btnm", "sdef", "rst", UpdateManager.BLE_STATE_TICK, "rm", "stat", "rst bt", "pin", "shdn"};

    @Override // com.etek.bluetoothlib.bluetooth.TBluetensFormat
    public byte[] getFormatData(EnumCmd enumCmd, String cmdValue) {
        byte[] data;
        int i;
        byte[] cmdStr = SHELL_CMD_STR[enumCmd.ordinal()].getBytes();
        if (cmdStr == null) {
            return null;
        }
        int lenValue = 0;
        if (cmdValue != null) {
            lenValue = cmdValue.length();
        }
        if (enumCmd.ordinal() > EnumCmd.COMMAND_OFF.ordinal()) {
            return null;
        }
        if (lenValue > 0) {
            data = new byte[lenValue + 3 + cmdStr.length + 1];
        } else {
            data = new byte[lenValue + 3 + cmdStr.length];
        }
        int i2 = 0 + 1;
        data[0] = CMD_HEADER;
        int n = 0;
        while (true) {
            i = i2;
            if (n >= cmdStr.length) {
                break;
            }
            i2 = i + 1;
            data[i] = cmdStr[n];
            n++;
        }
        if (lenValue > 0) {
            int i3 = i + 1;
            data[i] = 32;
            byte[] _value = cmdValue.getBytes();
            int n2 = 0;
            while (true) {
                i = i3;
                if (n2 >= _value.length) {
                    break;
                }
                i3 = i + 1;
                data[i] = _value[n2];
                n2++;
            }
        }
        int i4 = i + 1;
        data[i] = 13;
        int i5 = i4 + 1;
        data[i4] = 10;
        return data;
    }

    public byte[][] getFormatData2(EnumCmd enumCmd, String cmdValue) {
        byte[] data1;
        int i;
        byte[] cmdStr = SHELL_CMD_STR[enumCmd.ordinal()].getBytes();
        if (cmdStr != null) {
            int lenValue = 0;
            if (cmdValue != null) {
                lenValue = cmdValue.length();
            }
            if (enumCmd.ordinal() <= EnumCmd.COMMAND_OFF.ordinal()) {
                if (lenValue > 0) {
                    data1 = new byte[lenValue + 1 + cmdStr.length + 1];
                } else {
                    data1 = new byte[lenValue + 1 + cmdStr.length];
                }
                int i2 = 0 + 1;
                data1[0] = CMD_HEADER;
                int n = 0;
                while (true) {
                    i = i2;
                    if (n >= cmdStr.length) {
                        break;
                    }
                    i2 = i + 1;
                    data1[i] = cmdStr[n];
                    n++;
                }
                if (lenValue > 0) {
                    int i3 = i + 1;
                    data1[i] = 32;
                    byte[] _value = cmdValue.getBytes();
                    int n2 = 0;
                    while (true) {
                        int i4 = i3;
                        if (n2 >= _value.length) {
                            break;
                        }
                        i3 = i4 + 1;
                        data1[i4] = _value[n2];
                        n2++;
                    }
                }
                byte[] data2 = {13, 10};
                byte[][] restData = {data1, data2};
                return restData;
            }
            return (byte[][]) null;
        }
        return (byte[][]) null;
    }

    @Override // com.etek.bluetoothlib.bluetooth.TBluetensFormat
    public EnumCmd getReadDataType(byte[] data) {
        return null;
    }

    @Override // com.etek.bluetoothlib.bluetooth.TBluetensFormat
    public byte[] formatSendBluetensVerData() {
        return getFormatData(EnumCmd.COMMAND_VER, null);
    }

    @Override // com.etek.bluetoothlib.bluetooth.TBluetensFormat
    public int resolveBluetensVerData(byte[] data) {
        if (data == null || data.length <= 2) {
            return 0;
        }
        byte[] _data = new byte[data.length - 2];
        System.arraycopy(data, 0, _data, 0, data.length - 2);
        String _ver = byte2String(_data);
        if (_ver == null) {
            return 0;
        }
        String _ver2 = _ver.replace(".", "").replace("v", "");
        if (_ver2.getBytes().length <= 0 || _ver2.getBytes()[0] < 48 || _ver2.getBytes()[0] > 57) {
            return 0;
        }
        return string2Int(_ver2);
    }

    @Override // com.etek.bluetoothlib.bluetooth.TBluetensFormat
    public byte[] formatSendBluetensEPKData(String epkId) {
        return getFormatData(EnumCmd.COMMAND_ID, epkId);
    }

    @Override // com.etek.bluetoothlib.bluetooth.TBluetensFormat
    public String resolveBluetensEPKData(byte[] data) {
        return byte2String(data);
    }

    @Override // com.etek.bluetoothlib.bluetooth.TBluetensFormat
    public byte[] formatSendBluetensSwitchData(boolean isOn) {
        if (isOn) {
            return null;
        }
        return getFormatData(EnumCmd.COMMAND_OFF, null);
    }

    @Override // com.etek.bluetoothlib.bluetooth.TBluetensFormat
    public byte[] formatSendBluetensWorkData(boolean isWork) {
        return isWork ? getFormatData(EnumCmd.COMMAND_OSTA, null) : getFormatData(EnumCmd.COMMAND_OSTO, null);
    }

    @Override // com.etek.bluetoothlib.bluetooth.TBluetensFormat
    public boolean resolveBluetensChng(byte[] data) {
        String _str = byte2String(data);
        return _str != null && _str.contains("yes");
    }

    @Override // com.etek.bluetoothlib.bluetooth.TBluetensFormat
    public byte[] formatSendBluetensChng() {
        return getFormatData(EnumCmd.COMMAND_CHNG, null);
    }

    @Override // com.etek.bluetoothlib.bluetooth.TBluetensFormat
    public byte[] formatSendBluetensLs(String fileName) {
        return getFormatData(EnumCmd.COMMAND_LS, fileName);
    }

    @Override // com.etek.bluetoothlib.bluetooth.TBluetensFormat
    public String resolveBluetensLs(byte[] data) {
        return byte2String(data);
    }

    @Override // com.etek.bluetoothlib.bluetooth.TBluetensFormat
    public byte[] formatSendBluetensDump(String fileName, int filePos, int len) {
        String _value = fileName;
        if (filePos >= 0) {
            _value = _value + " -p=" + filePos;
        }
        if (len >= 0) {
            _value = _value + " -l=" + len;
        }
        return getFormatData(EnumCmd.COMMAND_DUMP, _value);
    }

    @Override // com.etek.bluetoothlib.bluetooth.TBluetensFormat
    public byte[] resolveSendBluetensDump(byte[] data) {
        return null;
    }

    @Override // com.etek.bluetoothlib.bluetooth.TBluetensFormat
    public byte[] formatSendBluetensCat(String fileName, int filePos, int len) {
        String _value = fileName;
        if (filePos >= 0) {
            _value = _value + " -p=" + filePos;
        }
        if (len >= 0) {
            _value = _value + " -l=" + len;
        }
        return getFormatData(EnumCmd.COMMAND_CAT, _value);
    }

    @Override // com.etek.bluetoothlib.bluetooth.TBluetensFormat
    public boolean resolveSendBluetensCat(byte[] data) {
        return true;
    }

    @Override // com.etek.bluetoothlib.bluetooth.TBluetensFormat
    public byte[] formatSendBluetensCRC(String fileName, int filePos, int len) {
        String _value = fileName;
        if (filePos >= 0) {
            _value = _value + " -p=" + filePos;
        }
        if (len >= 0) {
            _value = _value + " -l=" + len;
        }
        return getFormatData(EnumCmd.COMMAND_CRC, _value);
    }

    @Override // com.etek.bluetoothlib.bluetooth.TBluetensFormat
    public byte[] resolveSendBluetensCRC(byte[] data) {
        return null;
    }

    @Override // com.etek.bluetoothlib.bluetooth.TBluetensFormat
    public byte[] formatSendBluetensMD5(String fileName, int filePos, int len) {
        String _value = fileName;
        if (filePos >= 0) {
            _value = _value + " -p=" + filePos;
        }
        if (len >= 0) {
            _value = _value + " -l=" + len;
        }
        return getFormatData(EnumCmd.COMMAND_MD5, _value);
    }

    @Override // com.etek.bluetoothlib.bluetooth.TBluetensFormat
    public String resolveSendBluetensMD5(byte[] data) {
        return byte2String(data);
    }

    @Override // com.etek.bluetoothlib.bluetooth.TBluetensFormat
    public String resolveBluetensPTab(byte[] data) {
        return byte2String(data);
    }

    @Override // com.etek.bluetoothlib.bluetooth.TBluetensFormat
    public String resolveBluetensFTab(byte[] data) {
        return byte2String(data);
    }

    @Override // com.etek.bluetoothlib.bluetooth.TBluetensFormat
    public int resolveBluetensSTab(byte[] data) {
        return byteString2Int(data);
    }

    @Override // com.etek.bluetoothlib.bluetooth.TBluetensFormat
    public int resolveBluetensFREQ(byte[] data) {
        return byteString2Int(data);
    }

    @Override // com.etek.bluetoothlib.bluetooth.TBluetensFormat
    public byte[] formatSendBluetensFREQ(int value) {
        String _data = null;
        if (value >= 0) {
            _data = String.valueOf(value);
        }
        return getFormatData(EnumCmd.COMMAND_FREQ, _data);
    }

    @Override // com.etek.bluetoothlib.bluetooth.TBluetensFormat
    public int resolveBluetensPULS(byte[] data) {
        return byteString2Int(data);
    }

    @Override // com.etek.bluetoothlib.bluetooth.TBluetensFormat
    public byte[] formatSendBluetensPULS(int value) {
        String _data = null;
        if (value >= 0) {
            _data = String.valueOf(value);
        }
        return getFormatData(EnumCmd.COMMAND_PULS, _data);
    }

    @Override // com.etek.bluetoothlib.bluetooth.TBluetensFormat
    public int resolveBluetensSTR(byte[] data) {
        return byteString2Int(data);
    }

    @Override // com.etek.bluetoothlib.bluetooth.TBluetensFormat
    public byte[] formatSendBluetensSTR(int value) {
        String _data = null;
        if (value >= 0) {
            _data = String.valueOf(value);
        }
        return getFormatData(EnumCmd.COMMAND_STR, _data);
    }

    @Override // com.etek.bluetoothlib.bluetooth.TBluetensFormat
    public int resolveBluetensIntv(byte[] data) {
        return byteString2Int(data);
    }

    @Override // com.etek.bluetoothlib.bluetooth.TBluetensFormat
    public byte[] formatSendBluetensIntv(int value) {
        String _data = null;
        if (value >= 0) {
            _data = String.valueOf(value);
        }
        return getFormatData(EnumCmd.COMMAND_INTV, _data);
    }

    @Override // com.etek.bluetoothlib.bluetooth.TBluetensFormat
    public byte[] formatSendBluetensHelpData() {
        return getFormatData(EnumCmd.COMMAND_HELP, null);
    }

    @Override // com.etek.bluetoothlib.bluetooth.TBluetensFormat
    public String resolveBluetensHelpData(byte[] data) {
        return byte2String(data);
    }

    @Override // com.etek.bluetoothlib.bluetooth.TBluetensFormat
    public byte[] formatSendBluetensSsta(String filename) {
        return getFormatData(EnumCmd.COMMAND_SSTA, filename);
    }

    @Override // com.etek.bluetoothlib.bluetooth.TBluetensFormat
    public boolean resolveBluetensSsta(byte[] data) {
        String _rest = byte2String(data);
        return _rest.contains("ok");
    }

    @Override // com.etek.bluetoothlib.bluetooth.TBluetensFormat
    public byte[] formatSendBluetensIsp() {
        return getFormatData(EnumCmd.COMMAND_ISP, null);
    }

    private String byte2String(byte[] data) {
        if (data == null || data.length <= 0) {
            return null;
        }
        return new String(data).replace("\r\n", "");
    }

    @Override // com.etek.bluetoothlib.bluetooth.TBluetensFormat
    public int resolveBluetensTick(byte[] data) {
        if (data == null) {
            return 0;
        }
        int idx = 0;
        for (int i = 0; i < data.length; i++) {
            if (data[i] == 32) {
                idx = i;
            }
        }
        if (idx > 0) {
            byte[] _data = new byte[idx];
            System.arraycopy(data, 0, _data, 0, idx);
            return byteString2Int(_data);
        }
        return byteString2Int(data);
    }

    @Override // com.etek.bluetoothlib.bluetooth.TBluetensFormat
    public int resolveBluetensBat(byte[] data) {
        String _str;
        if (data[0] < 48 || data[0] > 57 || (_str = byte2String(data)) == null) {
            return 0;
        }
        try {
            int _bat = Integer.valueOf(_str.replace("\r\n", "").replace(" mv", "")).intValue();
            return _bat;
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    @Override // com.etek.bluetoothlib.bluetooth.TBluetensFormat
    public Map<String, String> resolveBluetensState(byte[] data) {
        try {
            String _str = new String(data);
            if (_str != null && !_str.isEmpty()) {
                HashMap<String, String> m = new HashMap<>();
                String[] strs = _str.split(",");
                for (String str : strs) {
                    if (str.split("=").length > 1) {
                        m.put(str.split("=")[0], str.split("=")[1]);
                    }
                }
                return m;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    private int byteString2Int(byte[] data) {
        String _str;
        if (data[0] < 48 || data[0] > 57 || (_str = byte2String(data)) == null) {
            return 0;
        }
        try {
            int _data = Integer.valueOf(_str.replace("\r\n", "")).intValue();
            return _data;
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    private int string2Int(String value) {
        try {
            int _value = Integer.valueOf(value).intValue();
            return _value;
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }
}
