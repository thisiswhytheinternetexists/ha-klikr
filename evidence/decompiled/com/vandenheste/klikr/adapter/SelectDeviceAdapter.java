package com.vandenheste.klikr.adapter;

import android.content.Context;
import android.content.res.Resources;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;
import com.etek.bluetoothlib.util.KLog;
import com.facebook.common.util.UriUtil;
import com.squareup.picasso.Picasso;
import com.vandenheste.klikr.R;
import com.vandenheste.klikr.bean.DeviceTypeBean;
import com.vandenheste.klikr.utils.MyHolderUtils;
import com.vandenheste.klikr.utils.MyResUtils;
import com.vandenheste.klikr.utils.PreferenceUtils;
import com.vandenheste.klikr.utils.constant.ResItem;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class SelectDeviceAdapter extends BaseAdapter {
    private Context context;
    private Animation in;
    private LayoutInflater inflater;
    private List<DeviceTypeBean> list;
    private String packageName;
    private Resources resources;
    private int tempW;
    private int width;

    public SelectDeviceAdapter(List<DeviceTypeBean> list, Context context) {
        this.list = list;
        this.context = context;
        this.inflater = LayoutInflater.from(context);
        this.resources = context.getResources();
        this.packageName = context.getPackageName();
        initAnimation();
        initWidth();
    }

    private void initWidth() {
        int screenWidth = PreferenceUtils.getScreenWidth(this.context);
        this.width = ((int) (((double) screenWidth) * 0.3d)) - 1;
        KLog.d("width = " + this.width);
        this.tempW = (int) (0.54d * ((double) this.width));
    }

    private void initAnimation() {
        this.in = AnimationUtils.loadAnimation(this.context, R.anim.fade_in);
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
        int type = getItemViewType(position);
        switch (type) {
            case 0:
                if (convertView == null) {
                    convertView = this.inflater.inflate(R.layout.select_room_type_item, parent, false);
                    ViewGroup.LayoutParams params = convertView.getLayoutParams();
                    params.height = this.width;
                    params.width = this.width;
                    convertView.setLayoutParams(params);
                }
                TextView tv_name = (TextView) MyHolderUtils.get(convertView, R.id.tv_name);
                ImageView iv_item = (ImageView) MyHolderUtils.get(convertView, R.id.iv_item);
                DeviceTypeBean bean = this.list.get(position);
                String img = bean.img_url;
                if (!img.contains(UriUtil.HTTP_SCHEME) && !img.contains("/")) {
                    Picasso.with(this.context).load(this.resources.getIdentifier(img, "drawable", this.packageName)).resize(this.tempW, this.tempW).into(iv_item);
                } else if (!img.contains(UriUtil.HTTP_SCHEME)) {
                    String uri = "file:///" + img;
                    Picasso.with(this.context).load(uri).resize(this.tempW, this.tempW).into(iv_item);
                }
                ResItem resItem = MyResUtils.getResItem(bean.type_name);
                if (resItem.resId != 0) {
                    tv_name.setText(resItem.resId);
                } else {
                    tv_name.setText(bean.type_name);
                }
                break;
            case 1:
                if (convertView == null) {
                    View convertView2 = this.inflater.inflate(R.layout.select_room_type_item2, parent, false);
                    ViewGroup.LayoutParams params2 = convertView2.getLayoutParams();
                    params2.height = this.width;
                    params2.width = this.width;
                    convertView2.setLayoutParams(params2);
                }
                break;
        }
        return convertView;
    }

    @Override // android.widget.BaseAdapter, android.widget.Adapter
    public int getItemViewType(int position) {
        return this.list.get(position).type;
    }

    @Override // android.widget.BaseAdapter, android.widget.Adapter
    public int getViewTypeCount() {
        return 2;
    }
}
