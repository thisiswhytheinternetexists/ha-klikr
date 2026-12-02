package com.vandenheste.klikr.adapter;

import android.content.Context;
import android.content.res.Resources;
import android.net.Uri;
import android.support.v7.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.etek.bluetoothlib.util.KLog;
import com.facebook.drawee.view.SimpleDraweeView;
import com.vandenheste.klikr.R;
import com.vandenheste.klikr.bean.LearningBean;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class LearningAdapter extends RecyclerView.Adapter<MyViewHolder> {
    private int[] colors;
    private Context context;
    private Animation in;
    private List<LearningBean> list;
    private MyItemClickListener mItemClickListener;
    private MyItemLongClickListener mItemLongClickListener;
    private String packageName;
    private Resources resources;
    private RecyclerView rv_devices;
    private Animation shake;
    private int width;

    public interface MyItemClickListener {
        void onItemClick(View view, int i);
    }

    public interface MyItemLongClickListener {
        boolean onItemLongClick(View view, int i);
    }

    public LearningAdapter(Context context, List<LearningBean> list, RecyclerView rv_devices) {
        this.list = list;
        this.context = context;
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
                View v = inflater.inflate(R.layout.learn_list_item, viewGroup, false);
                MyViewHolder holder = new MyViewHolder(v, this.mItemClickListener, this.mItemLongClickListener);
                holder.iv_item = (SimpleDraweeView) v.findViewById(R.id.iv_item);
                holder.ll_content = (LinearLayout) v.findViewById(R.id.ll_content);
                return holder;
            case 1:
                View v2 = inflater.inflate(R.layout.learn_list_item2, viewGroup, false);
                MyViewHolder holder2 = new MyViewHolder(v2, this.mItemClickListener, this.mItemLongClickListener);
                holder2.tv_item = (TextView) v2.findViewById(R.id.tv_item);
                holder2.ll_content = (LinearLayout) v2.findViewById(R.id.ll_content);
                return holder2;
            default:
                return null;
        }
    }

    @Override // android.support.v7.widget.RecyclerView.Adapter
    public void onBindViewHolder(MyViewHolder holder, int position) {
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
                String img = this.list.get(position).study_icon;
                KLog.d("img = " + img);
                Uri uri = Uri.parse("res://" + this.packageName + "/" + this.resources.getIdentifier(img, "drawable", this.packageName));
                holder.iv_item.setImageURI(uri);
                boolean isClick = this.list.get(position).isClick;
                enableClickState(isClick, holder, position);
                break;
            case 1:
                ViewGroup.LayoutParams params2 = holder.itemView.getLayoutParams();
                params2.height = this.width;
                params2.width = this.width;
                holder.itemView.setLayoutParams(params2);
                holder.position = position;
                String text = this.list.get(position).study_icon.replace("text:", "");
                KLog.d("text = " + text);
                int textId = this.resources.getIdentifier(text, "string", this.packageName);
                holder.tv_item.setText(textId);
                boolean isClick2 = this.list.get(position).isClick;
                enableClickState(isClick2, holder, position);
                break;
        }
    }

    private void enableClickState(boolean isClick, MyViewHolder holder, int posttion) {
        int learnState = this.list.get(posttion).learnState;
        if (isClick) {
            if (learnState == 2) {
                holder.ll_content.setBackgroundResource(R.drawable.learned_list_bg);
                return;
            } else if (learnState == 0) {
                holder.ll_content.setBackgroundResource(R.drawable.learn_list_click_bg);
                return;
            } else {
                if (learnState == 1) {
                    holder.ll_content.setBackgroundResource(R.drawable.learn_list_once_bg);
                    return;
                }
                return;
            }
        }
        if (learnState == 2) {
            holder.ll_content.setBackgroundResource(R.drawable.learned_list_bg);
        } else if (learnState == 0) {
            holder.ll_content.setBackgroundResource(R.drawable.learn_list_bg);
        } else if (learnState == 1) {
            holder.ll_content.setBackgroundResource(R.drawable.learn_list_once_bg);
        }
    }

    @Override // android.support.v7.widget.RecyclerView.Adapter
    public int getItemCount() {
        if (this.list != null) {
            return this.list.size();
        }
        return 0;
    }

    protected class MyViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener, View.OnLongClickListener {
        SimpleDraweeView iv_item;
        LinearLayout ll_content;
        private MyItemClickListener mItemClickListener;
        private MyItemLongClickListener mItemLongClickListener;
        public int position;
        TextView tv_item;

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
}
