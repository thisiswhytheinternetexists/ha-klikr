package com.vandenheste.klikr.utils.adpater;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.FrameLayout;
import android.widget.ProgressBar;
import com.vandenheste.klikr.utils.adpater.BaseAdapterHelper;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public abstract class BaseQuickAdapter<T, H extends BaseAdapterHelper> extends BaseAdapter {
    protected static final String TAG = BaseQuickAdapter.class.getSimpleName();
    protected final Context context;
    protected final List<T> data;
    protected boolean displayIndeterminateProgress;
    protected int layoutResId;
    protected MultiItemTypeSupport<T> mMultiItemSupport;

    protected abstract void convert(H h, T t);

    protected abstract H getAdapterHelper(int i, View view, ViewGroup viewGroup);

    public BaseQuickAdapter(Context context, int layoutResId) {
        this(context, layoutResId, (List) null);
    }

    public BaseQuickAdapter(Context context, int layoutResId, List<T> data) {
        this.displayIndeterminateProgress = false;
        this.data = data == null ? new ArrayList() : new ArrayList(data);
        this.context = context;
        this.layoutResId = layoutResId;
    }

    public BaseQuickAdapter(Context context, ArrayList<T> data, MultiItemTypeSupport<T> multiItemSupport) {
        this.displayIndeterminateProgress = false;
        this.mMultiItemSupport = multiItemSupport;
        this.data = data == null ? new ArrayList() : new ArrayList(data);
        this.context = context;
    }

    @Override // android.widget.Adapter
    public int getCount() {
        int extra = this.displayIndeterminateProgress ? 1 : 0;
        return this.data.size() + extra;
    }

    @Override // android.widget.Adapter
    public T getItem(int position) {
        if (position >= this.data.size()) {
            return null;
        }
        return this.data.get(position);
    }

    @Override // android.widget.Adapter
    public long getItemId(int position) {
        return position;
    }

    @Override // android.widget.BaseAdapter, android.widget.Adapter
    public int getViewTypeCount() {
        if (this.mMultiItemSupport != null) {
            return this.mMultiItemSupport.getViewTypeCount() + 1;
        }
        return 2;
    }

    /* JADX WARN: Type inference fix 'apply assigned field type' failed
    java.lang.UnsupportedOperationException: ArgType.getObject(), call class: class jadx.core.dex.instructions.args.ArgType$PrimitiveArg
    	at jadx.core.dex.instructions.args.ArgType.getObject(ArgType.java:593)
    	at jadx.core.dex.attributes.nodes.ClassTypeVarsAttr.getTypeVarsMapFor(ClassTypeVarsAttr.java:35)
    	at jadx.core.dex.nodes.utils.TypeUtils.replaceClassGenerics(TypeUtils.java:177)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.insertExplicitUseCast(FixTypesVisitor.java:397)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.tryFieldTypeWithNewCasts(FixTypesVisitor.java:359)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.applyFieldType(FixTypesVisitor.java:309)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.visit(FixTypesVisitor.java:94)
     */
    @Override // android.widget.BaseAdapter, android.widget.Adapter
    public int getItemViewType(int i) {
        if (this.displayIndeterminateProgress) {
            if (this.mMultiItemSupport != null) {
                if (i >= this.data.size()) {
                    return 0;
                }
                return this.mMultiItemSupport.getItemViewType(i, this.data.get(i));
            }
        } else if (this.mMultiItemSupport != null) {
            return this.mMultiItemSupport.getItemViewType(i, this.data.get(i));
        }
        return i < this.data.size() ? 1 : 0;
    }

    @Override // android.widget.Adapter
    public View getView(int position, View convertView, ViewGroup parent) {
        if (getItemViewType(position) == 0) {
            return createIndeterminateProgressView(convertView, parent);
        }
        BaseAdapterHelper adapterHelper = getAdapterHelper(position, convertView, parent);
        T item = getItem(position);
        adapterHelper.setAssociatedObject(item);
        convert(adapterHelper, item);
        return adapterHelper.getView();
    }

    private View createIndeterminateProgressView(View convertView, ViewGroup parent) {
        if (convertView == null) {
            FrameLayout container = new FrameLayout(this.context);
            container.setForegroundGravity(17);
            ProgressBar progress = new ProgressBar(this.context);
            container.addView(progress);
            return container;
        }
        return convertView;
    }

    @Override // android.widget.BaseAdapter, android.widget.ListAdapter
    public boolean isEnabled(int position) {
        return position < this.data.size();
    }

    public void add(T elem) {
        this.data.add(elem);
        notifyDataSetChanged();
    }

    public void addAll(List<T> elem) {
        this.data.addAll(elem);
        notifyDataSetChanged();
    }

    public void set(T oldElem, T newElem) {
        set(this.data.indexOf(oldElem), newElem);
    }

    public void set(int index, T elem) {
        this.data.set(index, elem);
        notifyDataSetChanged();
    }

    public void remove(T elem) {
        this.data.remove(elem);
        notifyDataSetChanged();
    }

    public void remove(int index) {
        this.data.remove(index);
        notifyDataSetChanged();
    }

    public void replaceAll(List<T> elem) {
        this.data.clear();
        this.data.addAll(elem);
        notifyDataSetChanged();
    }

    public boolean contains(T elem) {
        return this.data.contains(elem);
    }

    public void clear() {
        this.data.clear();
        notifyDataSetChanged();
    }

    public void showIndeterminateProgress(boolean display) {
        if (display != this.displayIndeterminateProgress) {
            this.displayIndeterminateProgress = display;
            notifyDataSetChanged();
        }
    }
}
