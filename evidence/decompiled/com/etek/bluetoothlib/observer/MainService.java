package com.etek.bluetoothlib.observer;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCallback;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattDescriptor;
import android.bluetooth.BluetoothGattService;
import android.bluetooth.BluetoothManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.os.SystemClock;
import android.util.Log;
import com.etek.bluetoothlib.bluetooth.XBluetoothGatt;
import com.etek.bluetoothlib.datasource.DeviceConfigDataSource;
import com.etek.bluetoothlib.datasource.GattDataSource;
import com.etek.bluetoothlib.datasource.NewDeviceDataSource;
import com.etek.bluetoothlib.notify.ConnectionNotify;
import com.etek.bluetoothlib.notify.ControlNotify;
import com.etek.bluetoothlib.util.BleControl;
import com.etek.bluetoothlib.util.BodyTonerCmdFormater;
import com.etek.bluetoothlib.util.BodyTonerCmdFormaterListener;
import com.etek.bluetoothlib.util.KLog;
import com.etek.bluetoothlib.util.XByteFormat;
import com.etek.bluetoothlib.uuid.CharacteristicUUID;
import com.etek.bluetoothlib.uuid.ServiceUUID;
import com.etek.bluetoothlib.xlib.XBaseService;
import com.etek.bluetoothlib.xlib.XLog;
import com.vandenheste.klikr.utils.constant.Constant;
import de.greenrobot.event.EventBus;
import java.lang.reflect.Method;
import java.util.Collection;
import java.util.Timer;
import java.util.TimerTask;
import java.util.UUID;

