package com.vandenheste.klikr.view;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import butterknife.ButterKnife;
import butterknife.InjectView;
import com.etek.bluetoothlib.util.KLog;
import com.vandenheste.klikr.R;
import com.vandenheste.klikr.bean.DeviceListBean;
import com.vandenheste.klikr.bean.DeviceTypeBean;
import com.vandenheste.klikr.db.MyDbUtils;
import com.vandenheste.klikr.event.AddDeviceEvent;
import com.vandenheste.klikr.iview.INameDeviceView;
import com.vandenheste.klikr.presenter.NameDevicePresenter;
import com.vandenheste.klikr.utils.BitmapManager;
import com.vandenheste.klikr.utils.MyStrUtils;
import com.vandenheste.klikr.utils.PhotoManager;
import com.vandenheste.klikr.utils.PreferenceUtils;
import de.greenrobot.event.EventBus;
import java.io.File;

/* JADX INFO: loaded from: classes.dex */
public class NameDeviceActivity extends BaseActivity implements INameDeviceView {
    private final int CLIP_PHOTO = 101;
    private DeviceTypeBean bean;
    private BitmapManager bitmapManger;

    @InjectView(R.id.btn_addroom)
    Button btn_addroom;
    private Dialog dialog;
    private String email;

    @InjectView(R.id.et_deviceName)
    EditText et_deviceName;

    @InjectView(R.id.iv_camera)
    ImageView iv_camera;
    private ImageView left_menu;
    private PhotoManager manager;
    private NameDevicePresenter presenter;
    private ImageView right_menu;
    private String room_local;
    private TextView tv_title;

    @Override // com.vandenheste.klikr.view.BaseActivity
    public void initActionBar() {
    }

    @Override // com.vandenheste.klikr.view.BaseActivity
    public void initView() {
        this.email = PreferenceUtils.getEmailAddr(this);
        EventBus.getDefault().register(this);
        setContentView(R.layout.activity_name_device);
        setActionBarLayout(R.layout.actionbar_sign_in);
        this.left_menu = (ImageView) find(R.id.left_menu);
        this.right_menu = (ImageView) find(R.id.right_menu);
        this.tv_title = (TextView) find(R.id.tv_title);
        ButterKnife.inject(this);
        this.left_menu.setImageResource(R.drawable.back_icon);
        this.left_menu.setBackgroundResource(R.drawable.back_btn);
        this.room_local = getIntent().getStringExtra("room_local");
        this.bitmapManger = new BitmapManager();
        this.manager = new PhotoManager(this);
    }

    @Override // com.vandenheste.klikr.view.BaseActivity
    public void initListener() {
        this.left_menu.setOnClickListener(this);
        this.btn_addroom.setOnClickListener(this);
        this.iv_camera.setOnClickListener(this);
    }

