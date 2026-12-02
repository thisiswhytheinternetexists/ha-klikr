package com.vandenheste.klikr.fragment;

import android.os.Bundle;
import android.support.annotation.Nullable;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import butterknife.ButterKnife;
import butterknife.InjectView;
import com.etek.bluetoothlib.util.BleControl;
import com.vandenheste.klikr.R;
import com.vandenheste.klikr.bean.LearningBean;
import com.vandenheste.klikr.db.MyDbUtils;
import com.vandenheste.klikr.event.ConnectEvent;
import com.vandenheste.klikr.event.EditRemoteEvent;
import com.vandenheste.klikr.event.EnablePaneEvent;
import com.vandenheste.klikr.event.PowerEvent;
import com.vandenheste.klikr.event.RefreshPaneEvent;
import com.vandenheste.klikr.event.RemoteTestEvent;
import com.vandenheste.klikr.event.SwitchPaneEvent;
import com.vandenheste.klikr.event.VoiceControlEvent;
import com.vandenheste.klikr.utils.thread.PaneThreadManager;
import de.greenrobot.event.EventBus;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class NumberFragment extends BaseFragment {
    private boolean connected;
    private String devMac;

    @InjectView(R.id.iv_blue)
    ImageView ivBlue;

    @InjectView(R.id.iv_green)
    ImageView ivGreen;

    @InjectView(R.id.iv_micro)
    ImageView ivMicro;

    @InjectView(R.id.iv_power)
    ImageView ivPower;

    @InjectView(R.id.iv_red)
    ImageView ivRed;

    @InjectView(R.id.iv_return)
    ImageView ivReturn;

    @InjectView(R.id.iv_yellow)
    ImageView ivYellow;
    private String local_id;
    private int powerType;

    @InjectView(R.id.rl_pane)
    RelativeLayout rl_pane;
    private String title;

    @InjectView(R.id.tv_custom)
    TextView tvCustom;

    @InjectView(R.id.tv_edit)
    TextView tvEdit;

    @InjectView(R.id.tv_num1)
    TextView tvNum1;

    @InjectView(R.id.tv_num2)
    TextView tvNum2;

    @InjectView(R.id.tv_num3)
    TextView tvNum3;

    @InjectView(R.id.tv_num4)
    TextView tvNum4;

    @InjectView(R.id.tv_num5)
    TextView tvNum5;

    @InjectView(R.id.tv_num6)
    TextView tvNum6;

    @InjectView(R.id.tv_num7)
    TextView tvNum7;

    @InjectView(R.id.tv_num8)
    TextView tvNum8;

    @InjectView(R.id.tv_num9)
    TextView tvNum9;

    @InjectView(R.id.tv_title)
    TextView tvTitle;

    @InjectView(R.id.tv_zero)
    TextView tvZero;
    private View.OnClickListener container = new View.OnClickListener() { // from class: com.vandenheste.klikr.fragment.NumberFragment.1
        @Override // android.view.View.OnClickListener
        public void onClick(View v) {
            if (!TextUtils.isEmpty(NumberFragment.this.devMac) && !NumberFragment.this.connected) {
                EventBus.getDefault().post(new ConnectEvent(NumberFragment.this.devMac));
            }
        }
    };
    public View.OnClickListener paneListener = new View.OnClickListener() { // from class: com.vandenheste.klikr.fragment.NumberFragment.2
        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            switch (view.getId()) {
                case R.id.iv_power /* 2131624141 */:
                    NumberFragment.this.sendCmd(1, view);
                    break;
                case R.id.tv_edit /* 2131624195 */:
                    EventBus.getDefault().post(new EditRemoteEvent());
                    break;
                case R.id.iv_micro /* 2131624196 */:
                    EventBus.getDefault().post(new VoiceControlEvent());
                    break;
                case R.id.iv_blue /* 2131624215 */:
                    NumberFragment.this.sendCmd(21, view);
                    break;
                case R.id.iv_return /* 2131624223 */:
                    EventBus.getDefault().post(new SwitchPaneEvent(NumberFragment.this.local_id));
                    break;
                case R.id.tv_num1 /* 2131624276 */:
                    NumberFragment.this.sendCmd(22, view);
                    break;
                case R.id.tv_num2 /* 2131624277 */:
                    NumberFragment.this.sendCmd(23, view);
                    break;
                case R.id.tv_num3 /* 2131624278 */:
                    NumberFragment.this.sendCmd(24, view);
                    break;
                case R.id.tv_num4 /* 2131624279 */:
                    NumberFragment.this.sendCmd(25, view);
                    break;
                case R.id.tv_num5 /* 2131624280 */:
                    NumberFragment.this.sendCmd(26, view);
                    break;
                case R.id.tv_num6 /* 2131624281 */:
                    NumberFragment.this.sendCmd(27, view);
                    break;
                case R.id.tv_num7 /* 2131624282 */:
                    NumberFragment.this.sendCmd(28, view);
                    break;
                case R.id.tv_num8 /* 2131624283 */:
                    NumberFragment.this.sendCmd(29, view);
                    break;
                case R.id.tv_num9 /* 2131624284 */:
                    NumberFragment.this.sendCmd(30, view);
                    break;
                case R.id.tv_custom /* 2131624285 */:
                    NumberFragment.this.sendCmd(40, view);
                    break;
                case R.id.tv_zero /* 2131624286 */:
                    NumberFragment.this.sendCmd(31, view);
                    break;
                case R.id.iv_red /* 2131624287 */:
                    NumberFragment.this.sendCmd(18, view);
                    break;
                case R.id.iv_green /* 2131624288 */:
                    NumberFragment.this.sendCmd(19, view);
                    break;
                case R.id.iv_yellow /* 2131624289 */:
                    NumberFragment.this.sendCmd(20, view);
                    break;
            }
        }
    };
    private Runnable refreshPane = new Runnable() { // from class: com.vandenheste.klikr.fragment.NumberFragment.3
        @Override // java.lang.Runnable
        public void run() {
            NumberFragment.this.initUI();
        }
    };

    public static NumberFragment newInstance(String title, String local_id, String devMac) {
        NumberFragment fragment = new NumberFragment();
        Bundle bundle = new Bundle();
        bundle.putString("local_id", local_id);
        bundle.putString("title", title);
        bundle.putString("devMac", devMac);
        fragment.setArguments(bundle);
        return fragment;
    }

    @Override // com.vandenheste.klikr.fragment.BaseFragment, android.support.v4.app.Fragment
    public void onCreate(@Nullable Bundle savedInstanceState) {
        EventBus.getDefault().register(this);
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            this.title = getArguments().getString("title");
            this.local_id = getArguments().getString("local_id");
            this.connected = getArguments().getBoolean("connected", false);
            this.devMac = getArguments().getString("devMac");
            this.myDevLocal = this.local_id;
        }
    }

    @Override // com.vandenheste.klikr.fragment.BaseFragment
    public void cancelPaneClickable() {
        this.rl_pane.setVisibility(0);
    }

    @Override // android.support.v4.app.Fragment
    @Nullable
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.number_pane, container, false);
        ButterKnife.inject(this, view);
        if (this.title != null) {
            this.tvTitle.setText(this.title);
        }
        initAlpha();
        return view;
    }

    @Override // android.support.v4.app.Fragment
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        initView();
    }

    private void initAlpha() {
        cancelPaneClickable();
        this.ivPower.setImageAlpha(100);
        this.ivMicro.setImageAlpha(100);
        this.ivRed.setImageAlpha(100);
        this.ivGreen.setImageAlpha(100);
        this.ivYellow.setImageAlpha(100);
        this.ivBlue.setImageAlpha(100);
        this.ivReturn.setImageAlpha(100);
        this.tvNum1.setAlpha(0.4f);
        this.tvNum2.setAlpha(0.4f);
        this.tvNum3.setAlpha(0.4f);
        this.tvNum4.setAlpha(0.4f);
        this.tvNum5.setAlpha(0.4f);
        this.tvNum6.setAlpha(0.4f);
        this.tvNum7.setAlpha(0.4f);
        this.tvNum8.setAlpha(0.4f);
        this.tvNum9.setAlpha(0.4f);
        this.tvCustom.setAlpha(0.4f);
        this.tvZero.setAlpha(0.4f);
        this.ivReturn.setOnClickListener(this.paneListener);
        setAlpha(this.ivReturn, 255);
    }

    private void initView() {
        this.rl_pane.setOnClickListener(this.container);
        if (!TextUtils.isEmpty(this.devMac) && BleControl.isConnectMac(this.devMac)) {
            this.currentConnectState = 1;
            this.connected = true;
            checkListener();
            initPane();
        }
    }

    @Override // com.vandenheste.klikr.fragment.BaseFragment
    public void initListener() {
        this.ivPower.setOnClickListener(this.paneListener);
        this.tvEdit.setOnClickListener(this.paneListener);
        this.ivMicro.setOnClickListener(this.paneListener);
        this.ivRed.setOnClickListener(this.paneListener);
        this.ivGreen.setOnClickListener(this.paneListener);
        this.ivYellow.setOnClickListener(this.paneListener);
        this.ivBlue.setOnClickListener(this.paneListener);
        this.tvNum1.setOnClickListener(this.paneListener);
        this.tvNum2.setOnClickListener(this.paneListener);
        this.tvNum3.setOnClickListener(this.paneListener);
        this.tvNum4.setOnClickListener(this.paneListener);
        this.tvNum5.setOnClickListener(this.paneListener);
        this.tvNum6.setOnClickListener(this.paneListener);
        this.tvNum7.setOnClickListener(this.paneListener);
        this.tvNum8.setOnClickListener(this.paneListener);
        this.tvNum9.setOnClickListener(this.paneListener);
        this.tvCustom.setOnClickListener(this.paneListener);
        this.tvZero.setOnClickListener(this.paneListener);
        this.ivReturn.setOnClickListener(this.paneListener);
    }

    public <T extends View> T find(int i) {
        return (T) getView().findViewById(i);
    }

    @Override // android.support.v4.app.Fragment
    public void onDestroy() {
        super.onDestroy();
    }

    @Override // com.vandenheste.klikr.fragment.BaseFragment, android.support.v4.app.Fragment
    public void onDestroyView() {
        EventBus.getDefault().unregister(this);
        super.onDestroyView();
        ButterKnife.reset(this);
    }

    public void clear() {
    }

    public void onEventMainThread(RemoteTestEvent event) {
        this.test = true;
    }

    public void onEventMainThread(PowerEvent event) {
        if (event.local_id.equals(this.local_id) && !this.connected) {
            this.powerType = event.powerType;
        }
    }

    public void onEventMainThread(EnablePaneEvent event) {
        if (event.local_id.equals(this.local_id) && !this.connected) {
            checkListener();
            initPane();
        }
    }

    public void onEventMainThread(RefreshPaneEvent event) {
        if (event.local_id.equals(this.local_id)) {
            if (!this.refreshDisconnect) {
                checkListener();
                initPane();
                return;
            }
            if (event.connectState == 1) {
                this.connected = true;
                checkListener();
                initPane();
            } else {
                this.connected = false;
                initAlpha();
            }
            this.currentConnectState = event.connectState;
        }
    }

    private void initPane() {
        this.rl_pane.setVisibility(8);
        PaneThreadManager.getInstance().start(this.refreshPane);
    }

    public void initUI() {
        List<LearningBean> list = MyDbUtils.getStudyListByDevice(getActivity(), this.local_id, this.email);
        if (list != null) {
            for (int i = 0; i < list.size(); i++) {
                int code = list.get(i).key_code;
                String cmd = list.get(i).study_cmd;
                int alpha = TextUtils.isEmpty(cmd) ? 100 : 255;
                switch (code) {
                    case 1:
                        setAlpha(this.ivPower, alpha);
                        break;
                    case 18:
                        setAlpha(this.ivRed, alpha);
                        break;
                    case 19:
                        setAlpha(this.ivGreen, alpha);
                        break;
                    case 20:
                        setAlpha(this.ivYellow, alpha);
                        break;
                    case 21:
                        setAlpha(this.ivBlue, alpha);
                        break;
                    case 22:
                        setAlpha(this.tvNum1, alpha);
                        break;
                    case 23:
                        setAlpha(this.tvNum2, alpha);
                        break;
                    case 24:
                        setAlpha(this.tvNum3, alpha);
                        break;
                    case 25:
                        setAlpha(this.tvNum4, alpha);
                        break;
                    case 26:
                        setAlpha(this.tvNum5, alpha);
                        break;
                    case 27:
                        setAlpha(this.tvNum6, alpha);
                        break;
                    case 28:
                        setAlpha(this.tvNum7, alpha);
                        break;
                    case 29:
                        setAlpha(this.tvNum8, alpha);
                        break;
                    case 30:
                        setAlpha(this.tvNum9, alpha);
                        break;
                    case 31:
                        setAlpha(this.tvZero, alpha);
                        break;
                    case 40:
                        setAlpha(this.tvCustom, alpha);
                        break;
                }
            }
            setAlpha(this.ivMicro, 255);
        }
    }

    private void setAlpha(final View view, final int alpha) {
        if (view instanceof ImageView) {
            if (getActivity() != null && view != null) {
                final ImageView iv = (ImageView) view;
                getActivity().runOnUiThread(new Runnable() { // from class: com.vandenheste.klikr.fragment.NumberFragment.4
                    @Override // java.lang.Runnable
                    public void run() {
                        if (iv.getImageAlpha() != alpha) {
                            iv.setImageAlpha(alpha);
                        }
                    }
                });
                return;
            }
            return;
        }
        if (getActivity() != null && view != null) {
            final float temp = (alpha * 1.0f) / 255.0f;
            getActivity().runOnUiThread(new Runnable() { // from class: com.vandenheste.klikr.fragment.NumberFragment.5
                @Override // java.lang.Runnable
                public void run() {
                    if (view.getAlpha() != temp) {
                        view.setAlpha(temp);
                    }
                }
            });
        }
    }
}
