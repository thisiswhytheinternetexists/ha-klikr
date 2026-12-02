package com.etek.bluetoothlib.bluetooth;

import android.os.Handler;
import com.etek.bluetoothlib.util.KLog;
import java.lang.reflect.Array;

/* JADX INFO: loaded from: classes.dex */
public class IspUpdate {
    public static final byte ADDR_ERROR = 13;
    public static final byte ADDR_NOT_MAPPED = 14;
    public static final byte BUSY = 11;
    public static final byte CMD_LOCKED = 15;
    public static final byte CMD_NULL = -1;
    public static final String CMD_SEND_ERROR_CHARGING = "isp mode need charging be connected";
    public static final byte CMD_SUCCESS = 0;
    public static final byte CODE_READ_PROTECTION_ENABLED = 19;
    public static final byte COMPARE_ERROR = 10;
    public static final byte COUNT_ERROR = 6;
    public static final byte DST_ADDR_ERROR = 3;
    public static final byte DST_ADDR_NOT_MAPPED = 5;
    public static final byte INVALID_BAUD_RATE = 17;
    public static final byte INVALID_CODE = 16;
    public static final byte INVALID_COMMAND = 1;
    public static final byte INVALID_SECTOR = 7;
    public static final byte INVALID_STOP_BIT = 18;
    private static final String ISP_CMD_END = "\r\n";
    private static final String ISP_CMD_END_EXT = "\n\n";
    private static final String ISP_REPLY_OK = "OK";
    private static final String ISP_REPLY_RESEND = "RESEND";
    public static final byte ISP_STATE_ERASE = 2;
    private static final byte ISP_STATE_ERASE_OPTER = 3;
    private static final byte ISP_STATE_ERASE_OPTER_OK = 4;
    private static final byte ISP_STATE_ERASE_PREPARE = 1;
    private static final byte ISP_STATE_ERASE_PREPARE_OK = 2;
    public static final byte ISP_STATE_FINAL = 5;
    public static final byte ISP_STATE_GO_START = 4;
    public static final byte ISP_STATE_NONE = 0;
    public static final byte ISP_STATE_NOT_SEND_FILE_BEGIN = 9;
    public static final byte ISP_STATE_NOT_SEND_FILE_END = 11;
    public static final byte ISP_STATE_NOT_SEND_FILE_ING = 10;
    public static final byte ISP_STATE_READY = 1;
    private static final byte ISP_STATE_READY_ANSWER = 7;
    private static final byte ISP_STATE_READY_ANSWER_OK = 8;
    private static final byte ISP_STATE_READY_ASK = 1;
    private static final byte ISP_STATE_READY_ASK_OK = 2;
    private static final byte ISP_STATE_READY_FOR_ASK = 11;
    private static final byte ISP_STATE_READY_SET_MHZ = 5;
    private static final byte ISP_STATE_READY_SET_MHZ_OK = 6;
    private static final byte ISP_STATE_READY_SYNCHRONIZED = 3;
    private static final byte ISP_STATE_READY_SYNCHRONIZED_OK = 4;
    private static final byte ISP_STATE_READY_UNLOCK = 9;
    private static final byte ISP_STATE_READY_UNLOCK_OK = 10;
    public static final byte ISP_STATE_REPLY_ZERO = 8;
    public static final byte ISP_STATE_REST = 7;
    public static final byte ISP_STATE_SUCCESS = 6;
    public static final byte ISP_STATE_WRITE = 3;
    private static final byte ISP_STATE_WRITE_GO_START_CMD = 9;
    private static final byte ISP_STATE_WRITE_GO_START_CMD_OK = 10;
    private static final byte ISP_STATE_WRITE_PREPARE = 5;
    private static final byte ISP_STATE_WRITE_PREPARE_OK = 6;
    private static final byte ISP_STATE_WRITE_RAM_TO_FLASH = 7;
    private static final byte ISP_STATE_WRITE_RAM_TO_FLASH_OK = 8;
    private static final byte ISP_STATE_WRITE_TO_RAM_CMD = 1;
    private static final byte ISP_STATE_WRITE_TO_RAM_CMD_OK = 2;
    private static final byte ISP_STATE_WRITE_TO_RAM_DATA = 3;
    private static final byte ISP_STATE_WRITE_TO_RAM_DATA_63BYTE = 1;
    private static final byte ISP_STATE_WRITE_TO_RAM_DATA_63BYTE_OVER = 2;
    private static final byte ISP_STATE_WRITE_TO_RAM_DATA_CHECKSUM = 3;
    private static final byte ISP_STATE_WRITE_TO_RAM_DATA_CHECKSUM_ERROR = 5;
    private static final byte ISP_STATE_WRITE_TO_RAM_DATA_CHECKSUM_OK = 4;
    private static final byte ISP_STATE_WRITE_TO_RAM_DATA_OK = 4;
    private static final byte ISP_STATE_WRITE_TO_RAM_DATA_OVER = 6;
    public static final byte PARAM_ERROR = 12;
    public static final byte SECTOR_NOT_BLANK = 8;
    public static final byte SECTOR_NOT_PREPARED_FOR_WRITE_OPERATION = 9;
    public static final byte SRC_ADDR_ERROR = 2;
    public static final byte SRC_ADDR_NOT_MAPPED = 4;
    private static final String[] StrIspCmd = {">isp", "?", "Synchronized", "U 23130", "E", "W", "P", "C", "A", "G", "ESC"};
    private static final String TAG = "IspUpdate";
    private String mFileName;
    private boolean isAnswer = false;
    private final int RAM_START_ADDR = 268439552;
    private final int RAM_MAX_LEN = 1024;
    private final int FLASH_START_ADDR = 0;
    private final byte UUCODE_MAX_CHAR = 42;
    private final byte UUCODE_MAX_SEND_COUNT = 20;
    private final byte UUCODE_PACK_LEN = 59;
    private final int GO_START_ADDR = 31744;
    private final String GO_START_CMD = "0`4@\"20%@_N<,[0#@!`#Z!0``\r\n";
    private final String GO_START_CMD_CHECK = "1462\r\n";
    private final byte GO_START_CMD_LEN = 16;
    private final int GO_START_ARM_ADDR = 268435456;
    private byte mAskCount = 0;
    private byte mAskCountQ = 0;
    private boolean isRest = false;
    private short mUpdateProgress = 0;
    private short mReadyProgress = 0;
    private OpterStateData mOpterStateData = new OpterStateData();
    private int mOpterPiecesIdx = 0;
    private EnumIspCmd mLastIspCmd = null;
    private ControlDeviceCallBack mWriteDataCallBack = null;
    private Handler mHandler = new Handler();
    private byte repeatCount = 0;
    private Runnable mRepeatDataTask = new Runnable() { // from class: com.etek.bluetoothlib.bluetooth.IspUpdate.2
        @Override // java.lang.Runnable
        public void run() {
            IspUpdate.this.PrintfLn("****** mRepeatDataTask opterRestData repeatCount:*****" + ((int) IspUpdate.this.repeatCount));
            if (BodyTonerCmdFormater.getPushReceivedZeroCount() >= 2) {
                if (IspUpdate.this.mOpterPiecesIdx >= 0) {
                    if (IspUpdate.this.mOpterStateData.mFirstState == 3) {
                        IspUpdate.this.mOpterStateData.mFirstState = (byte) 5;
                        if (IspUpdate.this.mWriteDataCallBack != null) {
                            IspUpdate.this.mWriteDataCallBack.sendUpdateInfo((byte) 8, 0, "send data time out!");
                            return;
                        }
                        return;
                    }
                    IspUpdate.this.mOpterStateData.mFirstState = (byte) 5;
                    if (IspUpdate.this.mWriteDataCallBack != null) {
                        IspUpdate.this.mWriteDataCallBack.sendUpdateInfo((byte) 8, 0, "send data time out!");
                        return;
                    }
                    return;
                }
                IspUpdate.this.mOpterStateData.mFirstState = (byte) 6;
                if (IspUpdate.this.mWriteDataCallBack != null) {
                    IspUpdate.this.mWriteDataCallBack.sendUpdateInfo(IspUpdate.this.mOpterStateData.mFirstState, 100, null);
                    return;
                }
                return;
            }
            if (IspUpdate.this.repeatCount < 6) {
                if (IspUpdate.this.repeatCount < 3 || IspUpdate.this.mOpterStateData.mFirstState != 4 || IspUpdate.this.mOpterStateData.mSecondState != 3) {
                    if (IspUpdate.this.opterRestData()) {
                        IspUpdate.this.repeatSendData();
                    }
                } else {
                    IspUpdate.this.mOpterStateData.mFirstState = (byte) 6;
                    if (IspUpdate.this.mWriteDataCallBack != null) {
                        IspUpdate.this.mWriteDataCallBack.sendUpdateInfo(IspUpdate.this.mOpterStateData.mFirstState, 100, null);
                    }
                }
            } else {
                IspUpdate.this.mOpterStateData.mFirstState = (byte) 5;
                if (IspUpdate.this.mWriteDataCallBack != null) {
                    IspUpdate.this.mWriteDataCallBack.sendUpdateInfo((byte) 5, 0, "send data time out!");
                }
            }
            IspUpdate.access$608(IspUpdate.this);
        }
    };