    @Override // com.vandenheste.klikr.view.BaseActivity
    public void initAdapter() {
        this.bean = new DeviceTypeBean();
        this.bean.isDefault = 1;
        this.bean.type_id = MyDbUtils.getDeviceTypeCount(this) + 1;
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.left_menu /* 2131624083 */:
                finish();
                break;
            case R.id.iv_camera /* 2131624129 */:
                this.presenter.showPhotoDialog();
                break;
            case R.id.btn_addroom /* 2131624131 */:
                if (this.bean.img_url != null) {
                    String name = this.et_deviceName.getText().toString();
                    if (!TextUtils.isEmpty(name)) {
                        this.bean.type_name = name;
                        MyDbUtils.insertDeviceType(this.bean, this);
                        DeviceListBean devicebean = new DeviceListBean();
                        devicebean.dev_name = name;
                        devicebean.type_id = this.bean.type_id;
                        devicebean.dev_icon = this.bean.img_url;
                        devicebean.ir_type = 1;
                        devicebean.model_id = 0;
                        devicebean.room_local = this.room_local;
                        devicebean.create_time = MyStrUtils.getTime();
                        Intent intent = new Intent(this, (Class<?>) LearningActivity.class);
                        intent.putExtra("room_local", this.room_local);
                        intent.putExtra("ir_type", 1);
                        intent.putExtra("bean", MyStrUtils.toJsonString(devicebean));
                        startActivity(intent);
                        finish();
                        EventBus.getDefault().post(new AddDeviceEvent(0));
                    }
                }
                break;
        }
    }

    @Override // com.vandenheste.klikr.view.BaseActivity
    public void initPresenter() {
        this.presenter = new NameDevicePresenter(this, this);
    }

    public void onEventMainThread(AddDeviceEvent event) {
        if (event.type == 0) {
            finish();
        }
    }

    @Override // android.support.v7.app.AppCompatActivity, android.support.v4.app.FragmentActivity, android.app.Activity
    protected void onDestroy() {
        super.onDestroy();
        EventBus.getDefault().unregister(this);
    }

    @Override // com.vandenheste.klikr.iview.INameDeviceView
    public View createPhotoView() {
        View view = LayoutInflater.from(this).inflate(R.layout.shrew_exit_dialog, (ViewGroup) null);
        Button btn_choose = (Button) view.findViewById(R.id.btn_choose);
        Button btn_photograph = (Button) view.findViewById(R.id.btn_photograph);
        Button btn_exit = (Button) view.findViewById(R.id.btn_exit);
        btn_choose.setOnClickListener(new View.OnClickListener() { // from class: com.vandenheste.klikr.view.NameDeviceActivity.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                NameDeviceActivity.this.manager.pickPhoto();
                NameDeviceActivity.this.dialog.dismiss();
            }
        });
        btn_photograph.setOnClickListener(new View.OnClickListener() { // from class: com.vandenheste.klikr.view.NameDeviceActivity.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                NameDeviceActivity.this.manager.photograph();
                NameDeviceActivity.this.dialog.dismiss();
            }
        });
        btn_exit.setOnClickListener(new View.OnClickListener() { // from class: com.vandenheste.klikr.view.NameDeviceActivity.3
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                NameDeviceActivity.this.dialog.dismiss();
            }
        });
        return view;
    }

    @Override // com.vandenheste.klikr.iview.INameDeviceView
    public void showPhotoDialog(View view) {
        if (this.dialog == null) {
            this.dialog = new Dialog(this, R.style.mydialog);
            this.dialog.setContentView(view);
        }
        this.dialog.show();
        WindowManager.LayoutParams params = this.dialog.getWindow().getAttributes();
        params.gravity = 80;
        params.width = PreferenceUtils.getScreenWidth(this);
        params.height = -2;
        this.dialog.getWindow().setAttributes(params);
    }

    @Override // com.vandenheste.klikr.iview.INameDeviceView
    public String getDeviceName() {
        String device = this.et_deviceName.getText().toString();
        return device;
    }

    @Override // android.support.v4.app.FragmentActivity, android.app.Activity
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        try {
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (requestCode == 10 && resultCode == -1) {
            Uri uri = data.getData();
            File file = this.manager.selectPhoto(uri);
            if (file != null) {
                Intent intent = new Intent(this, (Class<?>) ClipPictureActivity.class);
                intent.putExtra("path", file.getAbsolutePath());
                startActivityForResult(intent, 101);
            }
        } else if (requestCode == 11 && resultCode == -1) {
            File file2 = this.manager.takePhoto();
            if (file2 != null) {
                Intent intent2 = new Intent(this, (Class<?>) ClipPictureActivity.class);
                intent2.putExtra("path", file2.getAbsolutePath());
                startActivityForResult(intent2, 101);
            }
        } else {
            if (requestCode == 101 && resultCode == -1) {
                String path = data.getStringExtra("bitmap");
                KLog.d("bitmap = " + path);
                this.bean.img_url = path;
                Bitmap bitmap = BitmapFactory.decodeFile(path);
                this.iv_camera.setImageBitmap(bitmap);
            }
            super.onActivityResult(requestCode, resultCode, data);
        }
        super.onActivityResult(requestCode, resultCode, data);
    }
}
