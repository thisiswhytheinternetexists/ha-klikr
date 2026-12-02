package com.vandenheste.klikr.presenter;

import android.app.Activity;
import android.text.TextUtils;
import com.vandenheste.klikr.aircon.AirModel;
import com.vandenheste.klikr.bean.SearchDeviceBean;
import com.vandenheste.klikr.db.MyDbUtils;
import com.vandenheste.klikr.iview.IListView;
import com.vandenheste.klikr.model.SearchBrandModel;
import com.vandenheste.klikr.utils.MyStrUtils;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class SearchBrandPresenter extends EListViewPresenter<SearchDeviceBean> {
    private Activity context;
    private int ir_type;
    private List<SearchDeviceBean> list;
    private SearchBrandModel model;

    /* JADX WARN: Multi-variable type inference failed */
    public SearchBrandPresenter(IListView iListView, List<SearchDeviceBean> list, int ir_type) {
        super(iListView, list);
        this.list = list;
        this.context = (Activity) iListView;
        this.ir_type = ir_type;
    }

    @Override // com.vandenheste.klikr.presenter.EListViewPresenter
    public void initModel(IListView iListView, List<SearchDeviceBean> list) {
        this.model = new SearchBrandModel(iListView, list);
    }

    @Override // com.vandenheste.klikr.presenter.EListViewPresenter
    public void getLoadData() {
        if (this.list != null) {
            initData();
            this.iListView.refreshList();
        }
    }

    public void getLoadData(String item) {
        if (this.list != null) {
            this.list.clear();
            initData();
            if (!TextUtils.isEmpty(item)) {
                find(item);
            }
            this.iListView.refreshList();
        }
    }

    private void find(String item) {
        if (TextUtils.isEmpty(item)) {
            this.list.clear();
        } else {
            String itemLow = item.toLowerCase();
            clear(itemLow);
        }
    }

    private void clear(String itemLow) {
        for (int i = 0; i < this.list.size(); i++) {
            String str = this.list.get(i).name.toLowerCase();
            if (!str.contains(itemLow)) {
                this.list.remove(i);
                clear(itemLow);
                return;
            }
        }
    }

    public void selectBrand(int room_id, int position) {
        int[] model = AirModel.getModel(this.list.get(position).id);
        if (model == null) {
        }
    }

    private void initData() {
        List<SearchDeviceBean> airList = new ArrayList<>();
        if (this.ir_type == 3) {
            airList.addAll(MyDbUtils.getAirList(this.context));
        } else if (this.ir_type == 1) {
            String[] brands = MyStrUtils.getBrands();
            for (String brand : brands) {
                SearchDeviceBean bean = new SearchDeviceBean();
                bean.id = 2;
                bean.name = brand;
                airList.add(bean);
            }
        }
        this.list.addAll(airList);
    }

    @Override // com.vandenheste.klikr.presenter.EListViewPresenter
    public int getTotal() {
        return 0;
    }

    @Override // com.vandenheste.klikr.presenter.EListViewPresenter
    public void loadMore() {
    }
}
