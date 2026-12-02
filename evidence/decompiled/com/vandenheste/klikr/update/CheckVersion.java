package com.vandenheste.klikr.update;

import android.content.Context;
import android.text.TextUtils;
import com.vandenheste.klikr.db.MyDbUtils;

/* JADX INFO: loaded from: classes.dex */
public class CheckVersion {
    public Context context;
    private CheckCallBack mCallBack;
    public String macAddr;
    private boolean updating;

    public interface CheckCallBack {
        void send(byte[] bArr, String str);

        void update(String str);
    }

    public CheckVersion(Context context) {
        this.context = context;
    }

    public void setUpdating(boolean updating) {
        this.updating = updating;
    }

    public void setMacAddr(String macAddr) {
        this.macAddr = macAddr;
    }

    public void setCallBack(CheckCallBack mCallBack) {
        this.mCallBack = mCallBack;
    }

    public void receive(String result, String macAddr) {
        if (!TextUtils.isEmpty(result)) {
            if (result.contains("pin") || (result.contains("ok") && !this.updating)) {
                setMacAddr(macAddr);
                checkMac();
                return;
            }
            if (result.contains("v.") && this.updating) {
                if (TextUtils.isEmpty(this.macAddr)) {
                    setMacAddr(macAddr);
                }
                int localVer = versinStr2Int(FirmwareUpdate.FU_LOCAL_VERSION);
                int resultVer = versinStr2Int(result.replaceAll("\r|\n", ""));
                int recordCount = MyDbUtils.getUpdateRecordCount(this.context, macAddr);
                if (recordCount == 0) {
                    MyDbUtils.insertUpdateRecord(this.context, macAddr, result);
                }
                if (resultVer < localVer) {
                    if (this.mCallBack != null) {
                        this.mCallBack.update(macAddr);
                    }
                } else {
                    this.updating = false;
                    MyDbUtils.updateUpdateRecord(this.context, macAddr, result);
                }
            }
        }
    }

    public boolean directCheckVersion(String result, String macAddr) {
        if (TextUtils.isEmpty(result) || !result.contains("v.")) {
            return false;
        }
        if (TextUtils.isEmpty(this.macAddr)) {
            setMacAddr(macAddr);
        }
        int localVer = versinStr2Int(FirmwareUpdate.FU_LOCAL_VERSION);
        int resultVer = versinStr2Int(result.replaceAll("\r|\n", ""));
        int recordCount = MyDbUtils.getUpdateRecordCount(this.context, macAddr);
        if (recordCount == 0) {
            MyDbUtils.insertUpdateRecord(this.context, macAddr, result);
        }
        if (resultVer < localVer) {
            if (this.mCallBack == null) {
                return false;
            }
            this.mCallBack.update(macAddr);
            return true;
        }
        this.updating = false;
        MyDbUtils.updateUpdateRecord(this.context, macAddr, result);
        return false;
    }

    private void checkMac() {
        if (!TextUtils.isEmpty(this.macAddr)) {
            int recordCount = MyDbUtils.getUpdateRecordCount(this.context, this.macAddr);
            if (recordCount > 0) {
                String version = MyDbUtils.getUpdateVersion(this.context, this.macAddr);
                if (TextUtils.isEmpty(version)) {
                    this.updating = false;
                    return;
                }
                int localVer = versinStr2Int(FirmwareUpdate.FU_LOCAL_VERSION);
                int resultVer = versinStr2Int(version.replaceAll("\r|\n", ""));
                if (resultVer < localVer) {
                    this.updating = true;
                    this.mCallBack.send(">ver\r\n".getBytes(), this.macAddr);
                    return;
                } else {
                    this.updating = false;
                    return;
                }
            }
            if (this.mCallBack != null) {
                this.updating = true;
                this.mCallBack.send(">ver\r\n".getBytes(), this.macAddr);
            }
        }
    }

    public int versinStr2Int(String verStr) {
        int iIntValue = 0;
        String[] rs = verStr.split("\\.");
        try {
            if (rs.length == 4) {
                iIntValue = Integer.valueOf(String.format("%02d%02d%02d", Integer.valueOf(rs[1]), Integer.valueOf(rs[2]), Integer.valueOf(rs[3]))).intValue();
            } else {
                iIntValue = Integer.valueOf(verStr.replaceAll(".", "").replaceAll("V", "").replaceAll("v", "")).intValue();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return iIntValue;
    }
}
