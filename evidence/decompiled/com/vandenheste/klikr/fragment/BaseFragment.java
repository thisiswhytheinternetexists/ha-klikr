package com.vandenheste.klikr.fragment;

import android.os.Bundle;
import android.os.Handler;
import android.support.annotation.Nullable;
import android.support.v4.app.Fragment;
import android.view.View;
import android.widget.ImageView;
import com.etek.bluetoothlib.util.KLog;
import com.vandenheste.klikr.R;
import com.vandenheste.klikr.bean.AirConState;
import com.vandenheste.klikr.db.MyDbUtils;
import com.vandenheste.klikr.event.PaneEvent;
import com.vandenheste.klikr.utils.PreferenceUtils;
import de.greenrobot.event.EventBus;

/* JADX INFO: loaded from: classes.dex */
public abstract class BaseFragment extends Fragment {
    protected String email;
    public boolean initListener;
    protected String myDevLocal;
    private AirConState playState;
    protected int playType;
    public boolean test = false;
    public boolean disConnect = false;
    public int currentConnectState = 0;
    public boolean refreshDisconnect = true;
    protected Handler handler = new Handler();

    public abstract void cancelPaneClickable();

    public abstract void initListener();

    @Override // android.support.v4.app.Fragment
    public void onCreate(Bundle savedInstanceState) {
        this.initListener = false;
        this.email = PreferenceUtils.getEmailAddr(getActivity());
        super.onCreate(savedInstanceState);
    }

    @Override // android.support.v4.app.Fragment
    public void onViewCreated(View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        this.playState = MyDbUtils.getAirconState(this.myDevLocal, getActivity());
        if (this.playState == null) {
            this.playState = new AirConState();
            this.playState.dev_local = this.myDevLocal;
            this.playState.power_state = 8;
            MyDbUtils.insertAirconState(this.playState, getActivity());
        }
        if (this.playState.power_state == 8) {
            this.playType = 1;
        } else {
            this.playType = 0;
        }
        boolean enableVoiceControl = PreferenceUtils.getIsEnableVoiceControl(getContext());
        ImageView ivVoice = (ImageView) getView().findViewById(R.id.iv_micro);
        KLog.d("ivVoice = " + ivVoice);
        if (ivVoice != null) {
            int visibility = enableVoiceControl ? 0 : 8;
            ivVoice.setVisibility(visibility);
        }
    }

    public void checkListener() {
        if (!this.initListener) {
            this.initListener = true;
            initListener();
        }
    }

    public void setInitListener(boolean initListener) {
        this.initListener = initListener;
    }

    protected void sendCmd(int cmd, View view) {
        int type;
        if (view.getTag() == null) {
            view.setTag(0);
        }
        int type2 = ((Integer) view.getTag()).intValue();
        if (type2 == 0) {
            type = type2 + 1;
            view.setTag(Integer.valueOf(type));
            sendCmd(cmd, type);
        } else {
            type = 0;
            view.setTag(0);
            sendCmd(cmd, 0);
        }
        KLog.d("type = " + type);
    }

    protected void sendCmd(int cmd, int pos) {
        if (cmd == 8) {
            this.playState.power_state = 8;
        } else if (cmd == 51) {
            this.playState.power_state = 51;
        }
        if (!this.test) {
            EventBus.getDefault().post(new PaneEvent(cmd, pos));
        }
    }

    protected void sendCmd(int cmd) {
        if (!this.test) {
            EventBus.getDefault().post(new PaneEvent(cmd));
        }
    }

    @Override // android.support.v4.app.Fragment
    public void onDestroyView() {
        super.onDestroyView();
        MyDbUtils.updateAirconState(this.playState, getActivity());
    }

    @Override // android.support.v4.app.Fragment
    public void setUserVisibleHint(boolean isVisibleToUser) {
        super.setUserVisibleHint(true);
    }
}
