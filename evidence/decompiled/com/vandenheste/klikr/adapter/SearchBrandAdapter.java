package com.vandenheste.klikr.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;
import com.vandenheste.klikr.R;
import com.vandenheste.klikr.bean.SearchDeviceBean;
import com.vandenheste.klikr.utils.MyHolderUtils;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class SearchBrandAdapter extends BaseAdapter {
    private Context context;
    private LayoutInflater inflater;
    private List<SearchDeviceBean> list;

    public SearchBrandAdapter(List<SearchDeviceBean> list, Context context) {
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
            convertView = this.inflater.inflate(R.layout.search_brand_list_item, (ViewGroup) null);
        }
        TextView tv_item = (TextView) MyHolderUtils.get(convertView, R.id.tv_item);
        tv_item.setText(this.list.get(position).name);
        return convertView;
    }
}