    public enum EnumIspCmd {
        ISP_CMD_UPDATE_MODE,
        ISP_CMD_BEGIN_UPDATE_MODEL,
        ISP_CMD_SYNCHRONIZED,
        ISP_CMD_UNLOCK,
        ISP_CMD_ERASE_SECTOR,
        ISP_CMD_WRITE_RAM,
        ISP_CMD_PREPARE_SECTOR,
        ISP_CMD_COPY_RAM2FLASH,
        ISP_CMD_ANSWER,
        ISP_CMD_GO_START,
        ISP_CMD_ESC
    }

    static /* synthetic */ byte access$608(IspUpdate x0) {
        byte b = x0.repeatCount;
        x0.repeatCount = (byte) (b + 1);
        return b;
    }

    private class OpterStateData {
        byte mFirstState;
        String mGroupCheckSum;
        byte[][] mGroupData;
        byte[] mPiecesData;
        byte mSecondState;
        int mSendGroupIdx;
        int mSendLineIdx;
        int mSendPiecesIdx;
        byte mWirteDataState;

        private OpterStateData() {
        }

        void initOpterData(int maxPieces, int maxPiecesSize) {
            this.mSendPiecesIdx = maxPieces;
            this.mSendGroupIdx = 0;
            this.mSendLineIdx = 0;
        }

