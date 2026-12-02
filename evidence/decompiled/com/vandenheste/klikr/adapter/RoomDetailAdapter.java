package com.vandenheste.klikr.adapter;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.res.Resources;
import android.net.Uri;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.facebook.common.util.UriUtil;
import com.facebook.drawee.view.SimpleDraweeView;
import com.vandenheste.klikr.R;
import com.vandenheste.klikr.bean.DeviceListBean;
import com.vandenheste.klikr.utils.PreferenceUtils;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class RoomDetailAdapter extends RecyclerView.Adapter<MyViewHolder> {
    private int[] colors;
    private Context context;
    private List<DeviceListBean> deleleList;
    private Dialog dialog1;
    private Animation in;
    private List<DeviceListBean> list;
    private MyItemClickListener mItemClickListener;
    private MyItemLongClickListener mItemLongClickListener;
    private String packageName;
    private Resources resources;
    private RecyclerView rv_devices;
    private Animation shake;
    private int width;
    private boolean isShow = false;
    private boolean showhint = false;

    public interface MyItemClickListener {
        void onItemClick(View view, int i);
    }

    public interface MyItemLongClickListener {
        boolean onItemLongClick(View view, int i);
    }

    public RoomDetailAdapter(Context context, List<DeviceListBean> list, List<DeviceListBean> deleleList, RecyclerView rv_devices) {
        this.list = list;
        this.context = context;
        this.deleleList = deleleList;
        this.rv_devices = rv_devices;
        this.resources = context.getResources();
        this.packageName = context.getPackageName();
        initColors();
        initAnimation();
    }

    private void initAnimation() {
        this.in = AnimationUtils.loadAnimation(this.context, R.anim.fade_in);
        this.shake = AnimationUtils.loadAnimation(this.context, R.anim.shake);
    }

    private void initColors() {
        this.colors = new int[2];
        this.colors[0] = this.context.getResources().getColor(R.color.home_text_gray);
        this.colors[1] = this.context.getResources().getColor(R.color.white);
    }

    @Override // android.support.v7.widget.RecyclerView.Adapter
    public MyViewHolder onCreateViewHolder(ViewGroup viewGroup, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(this.context);
        switch (viewType) {
            case 0:
                View v = inflater.inflate(R.layout.room_detail_list_item, viewGroup, false);
                MyViewHolder holder = new MyViewHolder(v, this.mItemClickListener, this.mItemLongClickListener);
                holder.tv_name = (TextView) v.findViewById(R.id.tv_name);
                holder.iv_cycle = (ImageView) v.findViewById(R.id.iv_cycle);
                holder.iv_item = (SimpleDraweeView) v.findViewById(R.id.iv_item);
                holder.ll_content = (LinearLayout) v.findViewById(R.id.ll_content);
                return holder;
            case 1:
                return new MyViewHolder(inflater.inflate(R.layout.room_detail_list_item2, viewGroup, false), null, this.mItemLongClickListener);
            default:
                return null;
        }
    }

    @Override // android.support.v7.widget.RecyclerView.Adapter
    public void onBindViewHolder(MyViewHolder holder, final int position) {
        if (position == 0) {
            this.width = (int) (((double) this.rv_devices.getHeight()) * 0.9d);
        }
        int viewType = getItemViewType(position);
        switch (viewType) {
            case 0:
                ViewGroup.LayoutParams params = holder.itemView.getLayoutParams();
                params.height = this.width;
                params.width = this.width;
                holder.itemView.setLayoutParams(params);
                holder.position = position;
                holder.tv_name.setText(this.list.get(position).dev_name);
                String img = this.list.get(position).dev_icon;
                if (!img.contains(UriUtil.HTTP_SCHEME) && !img.contains("/")) {
                    Uri uri = Uri.parse("res://" + this.packageName + "/" + this.resources.getIdentifier(img, "drawable", this.packageName));
                    holder.iv_item.setImageURI(uri);
                } else if (!img.contains(UriUtil.HTTP_SCHEME)) {
                    Uri uri2 = Uri.parse("file://" + img);
                    holder.iv_item.setImageURI(uri2);
                }
                boolean isClick = this.list.get(position).isClick;
                if (this.isShow) {
                    if (!this.list.get(position).isShow) {
                        holder.iv_cycle.startAnimation(this.in);
                        this.list.get(position).isShow = true;
                    }
                    holder.iv_cycle.setOnClickListener(new View.OnClickListener() { // from class: com.vandenheste.klikr.adapter.RoomDetailAdapter.1
                        @Override // android.view.View.OnClickListener
                        public void onClick(View v) {
                            if (!RoomDetailAdapter.this.showhint) {
                                RoomDetailAdapter.this.showDialog(position);
                            } else {
                                RoomDetailAdapter.this.deleteItem(position);
                            }
                        }
                    });
                    enableEditorIcon(this.isShow, holder);
                    enableClickState(false, holder);
                } else {
                    enableEditorIcon(this.isShow, holder);
                    enableClickState(isClick, holder);
                    this.list.get(position).isShow = false;
                }
                break;
            case 1:
                ViewGroup.LayoutParams params2 = holder.itemView.getLayoutParams();
                params2.height = this.width;
                params2.width = this.width;
                holder.itemView.setLayoutParams(params2);
                break;
        }
    }

    private void enableClickState(boolean isClick, MyViewHolder holder) {
        if (isClick) {
            holder.ll_content.setBackgroundResource(R.drawable.room_detail_bg);
            holder.tv_name.setTextColor(this.colors[1]);
            holder.tv_name.setBackgroundResource(R.drawable.room_detail_selected);
        } else {
            holder.ll_content.setBackgroundResource(R.drawable.home_list_bg);
            holder.tv_name.setTextColor(this.colors[0]);
            holder.tv_name.setBackgroundDrawable(null);
        }
    }

    private void enableEditorIcon(boolean isShow, MyViewHolder holder) {
        if (isShow) {
            holder.iv_cycle.setVisibility(0);
            holder.ll_content.setBackgroundResource(R.drawable.home_list_bg);
            holder.tv_name.setTextColor(this.colors[0]);
            holder.tv_name.setBackgroundDrawable(null);
            return;
        }
        holder.iv_cycle.setVisibility(8);
    }

    @Override // android.support.v7.widget.RecyclerView.Adapter
    public int getItemCount() {
        if (this.list != null) {
            return this.list.size();
        }
        return 0;
    }

    protected class MyViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener, View.OnLongClickListener {
        ImageView iv_cycle;
        SimpleDraweeView iv_item;
        LinearLayout ll_content;
        private MyItemClickListener mItemClickListener;
        private MyItemLongClickListener mItemLongClickListener;
        public int position;
        TextView tv_name;

        public MyViewHolder(View itemView) {
            super(itemView);
            this.position = 0;
        }

        public MyViewHolder(View itemView, MyItemClickListener mItemClickListener, MyItemLongClickListener mItemLongClickListener) {
            super(itemView);
            this.position = 0;
            this.mItemClickListener = mItemClickListener;
            this.mItemLongClickListener = mItemLongClickListener;
            if (mItemClickListener != null) {
                itemView.setOnClickListener(this);
            }
            if (mItemLongClickListener != null) {
                itemView.setOnLongClickListener(this);
            }
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            this.mItemClickListener.onItemClick(view, this.position);
        }

        @Override // android.view.View.OnLongClickListener
        public boolean onLongClick(View view) {
            return this.mItemLongClickListener.onItemLongClick(view, this.position);
        }
    }

    @Override // android.support.v7.widget.RecyclerView.Adapter
    public int getItemViewType(int position) {
        return this.list.get(position).type;
    }

    public void setOnItemClickListener(MyItemClickListener listener) {
        this.mItemClickListener = listener;
    }

    public void setOnItemLongClickListener(MyItemLongClickListener listener) {
        this.mItemLongClickListener = listener;
    }

    public void performanClick(int position, View v) {
        this.mItemClickListener.onItemClick(v, position);
    }

    public void setVisbility(boolean isShow) {
        this.isShow = isShow;
    }

    public boolean isShow() {
        return this.isShow;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void deleteItem(int position) {
        this.deleleList.add(this.list.get(position));
        this.list.remove(position);
        notifyDataSetChanged();
    }

    private void createForgetDialog(final int position) {
        View view = View.inflate(this.context, R.layout.delete_device_dialog, null);
        view.findViewById(R.id.btn_cancel).setOnClickListener(new View.OnClickListener() { // from class: com.vandenheste.klikr.adapter.RoomDetailAdapter.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                RoomDetailAdapter.this.dialog1.dismiss();
            }
        });
        view.findViewById(R.id.btn_confirm).setOnClickListener(new View.OnClickListener() { // from class: com.vandenheste.klikr.adapter.RoomDetailAdapter.3
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                RoomDetailAdapter.this.dialog1.dismiss();
                RoomDetailAdapter.this.deleteItem(position);
            }
        });
        this.dialog1 = new Dialog(this.context, R.style.mydialog);
        this.dialog1.setContentView(view);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showDialog(int position) {
        if (this.dialog1 == null) {
            createForgetDialog(position);
        }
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
