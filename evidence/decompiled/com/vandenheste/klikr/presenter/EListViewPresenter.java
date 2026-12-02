package com.vandenheste.klikr.presenter;

import com.vandenheste.klikr.iview.IListView;
import com.vandenheste.klikr.model.IListViewCallback;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public abstract class EListViewPresenter<T> {
    public IListView iListView;

    public abstract void getLoadData();

    public abstract int getTotal();

    public abstract void initModel(IListView iListView, List<T> list);

    public abstract void loadMore();

    public void getData(IListViewCallback callback) {
    }

    public EListViewPresenter(IListView iListView, List<T> list) {
        this.iListView = iListView;
        initModel(iListView, list);
    }
}
