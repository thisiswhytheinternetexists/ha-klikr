package com.vandenheste.klikr.view;

import android.app.AlertDialog;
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
import com.vandenheste.klikr.bean.RoomInfo;
import com.vandenheste.klikr.bean.RoomTypeBean;
import com.vandenheste.klikr.db.MyDbUtils;
import com.vandenheste.klikr.event.AddRoomEvent;
import com.vandenheste.klikr.event.UploadData;
import com.vandenheste.klikr.iview.INameRoomView;
import com.vandenheste.klikr.presenter.NameRoomPresenter;
import com.vandenheste.klikr.utils.BackgroundTools;
import com.vandenheste.klikr.utils.BitmapManager;
import com.vandenheste.klikr.utils.MyResUtils;
import com.vandenheste.klikr.utils.MyStrUtils;
import com.vandenheste.klikr.utils.PhotoManager;
import com.vandenheste.klikr.utils.PreferenceUtils;
import com.vandenheste.klikr.utils.constant.ResItem;
import com.zhy.android.percent.support.PercentLinearLayout;
import de.greenrobot.event.EventBus;
import java.io.File;

/* JADX INFO: loaded from: classes.dex */
public class NameRoomActivity extends BaseActivity implements INameRoomView {
    private final int CLIP_PHOTO = 101;
    private RoomTypeBean bean;
    private BitmapManager bitmapManger;

    @InjectView(R.id.btn_addroom)
    Button btn_addroom;
    private Dialog dialog;
    private String email;

    @InjectView(R.id.et_roomName)
    EditText et_roomName;
    private AlertDialog hintDialog;

    @InjectView(R.id.iv_camera)
    ImageView iv_camera;
    private ImageView left_menu;
    private PercentLinearLayout ll_container;
    private PhotoManager manager;
    private NameRoomPresenter presenter;
    private ImageView right_menu;
    private TextView tv_name;
    private TextView tv_title;

    @Override // com.vandenheste.klikr.view.BaseActivity
    public void initActionBar() {
    }

    @Override // com.vandenheste.klikr.view.BaseActivity
    public void initView() {
        EventBus.getDefault().register(this);
        setContentView(R.layout.activity_name_room);
        this.email = PreferenceUtils.getEmailAddr(this);
        this.ll_container = (PercentLinearLayout) find(R.id.ll_container);
        this.left_menu = (ImageView) find(R.id.left_menu);
        this.right_menu = (ImageView) find(R.id.right_menu);
        this.tv_title = (TextView) find(R.id.tv_title);
        this.tv_name = (TextView) find(R.id.tv_name);
        ButterKnife.inject(this);
        this.tv_title.setText(R.string.home_addroom_rename_title);
        this.left_menu.setImageResource(R.drawable.back_icon);
        this.left_menu.setBackgroundResource(R.drawable.back_btn);
        this.bitmapManger = new BitmapManager();
        this.manager = new PhotoManager(this);
        BackgroundTools.transDark(this.ll_container);
    }

    @Override // com.vandenheste.klikr.view.BaseActivity
    public void initListener() {
        this.left_menu.setOnClickListener(this);
        this.btn_addroom.setOnClickListener(this);
        this.iv_camera.setOnClickListener(this);
    }

    @Override // com.vandenheste.klikr.view.BaseActivity
    public void initAdapter() {
        String room_name = getIntent().getStringExtra("room_name");
        if (room_name != null) {
            ResItem resId = MyResUtils.getResItem(room_name);
            if (resId.resId != 0) {
                this.tv_name.setText(resId.resId);
                this.et_roomName.setText(resId.resId);
            }
        }
        this.bean = new RoomTypeBean();
        this.bean.type_id = getIntent().getIntExtra("room_type", 0);
        String room_icon = getIntent().getStringExtra("room_icon");
        if (room_icon != null) {
            this.bean.img_url = room_icon;
            int picId = getResources().getIdentifier(room_icon, "drawable", getPackageName());
            this.iv_camera.setImageResource(picId);
        }
    }

