package com.vandenheste.klikr.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import com.vandenheste.klikr.bean.ConsultBean;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class ConsultListAdapter extends BaseAdapter {
    private Context context;
    private LayoutInflater inflater;
    private List<ConsultBean> list;

    public ConsultListAdapter(List<ConsultBean> list, Context context) {
        this.list = list;
        this.context = context;
        this.inflater = LayoutInflater.from(context);
    }

    @Override // android.widget.Adapter
    public int getCount() {
        if (this.list != null) {
            return this.list.size();
        }
        return 0;
    }

    @Override // android.widget.Adapter
    public Object getItem(int position) {
        return this.list.get(position);
    }

    @Override // android.widget.Adapter
    public long getItemId(int position) {
        return position;
    }

    @Override // android.widget.Adapter
    public View getView(int position, View convertView, ViewGroup parent) {
        return convertView;
    }
}
