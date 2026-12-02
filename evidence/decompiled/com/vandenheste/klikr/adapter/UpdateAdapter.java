package com.vandenheste.klikr.adapter;

import android.bluetooth.BluetoothDevice;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;
import com.vandenheste.klikr.R;
import com.vandenheste.klikr.utils.MyHolderUtils;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class UpdateAdapter extends BaseAdapter {
    private Context context;
    private LayoutInflater inflater;
    private List<BluetoothDevice> list;

    public UpdateAdapter(Context context, List<BluetoothDevice> list) {
        this.context = context;
        this.list = list;
        this.inflater = LayoutInflater.from(context);
    }

    @Override // android.widget.Adapter
    public int getCount() {
        return this.list.size();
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
            convertView = this.inflater.inflate(R.layout.update_device_item, (ViewGroup) null);
        }
        TextView tv_name = (TextView) MyHolderUtils.get(convertView, R.id.tv_name);
        TextView tv_mac = (TextView) MyHolderUtils.get(convertView, R.id.tv_mac);
        tv_name.setText(this.list.get(position).getName());
        tv_mac.setText(this.list.get(position).getAddress());
        return convertView;
    }
}
