package com.vandenheste.klikr.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;
import com.vandenheste.klikr.R;
import com.vandenheste.klikr.bean.DeviceTypeBean;
import com.vandenheste.klikr.utils.MyHolderUtils;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class SelectStreamAdapter extends BaseAdapter {
    private Context context;
    private LayoutInflater inflater;
    private List<DeviceTypeBean> list;

    public SelectStreamAdapter(List<DeviceTypeBean> list, Context context) {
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
        if (convertView == null) {
            convertView = this.inflater.inflate(R.layout.select_stream_item, (ViewGroup) null);
        }
        TextView tv_item = (TextView) MyHolderUtils.get(convertView, R.id.tv_item);
        tv_item.setText(this.list.get(position).type_name);
        return convertView;
    }
}