        private void checkData(byte[] data) {
            int value = 0;
            for (int i = 0; i < 28; i += 4) {
                value += IspUpdate.byteArrayToIntH(data, i);
            }
            byte[] _check = IspUpdate.intToByteArrayH((value ^ (-1)) + 1);
            IspUpdate.this.printForTest(_check);
            for (int i2 = 0; i2 < 4; i2++) {
                data[i2 + 28] = _check[i2];
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        public boolean initPiecesData(byte[] data, int piecesIdx) {
            if (data == null || piecesIdx > 28) {
                return false;
            }
            this.mPiecesData = data;
            this.mSendPiecesIdx = piecesIdx;
            this.mSendGroupIdx = 0;
            if (piecesIdx == 0) {
                IspUpdate.this.PrintfLn("******************************************************");
                checkData(data);
                IspUpdate.this.PrintfLn("******************************************************");
            }
            return true;
        }

        boolean initGroupData(int groupIdx) {
            this.mSendGroupIdx = groupIdx;
            this.mSendLineIdx = 0;
            this.mGroupCheckSum = null;
            int _len = groupIdx * 840;
            if (_len >= this.mPiecesData.length) {
                return false;
            }
            int len = Math.min(840, this.mPiecesData.length - _len);
            byte[] _data = new byte[len];
            System.arraycopy(this.mPiecesData, _len, _data, 0, len);
            this.mGroupData = getGroupData(_data, len);
            this.mGroupCheckSum = IspUpdate.this.sumCheck(_data) + IspUpdate.ISP_CMD_END;
            return true;
        }

        byte[] getLineData(int lineIdx) {
            this.mSendLineIdx = lineIdx;
            if (lineIdx < this.mGroupData.length) {
                return this.mGroupData[lineIdx];
            }
            return null;
        }

        byte[] getGroupSumCheck() {
            if (this.mGroupCheckSum != null) {
                return this.mGroupCheckSum.getBytes();
            }
            return null;
        }

        int getCurOpterFlshIdx() {
            return this.mSendPiecesIdx / 4;
        }

        int getCurFlashAddr() {
            return (this.mSendPiecesIdx * 1024) + 0;
        }

        int getCurFlashCopyLen() {
            if (this.mPiecesData != null) {
                return this.mPiecesData.length;
            }
            return 0;
        }

        public byte[][] getGroupData(byte[] data, int len) {
            if (data == null) {
                return (byte[][]) null;
            }
            int _len = Math.min(data.length, len);
            int _arrCount = _len / 42;
            if (_len % 42 > 0) {
                _arrCount++;
            }
            byte[][] writeData = (byte[][]) Array.newInstance((Class<?>) Byte.TYPE, _arrCount, 59);
            int nbytes = _len;
            int count = 0;
            while (nbytes > 0) {
                int n = Math.min(42, nbytes);
                nbytes -= n;
                if (n < 42) {
                    int _l = n / 3;
                    if (n % 3 != 0) {
                        _l++;
                    }
                    writeData[count] = new byte[(_l * 4) + 3];
                    IspUpdate.this.PrintfLn(" n:" + n + " _l:" + _l + "=" + (_l * 4) + 3);
                }
                int j = 0 + 1;
                writeData[count][0] = IspUpdate.this.ENCODE_BYTE((byte) n);
                for (int i = count * 42; i < (count * 42) + n; i += 3) {
                    byte ch1 = data[i];
                    byte ch2 = i + 1 < data.length ? data[i + 1] : (byte) 0;
                    byte ch3 = i + 2 < data.length ? data[i + 2] : (byte) 0;
                    int j2 = j + 1;
                    writeData[count][j] = IspUpdate.this.ENCODE_BYTE((ch1 & 252) >> 2);
                    int j3 = j2 + 1;
                    writeData[count][j2] = IspUpdate.this.ENCODE_BYTE(((ch1 & 3) << 4) + ((ch2 & 240) >> 4));
                    int j4 = j3 + 1;
                    writeData[count][j3] = IspUpdate.this.ENCODE_BYTE(((ch2 & 15) << 2) + ((ch3 & 192) >> 6));
                    j = j4 + 1;
                    writeData[count][j4] = IspUpdate.this.ENCODE_BYTE(ch3 & 63);
                }
                int j5 = j + 1;
                writeData[count][j] = 13;
                int i2 = j5 + 1;
                writeData[count][j5] = 10;
                count++;
            }
            return writeData;
        }
    }

    public void setWriteData2Device_CallBack(ControlDeviceCallBack callBack) {
        this.mWriteDataCallBack = callBack;
    }

    public boolean opterReadDataFromDevice(byte[] data) {
        return false;
    }

    public IspUpdate(String fileName) {
        this.mFileName = fileName;
    }

    public boolean getIsUpdateIng() {
        return (this.mOpterStateData.mFirstState == 5 || this.mOpterStateData.mFirstState == 6) ? false : true;
    }

    private boolean opterUpdateReady(OpterStateData opterState) {
        if (opterState.mFirstState == 1) {
            switch (opterState.mSecondState) {
                case 0:
                case 1:
                    opterState.mSecondState = (byte) 1;
                    return sendCmd2BeginUpdate();
                case 2:
                    opterState.mSecondState = (byte) 3;
                    try {
                        PrintfLn("*****ISP_STATE_READY_ASK_OK sleep ************8  ");
                        Thread.sleep(1000L);
                        break;
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                    return sendCmd2Synchronized();
                case 3:
                    return sendCmd2Synchronized();
                case 4:
                    opterState.mSecondState = (byte) 5;
                    return sendCmd2CpuMHz();
                case 5:
                    return sendCmd2CpuMHz();
                case 6:
                    opterState.mSecondState = (byte) 7;
                    return sendCmd2Answer(this.isAnswer);
                case 7:
                    return sendCmd2Answer(this.isAnswer);
                case 8:
                    opterState.mSecondState = (byte) 9;
                    return sendCmd2UnLock();
                case 9:
                    return sendCmd2UnLock();
                case 10:
                    opterState.mFirstState = (byte) 2;
                    opterState.mSecondState = (byte) 1;
                    return opterUpdateErase(opterState);
                case 11:
                    return sendCmd2BeginUpdate();
            }
        }
        return false;
    }

    private boolean opterUpdateErase(OpterStateData opterState) {
        if (opterState.mFirstState == 2) {
            switch (opterState.mSecondState) {
                case 0:
                case 1:
                    return sendCmd2PrepareSector(0, 7);
                case 2:
                    opterState.mSecondState = (byte) 3;
                    return sendCmd2EraseSector(0, 7);
                case 3:
                    return sendCmd2EraseSector(0, 7);
                case 4:
                    if (this.isRest) {
                        opterState.mFirstState = (byte) 4;
                        opterState.mSecondState = (byte) 0;
                        opterGoStart(this.mOpterStateData);
                        return true;
                    }
                    opterState.mFirstState = (byte) 3;
                    opterState.mSecondState = (byte) 1;
                    return opterUpdateWrite(opterState);
            }
        }
        return false;
    }

    private boolean opterUpdateWrite(OpterStateData opterState) {
        PrintfLn(" opterUpdateWrite mFirstState:" + ((int) this.mOpterStateData.mFirstState) + " mSecondState:" + ((int) this.mOpterStateData.mSecondState) + " mWirteDataState:" + ((int) this.mOpterStateData.mWirteDataState));
        if (opterState.mFirstState == 3) {
            switch (opterState.mSecondState) {
                case 1:
                    PrintfLn(" opterUpdateWrite mOpterPiecesIdx:" + this.mOpterPiecesIdx);
                    if (this.mOpterPiecesIdx >= 0) {
                        PrintfLn(" opterUpdateWrite mOpterPiecesIdx:" + this.mOpterPiecesIdx + " MAX_BLOCK_UPGRADE:" + FWDataSource.MAX_BLOCK_UPGRADE);
                        byte[] data = new byte[FWDataSource.MAX_BLOCK_UPGRADE];
                        int len = FWDataSource.getInstance().getFWDataPart(this.mOpterPiecesIdx, data, 0, FWDataSource.MAX_BLOCK_UPGRADE);
                        PrintfLn(" opterUpdateWrite data:" + data + " len:" + len);
                        if (len < FWDataSource.MAX_BLOCK_UPGRADE) {
                            for (int i = len; i < FWDataSource.MAX_BLOCK_UPGRADE; i++) {
                                data[i] = -1;
                            }
                        }
                        if (opterState.initPiecesData(data, this.mOpterPiecesIdx)) {
                            return sendCmd2WriteRam(268439552, data.length);
                        }
                    } else {
                        opterState.mFirstState = (byte) 4;
                        opterState.mSecondState = (byte) 0;
                        opterGoStart(this.mOpterStateData);
                        return true;
                    }
                case 3:
                    return opterUpdateWriteRamData(opterState);
                case 4:
                    opterState.mSecondState = (byte) 5;
                    return sendCmd2PrepareSector(opterState.getCurOpterFlshIdx(), opterState.getCurOpterFlshIdx());
                case 5:
                    return sendCmd2PrepareSector(opterState.getCurOpterFlshIdx(), opterState.getCurOpterFlshIdx());
                case 6:
                    opterState.mSecondState = (byte) 7;
                    return sendCmd2CopyRam2Flase(opterState.getCurFlashAddr(), 268439552, opterState.getCurFlashCopyLen());
                case 7:
                    return sendCmd2CopyRam2Flase(opterState.getCurFlashAddr(), 268439552, opterState.getCurFlashCopyLen());
                case 8:
                    opterState.mSecondState = (byte) 1;
                    this.mOpterPiecesIdx--;
                    return opterUpdateWrite(opterState);
            }
            opterState.mSecondState = (byte) 3;
            opterState.mWirteDataState = (byte) 0;
            return opterUpdateWriteRamData(opterState);
        }
        return false;
    }

    /* JADX WARN: Type inference failed for: r1v4, types: [com.etek.bluetoothlib.bluetooth.IspUpdate$1] */
    private boolean opterGoStart(OpterStateData opterState) {
        PrintfLn(" opterGoStart mFirstState:" + ((int) this.mOpterStateData.mFirstState) + " mSecondState:" + ((int) this.mOpterStateData.mSecondState) + " mWirteDataState:" + ((int) this.mOpterStateData.mWirteDataState));
        if (opterState.mFirstState == 4) {
            switch (opterState.mSecondState) {
                case 0:
                    return sendCmd2UnLock();
                case 1:
                    PrintfLn(" opterGoStart ISP_STATE_WRITE_TO_RAM_CMD...");
                    sendCmd2WriteRam(268435456, 16);
                    break;
                case 3:
                    sendData2Device("0`4@\"20%@_N<,[0#@!`#Z!0``\r\n".getBytes());
                    return sendData2Device("1462\r\n".getBytes());
                case 4:
                    opterState.mSecondState = (byte) 9;
                    sendCmd2GoStart();
                    return true;
                case 5:
                    return sendCmd2PrepareSector(7, 7);
                case 6:
                    opterState.mSecondState = (byte) 7;
                    return sendCmd2CopyRam2Flase(31744, 268439552, 16);
                case 7:
                    return sendCmd2CopyRam2Flase(31744, 268439552, 16);
                case 8:
                    opterState.mSecondState = (byte) 9;
                    sendCmd2GoStart();
                    if (this.mWriteDataCallBack == null) {
                        return true;
                    }
                    this.mWriteDataCallBack.sendUpdateInfo(opterState.mFirstState, 100, null);
                    return true;
                case 9:
                    return sendCmd2GoStart();
                case 10:
                    if (this.isRest) {
                        this.isRest = false;
                        opterState.mFirstState = (byte) 7;
                        new Thread() { // from class: com.etek.bluetoothlib.bluetooth.IspUpdate.1
                            @Override // java.lang.Thread, java.lang.Runnable
                            public void run() {
                                IspUpdate.this.restUpdate();
                            }
                        }.start();
                        return true;
                    }
                    opterState.mFirstState = (byte) 6;
                    if (this.mWriteDataCallBack == null) {
                        return true;
                    }
                    this.mWriteDataCallBack.sendUpdateInfo(opterState.mFirstState, 100, null);
                    return true;
            }
            opterState.mSecondState = (byte) 3;
            opterState.mWirteDataState = (byte) 0;
            return opterGoStart(opterState);
        }
        return false;
    }

    private boolean opterUpdateWriteRamData(OpterStateData opterState) {
        PrintfLn(" opterUpdateWriteRamData mFirstState:" + ((int) this.mOpterStateData.mFirstState) + " mSecondState:" + ((int) this.mOpterStateData.mSecondState) + " mWirteDataState:" + ((int) this.mOpterStateData.mWirteDataState));
        switch (opterState.mWirteDataState) {
            case 0:
                PrintfLn(" opterUpdateWriteRamData mSendGroupIdx:" + opterState.mSendGroupIdx);
                if (!opterState.initGroupData(opterState.mSendGroupIdx)) {
                    opterState.mWirteDataState = (byte) 6;
                    opterState.mSecondState = (byte) 4;
                    return opterUpdateWrite(opterState);
                }
                opterState.mSendLineIdx = 0;
                opterState.mWirteDataState = (byte) 1;
                break;
            case 1:
                if (this.isAnswer) {
                    PrintfLn(" opterUpdateWriteRamData ISP_STATE_WRITE_TO_RAM_DATA_63BYTE mSendGroupIdx:" + opterState.mSendGroupIdx + " mSendLineIdx:" + opterState.mSendLineIdx + " mSendPiecesIdx:" + opterState.mSendPiecesIdx);
                    byte[] _lineData = opterState.getLineData(opterState.mSendLineIdx);
                    if (_lineData != null) {
                        return sendData2Device(_lineData);
                    }
                    opterState.mWirteDataState = (byte) 3;
                    opterState.mSendLineIdx = 0;
                    return opterUpdateWriteRamData(opterState);
                }
                PrintfLn(" opterUpdateWriteRamData not isAnswer ISP_STATE_WRITE_TO_RAM_DATA_63BYTE mSendGroupIdx:" + opterState.mSendGroupIdx + " mSendPiecesIdx:" + opterState.mSendPiecesIdx);
                for (int i = 0; i <= 20; i++) {
                    byte[] _lineData2 = opterState.getLineData(i);
                    if (_lineData2 != null) {
                        sendData2Device(_lineData2);
                        sendCurProgress2UI();
                    } else {
                        opterState.mWirteDataState = (byte) 3;
                        opterState.mSendLineIdx = 0;
                        return opterUpdateWriteRamData(opterState);
                    }
                }
                break;
            case 2:
                opterState.mSendLineIdx++;
                opterState.mWirteDataState = (byte) 1;
                return opterUpdateWriteRamData(opterState);
            case 3:
                byte[] _data = opterState.getGroupSumCheck();
                PrintfLn(" opterUpdateWriteRamData _data:" + _data + " mGroupCheckSum:" + opterState.mGroupCheckSum);
                if (_data != null) {
                    return sendData2Device(_data);
                }
                return false;
            case 4:
                opterState.mWirteDataState = (byte) 0;
                opterState.mSendGroupIdx++;
                return opterUpdateWriteRamData(opterState);
            case 5:
                opterState.mWirteDataState = (byte) 1;
                return opterUpdateWriteRamData(opterState);
            default:
                return false;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean opterRestData() {
        PrintfLn(" opterRestData mFirstState:" + ((int) this.mOpterStateData.mFirstState) + " mSecondState:" + ((int) this.mOpterStateData.mSecondState) + " mWirteDataState:" + ((int) this.mOpterStateData.mWirteDataState));
        switch (this.mOpterStateData.mFirstState) {
            case 1:
                sendCurReadyProgress2UI();
                return opterUpdateReady(this.mOpterStateData);
            case 2:
                sendCurReadyProgress2UI();
                return opterUpdateErase(this.mOpterStateData);
            case 3:
                sendCurProgress2UI();
                return opterUpdateWrite(this.mOpterStateData);
            case 4:
                return opterGoStart(this.mOpterStateData);
            default:
                return false;
        }
    }

    private void sendCurProgress2UI() {
        if (this.mOpterStateData.mFirstState < 3) {
            sendCurReadyProgress2UI();
            return;
        }
        int _updateProgress = getCurProgress();
        if (_updateProgress > this.mUpdateProgress) {
            this.mUpdateProgress = (short) _updateProgress;
            if (this.mWriteDataCallBack != null) {
                this.mWriteDataCallBack.sendUpdateInfo(this.mOpterStateData.mFirstState, this.mUpdateProgress, null);
            }
        }
    }

    private void sendCurReadyProgress2UI() {
        if (this.mWriteDataCallBack != null) {
            ControlDeviceCallBack controlDeviceCallBack = this.mWriteDataCallBack;
            byte b = this.mOpterStateData.mFirstState;
            short s = this.mReadyProgress;
            this.mReadyProgress = (short) (s + 1);
            controlDeviceCallBack.sendUpdateInfo(b, s, null);
        }
    }

    private int getCurProgress() {
        int _groupIdx;
        int _total = FWDataSource.getInstance().getMaxPieces();
        if (_total > 0) {
            int idx = this.mOpterStateData.mSendPiecesIdx - 1;
            if (idx < 0) {
            }
            if (this.mOpterStateData.mSendGroupIdx > 1) {
                _groupIdx = 1;
            } else {
                _groupIdx = this.mOpterStateData.mSendGroupIdx;
            }
            int _sendLine = (((_total - this.mOpterStateData.mSendPiecesIdx) - 1) * 25) + (_groupIdx * 20) + this.mOpterStateData.mSendLineIdx;
            return (int) ((_sendLine / (_total * 25)) * 100.0f);
        }
        return 0;
    }

    public boolean beginUpdate(boolean isIspModel) {
        PrintfLn("beginUpdate mFileName:" + this.mFileName + " isIspModel:" + isIspModel);
        this.mOpterPiecesIdx = 0;
        if (this.mFileName == null) {
            this.mFileName = "BluetensX.bin";
        }
        if (this.mWriteDataCallBack != null) {
            this.mWriteDataCallBack.sendUpdateInfo((byte) 0, 0, null);
        }
        if (this.mFileName != null) {
            FWDataSource fwds = FWDataSource.getInstance();
            if (fwds.load(this.mFileName, 1024, 0)) {
                this.mOpterStateData.initOpterData(fwds.getMaxPieces(), 1024);
                this.mOpterPiecesIdx = fwds.getMaxPieces() - 1;
                PrintfLn(" beginUpdate mOpterPiecesIdx:" + this.mOpterPiecesIdx);
            } else {
                PrintfLn(" beginUpdate load file is final!");
            }
        }
        this.mUpdateProgress = (short) 0;
        this.mReadyProgress = (short) 0;
        if (isIspModel) {
            this.mOpterStateData.mFirstState = (byte) 1;
            this.mOpterStateData.mSecondState = (byte) 3;
            opterRestData();
            this.mAskCount = (byte) 0;
            this.mAskCountQ = (byte) 0;
            int n = 0;
            while (n < 5) {
                try {
                    Thread.sleep(3000L);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                if (this.mOpterStateData.mFirstState != 1 || this.mOpterStateData.mSecondState != 3) {
                    return true;
                }
                if (n == 0) {
                    this.mOpterStateData.mFirstState = (byte) 1;
                    this.mOpterStateData.mSecondState = (byte) 1;
                }
                delRepeatSendData();
                opterRestData();
                n++;
            }
        } else {
            this.mOpterStateData.mFirstState = (byte) 1;
            this.mOpterStateData.mSecondState = (byte) 1;
            this.mAskCount = (byte) 0;
            this.mAskCountQ = (byte) 0;
            this.isRest = true;
            int n2 = 0;
            while (n2 < 5) {
                try {
                    Thread.sleep(3000L);
                } catch (InterruptedException e2) {
                    e2.printStackTrace();
                }
                if (this.mOpterStateData.mFirstState != 1 || this.mOpterStateData.mSecondState != 1) {
                    return true;
                }
                delRepeatSendData();
                if (n2 == 1) {
                    sendCmd2UpdateModel();
                } else {
                    opterRestData();
                }
                n2++;
            }
        }
        if (BodyTonerCmdFormater.getPushReceivedZeroCount() >= 2) {
            if (this.mWriteDataCallBack != null) {
                this.mWriteDataCallBack.sendUpdateInfo((byte) 8, 0, "send data time out!");
            }
            this.mOpterStateData.mFirstState = (byte) 5;
        } else {
            if (this.mWriteDataCallBack != null) {
                this.mWriteDataCallBack.sendUpdateInfo((byte) 5, 0, "ready time out!");
            }
            this.mOpterStateData.mFirstState = (byte) 5;
        }
        return false;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean restUpdate() {
        try {
            Thread.sleep(2000L);
        } catch (InterruptedException e1) {
            e1.printStackTrace();
        }
        this.mUpdateProgress = (short) 0;
        this.mOpterStateData.mFirstState = (byte) 1;
        this.mOpterStateData.mSecondState = (byte) 1;
        delRepeatSendData();
        opterRestData();
        this.mAskCount = (byte) 0;
        this.mAskCountQ = (byte) 0;
        int n = 0;
        while (n < 3) {
            try {
                Thread.sleep(4000L);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
            if (this.mOpterStateData.mFirstState != 1 || this.mOpterStateData.mSecondState != 1) {
                return true;
            }
            delRepeatSendData();
            opterRestData();
            n++;
        }
        if (BodyTonerCmdFormater.getPushReceivedZeroCount() >= 2) {
            if (this.mWriteDataCallBack != null) {
                this.mWriteDataCallBack.sendUpdateInfo((byte) 8, 0, "send data time out!");
            }
            this.mOpterStateData.mFirstState = (byte) 5;
        } else {
            if (this.mWriteDataCallBack != null) {
                this.mWriteDataCallBack.sendUpdateInfo((byte) 5, 0, "ready time out!");
            }
            this.mOpterStateData.mFirstState = (byte) 5;
        }
        return false;
    }

    private boolean sendCmd2Device(String cmd) {
        if (this.mWriteDataCallBack == null || cmd == null || cmd.isEmpty()) {
            return false;
        }
        String sendCmd = cmd + ISP_CMD_END;
        return this.mWriteDataCallBack.writeData(sendCmd.getBytes());
    }

    private boolean sendData2Device(byte[] data) {
        if (this.mWriteDataCallBack == null || data == null) {
            return false;
        }
        return this.mWriteDataCallBack.writeData(data);
    }

    public boolean sendCmd2UpdateModel() {
        this.mLastIspCmd = EnumIspCmd.ISP_CMD_UPDATE_MODE;
        return sendCmd2Device(StrIspCmd[EnumIspCmd.ISP_CMD_UPDATE_MODE.ordinal()]);
    }

    public boolean sendCmd2BeginUpdate() {
        this.mLastIspCmd = EnumIspCmd.ISP_CMD_BEGIN_UPDATE_MODEL;
        if (this.mWriteDataCallBack == null) {
            return false;
        }
        String sendCmd = StrIspCmd[EnumIspCmd.ISP_CMD_BEGIN_UPDATE_MODEL.ordinal()];
        return this.mWriteDataCallBack.writeData(sendCmd.getBytes());
    }

    private boolean sendCmd2Synchronized() {
        this.mLastIspCmd = EnumIspCmd.ISP_CMD_SYNCHRONIZED;
        return sendCmd2Device(StrIspCmd[EnumIspCmd.ISP_CMD_SYNCHRONIZED.ordinal()]);
    }

    private boolean sendCmd2CpuMHz() {
        this.mLastIspCmd = EnumIspCmd.ISP_CMD_SYNCHRONIZED;
        return sendCmd2Device("12000");
    }

    private boolean sendCmd2Answer(boolean isAnswer) {
        String cmdStr;
        this.mLastIspCmd = EnumIspCmd.ISP_CMD_ANSWER;
        if (isAnswer) {
            cmdStr = StrIspCmd[EnumIspCmd.ISP_CMD_ANSWER.ordinal()] + " 1";
        } else {
            cmdStr = StrIspCmd[EnumIspCmd.ISP_CMD_ANSWER.ordinal()] + " 0";
        }
        return sendCmd2Device(cmdStr);
    }

    private boolean sendCmd2UnLock() {
        this.mLastIspCmd = EnumIspCmd.ISP_CMD_UNLOCK;
        return sendCmd2Device(StrIspCmd[EnumIspCmd.ISP_CMD_UNLOCK.ordinal()]);
    }

    private boolean sendCmd2EraseSector(int startIdx, int endIdx) {
        this.mLastIspCmd = EnumIspCmd.ISP_CMD_ERASE_SECTOR;
        return sendCmd2Device(StrIspCmd[EnumIspCmd.ISP_CMD_ERASE_SECTOR.ordinal()] + " " + startIdx + " " + endIdx);
    }

    private boolean sendCmd2WriteRam(int startAddr, int wirteLen) {
        this.mLastIspCmd = EnumIspCmd.ISP_CMD_WRITE_RAM;
        return sendCmd2Device(StrIspCmd[EnumIspCmd.ISP_CMD_WRITE_RAM.ordinal()] + " " + startAddr + " " + wirteLen);
    }

    private boolean sendCmd2GoStart() {
        this.mLastIspCmd = EnumIspCmd.ISP_CMD_GO_START;
        return sendCmd2Device(StrIspCmd[EnumIspCmd.ISP_CMD_GO_START.ordinal()] + " 268435456 T");
    }

    public boolean startSendCmd2GoStart() {
        if (this.mFileName != null) {
            FWDataSource fwds = FWDataSource.getInstance();
            if (fwds.load(this.mFileName, 1024, 0)) {
                this.mOpterStateData.initOpterData(fwds.getMaxPieces(), 1024);
                this.mOpterPiecesIdx = fwds.getMaxPieces() - 1;
                PrintfLn(" beginUpdate mOpterPiecesIdx:" + this.mOpterPiecesIdx);
            } else {
                PrintfLn(" beginUpdate load file is final!");
            }
        }
        this.mUpdateProgress = (short) 0;
        this.mReadyProgress = (short) 0;
        this.mOpterStateData.mFirstState = (byte) 4;
        this.mOpterStateData.mSecondState = (byte) 0;
        this.isRest = true;
        if (!opterGoStart(this.mOpterStateData)) {
            return false;
        }
        repeatSendData();
        return true;
    }

    private boolean sendCmd2PrepareSector(int beginIdx, int endIdx) {
        this.mLastIspCmd = EnumIspCmd.ISP_CMD_PREPARE_SECTOR;
        return sendCmd2Device(StrIspCmd[EnumIspCmd.ISP_CMD_PREPARE_SECTOR.ordinal()] + " " + beginIdx + " " + endIdx);
    }

    private boolean sendCmd2CopyRam2Flase(int flashAddr, int ramAddr, int dataLen) {
        int _len;
        this.mLastIspCmd = EnumIspCmd.ISP_CMD_COPY_RAM2FLASH;
        if (dataLen <= 256) {
            _len = 256;
        } else if (dataLen <= 512) {
            _len = 512;
        } else if (dataLen <= 1024) {
            _len = 1024;
        } else {
            _len = 4096;
        }
        PrintfLn("sendCmd2CopyRam2Flase daaLen:" + dataLen + " len:" + _len);
        return sendCmd2Device(StrIspCmd[EnumIspCmd.ISP_CMD_COPY_RAM2FLASH.ordinal()] + " " + flashAddr + " " + ramAddr + " " + _len);
    }

    public void resolveReadData(byte[] data) {
        PrintfLn(" resolveReadData data len:" + data.length + " str:" + new String(data));
        if (this.mOpterStateData.mFirstState == 3 && this.mOpterStateData.mSecondState == 3 && this.mOpterStateData.mWirteDataState == 1) {
            this.mOpterStateData.mWirteDataState = (byte) 2;
            delRepeatSendData();
            opterRestData();
            return;
        }
        if (data.length > 20) {
            if (new String(data).contains("isp mode need charger be connected")) {
                this.mOpterStateData.mFirstState = (byte) 5;
                return;
            } else {
                if ((this.mOpterStateData.mFirstState == 0 || 1 == this.mOpterStateData.mFirstState) && new String(data).contains(CMD_SEND_ERROR_CHARGING)) {
                    this.mOpterStateData.mFirstState = (byte) 5;
                    return;
                }
                return;
            }
        }
        boolean isOpter = false;
        String _strdata = new String(data);
        PrintfLn(" resolveReadData _strdata:" + _strdata);
        if (_strdata.contains("AT+NAME")) {
            this.mOpterStateData.mFirstState = (byte) 1;
            this.mOpterStateData.mSecondState = (byte) 1;
            isOpter = true;
        } else if (_strdata.contains(StrIspCmd[EnumIspCmd.ISP_CMD_SYNCHRONIZED.ordinal()] + ISP_CMD_END) && (this.mOpterStateData.mFirstState == 1 || this.mOpterStateData.mFirstState == 0)) {
            PrintfLn(" resolveReadData ISP_CMD_SYNCHRONIZED 1 isOpter:false mFirstState:" + ((int) this.mOpterStateData.mFirstState) + " mSecondState:" + ((int) this.mOpterStateData.mSecondState));
            if (this.mOpterStateData.mFirstState == 1) {
                if (this.mOpterStateData.mSecondState == 1 || this.mOpterStateData.mSecondState == 11) {
                    this.mOpterStateData.mSecondState = (byte) 2;
                    isOpter = true;
                }
            } else {
                this.mOpterStateData.mFirstState = (byte) 1;
                this.mOpterStateData.mSecondState = (byte) 1;
                isOpter = true;
            }
            PrintfLn(" resolveReadData ISP_CMD_SYNCHRONIZED 2 isOpter:" + isOpter + " mFirstState:" + ((int) this.mOpterStateData.mFirstState) + " mSecondState:" + ((int) this.mOpterStateData.mSecondState));
        } else if ((_strdata.contains(StrIspCmd[EnumIspCmd.ISP_CMD_BEGIN_UPDATE_MODEL.ordinal()] + ISP_CMD_END) || _strdata.contains(StrIspCmd[EnumIspCmd.ISP_CMD_BEGIN_UPDATE_MODEL.ordinal()] + ISP_CMD_END_EXT) || _strdata.equals(StrIspCmd[EnumIspCmd.ISP_CMD_BEGIN_UPDATE_MODEL.ordinal()])) && (this.mOpterStateData.mFirstState == 1 || this.mOpterStateData.mFirstState == 0 || !this.isAnswer)) {
            this.mOpterStateData.mSecondState = (byte) 11;
            isOpter = true;
        } else if ((!_strdata.startsWith(StrIspCmd[EnumIspCmd.ISP_CMD_UNLOCK.ordinal()] + " ") || this.mOpterStateData.mFirstState != 1) && ((!_strdata.startsWith(StrIspCmd[EnumIspCmd.ISP_CMD_ERASE_SECTOR.ordinal()] + " ") || this.mOpterStateData.mFirstState != 2) && ((!_strdata.startsWith(StrIspCmd[EnumIspCmd.ISP_CMD_WRITE_RAM.ordinal()] + " ") || this.mOpterStateData.mFirstState != 3) && ((!_strdata.startsWith(StrIspCmd[EnumIspCmd.ISP_CMD_PREPARE_SECTOR.ordinal()] + " ") || (this.mOpterStateData.mFirstState != 3 && this.mOpterStateData.mFirstState != 2)) && ((!_strdata.startsWith(StrIspCmd[EnumIspCmd.ISP_CMD_COPY_RAM2FLASH.ordinal()] + " ") || this.mOpterStateData.mFirstState != 3) && (!_strdata.startsWith(StrIspCmd[EnumIspCmd.ISP_CMD_ANSWER.ordinal()] + " ") || this.mOpterStateData.mFirstState != 1)))))) {
            if (_strdata.startsWith(ISP_REPLY_OK)) {
                if (this.mOpterStateData.mFirstState == 3 && this.mOpterStateData.mSecondState == 3) {
                    OpterStateData opterStateData = this.mOpterStateData;
                    opterStateData.mWirteDataState = (byte) (opterStateData.mWirteDataState + 1);
                } else {
                    OpterStateData opterStateData2 = this.mOpterStateData;
                    opterStateData2.mSecondState = (byte) (opterStateData2.mSecondState + 1);
                }
                isOpter = true;
            } else if (_strdata.startsWith(ISP_REPLY_RESEND)) {
                if (this.mOpterStateData.mFirstState == 3 && this.mOpterStateData.mSecondState == 3 && this.mOpterStateData.mWirteDataState == 3) {
                    this.mOpterStateData.mWirteDataState = (byte) 5;
                }
                isOpter = true;
            } else if (data.length < 6) {
                int _state = 1;
                try {
                    _state = Integer.valueOf(_strdata.replace(ISP_CMD_END, "")).intValue();
                } catch (Exception e) {
                    e.printStackTrace();
                }
                PrintfLn(" resolveReadData _state:" + _state);
                if (_state == 0) {
                    if (this.mOpterStateData.mFirstState == 3 && this.mOpterStateData.mSecondState == 3) {
                        OpterStateData opterStateData3 = this.mOpterStateData;
                        opterStateData3.mWirteDataState = (byte) (opterStateData3.mWirteDataState + 1);
                    } else {
                        OpterStateData opterStateData4 = this.mOpterStateData;
                        opterStateData4.mSecondState = (byte) (opterStateData4.mSecondState + 1);
                    }
                    isOpter = true;
                } else if (_state == 15) {
                    if (this.mOpterStateData.mFirstState == 2 && this.mOpterStateData.mSecondState == 3) {
                        this.mOpterStateData.mFirstState = (byte) 1;
                        this.mOpterStateData.mSecondState = (byte) 9;
                        isOpter = true;
                    }
                } else if (_state > 255) {
                    isOpter = false;
                    PrintfLn(" resolveReadData _state > 255  un:" + _state);
                } else {
                    PrintfLn(readStatus2Message(_state));
                    if (1 == this.mOpterStateData.mFirstState && 1 == this.mOpterStateData.mSecondState) {
                        if (this.mAskCount < 5) {
                            isOpter = true;
                        } else {
                            this.mOpterStateData.mFirstState = (byte) 5;
                        }
                    } else if (this.mOpterStateData.mFirstState == 0 || 1 == this.mOpterStateData.mFirstState || 2 == this.mOpterStateData.mFirstState) {
                        this.mOpterStateData.mFirstState = (byte) 5;
                    } else {
                        if (3 == this.mOpterStateData.mFirstState && 3 == this.mOpterStateData.mSecondState) {
                            this.mOpterStateData.mSecondState = (byte) 1;
                        }
                        if (this.mAskCount < 15) {
                            isOpter = true;
                        } else {
                            this.mOpterStateData.mFirstState = (byte) 5;
                        }
                    }
                    this.mAskCount = (byte) (this.mAskCount + 1);
                }
            }
        }
        if (isOpter) {
            delRepeatSendData();
            if (opterRestData()) {
                repeatSendData();
                return;
            }
            return;
        }
        if (this.mOpterStateData.mFirstState == 5 && this.mWriteDataCallBack != null) {
            this.mWriteDataCallBack.sendUpdateInfo((byte) 5, 0, "repeat data time out!");
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void repeatSendData() {
        if (this.mOpterStateData.mFirstState == 1) {
            this.mHandler.postDelayed(this.mRepeatDataTask, 1000L);
        } else {
            this.mHandler.postDelayed(this.mRepeatDataTask, 3000L);
        }
    }

    public void callRepeatSedData() {
        if (opterRestData()) {
            repeatSendData();
        }
    }

    private void delRepeatSendData() {
        this.repeatCount = (byte) 0;
        this.mHandler.removeCallbacks(this.mRepeatDataTask);
    }

    public String readStatus2Message(int status) {
        switch (status) {
            case 0:
                return "";
            case 1:
                return "INVALID_COMMAND";
            case 2:
                return "SRC_ADDR_ERROR: source address is not on word boundary";
            case 3:
                return "DST_ADDR_ERROR: destination address is not on a correct boundary";
            case 4:
                return "SRC_ADDR_NOT_MAPPED: source address is not mapped in the memory map";
            case 5:
                return "DST_ADDR_NOT_MAPPED: destination address is not mapped in the memory map; count value is taken into consideration where applicable";
            case 6:
                return "COUNT_ERROR: byte count is not multiple of 4 or is not a permitted value";
            case 7:
                return "INVALID_SECTOR: sector number is invalid or end sector number is greater than start sector number";
            case 8:
                return "SECTOR_NOT_BLANK";
            case 9:
                return "SECTOR_NOT_PREPARED_FOR_WRITE_OPERATION: command to prepare sector for write operation was not executed";
            case 10:
                return "COMPARE_ERROR: source and destination data not equal";
            case 11:
                return "BUSY: flash programming hardware interface is busy";
            case 12:
                return "PARAM_ERROR: insufficient number of parameters or invalid parameter";
            case 13:
                return "ADDR_ERROR: address is not on word boundary";
            case 14:
                return "ADDR_NOT_MAPPED: address is not mapped in the memory map; count value is taken in to consideration where applicable";
            case 15:
                return "CMD_LOCKED";
            case 16:
                return "INVALID_CODE: unlock code is invalid";
            case 17:
                return "INVALID_BAUD_RATE: invalid baud rate setting";
            case 18:
                return "INVALID_STOP_BIT: invalid stop bit setting";
            case 19:
                return "CODE READ PROTECTION ENABLED";
            case 255:
                return null;
            default:
                return "Unkwnow error";
        }
    }

    private byte[] SumCheck(byte[] msg, int length) {
        long mSum = 0;
        byte[] mByte = new byte[length];
        for (byte byteMsg : msg) {
            long mNum = ((long) byteMsg) >= 0 ? byteMsg : ((long) byteMsg) + 256;
            mSum += mNum;
        }
        for (int liv_Count = 0; liv_Count < length; liv_Count++) {
            mByte[(length - liv_Count) - 1] = (byte) ((mSum >> (liv_Count * 8)) & 255);
        }
        return mByte;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public String sumCheck(byte[] msg) {
        long mSum = 0;
        for (byte byteMsg : msg) {
            long mNum = ((long) byteMsg) >= 0 ? byteMsg : ((long) byteMsg) + 256;
            mSum += mNum;
        }
        String data = String.format("%d", Long.valueOf(mSum));
        PrintfLn("sumCheck:" + data + " mSum:" + mSum);
        return data;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public byte ENCODE_BYTE(int b) {
        byte _b = (byte) (b & 255);
        return (byte) (_b == 0 ? 96 : _b + 32);
    }

    public static byte[] intToByteArrayH(int i) {
        byte[] result = {(byte) (i & 255), (byte) ((i >> 8) & 255), (byte) ((i >> 16) & 255), (byte) ((i >> 24) & 255)};
        return result;
    }

    public static int byteArrayToIntH(byte[] b, int offset) {
        int value = 0;
        for (int i = 0; i < 4; i++) {
            int shift = i * 8;
            value += (b[i + offset] & 255) << shift;
        }
        return value;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void PrintfLn(String msg) {
        KLog.d("IspUpdate:" + msg);
    }

    public void printForTest(byte[] input) {
        StringBuffer sb = new StringBuffer();
        sb.append("printForTest:");
        for (byte b : input) {
            sb.append(String.format("%02X ", Byte.valueOf(b)));
        }
        KLog.d(sb.toString());
    }
}
