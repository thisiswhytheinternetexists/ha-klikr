package com.vandenheste.klikr.view;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import butterknife.ButterKnife;
import butterknife.InjectView;
import butterknife.OnClick;
import com.etek.bluetoothlib.util.KLog;
import com.google.android.gms.auth.api.credentials.CredentialsApi;
import com.vandenheste.klikr.R;
import com.vandenheste.klikr.adapter.VoiceControlAdapter;
import com.vandenheste.klikr.bean.DeviceListBean;
import com.vandenheste.klikr.bean.RoomInfo;
import com.vandenheste.klikr.bean.VoiceReplyBean;
import com.vandenheste.klikr.db.MyDbUtils;
import com.vandenheste.klikr.presenter.VoiceControlPresenter;
import com.vandenheste.klikr.utils.MyStrUtils;
import com.vandenheste.klikr.utils.PreferenceUtils;
import com.vandenheste.klikr.view.dialog.MessageDialog;
import com.vandenheste.klikr.voice.TestStr;
import com.vandenheste.klikr.voice.VoiceControlManger;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class VoiceControlActivity extends BaseActivity {
    private VoiceControlAdapter adapter;

    @InjectView(R.id.btnSend)
    Button btnSend;
    private VoiceControlManger controlManger;

    @InjectView(R.id.etInput)
    EditText etInput;
    private boolean first;
    private boolean fromRoom;

    @InjectView(R.id.iv_voice)
    ImageView ivVoice;

    @InjectView(R.id.iv_back)
    ImageView iv_back;
    private List<RoomInfo> list;

    @InjectView(R.id.lv_msg)
    ListView lvMsg;
    private MessageDialog messageDialog;
    private VoiceControlPresenter presenter;

    @InjectView(R.id.test)
    TextView test;
    private int type;
    private List<VoiceReplyBean> voiceList;
    private final int VOICE_RECOGNITION_REQUEST_CODE = CredentialsApi.ACTIVITY_RESULT_OTHER_ACCOUNT;
    private final String SPEECH_PROMPT = "Please speak.";
    private BroadcastReceiver mBatInfoReceiver = new BroadcastReceiver() { // from class: com.vandenheste.klikr.view.VoiceControlActivity.2
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if ("android.intent.action.SCREEN_ON".equals(action)) {
                KLog.d("screen on");
                return;
            }
            if ("android.intent.action.SCREEN_OFF".equals(action)) {
                KLog.d("screen off");
                VoiceControlActivity.this.presenter.disConnection();
            } else if ("android.intent.action.USER_PRESENT".equals(action)) {
                KLog.d("screen unlock");
            } else if ("android.intent.action.CLOSE_SYSTEM_DIALOGS".equals(intent.getAction())) {
                KLog.i(" receive Intent.ACTION_CLOSE_SYSTEM_DIALOGS");
            }
        }
    };
    private Handler handler = new Handler();
    private StringBuffer sb = new StringBuffer();

    @Override // com.vandenheste.klikr.view.BaseActivity, android.support.v7.app.AppCompatActivity, android.support.v4.app.FragmentActivity, android.support.v4.app.BaseFragmentActivityDonut, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.presenter.addConnectionNotification();
    }

    @Override // com.vandenheste.klikr.view.BaseActivity
    public void initActionBar() {
        this.list = new ArrayList();
        String email = PreferenceUtils.getEmailAddr(this);
        List<RoomInfo> roomInfoList = MyDbUtils.getRoomInfoList(this, email);
        if (roomInfoList != null) {
            this.list.addAll(roomInfoList);
        }
    }

    private void testSocket() throws Throwable {
        Socket s;
        byte[] serverSay = new byte[1000];
        Socket s2 = null;
        OutputStream outputstream = null;
        InputStream inputstream = null;
        while (true) {
            try {
                s = s2;
            } catch (Exception e) {
                s2 = s;
            } catch (Throwable th) {
                th = th;
                s2 = s;
            }
            if ("Hello".equals("quit")) {
                try {
                    inputstream.close();
                    outputstream.close();
                    s.close();
                    return;
                } catch (Exception e2) {
                    return;
                }
            }
            String temp = "client.....Hello";
            s2 = new Socket(InetAddress.getByName("192.168.1.109"), 9527);
            try {
                outputstream = s2.getOutputStream();
                inputstream = s2.getInputStream();
                outputstream.write(temp.getBytes("utf-8"));
                int len = inputstream.read(serverSay);
                final String info = new String(serverSay, 0, len);
                KLog.d(info);
                runOnUiThread(new Runnable() { // from class: com.vandenheste.klikr.view.VoiceControlActivity.1
                    @Override // java.lang.Runnable
                    public void run() {
                        VoiceControlActivity.this.controlManger.analyzeSentence(info.toLowerCase());
                    }
                });
                try {
                    inputstream.close();
                    outputstream.close();
                    s2.close();
                } catch (Exception e3) {
                }
            } catch (Exception e4) {
                try {
                    inputstream.close();
                    outputstream.close();
                    s2.close();
                } catch (Exception e5) {
                }
            } catch (Throwable th2) {
                th = th2;
                try {
                    inputstream.close();
                    outputstream.close();
                    s2.close();
                } catch (Exception e6) {
                }
                throw th;
            }
        }
    }

    @Override // com.vandenheste.klikr.view.BaseActivity
    public void initView() {
        setContentView(R.layout.activity_voice_control);
        ButterKnife.inject(this);
        this.fromRoom = getIntent().getBooleanExtra("fromRoom", false);
        if (!this.fromRoom) {
            initScreenListener();
        }
    }

    private void initScreenListener() {
        IntentFilter filter = new IntentFilter();
        filter.addAction("android.intent.action.SCREEN_OFF");
        filter.addAction("android.intent.action.SCREEN_ON");
        filter.addAction("android.intent.action.USER_PRESENT");
        filter.addAction("android.intent.action.CLOSE_SYSTEM_DIALOGS");
        registerReceiver(this.mBatInfoReceiver, filter);
    }

    @Override // com.vandenheste.klikr.view.BaseActivity
    public void initListener() {
        this.iv_back.setOnClickListener(this);
        this.ivVoice.setOnClickListener(this);
        this.controlManger.setVoiceControlCallBack(new VoiceControlManger.VoiceControlCallBack() { // from class: com.vandenheste.klikr.view.VoiceControlActivity.3
            @Override // com.vandenheste.klikr.voice.VoiceControlManger.VoiceControlCallBack
            public void msgCallBack(String msg, int state) {
                String log = "state = " + state;
                KLog.d(log);
                VoiceControlActivity.this.sb.append(log);
                VoiceControlActivity.this.sb.append("\r\n");
                switch (state) {
                    case 2:
                        VoiceControlActivity.this.refreshMsg(msg, 0);
                        break;
                    case 3:
                        VoiceControlActivity.this.refreshMsg(msg, 0);
                        break;
                    case 5:
                        VoiceControlActivity.this.refreshMsg(msg, 0);
                        break;
                    case 6:
                        VoiceControlActivity.this.refreshMsg(msg, 0);
                        break;
                    case 7:
                        VoiceControlActivity.this.refreshMsg(msg, 0);
                        break;
                    case 8:
                        VoiceControlActivity.this.refreshMsg(msg, 0);
                        break;
                }
            }

            @Override // com.vandenheste.klikr.voice.VoiceControlManger.VoiceControlCallBack
            public void otherCallBack(int type) {
            }

            @Override // com.vandenheste.klikr.voice.VoiceControlManger.VoiceControlCallBack
            public void sendCmd(String cmd, String macAddr) {
                VoiceControlActivity.this.presenter.sendCmd(cmd, macAddr);
            }
        });
    }

    public void receiveCmdCallBack(int result) {
        this.controlManger.receiveCmdResult(result);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void refreshMsg(final String msg, final int type) {
        runOnUiThread(new Runnable() { // from class: com.vandenheste.klikr.view.VoiceControlActivity.4
            @Override // java.lang.Runnable
            public void run() {
                VoiceReplyBean replyBean = new VoiceReplyBean();
                replyBean.info = msg;
                replyBean.type = type;
                VoiceControlActivity.this.voiceList.add(replyBean);
                VoiceControlActivity.this.adapter.notifyDataSetChanged();
            }
        });
    }

    @Override // com.vandenheste.klikr.view.BaseActivity
    public void initAdapter() {
        this.voiceList = new ArrayList();
        this.adapter = new VoiceControlAdapter(this.voiceList, this);
        this.lvMsg.setAdapter((ListAdapter) this.adapter);
    }

    @Override // android.support.v4.app.FragmentActivity, android.app.Activity
    protected void onResume() {
        super.onResume();
        if (!this.first) {
            this.first = true;
            openVoiceSearch();
        }
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.iv_voice /* 2131624105 */:
                openVoiceSearch();
                break;
            case R.id.iv_back /* 2131624165 */:
                finish();
                break;
        }
    }

    private void openVoiceSearch() {
        PackageManager pm = getPackageManager();
        List<ResolveInfo> activities = pm.queryIntentActivities(new Intent("android.speech.action.RECOGNIZE_SPEECH"), 0);
        if (activities.size() != 0) {
            startVoiceRecognitionActivity();
            return;
        }
        if (this.messageDialog == null) {
            this.messageDialog = new MessageDialog(this);
        }
        this.messageDialog.show(getString(R.string.google_voice_not_install));
    }

    @Override // com.vandenheste.klikr.view.BaseActivity
    public void initPresenter() {
        this.controlManger = new VoiceControlManger(getApplicationContext());
        this.presenter = new VoiceControlPresenter(this);
        Intent intent = getIntent();
        int type = intent.getIntExtra("type", 0);
        if (type == 0) {
            this.controlManger.setTargetFlag(VoiceControlManger.NO_TARGET_FLAG);
            return;
        }
        DeviceListBean bean = (DeviceListBean) MyStrUtils.toJsonObject(intent.getStringExtra("bean"), DeviceListBean.class);
        this.controlManger.setTargetFlag(VoiceControlManger.DEVICE_TARGET_FLAG);
        this.controlManger.setDeviceInfo(bean);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void startVoiceRecognitionActivity() {
        Intent intent = new Intent("android.speech.action.RECOGNIZE_SPEECH");
        intent.putExtra("android.speech.extra.LANGUAGE_MODEL", "free_form");
        intent.putExtra("android.speech.extra.PROMPT", getString(R.string.please_speak));
        startActivityForResult(intent, CredentialsApi.ACTIVITY_RESULT_OTHER_ACCOUNT);
    }

    @Override // android.support.v4.app.FragmentActivity, android.app.Activity
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == 1001 && resultCode == -1) {
            ArrayList<String> matches = data.getStringArrayListExtra("android.speech.extra.RESULTS");
            if (matches != null && matches.size() > 0) {
                KLog.d("matches = " + matches);
                this.controlManger.analyzeSentence(matches.get(0));
            } else {
                Toast.makeText(this, "Not found the keyword, please try again", 0).show();
                this.handler.postDelayed(new Runnable() { // from class: com.vandenheste.klikr.view.VoiceControlActivity.5
                    @Override // java.lang.Runnable
                    public void run() {
                        VoiceControlActivity.this.startVoiceRecognitionActivity();
                    }
                }, 1000L);
            }
        }
        super.onActivityResult(requestCode, resultCode, data);
    }

    @Override // android.support.v4.app.FragmentActivity, android.app.Activity
    protected void onPause() {
        super.onPause();
    }

    @Override // android.support.v7.app.AppCompatActivity, android.support.v4.app.FragmentActivity, android.app.Activity
    protected void onDestroy() {
        if (!this.fromRoom) {
            unregisterReceiver(this.mBatInfoReceiver);
        }
        this.presenter.removeNotification();
        this.presenter.disConnection();
        super.onDestroy();
    }

    private void test() {
        new TestStr(this);
        this.controlManger.analyzeSentence("turn on the tv".toLowerCase());
    }

    @OnClick({R.id.btnSend})
    public void onClick() {
        String s = this.etInput.getText().toString();
        this.controlManger.analyzeSentence(s);
    }
}
