package com.vandenheste.klikr.adapter;

import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentManager;
import android.view.ViewGroup;
import com.etek.bluetoothlib.util.KLog;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class RoomPagerAdapter extends SmartFragmentStatePagerAdapter {
    private FragmentManager fm;
    private List<Fragment> fragments;

    public RoomPagerAdapter(FragmentManager fm, List<Fragment> fragList) {
        super(fm);
        this.fm = fm;
        this.fragments = fragList;
    }

    @Override // android.support.v4.app.FragmentStatePagerAdapter
    public Fragment getItem(int position) {
        return this.fragments.get(position);
    }

    @Override // android.support.v4.view.PagerAdapter
    public int getCount() {
        if (this.fragments != null) {
            return this.fragments.size();
        }
        return 0;
    }

    @Override // android.support.v4.view.PagerAdapter
    public int getItemPosition(Object item) {
        return -2;
    }

    @Override // com.vandenheste.klikr.adapter.SmartFragmentStatePagerAdapter, android.support.v4.app.FragmentStatePagerAdapter, android.support.v4.view.PagerAdapter
    public void destroyItem(ViewGroup container, int position, Object object) {
        KLog.d("destroyItem = ");
        super.destroyItem(container, position, object);
    }
}
