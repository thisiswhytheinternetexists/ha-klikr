package com.vandenheste.klikr.adapter;

import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentManager;
import android.support.v4.app.FragmentStatePagerAdapter;
import com.vandenheste.klikr.bean.DeviceListBean;
import com.vandenheste.klikr.fragment.AirConFragment;
import com.vandenheste.klikr.fragment.AmazonFireFragment;
import com.vandenheste.klikr.fragment.AppleTvFragment;
import com.vandenheste.klikr.fragment.OtherFragment;
import com.vandenheste.klikr.fragment.RokuFragment;
import com.vandenheste.klikr.fragment.SwitchFragment;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class RoomTestAdapter extends FragmentStatePagerAdapter {
    public final int LOOPS_COUNT;
    private List<DeviceListBean> list;

    public RoomTestAdapter(FragmentManager fm, List<DeviceListBean> list) {
        super(fm);
        this.LOOPS_COUNT = 10000;
        this.list = list;
    }

    @Override // android.support.v4.app.FragmentStatePagerAdapter
    public Fragment getItem(int position) {
        if (this.list == null || this.list.size() <= 0) {
            return null;
        }
        int position2 = position % this.list.size();
        DeviceListBean bean = this.list.get(position2);
        return getFragment(bean.type_id, bean.local_id, position2);
    }

    private Fragment getFragment(int room_type, String local_id, int position) {
        String mac = this.list.get(position).dev_mac;
        String name = this.list.get(position).dev_name;
        int devType = this.list.get(position).type_id;
        switch (room_type) {
            case 1:
            case 3:
            case 4:
            case 5:
            case 6:
            case 7:
            case 8:
            case 9:
            case 10:
            case 11:
                Fragment pane = SwitchFragment.newInstance(room_type, local_id, devType, mac, name);
                return pane;
            case 2:
                Fragment pane2 = AirConFragment.createFragment(this.list.get(position));
                return pane2;
            case 12:
                Fragment pane3 = OtherFragment.createFragment(local_id, mac, name);
                return pane3;
            case 13:
                Fragment pane4 = AppleTvFragment.createFragment(local_id, mac, name);
                return pane4;
            case 14:
                Fragment pane5 = AmazonFireFragment.createFragment(local_id, mac, name);
                return pane5;
            case 15:
                Fragment pane6 = RokuFragment.createFragment(local_id, mac, name);
                return pane6;
            default:
                return null;
        }
    }

    @Override // android.support.v4.view.PagerAdapter
    public int getCount() {
        if (this.list != null && this.list.size() > 0) {
            if (this.list.size() == 1) {
                return 1;
            }
            return this.list.size() * 10000;
        }
        return 0;
    }
}
