package com.vandenheste.klikr.view;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import butterknife.ButterKnife;
import butterknife.InjectView;
import com.vandenheste.klikr.R;
import com.vandenheste.klikr.adapter.SelectStreamAdapter;
import com.vandenheste.klikr.bean.DeviceListBean;
import com.vandenheste.klikr.bean.DeviceTypeBean;
import com.vandenheste.klikr.db.MyDbUtils;
import com.vandenheste.klikr.event.AddDeviceEvent;
import com.vandenheste.klikr.utils.BackgroundTools;
import com.vandenheste.klikr.utils.MyStrUtils;
import com.vandenheste.klikr.utils.PreferenceUtils;
import com.zhy.android.percent.support.PercentLinearLayout;
import de.greenrobot.event.EventBus;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class SelectStreamActivity extends BaseActivity {
    private SelectStreamAdapter adapter;
    private List<DeviceTypeBean> backUp;
    private DeviceListBean bean;
    public int dev_id;
    private String email;

    @InjectView(R.id.et_search)
    EditText etSearch;
    public int ir_type;
    private boolean isClicked;

    @InjectView(R.id.iv_search)
    ImageView ivSearch;
    private String lastItem;

    @InjectView(R.id.left_menu)
    ImageView leftMenu;
    private List<DeviceTypeBean> list;
    private PercentLinearLayout ll_container;

    @InjectView(R.id.lv_devices)
    ListView lvDevices;

    @InjectView(R.id.right_menu)
    ImageView rightMenu;
    public String room_local;
    private TextWatcher textWatcher = new TextWatcher() { // from class: com.vandenheste.klikr.view.SelectStreamActivity.2
        @Override // android.text.TextWatcher
        public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
        }

        @Override // android.text.TextWatcher
        public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
        }

        @Override // android.text.TextWatcher
        public void afterTextChanged(Editable editable) {
            String item = SelectStreamActivity.this.etSearch.getText().toString();
            if (!TextUtils.isEmpty(item)) {
                if (!item.equalsIgnoreCase(SelectStreamActivity.this.lastItem)) {
                    SelectStreamActivity.this.lastItem = item;
                    SelectStreamActivity.this.find(item);
                    return;
                }
                return;
            }
            SelectStreamActivity.this.find("");
            SelectStreamActivity.this.lastItem = "";
        }
    };

    @InjectView(R.id.tv_notListed)
    TextView tvNotListed;

    @InjectView(R.id.tv_title)
    TextView tvTitle;

    @Override // com.vandenheste.klikr.view.BaseActivity, android.support.v7.app.AppCompatActivity, android.support.v4.app.FragmentActivity, android.support.v4.app.BaseFragmentActivityDonut, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override // com.vandenheste.klikr.view.BaseActivity
    public void initPresenter() {
        this.email = PreferenceUtils.getEmailAddr(this);
        Intent intent = getIntent();
        this.ir_type = intent.getIntExtra("ir_type", 0);
        this.room_local = intent.getStringExtra("room_local");
        this.dev_id = intent.getIntExtra("dev_id", 0);
        this.bean = (DeviceListBean) MyStrUtils.toJsonObject(intent.getStringExtra("bean"), DeviceListBean.class);
    }

    @Override // com.vandenheste.klikr.view.BaseActivity
    public void initView() {
        setContentView(R.layout.activity_select_stream);
        ButterKnife.inject(this);
        this.ll_container = (PercentLinearLayout) find(R.id.ll_container);
        this.tvTitle.setText(R.string.device_addstreaming_title);
        this.leftMenu.setImageResource(R.drawable.back_icon);
        this.leftMenu.setBackgroundResource(R.drawable.back_btn);
        BackgroundTools.transDark(this.ll_container);
    }

    @Override // com.vandenheste.klikr.view.BaseActivity
    public void initActionBar() {
    }

    @Override // com.vandenheste.klikr.view.BaseActivity
    public void initListener() {
        this.leftMenu.setOnClickListener(this);
        this.tvNotListed.setOnClickListener(this);
        this.etSearch.setOnClickListener(this);
        this.etSearch.addTextChangedListener(this.textWatcher);
        this.lvDevices.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.vandenheste.klikr.view.SelectStreamActivity.1
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                if (!SelectStreamActivity.this.isClicked) {
                    SelectStreamActivity.this.isClicked = true;
                    SelectStreamActivity.this.learn(position);
                }
            }
        });
    }

    @Override // com.vandenheste.klikr.view.BaseActivity
    public void initAdapter() {
        this.list = new ArrayList();
        this.backUp = new ArrayList();
        List<DeviceTypeBean> temp = MyDbUtils.getDeviceTypeList(this, 10);
        if (temp != null) {
            this.list.addAll(temp);
            this.backUp.addAll(temp);
        }
        this.adapter = new SelectStreamAdapter(this.list, this);
        this.lvDevices.setAdapter((ListAdapter) this.adapter);
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.left_menu /* 2131624083 */:
                finish();
                break;
            case R.id.et_search /* 2131624086 */:
                this.ivSearch.setVisibility(8);
                break;
            case R.id.tv_notListed /* 2131624150 */:
                if (!this.isClicked) {
                    this.isClicked = true;
                    learn();
                }
                break;
        }
    }

    public void learn(int position) {
        DeviceListBean bean = new DeviceListBean();
        bean.dev_name = checkDevName(this.list.get(position).type_name, this.room_local);
        bean.type_id = this.list.get(position).type_id;
        bean.ir_type = this.list.get(position).ir_type;
        bean.dev_icon = this.list.get(position).img_url;
        bean.room_local = this.room_local;
        bean.model_id = 0;
        bean.pin_code = PreferenceUtils.getPinCode(this);
        bean.create_time = MyStrUtils.getTime();
        bean.user = PreferenceUtils.getEmailAddr(this);
        Intent intent = new Intent(this, (Class<?>) AddKlikrActivity.class);
        intent.putExtra("room_local", this.room_local);
        intent.putExtra("ir_type", this.list.get(position).ir_type);
        intent.putExtra("bean", MyStrUtils.toJsonString(bean));
        startActivity(intent);
        EventBus.getDefault().post(new AddDeviceEvent(0));
        finish();
    }

    public void learn() {
        DeviceListBean bean = new DeviceListBean();
        bean.dev_name = checkDevName(getString(R.string.device_add_streaming), this.room_local);
        bean.type_id = 10;
        bean.ir_type = 3;
        bean.dev_icon = "streaming_icon";
        bean.model_id = 0;
        bean.room_local = this.room_local;
        bean.create_time = MyStrUtils.getTime();
        bean.pin_code = PreferenceUtils.getPinCode(this);
        bean.user = PreferenceUtils.getEmailAddr(this);
        Intent intent = new Intent(this, (Class<?>) AddKlikrActivity.class);
        intent.putExtra("room_local", this.room_local);
        intent.putExtra("ir_type", 3);
        intent.putExtra("bean", MyStrUtils.toJsonString(bean));
        startActivity(intent);
        EventBus.getDefault().post(new AddDeviceEvent(0));
        finish();
    }

    private String checkDevName(String original, String room_local) {
        int nameCount = MyDbUtils.getDeviceNameCount(this, original, room_local, this.email);
        int num = 1;
        if (nameCount != 0) {
            String temp = "";
            while (nameCount != 0) {
                num++;
                temp = original + " " + num;
                nameCount = MyDbUtils.getDeviceNameCount(this, temp, room_local, this.email);
            }
            return temp;
        }
        return original;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void find(String item) {
        String item2 = item.toLowerCase();
        this.list.clear();
        if (TextUtils.isEmpty(item2)) {
            this.list.addAll(this.backUp);
        } else {
            for (int i = 0; i < this.backUp.size(); i++) {
                String type_name = this.backUp.get(i).type_name.toLowerCase();
                if (type_name.contains(item2)) {
                    this.list.add(this.backUp.get(i));
                }
            }
        }
        this.adapter.notifyDataSetChanged();
    }
}
