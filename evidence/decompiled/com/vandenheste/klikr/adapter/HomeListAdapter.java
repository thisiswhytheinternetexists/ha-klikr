package com.vandenheste.klikr.adapter;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.res.Resources;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.etek.bluetoothlib.util.KLog;
import com.facebook.common.util.UriUtil;
import com.squareup.picasso.Picasso;
import com.vandenheste.klikr.R;
import com.vandenheste.klikr.bean.RoomInfo;
import com.vandenheste.klikr.event.CheckShareData;
import com.vandenheste.klikr.utils.MyHolderUtils;
import com.vandenheste.klikr.utils.PreferenceUtils;
import de.greenrobot.event.EventBus;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class HomeListAdapter extends BaseAdapter {
    private MyClickListener clickListener;
    private Context context;
    private List<RoomInfo> deleleList;
    private Dialog dialog1;
    private Animation in;
    private LayoutInflater inflater;
    private List<RoomInfo> list;
    private MyLongClickListener longClickListener;
    private String packageName;
    private Resources resources;
    private Animation shake;
    private int tempW;
    private int width;
    private boolean isShow = false;
    private boolean isShare = false;
    private boolean showhint = false;
    private View.OnClickListener itemClickListener = new View.OnClickListener() { // from class: com.vandenheste.klikr.adapter.HomeListAdapter.2
        @Override // android.view.View.OnClickListener
        public void onClick(View v) {
            int pos = ((Integer) v.getTag()).intValue();
            if (HomeListAdapter.this.clickListener != null) {
                HomeListAdapter.this.clickListener.click(pos);
            }
        }
    };
    private View.OnLongClickListener itemLongClickListener = new View.OnLongClickListener() { // from class: com.vandenheste.klikr.adapter.HomeListAdapter.3
        @Override // android.view.View.OnLongClickListener
        public boolean onLongClick(View v) {
            int pos = ((Integer) v.getTag()).intValue();
            if (HomeListAdapter.this.longClickListener != null) {
                HomeListAdapter.this.longClickListener.click(pos);
                return true;
            }
            return true;
        }
    };

    public interface MyClickListener {
        void click(int i);
    }

    public interface MyLongClickListener {
        void click(int i);
    }

    public void setIsShare(boolean isShare) {
        this.isShare = isShare;
    }

    public HomeListAdapter(List<RoomInfo> list, List<RoomInfo> deleleList, Context context) {
        this.list = list;
        this.context = context;
        this.deleleList = deleleList;
        this.inflater = LayoutInflater.from(context);
        this.resources = context.getResources();
        this.packageName = context.getPackageName();
        initAnimation();
        initWidth();
    }

    public void setClickListener(MyClickListener clickListener) {
        this.clickListener = clickListener;
    }

    public void setLongClickListener(MyLongClickListener longClickListener) {
        this.longClickListener = longClickListener;
    }

    private void initWidth() {
        this.width = (int) (((double) PreferenceUtils.getScreenWidth(this.context)) * 0.486d);
        this.tempW = (int) (0.43d * ((double) this.width));
    }

    private void initAnimation() {
        this.shake = AnimationUtils.loadAnimation(this.context, R.anim.shake);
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

    @Override // android.widget.BaseAdapter
    public void notifyDataSetChanged() {
        super.notifyDataSetChanged();
    }

    @Override // android.widget.Adapter
    public View getView(int position, View convertView, ViewGroup parent) {
        int type = getItemViewType(position);
        switch (type) {
            case 0:
                if (convertView == null) {
                    convertView = this.inflater.inflate(R.layout.home_list_item, parent, false);
                    ViewGroup.LayoutParams params = convertView.getLayoutParams();
                    params.height = this.width;
                    params.width = this.width;
                    convertView.setLayoutParams(params);
                }
                setBindView(convertView, position);
                break;
            case 1:
                if (convertView == null) {
                    View convertView2 = this.inflater.inflate(R.layout.home_list_item2, parent, false);
                    ViewGroup.LayoutParams params2 = convertView2.getLayoutParams();
                    params2.height = this.width;
                    params2.width = this.width;
                    convertView2.setLayoutParams(params2);
                }
                break;
        }
        return convertView;
    }

    private void setBindView(View convertView, final int position) {
        TextView tv_name = (TextView) MyHolderUtils.get(convertView, R.id.tv_name);
        TextView tv_counts = (TextView) MyHolderUtils.get(convertView, R.id.tv_counts);
        ImageView iv_cycle = (ImageView) MyHolderUtils.get(convertView, R.id.iv_cycle);
        ImageView iv_item = (ImageView) MyHolderUtils.get(convertView, R.id.iv_item);
        LinearLayout ll_share = (LinearLayout) MyHolderUtils.get(convertView, R.id.ll_share);
        LinearLayout ll_item = (LinearLayout) MyHolderUtils.get(convertView, R.id.ll_item);
        RoomInfo info = this.list.get(position);
        tv_name.setText(info.room_name);
        int counts = this.list.get(position).counts;
        if (counts > 1) {
            tv_counts.setText(counts + " KlikRs");
        } else {
            tv_counts.setText(counts + " KlikR");
        }
        String img = info.room_icon;
        ll_item.setTag(Integer.valueOf(position));
        ll_item.setOnClickListener(this.itemClickListener);
        ll_item.setOnLongClickListener(this.itemLongClickListener);
        if (!img.contains(UriUtil.HTTP_SCHEME) && !img.contains("/")) {
            Picasso.with(this.context).load(this.resources.getIdentifier(img, "drawable", this.packageName)).resize(this.tempW, this.tempW).into(iv_item);
        } else if (!img.contains(UriUtil.HTTP_SCHEME)) {
            String uri = "file:///" + img;
            Picasso.with(this.context).load(uri).resize(this.tempW, this.tempW).into(iv_item);
        }
        if (this.isShow) {
            if (!this.list.get(position).isShow) {
                iv_cycle.startAnimation(this.in);
                this.list.get(position).isShow = true;
            }
            iv_cycle.setOnClickListener(new View.OnClickListener() { // from class: com.vandenheste.klikr.adapter.HomeListAdapter.1
                @Override // android.view.View.OnClickListener
                public void onClick(View v) {
                    HomeListAdapter.this.showDialog(position);
                }
            });
            iv_cycle.setVisibility(0);
        } else {
            this.list.get(position).isShow = false;
            iv_cycle.setVisibility(8);
            iv_cycle.setOnClickListener(null);
        }
        share(this.isShare, ll_share, position);
    }

    @Override // android.widget.BaseAdapter, android.widget.Adapter
    public int getItemViewType(int position) {
        return this.list.get(position).type;
    }

    private void share(boolean isShare, LinearLayout ll_share, final int position) {
        final ImageView iv_select = (ImageView) ll_share.findViewById(R.id.iv_select);
        if (isShare) {
            ll_share.setVisibility(0);
            ll_share.setBackgroundResource(R.drawable.share_not_select_bg);
            ll_share.setOnClickListener(new View.OnClickListener() { // from class: com.vandenheste.klikr.adapter.HomeListAdapter.4
                @Override // android.view.View.OnClickListener
                public void onClick(View v) {
                    boolean share = ((RoomInfo) HomeListAdapter.this.list.get(position)).isShare;
                    if (share) {
                        ((RoomInfo) HomeListAdapter.this.list.get(position)).isShare = false;
                        v.setBackgroundResource(R.drawable.share_not_select_bg);
                        iv_select.setVisibility(8);
                        EventBus.getDefault().post(new CheckShareData());
                        return;
                    }
                    ((RoomInfo) HomeListAdapter.this.list.get(position)).isShare = true;
                    v.setBackgroundResource(R.drawable.share_select_bg);
                    iv_select.setVisibility(0);
                    EventBus.getDefault().post(new CheckShareData());
                }
            });
        } else {
            ll_share.setVisibility(8);
            iv_select.setVisibility(8);
        }
    }

    @Override // android.widget.BaseAdapter, android.widget.Adapter
    public int getViewTypeCount() {
        return 2;
    }

    public void setVisbility(boolean isShow) {
        this.isShow = isShow;
    }

    public boolean isShow() {
        if (!this.isShow) {
            this.showhint = false;
        }
        return this.isShow;
    }

    public boolean isShare() {
        return this.isShare;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void deleteItem(int position) {
        this.deleleList.add(this.list.get(position));
        this.list.remove(position);
        notifyDataSetChanged();
    }

    private void createForgetDialog(final int position) {
        View view = View.inflate(this.context, R.layout.delete_dialog, null);
        view.findViewById(R.id.btn_cancel).setOnClickListener(new View.OnClickListener() { // from class: com.vandenheste.klikr.adapter.HomeListAdapter.5
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                HomeListAdapter.this.dialog1.dismiss();
            }
        });
        KLog.d("delete = " + position);
        view.findViewById(R.id.btn_confirm).setOnClickListener(new View.OnClickListener() { // from class: com.vandenheste.klikr.adapter.HomeListAdapter.6
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                HomeListAdapter.this.dialog1.dismiss();
                HomeListAdapter.this.deleteItem(position);
            }
        });
        this.dialog1 = new Dialog(this.context, R.style.mydialog);
        this.dialog1.setContentView(view);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showDialog(int position) {
        createForgetDialog(position);
        Activity activity = (Activity) this.context;
        if (activity != null && !activity.isFinishing()) {
            this.dialog1.show();
            WindowManager.LayoutParams params = this.dialog1.getWindow().getAttributes();
            params.width = (int) (((double) PreferenceUtils.getScreenWidth(this.context)) * 0.85d);
            params.height = -2;
            this.dialog1.getWindow().setAttributes(params);
            this.showhint = true;
        }
    }
}
