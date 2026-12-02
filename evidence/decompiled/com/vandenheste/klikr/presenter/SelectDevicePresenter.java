package com.vandenheste.klikr.presenter;

import android.app.Activity;
import android.content.Intent;
import com.vandenheste.klikr.bean.DeviceListBean;
import com.vandenheste.klikr.bean.DeviceTypeBean;
import com.vandenheste.klikr.db.MyDbUtils;
import com.vandenheste.klikr.iview.IListView;
import com.vandenheste.klikr.iview.ISelectDeviceView;
import com.vandenheste.klikr.model.SelectDeviceModel;
import com.vandenheste.klikr.utils.MyStrUtils;
import com.vandenheste.klikr.utils.PreferenceUtils;
import com.vandenheste.klikr.view.AddKlikrActivity;
import com.vandenheste.klikr.view.NameDeviceActivity;
import com.vandenheste.klikr.view.SearchBrandActivity;
import com.vandenheste.klikr.view.SelectStreamActivity;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class SelectDevicePresenter extends EListViewPresenter<DeviceTypeBean> {
    private Activity context;
    private String email;
    private List<DeviceTypeBean> list;
    private SelectDeviceModel model;

    public SelectDevicePresenter(ISelectDeviceView iListView, List<DeviceTypeBean> list, Activity context) {
        super(iListView, list);
        this.context = context;
        this.list = list;
        this.email = PreferenceUtils.getEmailAddr(context);
    }

    @Override // com.vandenheste.klikr.presenter.EListViewPresenter
    public void initModel(IListView iListView, List<DeviceTypeBean> list) {
        this.model = new SelectDeviceModel(iListView, list);
    }

    @Override // com.vandenheste.klikr.presenter.EListViewPresenter
    public void getLoadData() {
        if (this.list != null) {
            this.list.clear();
            initData();
            this.iListView.refreshList();
        }
    }

    private void initData() {
        List<DeviceTypeBean> temp = MyDbUtils.getDeviceTypeList(this.context, 0);
        if (temp != null) {
            this.list.addAll(temp);
        }
    }

    public void searching(int position, String room_local) {
        DeviceListBean bean = new DeviceListBean();
        bean.dev_name = this.list.get(position).type_name;
        bean.type_id = this.list.get(position).type_id;
        bean.room_local = room_local;
        bean.ir_type = this.list.get(position).ir_type;
        bean.dev_icon = this.list.get(position).img_url;
        bean.model_id = 0;
        bean.pin_code = PreferenceUtils.getPinCode(this.context);
        bean.create_time = MyStrUtils.getTime();
        bean.user = PreferenceUtils.getEmailAddr(this.context);
        Intent intent = new Intent(this.context, (Class<?>) SelectStreamActivity.class);
        intent.putExtra("room_local", room_local);
        intent.putExtra("ir_type", this.list.get(position).ir_type);
        intent.putExtra("bean", MyStrUtils.toJsonString(bean));
        this.context.startActivity(intent);
    }

    public void learn(int position, String room_local) {
        DeviceListBean bean = new DeviceListBean();
        bean.dev_name = checkDevName(this.list.get(position).type_name, room_local);
        bean.type_id = this.list.get(position).type_id;
        bean.ir_type = this.list.get(position).ir_type;
        bean.dev_icon = this.list.get(position).img_url;
        bean.model_id = 0;
        bean.room_local = room_local;
        bean.pin_code = PreferenceUtils.getPinCode(this.context);
        bean.create_time = MyStrUtils.getTime();
        bean.user = PreferenceUtils.getEmailAddr(this.context);
        Intent intent = new Intent(this.context, (Class<?>) AddKlikrActivity.class);
        intent.putExtra("room_local", room_local);
        intent.putExtra("ir_type", this.list.get(position).ir_type);
        intent.putExtra("bean", MyStrUtils.toJsonString(bean));
        this.context.startActivity(intent);
        this.context.finish();
    }

    private String checkDevName(String original, String room_local) {
        int nameCount = MyDbUtils.getDeviceNameCount(this.context, original, room_local, this.email);
        int num = 1;
        if (nameCount != 0) {
            String temp = "";
            while (nameCount != 0) {
                num++;
                temp = original + " " + num;
                nameCount = MyDbUtils.getDeviceNameCount(this.context, temp, room_local, this.email);
            }
            return temp;
        }
        return original;
    }

    public void nameDevice(String room_local) {
        Intent intent = new Intent(this.context, (Class<?>) NameDeviceActivity.class);
        intent.putExtra("room_local", room_local);
        this.context.startActivity(intent);
    }

    public void searchBrand(int position, String room_local) {
        Intent intent = new Intent(this.context, (Class<?>) SearchBrandActivity.class);
        intent.putExtra("room_local", room_local);
        intent.putExtra("ir_type", this.list.get(position).ir_type);
        this.context.startActivity(intent);
    }

    @Override // com.vandenheste.klikr.presenter.EListViewPresenter
    public int getTotal() {
        return 0;
    }

    @Override // com.vandenheste.klikr.presenter.EListViewPresenter
    public void loadMore() {
    }
}
