package com.vandenheste.klikr.view;

import android.animation.ObjectAnimator;
import android.app.Dialog;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Messenger;
import android.support.v7.widget.GridLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import com.etek.bluetoothlib.util.BleControl;
import com.etek.bluetoothlib.util.KLog;
import com.squareup.picasso.Picasso;
import com.vandenheste.klikr.AirConUtil;
import com.vandenheste.klikr.R;
import com.vandenheste.klikr.adapter.HomeItemAdapter;
import com.vandenheste.klikr.bean.DeviceListBean;
import com.vandenheste.klikr.bean.LearningBean;
import com.vandenheste.klikr.bean.RoomInfo;
import com.vandenheste.klikr.db.MyDbUtils;
import com.vandenheste.klikr.event.CheckShareData;
import com.vandenheste.klikr.event.LogoutEvent;
import com.vandenheste.klikr.event.UpdateEvent;
import com.vandenheste.klikr.event.UploadData;
import com.vandenheste.klikr.iview.IHomeView;
import com.vandenheste.klikr.presenter.HomePresenter;
import com.vandenheste.klikr.utils.BackgroundTools;
import com.vandenheste.klikr.utils.CommonUtils;
import com.vandenheste.klikr.utils.MyAnimationUtils;
import com.vandenheste.klikr.utils.PreferenceUtils;
import com.vandenheste.klikr.widget.advrecyclerview.animator.GeneralItemAnimator;
import com.vandenheste.klikr.widget.advrecyclerview.animator.RefactoredDefaultItemAnimator;
import com.vandenheste.klikr.widget.advrecyclerview.draggable.RecyclerViewDragDropManager;
import com.vandenheste.klikr.widget.advrecyclerview.utils.WrapperAdapterUtils;
import com.zhy.android.percent.support.PercentRelativeLayout;
import de.greenrobot.event.EventBus;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class HomeActivity extends XBaseActivity implements IHomeView {
    private static boolean isActivityExist = false;
    private Animation abAnimation1;
    private Animation abAnimation2;
    private Animation abAnimation3;
    private Animation abAnimation4;
    private Animation abAnimation5;
    private ObjectAnimator animator;
    private boolean enableVoiceControl;
    private HomePresenter homePresenter;
    private HomeItemAdapter itemAdapter;
    private ImageView iv_add;
    private ImageView iv_cancel;
    private ImageView iv_confirm;
    private ImageView iv_settings;
    private ImageView iv_sharePane;
    private ImageView iv_voice;
    private long lastClickTime;
    private LinearLayout ll_leftMenu;
    private LinearLayout ll_rightMenu;
    private RecyclerView.Adapter mAdapter;
    private RecyclerView.LayoutManager mLayoutManager;
    private RecyclerView mRecyclerView;
    private RecyclerViewDragDropManager mRecyclerViewDragDropManager;
    private RecyclerView.Adapter mWrappedAdapter;
    private LinearLayout ptr_scv;
    private PercentRelativeLayout rl_deleteHint;
    private PercentRelativeLayout rl_pane;
    private PercentRelativeLayout rl_shareHint;
    private Dialog shareDialog;
    private TextView tv_createQR;
    private TextView tv_klikr;
    private TextView tv_name;
    private TextView tv_noRoom;
    private TextView tv_title;
    private final String TAG = "MainTabServiceActivity";
    private List<RoomInfo> list = new ArrayList();
    private List<RoomInfo> backup = new ArrayList();
    private boolean enableEditor = false;
    private boolean enableShare = false;
    private List<RoomInfo> deleteList = new ArrayList();
    private Handler handler = new Handler();
    private final int CAPTURE = 333;
    private HomeItemAdapter.MyClickListener myClickListener = new HomeItemAdapter.MyClickListener() { // from class: com.vandenheste.klikr.view.HomeActivity.1
        @Override // com.vandenheste.klikr.adapter.HomeItemAdapter.MyClickListener
        public void click(int position) {
            if (!HomeActivity.this.itemAdapter.isShow() && !HomeActivity.this.itemAdapter.isShare()) {
                Intent intent = new Intent(HomeActivity.this, (Class<?>) RoomDetailActivity.class);
                intent.putExtra("room_local", ((RoomInfo) HomeActivity.this.list.get(position)).local_id);
                intent.putExtra("roomName", ((RoomInfo) HomeActivity.this.list.get(position)).room_name);
                intent.putExtra("lastDevLocal", MyDbUtils.getLastDevLocal(HomeActivity.this, ((RoomInfo) HomeActivity.this.list.get(position)).local_id, ((RoomInfo) HomeActivity.this.list.get(position)).user));
                HomeActivity.this.startActivityForResult(intent, 111);
            }
        }
    };
    private HomeItemAdapter.MyLongClickListener myLongClickListener = new HomeItemAdapter.MyLongClickListener() { // from class: com.vandenheste.klikr.view.HomeActivity.2
        @Override // com.vandenheste.klikr.adapter.HomeItemAdapter.MyLongClickListener
        public void click(int position) {
            if (!HomeActivity.this.itemAdapter.isShare()) {
                if (!HomeActivity.this.itemAdapter.isShow()) {
                    HomeActivity.this.homePresenter.showItemEditor();
                } else {
                    HomeActivity.this.homePresenter.hideItemEditor();
                }
            }
        }
    };
    private Runnable gctask = new Runnable() { // from class: com.vandenheste.klikr.view.HomeActivity.3
        @Override // java.lang.Runnable
        public void run() {
            System.gc();
            Runtime.getRuntime().gc();
            HomeActivity.this.handler.removeCallbacks(this);
        }
    };
    private boolean logout = false;

    private void initPinCode() {
        String temp = PreferenceUtils.getPinCode(this);
        if (TextUtils.isEmpty(temp)) {
            String emailAddr = PreferenceUtils.getEmailAddr(this);
            String hash = String.valueOf(emailAddr.hashCode());
            if (!TextUtils.isEmpty(emailAddr)) {
                if (emailAddr.length() >= 6) {
                    String pin_code = hash.substring(0, 6);
                    PreferenceUtils.savePinCode(this, pin_code);
                } else {
                    PreferenceUtils.savePinCode(this, hash);
                }
            }
        }
    }

    @Override // com.vandenheste.klikr.view.XBaseActivity, android.support.v7.app.AppCompatActivity, android.support.v4.app.FragmentActivity, android.support.v4.app.BaseFragmentActivityDonut, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EventBus.getDefault().register(this);
        this.homePresenter.initService();
        this.homePresenter.openBlueTooth();
        initPinCode();
        isActivityExist = true;
        AirConUtil.getInstance();
        initAnimation();
        Log.d("MainService", "onCreate .isActivityExist:" + isActivityExist);
    }

    @Override // com.vandenheste.klikr.view.XBaseActivity
    public void initActionBar() {
        LayoutInflater inflater = LayoutInflater.from(this);
        this.iv_confirm = (ImageView) inflater.inflate(R.layout.actionbar_img_item, (ViewGroup) this.ll_rightMenu, false);
        this.iv_settings = (ImageView) inflater.inflate(R.layout.actionbar_img_item, (ViewGroup) this.ll_leftMenu, false);
        this.iv_cancel = (ImageView) inflater.inflate(R.layout.actionbar_img_item, (ViewGroup) this.ll_leftMenu, false);
        this.iv_add = (ImageView) inflater.inflate(R.layout.actionbar_img_item, (ViewGroup) this.ll_rightMenu, false);
        this.iv_cancel.setId(R.id.iv_cancel);
        this.iv_confirm.setId(R.id.iv_confirm);
        this.iv_settings.setId(R.id.iv_settings);
        this.iv_add.setId(R.id.iv_add);
        int height = (int) (((double) CommonUtils.getActionbarHeight(this)) * 0.8d);
        Picasso.with(this).load(R.drawable.confirm_icon).resize(height, height).into(this.iv_confirm);
        Picasso.with(this).load(R.drawable.delete_icon).resize(height, height).into(this.iv_cancel);
        Picasso.with(this).load(R.drawable.settings).resize(height, height).into(this.iv_settings);
        Picasso.with(this).load(R.drawable.add_icon).resize(height, height).into(this.iv_add);
        this.iv_confirm.setVisibility(8);
        this.iv_cancel.setVisibility(8);
        this.ll_leftMenu.addView(this.iv_cancel);
        this.ll_leftMenu.addView(this.iv_settings);
        this.ll_rightMenu.addView(this.iv_confirm);
        this.ll_rightMenu.addView(this.iv_add);
    }

    @Override // com.vandenheste.klikr.view.XBaseActivity
    public void initView() {
        setContentView(R.layout.activity_home);
        this.tv_title = (TextView) find(R.id.tv_title);
        this.ptr_scv = (LinearLayout) find(R.id.ptr_scv);
        this.ll_rightMenu = (LinearLayout) find(R.id.ll_rightMenu);
        this.ll_leftMenu = (LinearLayout) find(R.id.ll_leftMenu);
        this.rl_pane = (PercentRelativeLayout) find(R.id.rl_pane);
        this.rl_shareHint = (PercentRelativeLayout) find(R.id.rl_shareHint);
        this.rl_deleteHint = (PercentRelativeLayout) find(R.id.rl_deleteHint);
        this.iv_voice = (ImageView) find(R.id.iv_voice);
        this.iv_sharePane = (ImageView) find(R.id.iv_sharePane);
        this.tv_name = (TextView) find(R.id.tv_name);
        this.tv_klikr = (TextView) find(R.id.tv_klikr);
        this.tv_noRoom = (TextView) find(R.id.tv_noRoom);
        this.tv_title.setText(R.string.home_title);
        this.mRecyclerView = (RecyclerView) find(R.id.recycler_view);
        int screenWidth = PreferenceUtils.getScreenWidth(this);
        int right = (int) (((double) screenWidth) * 0.028572d);
        this.mRecyclerView.setPadding(0, 0, right, right);
        BackgroundTools.transDark(this.ptr_scv);
        String firstName = PreferenceUtils.getFirstName(this);
        if (!TextUtils.isEmpty(firstName)) {
            this.tv_name.setText(firstName);
        }
    }

    private void refreshCount() {
        BleControl.stopDiscovery();
        String email = PreferenceUtils.getEmailAddr(this);
        int count = MyDbUtils.getAllDeviceCount(this, email);
        if (count > 1) {
            this.tv_klikr.setText(count + " KlikRs");
            setVoiceIconVisible(true);
            return;
        }
        this.tv_klikr.setText(count + " KlikR");
        if (count == 0) {
            setVoiceIconVisible(false);
        } else {
            setVoiceIconVisible(true);
        }
    }

    private void initAnimation() {
    }

    private void stopAnimation() {
    }

    @Override // com.vandenheste.klikr.view.XBaseActivity
    public void initListener() {
        this.iv_sharePane.setOnClickListener(this);
        this.iv_voice.setOnClickListener(this);
        this.iv_add.setOnClickListener(this);
        this.iv_cancel.setOnClickListener(this);
        this.iv_confirm.setOnClickListener(this);
        this.iv_settings.setOnClickListener(this);
    }

    @Override // com.vandenheste.klikr.view.XBaseActivity
    public void initAdatper() {
        this.mLayoutManager = new GridLayoutManager((Context) this, 2, 1, false);
        this.mRecyclerViewDragDropManager = new RecyclerViewDragDropManager();
        this.mRecyclerViewDragDropManager.setInitiateOnMove(false);
        this.itemAdapter = new HomeItemAdapter(this.list, this.deleteList, this);
        this.itemAdapter.setClickListener(this.myClickListener);
        this.itemAdapter.setLongClickListener(this.myLongClickListener);
        this.mAdapter = this.itemAdapter;
        this.mWrappedAdapter = this.mRecyclerViewDragDropManager.createWrappedAdapter(this.itemAdapter);
        GeneralItemAnimator animator = new RefactoredDefaultItemAnimator();
        this.mRecyclerView.setLayoutManager(this.mLayoutManager);
        this.mRecyclerView.setAdapter(this.mWrappedAdapter);
        this.mRecyclerView.setItemAnimator(animator);
        if (supportsViewElevation()) {
        }
        this.mRecyclerViewDragDropManager.attachRecyclerView(this.mRecyclerView);
    }

    private boolean supportsViewElevation() {
        return Build.VERSION.SDK_INT >= 21;
    }

    @Override // android.support.v4.app.FragmentActivity, android.app.Activity
    protected void onResume() {
        super.onResume();
        this.enableVoiceControl = PreferenceUtils.getIsEnableVoiceControl(this);
        int visibility = this.enableVoiceControl ? 0 : 8;
        this.iv_voice.setVisibility(visibility);
        refreshCount();
        this.homePresenter.getLoadData();
    }

    @Override // android.support.v4.app.FragmentActivity, android.app.Activity
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        String result;
        super.onActivityResult(requestCode, resultCode, data);
        this.homePresenter.activityResult(requestCode, resultCode, data);
        if (requestCode == 111) {
        }
        if (resultCode == 1111 && requestCode == 333 && (result = data.getStringExtra("result")) != null) {
            KLog.d("result = " + result);
            this.homePresenter.parseJson(result);
        }
    }

    private void showShareDialog() {
        if (this.shareDialog == null) {
            View view = View.inflate(this, R.layout.share_dialog, null);
            this.tv_createQR = (TextView) view.findViewById(R.id.tv_createQR);
            TextView tv_scan = (TextView) view.findViewById(R.id.tv_scan);
            TextView tv_cancel = (TextView) view.findViewById(R.id.tv_cancel);
            tv_scan.setOnClickListener(this);
            tv_cancel.setOnClickListener(this);
            this.shareDialog = new Dialog(this, R.style.loadingDialog);
            this.shareDialog.setContentView(view);
        }
        if (this.list.size() == 0) {
            this.tv_createQR.setTextColor(getResources().getColor(R.color.gray_black));
            this.tv_createQR.setOnClickListener(null);
        } else {
            this.tv_createQR.setTextColor(getResources().getColor(R.color.blue_text));
            this.tv_createQR.setOnClickListener(this);
        }
        this.shareDialog.show();
        WindowManager.LayoutParams params = this.shareDialog.getWindow().getAttributes();
        int screenWidth = PreferenceUtils.getScreenWidth(this);
        params.gravity = 80;
        params.width = (int) (((double) screenWidth) * 0.9d);
        params.height = -2;
        this.shareDialog.getWindow().setAttributes(params);
        this.shareDialog.getWindow().setWindowAnimations(R.style.dialogAnimation);
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.iv_add /* 2131623947 */:
                if (System.currentTimeMillis() - this.lastClickTime >= 1000) {
                    this.lastClickTime = System.currentTimeMillis();
                    Intent intent = new Intent(this, (Class<?>) SelectRoomTypeActivity.class);
                    startActivity(intent);
                }
                break;
            case R.id.iv_cancel /* 2131623948 */:
                if (this.enableEditor && !this.enableShare) {
                    this.homePresenter.cancelDeletion();
                    KLog.d("cancelDeletion ");
                    break;
                } else if (!this.enableEditor && this.enableShare) {
                    this.homePresenter.hideShare();
                    KLog.d("hideShare ");
                    break;
                }
                break;
            case R.id.iv_confirm /* 2131623949 */:
                if (this.enableEditor && !this.enableShare) {
                    this.homePresenter.confirmDeletion();
                } else if (!this.enableEditor && this.enableShare) {
                    this.homePresenter.initQR();
                    this.homePresenter.hideShare();
                }
                refreshCount();
                break;
            case R.id.iv_settings /* 2131623955 */:
                Intent intent2 = new Intent(this, (Class<?>) SettingActivity.class);
                startActivity(intent2);
                break;
            case R.id.left_menu /* 2131624083 */:
                Toast.makeText(this, "left ~", 0).show();
                break;
            case R.id.right_menu /* 2131624084 */:
                Toast.makeText(this, "right ~", 0).show();
                break;
            case R.id.iv_sharePane /* 2131624102 */:
                showShareDialog();
                break;
            case R.id.iv_voice /* 2131624105 */:
                Intent intent3 = new Intent(this, (Class<?>) VoiceControlActivity.class);
                startActivity(intent3);
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                break;
            case R.id.tv_cancel /* 2131624259 */:
                if (this.shareDialog != null) {
                    this.shareDialog.dismiss();
                }
                break;
            case R.id.tv_createQR /* 2131624321 */:
                if (this.shareDialog != null) {
                    this.shareDialog.dismiss();
                }
                this.homePresenter.getLoadData();
                this.homePresenter.showShare();
                break;
            case R.id.tv_scan /* 2131624322 */:
                if (this.shareDialog != null) {
                    this.shareDialog.dismiss();
                }
                Intent intent4 = new Intent(this, (Class<?>) CaptureActivity.class);
                startActivityForResult(intent4, 333);
                break;
        }
    }

    @Override // com.vandenheste.klikr.iview.IListView
    public void refreshList() {
        this.itemAdapter.notifyDataSetChanged();
        if (this.list.size() == 0) {
            this.tv_noRoom.setVisibility(0);
            this.mRecyclerView.setVisibility(8);
        } else {
            this.tv_noRoom.setVisibility(8);
            this.mRecyclerView.setVisibility(0);
        }
        refreshCount();
        initAnimation();
    }

    @Override // android.support.v4.app.FragmentActivity, android.app.Activity
    protected void onPause() {
        this.mRecyclerViewDragDropManager.cancelDrag();
        super.onPause();
    }

    @Override // com.vandenheste.klikr.view.XBaseActivity
    public void initPresenter() {
        this.homePresenter = new HomePresenter(this, this.list, this);
    }

    @Override // android.support.v4.app.FragmentActivity, android.app.Activity
    public void onBackPressed() {
        if (this.itemAdapter.isShare()) {
            this.homePresenter.hideShare();
        } else if (this.itemAdapter.isShow()) {
            this.homePresenter.hideItemEditor();
        } else {
            super.onBackPressed();
        }
    }

    @Override // com.vandenheste.klikr.iview.IHomeView
    public void enableItemEditor() {
        this.mRecyclerViewDragDropManager.setInitiateOnMove(true);
        this.enableEditor = true;
        this.itemAdapter.setVisbility(true);
        this.itemAdapter.notifyDataSetChanged();
        this.iv_confirm.startAnimation(getAnimation(0));
        this.iv_cancel.startAnimation(getAnimation(0));
        this.iv_confirm.setVisibility(0);
        if (!this.enableEditor) {
            this.iv_cancel.setVisibility(0);
        }
        this.iv_add.setVisibility(8);
        this.iv_settings.setVisibility(8);
        this.tv_title.setText(R.string.home_edit_title);
        this.rl_pane.setVisibility(8);
        this.rl_deleteHint.setVisibility(0);
    }

    @Override // com.vandenheste.klikr.iview.IHomeView
    public void disableItemEditor() {
        this.mRecyclerViewDragDropManager.setInitiateOnMove(false);
        this.enableEditor = false;
        this.itemAdapter.setVisbility(false);
        this.itemAdapter.notifyDataSetChanged();
        if (!this.enableEditor) {
            this.iv_cancel.startAnimation(getAnimation(4));
        }
        this.iv_confirm.startAnimation(getAnimation(1));
        this.tv_title.setText(R.string.home_title);
        this.rl_pane.setVisibility(0);
        this.rl_deleteHint.setVisibility(8);
    }

    private Animation getAnimation(int type) {
        switch (type) {
            case 0:
                if (this.abAnimation1 == null) {
                    this.abAnimation1 = MyAnimationUtils.getAnimation(this, 0);
                }
                return this.abAnimation1;
            case 1:
                if (this.abAnimation2 == null) {
                    this.abAnimation2 = MyAnimationUtils.getAnimation(this, 1);
                    this.abAnimation2.setAnimationListener(new Animation.AnimationListener() { // from class: com.vandenheste.klikr.view.HomeActivity.4
                        @Override // android.view.animation.Animation.AnimationListener
                        public void onAnimationStart(Animation animation) {
                        }

                        @Override // android.view.animation.Animation.AnimationListener
                        public void onAnimationRepeat(Animation animation) {
                        }

                        @Override // android.view.animation.Animation.AnimationListener
                        public void onAnimationEnd(Animation animation) {
                            HomeActivity.this.iv_confirm.setVisibility(8);
                            HomeActivity.this.iv_add.setVisibility(0);
                        }
                    });
                }
                return this.abAnimation2;
            case 2:
                if (this.abAnimation3 == null) {
                    this.abAnimation3 = MyAnimationUtils.getAnimation(this, 3);
                }
                return this.abAnimation3;
            case 3:
                if (this.abAnimation4 == null) {
                    this.abAnimation4 = MyAnimationUtils.getAnimation(this, 2);
                }
                return this.abAnimation4;
            case 4:
                if (this.abAnimation5 == null) {
                    this.abAnimation5 = MyAnimationUtils.getAnimation(this, 1);
                }
                this.abAnimation5.setAnimationListener(new Animation.AnimationListener() { // from class: com.vandenheste.klikr.view.HomeActivity.5
                    @Override // android.view.animation.Animation.AnimationListener
                    public void onAnimationStart(Animation animation) {
                    }

                    @Override // android.view.animation.Animation.AnimationListener
                    public void onAnimationRepeat(Animation animation) {
                    }

                    @Override // android.view.animation.Animation.AnimationListener
                    public void onAnimationEnd(Animation animation) {
                        HomeActivity.this.iv_cancel.setVisibility(8);
                        HomeActivity.this.iv_settings.setVisibility(0);
                    }
                });
                return this.abAnimation5;
            default:
                return null;
        }
    }

    @Override // com.vandenheste.klikr.iview.IHomeView
    public void enableItemShare() {
        this.enableShare = true;
        this.itemAdapter.setIsShare(true);
        this.itemAdapter.notifyDataSetChanged();
        this.tv_title.setText(R.string.home_share_selection_title);
        this.iv_cancel.startAnimation(getAnimation(0));
        this.iv_add.setVisibility(8);
        this.iv_settings.setVisibility(8);
        this.iv_cancel.setVisibility(0);
        this.rl_pane.setVisibility(8);
        this.rl_shareHint.setVisibility(0);
    }

    @Override // com.vandenheste.klikr.iview.IHomeView
    public void disableItemShare() {
        this.enableShare = false;
        this.itemAdapter.setIsShare(false);
        this.itemAdapter.notifyDataSetChanged();
        this.tv_title.setText(R.string.home_title);
        this.iv_cancel.startAnimation(getAnimation(4));
        this.iv_confirm.startAnimation(getAnimation(1));
        this.rl_pane.setVisibility(0);
        this.rl_shareHint.setVisibility(8);
    }

    @Override // com.vandenheste.klikr.iview.IHomeView
    public void backUpList(List<RoomInfo> list) {
        this.backup.clear();
        this.backup.addAll(list);
    }

    @Override // com.vandenheste.klikr.iview.IHomeView
    public void recoverList(List<RoomInfo> list) {
        list.clear();
        list.addAll(this.backup);
    }

    @Override // com.vandenheste.klikr.iview.IHomeView
    public List<RoomInfo> getDeleteList() {
        return this.deleteList;
    }

    @Override // com.vandenheste.klikr.iview.IHomeView
    public void setVoiceIconVisible(boolean show) {
        if (show && this.enableVoiceControl) {
            this.iv_voice.setVisibility(0);
        } else {
            this.iv_voice.setVisibility(8);
        }
    }

    @Override // com.etek.bluetoothlib.xlib.XBaseServiceActivity
    protected Messenger createMessengerToHandleMessagesFromService() {
        Messenger aNewMessenger = new Messenger(this.homePresenter.getIncomHanlder());
        return aNewMessenger;
    }

    @Override // com.etek.bluetoothlib.xlib.XBaseServiceActivity
    protected void onServiceConnection(ComponentName className, IBinder service) {
        this.homePresenter.serviceConntection();
    }

    @Override // com.etek.bluetoothlib.xlib.XBaseServiceActivity
    public void onServiceDisconnected(ComponentName className) {
        this.homePresenter.serviceDisconnected();
    }

    @Override // android.support.v7.app.AppCompatActivity, android.support.v4.app.FragmentActivity, android.app.Activity
    protected void onDestroy() {
        this.homePresenter.closeConnection();
        BleControl.stopDiscovery();
        EventBus.getDefault().unregister(this);
        this.homePresenter.freeService();
        stopAnimation();
        AirConUtil.release();
        destroyRecycle();
        super.onDestroy();
        isActivityExist = false;
        Log.d("MainService", "onDestroy .isActivityExist:" + isActivityExist);
    }

    private void destroyRecycle() {
        if (this.mRecyclerViewDragDropManager != null) {
            this.mRecyclerViewDragDropManager.release();
            this.mRecyclerViewDragDropManager = null;
        }
        if (this.mRecyclerView != null) {
            this.mRecyclerView.setItemAnimator(null);
            this.mRecyclerView.setAdapter(null);
            this.mRecyclerView = null;
        }
        if (this.mWrappedAdapter != null) {
            WrapperAdapterUtils.releaseAll(this.mWrappedAdapter);
            this.mWrappedAdapter = null;
        }
        this.mAdapter = null;
        this.mLayoutManager = null;
    }

    public void onEventMainThread(final UploadData event) {
        KLog.d("UploadData");
        new Thread(new Runnable() { // from class: com.vandenheste.klikr.view.HomeActivity.6
            @Override // java.lang.Runnable
            public void run() {
                RoomInfo info = event.info;
                if (info != null) {
                    HomeActivity.this.homePresenter.uploadRoominfo(info);
                }
                if (event.deviceBean != null) {
                    HomeActivity.this.homePresenter.uploadDeviceInfo(event.deviceBean, event.learnList);
                }
                if (event.deviceList != null) {
                    for (int i = 0; i < event.deviceList.size(); i++) {
                        DeviceListBean bean = event.deviceList.get(i);
                        HomeActivity.this.homePresenter.uploadDeviceInfo(bean);
                    }
                }
                if (event.learnList != null) {
                    for (int i2 = 0; i2 < event.learnList.size(); i2++) {
                        LearningBean temp = event.learnList.get(i2);
                        HomeActivity.this.homePresenter.uploadStudyCmdInfo(temp);
                    }
                }
            }
        }).start();
    }

    public void onEventMainThread(LogoutEvent event) {
        this.logout = true;
        finish();
    }

    public void onEventMainThread(CheckShareData event) {
        int count = 0;
        for (int i = 0; i < this.list.size(); i++) {
            RoomInfo info = this.list.get(i);
            if (info.isShare) {
                count++;
            }
        }
        if (count > 0) {
            this.iv_confirm.setVisibility(0);
        } else {
            this.iv_confirm.setVisibility(8);
        }
    }

    public void onEventMainThread(UpdateEvent event) {
        if (event != null) {
            if (event.roomList != null) {
                for (int i = 0; i < event.roomList.size(); i++) {
                    this.homePresenter.updateRoomIndex(event.roomList.get(i));
                }
            }
            if (event.deviceBean != null) {
                this.homePresenter.updateDevice(event.deviceBean);
            }
            if (event.learnList != null) {
                KLog.d("HomePresenter", "event.learnList = " + event.learnList.size());
                for (int i2 = 0; i2 < event.learnList.size(); i2++) {
                    this.homePresenter.updateStudyKey(event.learnList.get(i2));
                }
            }
        }
    }

    @Override // android.app.Activity, android.view.Window.Callback
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
    }

    public static boolean isHomeActivityIsExist(Context cxt) {
        Log.d("MainService", "isHomeActivityIsExist .isActivityExist:" + isActivityExist);
        return isActivityExist;
    }
}