/* JADX INFO: loaded from: classes.dex */
public class MainService extends XBaseService {
    private static final long SCAN_PERIOD = 10000;
    public static final String TAG = MainService.class.getSimpleName();
    private static final int TICK_FOR_GATT_MAIN_LOOP = 500;
    private static final int TICK_FOR_READ = 20;
    private static final int TICK_FOR_SCANING_LOOP = 3000;
    private BluetoothGatt mTestGatt;
    private BluetoothGattCharacteristic mTestReadCharacteristic;
    private BluetoothManager mBluetoothManager = null;
    private BluetoothAdapter mBluetoothAdapter = null;
    protected Handler mScanHandler = null;
    private GattDataSource mGattSrc = GattDataSource.defaultSrc();
    private boolean mIsScanning = false;
    private String mCurAddress = null;
    private boolean isSamsung = false;
    private int autoStartEvent = 1;
    private BroadcastReceiver mConnectivityChangeReceiver = new BroadcastReceiver() { // from class: com.etek.bluetoothlib.observer.MainService.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            int state = intent.getIntExtra("android.bluetooth.adapter.extra.STATE", -1);
            if (MainService.this.autoStartEvent != 2) {
                String msg = null;
                switch (state) {
                    case 10:
                        msg = "off";
                        if (!MainService.this.mBluetoothAdapter.isEnabled()) {
                            MainService.this.mBluetoothAdapter.enable();
                        }
                        break;
                    case 11:
                        msg = "turning on";
                        break;
                    case 12:
                        msg = "on";
                        break;
                    case 13:
                        msg = "turning off";
                        break;
                }
                KLog.d("msg = " + msg);
            }
        }
    };
    protected BluetoothAdapter.LeScanCallback mLeScanCallback = new BluetoothAdapter.LeScanCallback() { // from class: com.etek.bluetoothlib.observer.MainService.2
        @Override // android.bluetooth.BluetoothAdapter.LeScanCallback
        public void onLeScan(BluetoothDevice device, int rssi, byte[] scanRecord) {
            if (!NewDeviceDataSource.defaultSrc().contain(device)) {
                NewDeviceDataSource.defaultSrc().addItem(device, rssi, scanRecord);
                MainService.this.sendMessageToActivity(ConnectionNotify.CONN_NOTIFY_DISCOVERY, 0, 0, device.getAddress());
            } else {
                NewDeviceDataSource.defaultSrc().changItemRssi(device, rssi, scanRecord);
            }
        }
    };
    private byte mScanErrorCount = 0;
    private boolean isRefresh = false;
    private final BluetoothGattCallback mGattCallback = new BluetoothGattCallback() { // from class: com.etek.bluetoothlib.observer.MainService.6
        @Override // android.bluetooth.BluetoothGattCallback
        public void onConnectionStateChange(BluetoothGatt gatt, int status, int newState) {
            XLog.w(MainService.TAG, "************** onConnectionStateChange:" + newState + " satus:" + status);
            String macAddr = gatt.getDevice().getAddress();
            XBluetoothGatt gat = MainService.this.mGattSrc.itemFor(macAddr);
            if (gat != null) {
                gat.setConnectionState(newState);
            }
            if (status == 133) {
                if (!MainService.this.refreshDeviceCache(gatt) && MainService.this.mBluetoothAdapter.isEnabled()) {
                    MainService.this.mBluetoothAdapter.disable();
                }
                XLog.e(MainService.TAG, "SSSSSSSSSSSSSSSSSSSSSSSSSSSSSSSS BluetoothGattCallback  mBluetoothAdapter.disable ! CONN_NOTIFY_BT_CHECK_RET********** macAddr:" + macAddr);
                XLog.w(MainService.TAG, "************** onConnectionStateChange gatt close:" + gatt);
                gatt.disconnect();
                gatt.close();
                MainService.this.mGattSrc.removeItem(macAddr);
                MainService.this.mCurAddress = null;
                return;
            }
            if (newState == 3) {
                KLog.d("STATE_DISCONNECTING");
            }
            if (newState == 2) {
                MainService.this.mCurAddress = macAddr;
                XLog.v(MainService.TAG, "Connected:" + macAddr);
                gatt.discoverServices();
                if (gat != null) {
                    MainService.this.mGattSrc.startCountDown(gat);
                    return;
                }
                return;
            }
            if (newState == 0) {
                KLog.d("STATE_DISCONNECTED");
                XLog.v(MainService.TAG, "DisConnected:" + macAddr + " name:" + gatt.getDevice().getName());
                if (CharacteristicUUID.DEVICE_NAME_RSSI.equals(gatt.getDevice().getName())) {
                    MainService.this.setupGattServicesByOneKey(gatt, false);
                } else {
                    MainService.this.setupGattServices(gatt, false);
                }
                gatt.close();
                if (gat != null && MainService.this.mGattSrc.isCountdownTimeUp(gat)) {
                    MainService.this.sendMessageToActivity(ConnectionNotify.CONN_NOTIFY_CONNECTION_COUNT_DOWN, 0, 0, macAddr);
                } else if (gat == null || !MainService.this.mGattSrc.isConnectCountOut(gat)) {
                    MainService.this.sendMessageToActivity(1011, 0, 0, macAddr);
                } else {
                    MainService.this.sendMessageToActivity(ConnectionNotify.CONN_NOTIFY_CONNECTION_COUNT_DOWN, 0, 1, macAddr);
                }
                MainService.this.mGattSrc.removeItem(macAddr);
                MainService.this.mCurAddress = null;
            }
        }

        @Override // android.bluetooth.BluetoothGattCallback
        public void onServicesDiscovered(BluetoothGatt gatt, int status) {
            XLog.v(MainService.TAG, "onServicesDiscovered:" + gatt.getDevice().getAddress() + " name:" + gatt.getDevice().getName());
            if (status == 0) {
                gatt.getDevice().getAddress();
                if (CharacteristicUUID.DEVICE_NAME_RSSI.equals(gatt.getDevice().getName())) {
                    MainService.this.setupGattServicesByOneKey(gatt, true);
                    return;
                } else {
                    MainService.this.setupGattServices(gatt, true);
                    return;
                }
            }
            XLog.v(MainService.TAG, "onServicesDiscovered received: " + status);
        }

        @Override // android.bluetooth.BluetoothGattCallback
        public void onDescriptorWrite(BluetoothGatt gatt, BluetoothGattDescriptor descriptor, int status) {
            if (status == 0) {
                XLog.v(MainService.TAG, "Callback: Wrote GATT Descriptor successfully.");
                MainService.this.sendMessageToActivity(1011, 1, 0, gatt.getDevice().getAddress());
            } else {
                XLog.v(MainService.TAG, "Callback: Error writing GATT Descriptor: " + status);
                MainService.this.refreshDeviceCache(gatt);
            }
        }

        @Override // android.bluetooth.BluetoothGattCallback
        public void onReadRemoteRssi(BluetoothGatt gatt, int rssi, int status) {
            XLog.i(MainService.TAG, "onReadRemoteRssi:" + rssi);
        }

        @Override // android.bluetooth.BluetoothGattCallback
        public void onCharacteristicRead(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, int status) {
            XLog.v(MainService.TAG, "onCharacteristicRead ****** status:" + status);
            if (status == 0) {
                MainService.this.doCharacteristicDataDispatch(gatt, characteristic);
            }
        }

        @Override // android.bluetooth.BluetoothGattCallback
        public void onCharacteristicChanged(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
            XLog.v(MainService.TAG, "************ onCharacteristicChanged :" + characteristic.getUuid());
            MainService.this.doCharacteristicDataDispatch(gatt, characteristic);
        }

        @Override // android.bluetooth.BluetoothGattCallback
        public void onCharacteristicWrite(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, int status) {
            if (status == 0) {
            }
            XBluetoothGatt gat = MainService.this.mGattSrc.itemFor(gatt.getDevice().getAddress());
            if (gat != null) {
                gat.doSpeedTestOnWriteOver();
                gat.onWriteResult(characteristic, status);
            }
        }

        @Override // android.bluetooth.BluetoothGattCallback
        public void onDescriptorRead(BluetoothGatt gatt, BluetoothGattDescriptor descriptor, int status) {
            XLog.v(MainService.TAG, "onDescriptorRead:");
        }

        @Override // android.bluetooth.BluetoothGattCallback
        public void onReliableWriteCompleted(BluetoothGatt gatt, int status) {
            XLog.v(MainService.TAG, "onReliableWriteCompleted:");
        }
    };
    private Timer mReadTaskTimer = null;
    private Timer mScanWatcherTimer = null;
    private Timer mGattMainLoopTaskTimer = null;
    private BodyTonerCmdFormater btFormatter = new BodyTonerCmdFormater();
    private BodyTonerCmdFormaterListener btFormatterListener = new BodyTonerCmdFormaterListener() { // from class: com.etek.bluetoothlib.observer.MainService.7
        @Override // com.etek.bluetoothlib.util.BodyTonerCmdFormaterListener
        public void OnCommandReady(byte[] data, String macAddress) {
            XLog.i(MainService.TAG, "OnCommandReady:" + XByteFormat.bytesToStr(data, 0, data.length));
            Bundle bundle = new Bundle();
            bundle.putByteArray("data", data);
            MainService.this.sendMessageToActivity(ConnectionNotify.CONN_NOTIFY_DATA_RECEIVED, 0, 0, macAddress, bundle);
        }
    };

    private boolean checkIsSamsung() {
        String brand = Build.BRAND;
        Log.e(TAG, " brand:" + brand);
        return brand.toLowerCase().equals("samsung");
    }

    @Override // com.etek.bluetoothlib.xlib.XBaseService, android.app.Service
    public void onCreate() {
        super.onCreate();
        EventBus.getDefault().register(this);
        IntentFilter filter = new IntentFilter();
        filter.addAction(XBaseService.MSG_CONNECT_BLE);
        registerReceiver(this.mConnectivityChangeReceiver, filter);
        this.mBluetoothManager = (BluetoothManager) getSystemService("bluetooth");
        this.mBluetoothAdapter = this.mBluetoothManager.getAdapter();
        if (this.mBluetoothAdapter != null) {
            this.mScanHandler = new Handler(getMainLooper());
            if (this.mBluetoothAdapter.isEnabled()) {
            }
            BleControl.setBluetoothAdapter(this.mBluetoothAdapter);
        }
        startGattMainLoopSession();
        this.isSamsung = checkIsSamsung();
        this.mGattSrc.startTaskSession();
    }

    @Override // com.etek.bluetoothlib.xlib.XBaseService, android.app.Service
    public void onDestroy() {
        EventBus.getDefault().unregister(this);
        stopScaningWatcherSession();
        stopGattMainLoopSession();
        stopReadSession();
        unregisterReceiver(this.mConnectivityChangeReceiver);
        this.mGattSrc.stopTaskSession();
        super.onDestroy();
    }

    public void onEventMainThread(BluetoothEvent event) {
        if (this.autoStartEvent != event.type) {
            this.autoStartEvent = event.type;
            if (event.type == 1 && !this.mBluetoothAdapter.isEnabled()) {
                this.mBluetoothAdapter.enable();
            }
        }
    }

    @Override // com.etek.bluetoothlib.xlib.XBaseService
    protected void onIncomingMsgHandling(Message msg) {
        byte[] data;
        switch (msg.what) {
            case ControlNotify.CTL_NOTIFY_CHECK_BT_ENABLED /* 150 */:
                XLog.e(TAG, "ControlNotify.CTL_NOTIFY_CHECK_BT_ENABLED");
                sendMessageToActivity(1000, this.mBluetoothAdapter.isEnabled() ? 1 : 0, 0);
                break;
            case 160:
                NewDeviceDataSource.defaultSrc().clear();
                if (this.mBluetoothAdapter.isEnabled()) {
                    if (msg.arg1 == 0) {
                        stopBleScanning(false);
                    } else if (1 == msg.arg1) {
                        NewDeviceDataSource.defaultSrc().clearScan();
                        startBleScanning(false);
                    } else if (2 == msg.arg1) {
                        NewDeviceDataSource.defaultSrc().clearScan();
                        startBleScanning(true);
                    }
                }
                sendMessageToActivity(ConnectionNotify.CONN_NOTIFY_DISCOVERY, 0, 0);
                break;
            case 161:
                Log.d(TAG, "^^^^^^^^^^^^^^^^^^^^^^^^^^^^^^ ControlNotify.CTL_NOTIFY_CONNECT:arg1 :" + msg.arg1 + " addr:" + msg.obj);
                if (1 == msg.arg1) {
                    if (msg.arg2 == 0) {
                        connectCountdown((String) msg.obj, false);
                    } else {
                        connectCountdown((String) msg.obj, true);
                    }
                } else if (msg.arg1 == 0) {
                    disconnect((String) msg.obj);
                } else if (2 == msg.arg1) {
                    this.mGattSrc.disconnectAll();
                    this.mCurAddress = null;
                } else if (3 == msg.arg1) {
                    if (msg.arg2 == 0) {
                        this.mGattSrc.setCountDownState((String) msg.obj, false);
                    } else {
                        this.mGattSrc.setCountDownState((String) msg.obj, true);
                    }
                }
                break;
            case 162:
                Bundle bundle = msg.getData();
                if (bundle != null && (data = bundle.getByteArray("data")) != null) {
                    BleControl.writeSrcDataDirectWithMsg((String) msg.obj, data, 20);
                    break;
                }
                break;
            case ControlNotify.CTL_NOTIFY_CLOSE_BLE /* 164 */:
                closeBle((String) msg.obj, msg.arg1 == 1);
                break;
        }
    }

    @Override // com.etek.bluetoothlib.xlib.XBaseService
    protected void onClientRegister(Object clientObj) {
        this.btFormatter.registerListener(this.btFormatterListener);
    }

    @Override // com.etek.bluetoothlib.xlib.XBaseService
    protected void onClientUnregister(Object clientObj) {
        stopBleScanning(false);
        this.mGattSrc.clear();
        NewDeviceDataSource.defaultSrc().clear();
        DeviceConfigDataSource.defaultSrc().clear();
    }

    private void startBleScanning(boolean bForce) {
        stopBleScanning(bForce);
        if (!this.mIsScanning) {
            if (this.mBluetoothAdapter.startLeScan(this.mLeScanCallback)) {
                XLog.e(TAG, "mBluetoothAdapter.startLeScan ok!");
                this.mIsScanning = true;
                this.mScanErrorCount = (byte) 0;
                return;
            }
            XLog.e(TAG, "mBluetoothAdapter.startLeScan filan ! mScanErrorCount:" + ((int) this.mScanErrorCount));
            if (this.mBluetoothAdapter != null && this.mScanErrorCount < 4) {
                if (this.mBluetoothAdapter.isEnabled()) {
                    this.mBluetoothAdapter.disable();
                    XLog.e(TAG, "*************  mBluetoothAdapter.disable ! CONN_NOTIFY_BT_CHECK_RET**********");
                    sendMessageToActivity(1000, 0, 0);
                }
                this.mScanErrorCount = (byte) (this.mScanErrorCount + 1);
            }
        }
    }

    protected void stopBleScanning(boolean bForce) {
        if (!bForce) {
            if (this.mIsScanning) {
                try {
                    this.mBluetoothAdapter.stopLeScan(this.mLeScanCallback);
                    this.mIsScanning = false;
                    return;
                } catch (Exception e) {
                    e.printStackTrace();
                    return;
                }
            }
            return;
        }
        try {
            this.mBluetoothAdapter.stopLeScan(this.mLeScanCallback);
            this.mIsScanning = false;
        } catch (Exception e2) {
            e2.printStackTrace();
        }
    }

    public void connectGatt(BluetoothDevice device, BluetoothGatt gatt) {
        if (device != null) {
            if (gatt != null) {
                gatt.close();
                gatt.disconnect();
                this.mGattSrc.removeItem(gatt.getDevice().getAddress());
                gatt.close();
                this.mCurAddress = null;
            }
            device.connectGatt(this, false, this.mGattCallback);
            return;
        }
        Log.e(TAG, "the bluetoothDevice is null, please reset the bluetoothDevice");
    }

    public boolean connect(String address) {
        if (this.mBluetoothAdapter == null || address == null) {
            XLog.v(TAG, "BluetoothAdapter not initialized or unspecified address.");
            return false;
        }
        XLog.v(TAG, "CCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCC connect address:" + address);
        if (address.length() != 17) {
            XLog.v(TAG, "Invalid address to connect:" + address);
            return false;
        }
        if (this.mBluetoothAdapter.isEnabled()) {
            XLog.v(TAG, "Stop scan before connect!");
            stopBleScanning(false);
        }
        BluetoothGatt gatt = this.mGattSrc.itemForCore(address);
        XLog.v(TAG, "connect gatt:" + gatt);
        if (gatt != null) {
            XLog.v(TAG, "Reconnt isSamsung:" + this.isSamsung);
            if (this.isSamsung) {
                try {
                    Thread.sleep(300L);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                return gatt.connect();
            }
            gatt.disconnect();
            try {
                Thread.sleep(30L);
            } catch (InterruptedException e2) {
                e2.printStackTrace();
            }
            this.mGattSrc.removeItem(address);
            gatt.close();
            this.mCurAddress = null;
        }
        BluetoothDevice device = this.mBluetoothAdapter.getRemoteDevice(address);
        if (device == null) {
            XLog.v(TAG, "Device not found.  Unable to connect.");
            return false;
        }
        BluetoothGatt gatt2 = device.connectGatt(this, false, this.mGattCallback);
        XLog.v(TAG, "connect device.connectGatt gatt:" + gatt2);
        if (gatt2 != null) {
            this.mGattSrc.addItem(gatt2.getDevice().getAddress(), new XBluetoothGatt(gatt2));
        }
        XLog.v(TAG, "Trying to create a new connection.");
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public boolean refreshDeviceCache(BluetoothGatt gatt) {
        Log.d(TAG, "refreshDeviceCache ...");
        try {
            Method localMethod = gatt.getClass().getMethod("refresh", new Class[0]);
            Log.d(TAG, "refreshDeviceCache ...localMethod:" + localMethod);
            if (localMethod != null) {
                boolean bool = ((Boolean) localMethod.invoke(gatt, new Object[0])).booleanValue();
                Log.d(TAG, "refreshDeviceCache ...bool:" + bool);
                return bool;
            }
        } catch (Exception e) {
            Log.e(TAG, "An exception occured while refreshing device");
        }
        return false;
    }

    private void checkHaveConnectingGatt(final String macAddr) {
        new Thread(new Runnable() { // from class: com.etek.bluetoothlib.observer.MainService.3
            @Override // java.lang.Runnable
            public void run() {
                synchronized (this) {
                    while (MainService.this.mGattSrc.isHaveConnectingGatt()) {
                        XLog.e(MainService.TAG, "******* checkHaveConnectingGatt ************");
                        SystemClock.sleep(50L);
                    }
                    XLog.d(MainService.TAG, "******* checkHaveConnectingGatt ************mac:" + macAddr);
                    BleControl.connectMac(macAddr);
                }
            }
        }).start();
    }

    private boolean connectStart(String address, boolean isCountdown) {
        BluetoothDevice device = this.mBluetoothAdapter.getRemoteDevice(address);
        if (device == null) {
            XLog.v(TAG, "Device not found.  Unable to connect.");
            return false;
        }
        BluetoothGatt gatt = device.connectGatt(this, false, this.mGattCallback);
        XLog.v(TAG, "connect device.connectGatt gatt:" + gatt);
        if (gatt == null) {
            return false;
        }
        this.mGattSrc.addItem(gatt.getDevice().getAddress(), new XBluetoothGatt(gatt), isCountdown);
        XLog.v(TAG, "Trying to create a new connection.");
        return true;
    }

    public boolean connectCountdown(String address, boolean isCountdown) {
        if (this.mBluetoothAdapter == null || address == null) {
            XLog.v(TAG, "BluetoothAdapter not initialized or unspecified address.");
            return false;
        }
        XLog.v(TAG, "CCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCC connect address:" + address);
        if (address.length() != 17) {
            XLog.v(TAG, "Invalid address to connect:" + address);
            return false;
        }
        BluetoothGatt gatt = this.mGattSrc.itemForCore(address);
        XBluetoothGatt gat = this.mGattSrc.itemFor(address);
        XLog.v(TAG, "connect gatt:" + gatt + " gat:" + gat);
        if (gat != null && gat.isConnecting()) {
            XLog.v(TAG, ".......... Connecting ........... ");
            return false;
        }
        if (gatt != null) {
            if (gat.isConnected() || gat.isConnecting()) {
                XLog.v(TAG, "connect gatt is connect ... :" + gatt);
                if (gat != null) {
                    gat.setCountdownTickTimeZero();
                }
                return true;
            }
            if (gatt != null && gat.isDisconnecting()) {
                gatt.disconnect();
                gatt.close();
                if (this.mGattSrc.isConnectCountOut(gat)) {
                    sendMessageToActivity(ConnectionNotify.CONN_NOTIFY_CONNECTION_COUNT_DOWN, 0, 1, address);
                }
                this.mGattSrc.removeItem(address);
                this.mCurAddress = null;
                SystemClock.sleep(30L);
            }
        }
        if (this.mGattSrc.isHaveConnectingGatt()) {
            checkHaveConnectingGatt(address);
            return false;
        }
        if (this.mBluetoothAdapter.isEnabled()) {
            XLog.v(TAG, "Stop scan before connect!");
            stopBleScanning(false);
        }
        if (this.mGattSrc.isConnectExceedMax()) {
            String macAddr = this.mGattSrc.disconnectMaxTickTime();
            if (macAddr != null) {
                SystemClock.sleep(30L);
            }
            return connectStart(address, isCountdown);
        }
        return connectStart(address, isCountdown);
    }

    public boolean disconnect(final String address) {
        this.mScanHandler.postDelayed(new Runnable() { // from class: com.etek.bluetoothlib.observer.MainService.4
            @Override // java.lang.Runnable
            public void run() {
                if (MainService.this.mBluetoothAdapter != null && address != null && address.length() == 17) {
                    if (MainService.this.mBluetoothAdapter.isEnabled()) {
                        XLog.v(MainService.TAG, "Stop scan before disconnect!");
                        MainService.this.stopBleScanning(false);
                    }
                    XLog.v(MainService.TAG, "DDDDDDDDDDDDDDDDDDDDDDDDDDDDDD disconnect address:" + address);
                    XBluetoothGatt gat = MainService.this.mGattSrc.itemFor(address);
                    XLog.v(MainService.TAG, "disconnect gat:" + gat);
                    if (gat != null) {
                        gat.clearAll();
                    }
                    BluetoothGatt gatt = MainService.this.mGattSrc.itemForCore(address);
                    XLog.v(MainService.TAG, "disconnect gatt:" + gatt);
                    if (gatt != null) {
                        XLog.v(MainService.TAG, "disconnect");
                        gat.mConnOrDsconnIngTickTime = 0;
                        gatt.disconnect();
                        try {
                            Thread.sleep(30L);
                            BluetoothGatt gatt2 = MainService.this.mGattSrc.itemForCore(address);
                            XLog.v(MainService.TAG, "!!! disconnect sleep 30 gatt:" + gatt2);
                            if (gatt2 != null) {
                                MainService.this.mGattSrc.removeItem(address);
                                gatt2.close();
                            }
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                        MainService.this.mCurAddress = null;
                    }
                }
            }
        }, 0L);
        return true;
    }

    public boolean closeBle(final String address, final boolean isReconnection) {
        this.mScanHandler.postDelayed(new Runnable() { // from class: com.etek.bluetoothlib.observer.MainService.5
            @Override // java.lang.Runnable
            public void run() {
                if (MainService.this.mBluetoothAdapter != null && address != null && address.length() == 17) {
                    XLog.v(MainService.TAG, "GGGGGGGGGGGGGGGGGGGGGGGGG disconnect address:" + address);
                    XBluetoothGatt gat = MainService.this.mGattSrc.itemFor(address);
                    XLog.v(MainService.TAG, "close ble gat:" + gat);
                    if (gat != null) {
                        gat.clearAll();
                    }
                    BluetoothGatt gatt = MainService.this.mGattSrc.itemForCore(address);
                    XLog.v(MainService.TAG, "close ble gatt:" + gatt);
                    if (gatt != null) {
                        gatt.disconnect();
                        gatt.close();
                    }
                    MainService.this.mGattSrc.removeItem(address);
                    MainService.this.mCurAddress = null;
                    if (isReconnection) {
                        SystemClock.sleep(100L);
                        BleControl.doDiscovery();
                        BleControl.connectMac(address);
                    }
                }
            }
        }, 0L);
        return true;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setupGattServices(BluetoothGatt gatt, boolean bNotify) {
        XLog.v(TAG, "setupGattServices:" + gatt.getDevice().getAddress());
        this.btFormatter.clear();
        BluetoothGattCharacteristic readCharacteristic = getCharacteristicByUuid(gatt, ServiceUUID.SERVICE_BOLUTEK, CharacteristicUUID.BODY_TONER_BOLUTEK);
        BluetoothGattCharacteristic writeCharacteristic = getCharacteristicByUuid(gatt, ServiceUUID.SERVICE_BOLUTEK, CharacteristicUUID.BODY_TONER_WRITE);
        XLog.v(TAG, "setupGattServices readCharacteristic:" + readCharacteristic + " writeCharacteristic:" + writeCharacteristic);
        if (readCharacteristic != null) {
            setCharacteristicNotification(gatt, readCharacteristic, bNotify);
        }
        if (writeCharacteristic != null) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setupGattServicesByOneKey(BluetoothGatt gatt, boolean bNotify) {
        XLog.v(TAG, "setupGattServicesByOneKey:" + gatt.getDevice().getAddress() + " UUID_SMART_BUTTION:" + CharacteristicUUID.UUID_SMART_BUTTION);
        this.btFormatter.clear();
        BluetoothGattCharacteristic readCharacteristic = getCharacteristicByUuid(gatt, ServiceUUID.SERVICE_BOLUTEK_BUTTION, CharacteristicUUID.UUID_SMART_BUTTION);
        BluetoothGattCharacteristic writeCharacteristic = getCharacteristicByUuid(gatt, ServiceUUID.SERVICE_BOLUTEK, CharacteristicUUID.UUID_SMART_BUTTION);
        XLog.v(TAG, "setupGattServicesByOneKey readCharacteristic:" + readCharacteristic + " writeCharacteristic:" + writeCharacteristic);
        if (readCharacteristic != null) {
            setCharacteristicNotification(gatt, readCharacteristic, bNotify);
        }
        if (writeCharacteristic != null) {
        }
        this.mTestGatt = gatt;
        this.mTestReadCharacteristic = readCharacteristic;
        if (bNotify) {
            sendMessageToActivity(1011, 1, 0, gatt.getDevice().getAddress());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void testReadCharacteristic() {
        if (this.mTestGatt != null && this.mTestReadCharacteristic != null) {
            boolean isRead = this.mTestGatt.readCharacteristic(this.mTestReadCharacteristic);
            XLog.d(TAG, " setCharacteristicNotification isRead:" + isRead);
        }
    }

    private void setCharacteristicNotification(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic, boolean enabled) {
        if (this.mBluetoothAdapter != null || this.mBluetoothAdapter.isEnabled()) {
            XLog.d(TAG, " setCharacteristicNotification:" + characteristic + " enabled:" + enabled);
            boolean isSet = gatt.setCharacteristicNotification(characteristic, enabled);
            BluetoothGattDescriptor descriptor = characteristic.getDescriptor(CharacteristicUUID.CLIENT_CHARACTERISTIC_CONFIG);
            XLog.d(TAG, "   **** isSet:" + isSet + " descriptor:" + descriptor);
            byte[] theValue = descriptor.getValue();
            if (theValue == null || theValue.length <= 0 || 1 != theValue[0]) {
                descriptor.setValue(enabled ? BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE : BluetoothGattDescriptor.DISABLE_NOTIFICATION_VALUE);
                gatt.writeDescriptor(descriptor);
                XLog.e(TAG, "Write desc");
            }
        }
    }

    private final BluetoothGattCharacteristic getCharacteristicByUuid(BluetoothGatt gatt, UUID serviceUuid, UUID characteristicUuid) {
        BluetoothGattService service = gatt.getService(serviceUuid);
        if (service == null) {
            return null;
        }
        BluetoothGattCharacteristic characteristic = service.getCharacteristic(characteristicUuid);
        return characteristic;
    }

    private class ReadTimerTask extends TimerTask {
        private ReadTimerTask() {
        }

        @Override // java.util.TimerTask, java.lang.Runnable
        public void run() {
            XLog.d(MainService.TAG, " ReadTimerTask run");
            MainService.this.testReadCharacteristic();
        }
    }

    public void startReadSession() {
        stopReadSession();
        this.mReadTaskTimer = new Timer();
        this.mReadTaskTimer.schedule(new ReadTimerTask(), Constant.LEARN_TIME_OUT, 40L);
    }

    public void stopReadSession() {
        if (this.mReadTaskTimer != null) {
            this.mReadTaskTimer.cancel();
            this.mReadTaskTimer = null;
        }
    }

    private class ScanWatcherTimerTask extends TimerTask {
        private ScanWatcherTimerTask() {
        }

        @Override // java.util.TimerTask, java.lang.Runnable
        public void run() {
            if (MainService.this.mBluetoothAdapter != null && MainService.this.mBluetoothAdapter.isEnabled()) {
                XLog.v(MainService.TAG, "Rest scaning");
                Collection<XBluetoothGatt> gats = MainService.this.mGattSrc.allItems();
                for (XBluetoothGatt gat : gats) {
                    String macAddr = gat.getGatt().getDevice().getAddress();
                    if (macAddr == null || gat.getConnectionState() == 0) {
                    }
                }
            }
        }
    }

    public void startScaningWatcherSession() {
        stopScaningWatcherSession();
        this.mScanWatcherTimer = new Timer();
        this.mScanWatcherTimer.schedule(new ScanWatcherTimerTask(), 3000L, 3000L);
    }

    public void stopScaningWatcherSession() {
        if (this.mScanWatcherTimer != null) {
            this.mScanWatcherTimer.cancel();
            this.mScanWatcherTimer = null;
        }
    }

    private class GattMainLoopTimerTask extends TimerTask {
        private GattMainLoopTimerTask() {
        }

        @Override // java.util.TimerTask, java.lang.Runnable
        public void run() {
            if (MainService.this.mBluetoothAdapter != null && MainService.this.mBluetoothAdapter.isEnabled()) {
                Collection<XBluetoothGatt> gatts = MainService.this.mGattSrc.allItems();
                for (XBluetoothGatt gatt : gatts) {
                    gatt.onTimeoutCheckTick();
                }
            }
        }
    }

    public void startGattMainLoopSession() {
        stopGattMainLoopSession();
        this.mGattMainLoopTaskTimer = new Timer();
        this.mGattMainLoopTaskTimer.schedule(new GattMainLoopTimerTask(), 500L, 500L);
    }

    public void stopGattMainLoopSession() {
        if (this.mGattMainLoopTaskTimer != null) {
            this.mGattMainLoopTaskTimer.cancel();
            this.mGattMainLoopTaskTimer = null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void doCharacteristicDataDispatch(BluetoothGatt gatt, BluetoothGattCharacteristic characteristic) {
        UUID characteristicUuid = characteristic.getUuid();
        XLog.d(TAG, " doCharacteristicDataDispatch: characteristic.getUuid()" + characteristic.getUuid() + " characteristicUuid:" + characteristicUuid);
        byte[] rawData = characteristic.getValue();
        if (rawData != null && rawData.length >= 1) {
            XLog.i(TAG, "CharacRead:" + XByteFormat.bytesToStr(rawData, 0, rawData.length));
            String macAddr = gatt.getDevice().getAddress();
            XLog.d(TAG, " doCharacteristicDataDispatch: macAddr:" + macAddr);
            if (characteristicUuid.equals(CharacteristicUUID.BODY_TONER_BOLUTEK)) {
                this.btFormatter.pushReceivedData(rawData, macAddr);
            } else if (characteristicUuid.equals(CharacteristicUUID.UUID_SMART_BUTTION)) {
                XLog.d(TAG, " doCharacteristicDataDispatch: pushReceivedDataNotification:" + rawData.length);
                this.btFormatter.pushReceivedDataNotification(rawData, macAddr);
            }
        }
    }
}
