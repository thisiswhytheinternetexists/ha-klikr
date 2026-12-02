package com.vandenheste.klikr.fragment;

import android.os.Bundle;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentManager;
import android.support.v4.app.FragmentTransaction;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import com.etek.bluetoothlib.util.BleControl;
import com.vandenheste.klikr.R;
import com.vandenheste.klikr.event.RemoteTestEvent;
import com.vandenheste.klikr.event.SwitchPaneEvent;
import de.greenrobot.event.EventBus;

/* JADX INFO: loaded from: classes.dex */
public class SwitchFragment extends Fragment {
    private Fragment avFragment;
    private String devMac;
    private String devName;
    private int dev_type;
    private boolean disConnect;
    private FragmentManager fragmentManager;
    private String local_id;
    private Fragment mainFrag;
    private Fragment number2Fragment;
    private Fragment numberFragment;
    private int room_type;
    private int type;

    public static SwitchFragment newInstance(int room_type, String local_id, int devType, String devMac, String devName) {
        SwitchFragment fragment = new SwitchFragment();
        Bundle args = new Bundle();
        args.putInt("room_type", room_type);
        args.putString("local_id", local_id);
        args.putInt("devType", devType);
        args.putString("devMac", devMac);
        args.putString("devName", devName);
        fragment.setArguments(args);
        return fragment;
    }

    @Override // android.support.v4.app.Fragment
    public void onCreate(Bundle savedInstanceState) {
        EventBus.getDefault().register(this);
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            this.room_type = getArguments().getInt("room_type");
            this.local_id = getArguments().getString("local_id");
            this.devMac = getArguments().getString("devMac");
            this.dev_type = getArguments().getInt("devType");
            this.devName = getArguments().getString("devName");
        }
    }

    @Override // android.support.v4.app.Fragment
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_switch, container, false);
    }

    @Override // android.support.v4.app.Fragment
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        initChildFragment();
        this.fragmentManager = getChildFragmentManager();
        FragmentTransaction transaction = this.fragmentManager.beginTransaction();
        transaction.replace(R.id.frame, this.mainFrag);
        transaction.commit();
    }

    private void initChildFragment() {
        switch (this.room_type) {
            case 1:
                this.mainFrag = TVFragment.newInstance(this.local_id, this.devMac, this.devName);
                break;
            case 3:
            case 5:
            case 6:
            case 8:
            case 10:
            case 11:
                this.mainFrag = DVDFragment.newInstance(getDeviceName(), this.local_id, this.devMac);
                break;
            case 4:
                this.mainFrag = CableFragment.newInstance(this.local_id, this.devMac, this.devName);
                break;
            case 7:
                this.mainFrag = ProjectorFragment.newInstance(this.local_id, this.devMac, this.devName);
                break;
            case 9:
                this.mainFrag = TVFragment.newInstance(this.local_id, this.devMac, this.devName);
                break;
        }
    }

    private String getDeviceName() {
        Log.d("SwitchFragment", "room_type = " + this.room_type);
        switch (this.room_type) {
            case 1:
                return getString(R.string.device_add_television);
            case 2:
                return getString(R.string.device_add_air_con);
            case 3:
                return getString(R.string.device_add_bluray);
            case 4:
                return getString(R.string.device_add_cable_box);
            case 5:
                return getString(R.string.device_add_cd);
            case 6:
                return getString(R.string.device_add_dvd);
            case 7:
                return getString(R.string.device_add_projector);
            case 8:
                return getString(R.string.device_add_soundbar);
            case 9:
                return getString(R.string.device_add_av);
            case 10:
                return getString(R.string.device_add_streaming);
            case 11:
                return getString(R.string.device_add_vcr);
            case 12:
                return getString(R.string.device_add_other);
            case 13:
                return getString(R.string.apple_tv);
            case 14:
            default:
                return null;
            case 15:
                return getString(R.string.roku);
        }
    }

    public void onEventMainThread(SwitchPaneEvent event) {
        if (event != null && this.local_id.equals(event.local_id)) {
            FragmentTransaction beginTransaction = this.fragmentManager.beginTransaction();
            if (this.type == 0) {
                if (this.dev_type == 1 || this.dev_type == 4) {
                    if (this.numberFragment == null) {
                        this.numberFragment = NumberFragment.newInstance(getDeviceName(), this.local_id, this.devMac);
                    }
                    beginTransaction.replace(R.id.frame, this.numberFragment);
                } else if (this.dev_type != 9) {
                    if (this.number2Fragment == null) {
                        this.number2Fragment = Number2Fragment.newInstance(getDeviceName(), this.local_id, this.devMac);
                    }
                    beginTransaction.replace(R.id.frame, this.number2Fragment);
                } else {
                    if (this.avFragment == null) {
                        this.avFragment = AVFragment.newInstance(getDeviceName(), this.local_id, this.devMac);
                    }
                    beginTransaction.replace(R.id.frame, this.avFragment);
                }
                this.type = 1;
            } else {
                beginTransaction.replace(R.id.frame, this.mainFrag);
                this.type = 0;
            }
            beginTransaction.commit();
        }
    }

    @Override // android.support.v4.app.Fragment
    public void onDestroyView() {
        disConnect();
        EventBus.getDefault().unregister(this);
        super.onDestroyView();
    }

    private void disConnect() {
        if (this.disConnect && BleControl.isConnectMac(this.devMac)) {
            BleControl.disconnecttMac(this.devMac);
        }
    }

    public void onEventMainThread(RemoteTestEvent event) {
    }

    @Override // android.support.v4.app.Fragment
    public void setUserVisibleHint(boolean isVisibleToUser) {
        super.setUserVisibleHint(true);
    }
}
