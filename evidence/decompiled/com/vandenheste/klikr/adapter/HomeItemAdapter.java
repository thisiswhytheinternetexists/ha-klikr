package com.vandenheste.klikr.adapter;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.res.Resources;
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
import com.etek.bluetoothlib.util.KLog;
import com.facebook.common.util.UriUtil;
import com.squareup.picasso.Picasso;
import com.vandenheste.klikr.R;
import com.vandenheste.klikr.bean.RoomInfo;
import com.vandenheste.klikr.event.CheckShareData;
import com.vandenheste.klikr.utils.MyHolderUtils;
import com.vandenheste.klikr.utils.MyResUtils;
import com.vandenheste.klikr.utils.PreferenceUtils;
import com.vandenheste.klikr.widget.advrecyclerview.draggable.DraggableItemAdapter;
import com.vandenheste.klikr.widget.advrecyclerview.draggable.ItemDraggableRange;
import com.vandenheste.klikr.widget.advrecyclerview.utils.AbstractDraggableItemViewHolder;
import de.greenrobot.event.EventBus;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class HomeItemAdapter extends RecyclerView.Adapter<MyViewHolder> implements DraggableItemAdapter<MyViewHolder> {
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
    private int tempW;
    private int width;
    private boolean isShow = false;
    private boolean isShare = false;
    private boolean showhint = false;
    private View.OnClickListener itemClickListener = new View.OnClickListener() { // from class: com.vandenheste.klikr.adapter.HomeItemAdapter.5
        @Override // android.view.View.OnClickListener
        public void onClick(View v) {
            int pos = ((Integer) v.getTag()).intValue();
            if (HomeItemAdapter.this.clickListener != null) {
                HomeItemAdapter.this.clickListener.click(pos);
            }
        }
    };
    private View.OnLongClickListener itemLongClickListener = new View.OnLongClickListener() { // from class: com.vandenheste.klikr.adapter.HomeItemAdapter.6
        @Override // android.view.View.OnLongClickListener
        public boolean onLongClick(View v) {
            int pos = ((Integer) v.getTag()).intValue();
            if (HomeItemAdapter.this.longClickListener != null) {
                HomeItemAdapter.this.longClickListener.click(pos);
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

    public HomeItemAdapter(List<RoomInfo> list, List<RoomInfo> deleleList, Context context) {
        setHasStableIds(true);
        this.list = list;
        this.context = context;
        this.deleleList = deleleList;
        this.inflater = LayoutInflater.from(context);
        this.resources = context.getResources();
        this.packageName = context.getPackageName();
        initAnimation();
        initWidth();
    }

    private void initWidth() {
        this.width = (int) (((double) PreferenceUtils.getScreenWidth(this.context)) * 0.486d);
        this.tempW = (int) (0.43d * ((double) this.width));
    }

    private void initAnimation() {
        this.in = AnimationUtils.loadAnimation(this.context, R.anim.fade_in);
    }

    @Override // android.support.v7.widget.RecyclerView.Adapter
    public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = this.inflater.inflate(R.layout.home_list_item, parent, false);
        RecyclerView.LayoutParams params = (RecyclerView.LayoutParams) view.getLayoutParams();
        params.height = this.width;
        params.width = this.width;
        view.setLayoutParams(params);
        return new MyViewHolder(view);
    }

    @Override // android.support.v7.widget.RecyclerView.Adapter
    public void onBindViewHolder(MyViewHolder holder, final int position) {
        RoomInfo info = this.list.get(position);
        holder.tv_name.setText(MyResUtils.getFinalReplace(this.context, info.room_name));
        int counts = this.list.get(position).counts;
        if (counts > 1) {
            holder.tv_counts.setText(counts + " KlikRs");
        } else {
            holder.tv_counts.setText(counts + " KlikR");
        }
        String img = info.room_icon;
        holder.ll_item.setTag(Integer.valueOf(position));
        holder.ll_item.setOnClickListener(this.itemClickListener);
        holder.ll_item.setOnLongClickListener(this.itemLongClickListener);
        if (!img.contains(UriUtil.HTTP_SCHEME) && !img.contains("/")) {
            Picasso.with(this.context).load(this.resources.getIdentifier(img, "drawable", this.packageName)).resize(this.tempW, this.tempW).into(holder.iv_item);
        } else if (!img.contains(UriUtil.HTTP_SCHEME)) {
            String uri = "file:///" + img;
            Picasso.with(this.context).load(uri).resize(this.tempW, this.tempW).into(holder.iv_item);
        }
        if (this.isShow) {
            if (!this.list.get(position).isShow) {
                holder.iv_cycle.startAnimation(this.in);
                this.list.get(position).isShow = true;
            }
            holder.iv_cycle.setOnClickListener(new View.OnClickListener() { // from class: com.vandenheste.klikr.adapter.HomeItemAdapter.1
                @Override // android.view.View.OnClickListener
                public void onClick(View v) {
                    HomeItemAdapter.this.showDialog(position);
                }
            });
            holder.iv_cycle.setVisibility(0);
        } else {
            this.list.get(position).isShow = false;
            holder.iv_cycle.setVisibility(8);
            holder.iv_cycle.setOnClickListener(null);
        }
        share(this.isShare, holder.ll_share, position);
    }

    @Override // android.support.v7.widget.RecyclerView.Adapter
    public int getItemCount() {
        return this.list.size();
    }

    @Override // android.support.v7.widget.RecyclerView.Adapter
    public long getItemId(int position) {
        return 10L;
    }

    @Override // android.support.v7.widget.RecyclerView.Adapter
    public int getItemViewType(int position) {
        return 0;
    }

    @Override // com.vandenheste.klikr.widget.advrecyclerview.draggable.DraggableItemAdapter
    public boolean onCheckCanStartDrag(MyViewHolder holder, int position, int x, int y) {
        return true;
    }

    @Override // com.vandenheste.klikr.widget.advrecyclerview.draggable.DraggableItemAdapter
    public ItemDraggableRange onGetItemDraggableRange(MyViewHolder holder, int position) {
        return null;
    }

    @Override // com.vandenheste.klikr.widget.advrecyclerview.draggable.DraggableItemAdapter
    public void onMoveItem(int fromPosition, int toPosition) {
        KLog.d("onMoveItem(fromPosition = " + fromPosition + ", toPosition = " + toPosition + ")");
        if (fromPosition != toPosition) {
            moveItem(fromPosition, toPosition);
            notifyItemMoved(fromPosition, toPosition);
        }
    }

    public void moveItem(int fromPosition, int toPosition) {
        if (fromPosition != toPosition) {
            RoomInfo item = this.list.remove(fromPosition);
            this.list.add(toPosition, item);
        }
    }

    public static class MyViewHolder extends AbstractDraggableItemViewHolder {
        public ImageView iv_cycle;
        public ImageView iv_item;
        public ImageView iv_select;
        public LinearLayout ll_item;
        public LinearLayout ll_share;
        public TextView tv_counts;
        public TextView tv_name;

        public MyViewHolder(View view) {
            super(view);
            this.tv_name = (TextView) MyHolderUtils.get(view, R.id.tv_name);
            this.tv_counts = (TextView) MyHolderUtils.get(view, R.id.tv_counts);
            this.iv_cycle = (ImageView) MyHolderUtils.get(view, R.id.iv_cycle);
            this.iv_item = (ImageView) MyHolderUtils.get(view, R.id.iv_item);
            this.ll_share = (LinearLayout) MyHolderUtils.get(view, R.id.ll_share);
            this.iv_select = (ImageView) MyHolderUtils.get(view, R.id.iv_select);
            this.ll_item = (LinearLayout) MyHolderUtils.get(view, R.id.ll_item);
        }
    }

    private void share(boolean isShare, LinearLayout ll_share, final int position) {
        final ImageView iv_select = (ImageView) ll_share.findViewById(R.id.iv_select);
        if (isShare) {
            ll_share.setVisibility(0);
            ll_share.setBackgroundResource(R.drawable.share_not_select_bg);
            ll_share.setOnClickListener(new View.OnClickListener() { // from class: com.vandenheste.klikr.adapter.HomeItemAdapter.2
                @Override // android.view.View.OnClickListener
                public void onClick(View v) {
                    boolean share = ((RoomInfo) HomeItemAdapter.this.list.get(position)).isShare;
                    if (share) {
                        ((RoomInfo) HomeItemAdapter.this.list.get(position)).isShare = false;
                        v.setBackgroundResource(R.drawable.share_not_select_bg);
                        iv_select.setVisibility(8);
                        EventBus.getDefault().post(new CheckShareData());
                        return;
                    }
                    ((RoomInfo) HomeItemAdapter.this.list.get(position)).isShare = true;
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

    private void createForgetDialog(final int position) {
        View view = View.inflate(this.context, R.layout.delete_dialog, null);
        view.findViewById(R.id.btn_cancel).setOnClickListener(new View.OnClickListener() { // from class: com.vandenheste.klikr.adapter.HomeItemAdapter.3
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                HomeItemAdapter.this.dialog1.dismiss();
            }
        });
        KLog.d("delete = " + position);
        view.findViewById(R.id.btn_confirm).setOnClickListener(new View.OnClickListener() { // from class: com.vandenheste.klikr.adapter.HomeItemAdapter.4
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                HomeItemAdapter.this.dialog1.dismiss();
                HomeItemAdapter.this.deleteItem(position);
            }
        });
        this.dialog1 = new Dialog(this.context, R.style.mydialog);
        this.dialog1.setContentView(view);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void deleteItem(int position) {
        this.deleleList.add(this.list.get(position));
        this.list.remove(position);
        notifyDataSetChanged();
    }

    public void setClickListener(MyClickListener clickListener) {
        this.clickListener = clickListener;
    }

    public void setLongClickListener(MyLongClickListener longClickListener) {
        this.longClickListener = longClickListener;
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

    public void setVisbility(boolean isShow) {
        this.isShow = isShow;
    }

    public void setIsShare(boolean isShare) {
        this.isShare = isShare;
    }
}