    private void createHintDialog() {
        if (this.hintDialog == null) {
            View view = View.inflate(this, R.layout.rename_dialog, null);
            TextView tv_confirm = (TextView) view.findViewById(R.id.tv_confirm);
            tv_confirm.setOnClickListener(this);
            AlertDialog.Builder builder = new AlertDialog.Builder(this);
            builder.setView(view);
            this.hintDialog = builder.create();
            WindowManager.LayoutParams params = this.hintDialog.getWindow().getAttributes();
            params.width = (int) (((double) PreferenceUtils.getScreenWidth(this)) * 0.7d);
            params.height = -2;
            this.hintDialog.getWindow().setAttributes(params);
        }
        this.hintDialog.show();
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.left_menu /* 2131624083 */:
                finish();
                break;
            case R.id.btn_addroom /* 2131624131 */:
                String name = this.et_roomName.getText().toString();
                if (!TextUtils.isEmpty(name)) {
                    String english = getEnglish(name);
                    System.out.println("finalReplace = " + english);
                    if (MyDbUtils.getRoomName(this, english, this.email)) {
                        createHintDialog();
                    } else {
                        ResItem resItem = MyResUtils.getResItem(this, name);
                        if (resItem.resId != 0) {
                            String translation = getString(resItem.resId);
                            String roomName = name.replace(translation, resItem.name);
                            KLog.d("roomName = " + roomName);
                            this.bean.type_name = roomName;
                        } else {
                            this.bean.type_name = name;
                        }
                        RoomInfo info = new RoomInfo();
                        info.room_name = this.bean.type_name;
                        info.room_icon = this.bean.img_url;
                        info.room_type = this.bean.type_id;
                        info.room_index = MyDbUtils.getRoomCount(this, this.email) + 1;
                        info.create_time = MyStrUtils.getTime();
                        info.user = PreferenceUtils.getEmailAddr(this);
                        info.local_id = MyStrUtils.createLocalCode(info, info.room_name);
                        MyDbUtils.insertRoomInfo(info, this);
                        UploadData uploadData = new UploadData();
                        uploadData.info = info;
                        EventBus.getDefault().post(uploadData);
                        Intent intent = new Intent(this, (Class<?>) SelectDeviceTypeActivity.class);
                        intent.putExtra("room_local", info.local_id);
                        startActivity(intent);
                        finish();
                        EventBus.getDefault().post(new AddRoomEvent(0));
                    }
                }
                break;
            case R.id.tv_confirm /* 2131624244 */:
                if (this.hintDialog != null) {
                    this.hintDialog.dismiss();
                }
                break;
        }
    }

    @Override // com.vandenheste.klikr.view.BaseActivity
    public void initPresenter() {
        this.presenter = new NameRoomPresenter(this, this);
    }

    public void onEventMainThread(AddRoomEvent event) {
        if (event.type == 0) {
            finish();
        }
    }

    private String getEnglish(String name) {
        ResItem resItem = MyResUtils.getResItem(this, name);
        if (resItem.resId != 0) {
            String translation = getString(resItem.resId);
            String roomName = name.replace(translation, resItem.name);
            return roomName;
        }
        return name;
    }

    @Override // com.vandenheste.klikr.iview.INameRoomView
    public View createPhotoView() {
        View view = LayoutInflater.from(this).inflate(R.layout.shrew_exit_dialog, (ViewGroup) null);
        Button btn_choose = (Button) view.findViewById(R.id.btn_choose);
        Button btn_photograph = (Button) view.findViewById(R.id.btn_photograph);
        Button btn_exit = (Button) view.findViewById(R.id.btn_exit);
        btn_choose.setOnClickListener(new View.OnClickListener() { // from class: com.vandenheste.klikr.view.NameRoomActivity.1
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                NameRoomActivity.this.manager.pickPhoto();
                NameRoomActivity.this.dialog.dismiss();
            }
        });
        btn_photograph.setOnClickListener(new View.OnClickListener() { // from class: com.vandenheste.klikr.view.NameRoomActivity.2
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                NameRoomActivity.this.manager.photograph();
                NameRoomActivity.this.dialog.dismiss();
            }
        });
        btn_exit.setOnClickListener(new View.OnClickListener() { // from class: com.vandenheste.klikr.view.NameRoomActivity.3
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                NameRoomActivity.this.dialog.dismiss();
            }
        });
        return view;
    }

    @Override // com.vandenheste.klikr.iview.INameRoomView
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

    @Override // android.support.v7.app.AppCompatActivity, android.support.v4.app.FragmentActivity, android.app.Activity
    protected void onDestroy() {
        super.onDestroy();
        EventBus.getDefault().unregister(this);
        this.bitmapManger.clearAll();
    }
}
