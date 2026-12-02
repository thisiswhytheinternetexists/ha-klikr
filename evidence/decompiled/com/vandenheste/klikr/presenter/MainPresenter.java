package com.vandenheste.klikr.presenter;

import com.vandenheste.klikr.iview.IMainView;

/* JADX INFO: loaded from: classes.dex */
public class MainPresenter {
    private IMainView iview;

    public MainPresenter(IMainView iview) {
        this.iview = iview;
    }

    public void showTermsPage() {
        this.iview.createTermsDialog();
        this.iview.showTermsDialog();
    }
}
