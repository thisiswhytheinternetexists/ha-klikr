package com.vandenheste.klikr.view;

import android.animation.ObjectAnimator;
import android.app.Dialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.Resources;
import android.os.Bundle;
import android.os.Handler;
import android.support.v4.app.Fragment;
import android.support.v4.view.ViewPager;
import android.text.TextUtils;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import butterknife.ButterKnife;
import com.etek.bluetoothlib.util.BleControl;
import com.etek.bluetoothlib.util.KLog;
import com.squareup.picasso.Picasso;
import com.vandenheste.klikr.R;
import com.vandenheste.klikr.adapter.RoomPagerAdapter;
import com.vandenheste.klikr.bean.DeviceListBean;
import com.vandenheste.klikr.db.MyDbUtils;
import com.vandenheste.klikr.event.AddDeviceEvent;
import com.vandenheste.klikr.event.AirconPaneEvent;
import com.vandenheste.klikr.event.CheckRoomOpen;
import com.vandenheste.klikr.event.ConnectEvent;
import com.vandenheste.klikr.event.DeleteDeviceEvent;
import com.vandenheste.klikr.event.EditRemoteEvent;
import com.vandenheste.klikr.event.PaneEvent;
import com.vandenheste.klikr.event.PauseEvent;
import com.vandenheste.klikr.event.RoomOpenEvent;
import com.vandenheste.klikr.event.UpdateFinishEvent;
import com.vandenheste.klikr.event.VoiceControlEvent;
import com.vandenheste.klikr.fragment.AirConFragment;
import com.vandenheste.klikr.fragment.AmazonFireFragment;
import com.vandenheste.klikr.fragment.AppleTvFragment;
import com.vandenheste.klikr.fragment.OtherFragment;
import com.vandenheste.klikr.fragment.RokuFragment;
import com.vandenheste.klikr.fragment.SwitchFragment;
import com.vandenheste.klikr.iview.IRoomDetailView;
import com.vandenheste.klikr.presenter.RoomDetailPresenter;
import com.vandenheste.klikr.utils.BackgroundTools;
import com.vandenheste.klikr.utils.CommonUtils;
import com.vandenheste.klikr.utils.MyResUtils;
import com.vandenheste.klikr.utils.MyStrUtils;
import com.vandenheste.klikr.utils.PreferenceUtils;
import com.vandenheste.klikr.view.dialog.BatteryDialog;
import com.vandenheste.klikr.view.dialog.MessageDialog;
import com.vandenheste.klikr.widget.FixedSpeedScroller;
import com.vandenheste.klikr.widget.MyViewPager;
import com.vandenheste.klikr.widget.WheelView;
import com.zhy.android.percent.support.PercentLinearLayout;
import de.greenrobot.event.EventBus;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class RoomDetailActivity extends BaseActivity implements IRoomDetailView {
    private ObjectAnimator animator;
    private BatteryDialog batteryDialog;
    private FrameLayout bottom;
    private boolean canscroll;
    private int currScrollState;
    public int dev_id;
    private Dialog dialog1;
    private String email;
    private boolean firstCreate;
    private List<Fragment> fragList;
    private LayoutInflater inflater;
    private ImageView iv_add;
    private ImageView iv_cancel;
    private ImageView iv_confirm;
    private ImageView iv_home;
    private boolean justAdd;
    private long lastClickTime;
    private String lastDevLocal;
    private PercentLinearLayout ll_container;
    private LinearLayout ll_leftMenu;
    private LinearLayout ll_rightMenu;
    private MyViewPager mPager;
    private RoomPagerAdapter pagerAdapter;
    private RoomDetailPresenter presenter;
    private int previousState;
    private MessageDialog readyDialog;
    private String roomName;
    private String room_local;
    private boolean running;
    private int scrollDirection;
    private boolean showhint;
    private long switchTime;
    private TextView tv_title;
    private WheelView wheelView;
    private List<DeviceListBean> list = new ArrayList();
    private Handler handler = new Handler();
    private List<DeviceListBean> deleleList = new ArrayList();
    private List<DeviceListBean> backup = new ArrayList();
    private boolean enableEditor = false;
    public int currpos = -1;
    private final int LEFT = 1;
    private final int RIGHT = 2;
    private BroadcastReceiver mBatInfoReceiver = new BroadcastReceiver() { // from class: com.vandenheste.klikr.view.RoomDetailActivity.1
        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if ("android.intent.action.SCREEN_ON".equals(action)) {
                KLog.d("screen on");
                return;
            }
            if ("android.intent.action.SCREEN_OFF".equals(action)) {
                KLog.d("screen off");
                RoomDetailActivity.this.presenter.disconnectAll();
            } else if ("android.intent.action.USER_PRESENT".equals(action)) {
                KLog.d("screen unlock");
            } else if ("android.intent.action.CLOSE_SYSTEM_DIALOGS".equals(intent.getAction())) {
                KLog.i(" receive Intent.ACTION_CLOSE_SYSTEM_DIALOGS");
            }
        }
    };
    private Runnable runnable = new Runnable() { // from class: com.vandenheste.klikr.view.RoomDetailActivity.5
        @Override // java.lang.Runnable
        public void run() {
            Log.d("BleControl", "runnable time:" + (System.currentTimeMillis() - RoomDetailActivity.this.switchTime));
            KLog.d("connect");
            RoomDetailActivity.this.connectDevice();
        }
    };

    @Override // com.vandenheste.klikr.view.BaseActivity, android.support.v7.app.AppCompatActivity, android.support.v4.app.FragmentActivity, android.support.v4.app.BaseFragmentActivityDonut, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        this.fragList = new ArrayList();
        this.presenter.getData(this.room_local);
        initViewPager();
        initConnection();
        if (this.firstCreate && this.currpos >= 0 && this.currpos < this.list.size() && this.list.get(this.currpos).ir_type != 2) {
            showReadyDialog();
        }
        this.presenter.addConnectionNotificationCenterHandler();
        initAnimation();
        Log.d("MainService", "RoomDetailActivity onCreate...");
        if (!HomeActivity.isHomeActivityIsExist(this)) {
            finish();
        }
        initScreenListener();
    }

    private void initScreenListener() {
        IntentFilter filter = new IntentFilter();
        filter.addAction("android.intent.action.SCREEN_OFF");
        filter.addAction("android.intent.action.SCREEN_ON");
        filter.addAction("android.intent.action.USER_PRESENT");
        filter.addAction("android.intent.action.CLOSE_SYSTEM_DIALOGS");
        registerReceiver(this.mBatInfoReceiver, filter);
    }

    @Override // com.vandenheste.klikr.view.BaseActivity
    public void initActionBar() {
        EventBus.getDefault().register(this);
        LayoutInflater inflater = LayoutInflater.from(this);
        this.iv_home = (ImageView) inflater.inflate(R.layout.actionbar_img_item, (ViewGroup) this.ll_leftMenu, false);
        this.iv_cancel = (ImageView) inflater.inflate(R.layout.actionbar_img_item, (ViewGroup) this.ll_leftMenu, false);
        this.iv_add = (ImageView) inflater.inflate(R.layout.actionbar_img_item, (ViewGroup) this.ll_rightMenu, false);
        this.iv_confirm = (ImageView) inflater.inflate(R.layout.actionbar_img_item, (ViewGroup) this.ll_rightMenu, false);
        this.iv_home.setId(R.id.iv_item1);
        this.iv_add.setId(R.id.iv_add);
        this.iv_confirm.setId(R.id.iv_confirm);
        this.iv_cancel.setId(R.id.iv_cancel);
        int height = (int) (((double) CommonUtils.getActionbarHeight(this)) * 0.8d);
        this.iv_home.setImageResource(R.drawable.home_icon);
        Picasso.with(this).load(R.drawable.add_icon).resize(height, height).into(this.iv_add);
        Picasso.with(this).load(R.drawable.confirm_icon).resize(height, height).into(this.iv_confirm);
        Picasso.with(this).load(R.drawable.delete_icon).resize(height, height).into(this.iv_cancel);
        this.ll_leftMenu.addView(this.iv_home);
        this.ll_leftMenu.addView(this.iv_cancel);
        this.ll_rightMenu.addView(this.iv_add);
        this.ll_rightMenu.addView(this.iv_confirm);
        this.iv_cancel.setVisibility(8);
        this.iv_confirm.setVisibility(8);
        this.room_local = getIntent().getStringExtra("room_local");
        this.roomName = getIntent().getStringExtra("roomName");
        this.lastDevLocal = getIntent().getStringExtra("lastDevLocal");
        this.firstCreate = getIntent().getBooleanExtra("firstCreate", false);
        if (this.roomName != null) {
            this.tv_title.setText(MyResUtils.getFinalReplace(this, this.roomName));
        }
    }

    @Override // com.vandenheste.klikr.view.BaseActivity
    public void initView() {
        setContentView(R.layout.activity_room_detail);
        this.email = PreferenceUtils.getEmailAddr(this);
        this.ll_container = (PercentLinearLayout) find(R.id.ll_container);
        this.ll_rightMenu = (LinearLayout) find(R.id.ll_rightMenu);
        this.ll_leftMenu = (LinearLayout) find(R.id.ll_leftMenu);
        this.tv_title = (TextView) find(R.id.tv_title);
        this.mPager = (MyViewPager) find(R.id.mPager);
        this.wheelView = (WheelView) find(R.id.wheelView);
        this.bottom = (FrameLayout) find(R.id.bottom);
        ButterKnife.inject(this);
        String title = getIntent().getStringExtra("name");
        if (title != null) {
            this.tv_title.setText(title);
        }
        this.batteryDialog = new BatteryDialog(this);
        this.inflater = LayoutInflater.from(this);
        this.canscroll = true;
        speed();
    }

    @Override // com.vandenheste.klikr.view.BaseActivity
    public void initListener() {
        this.iv_home.setOnClickListener(this);
        this.iv_add.setOnClickListener(this);
        this.iv_cancel.setOnClickListener(this);
        this.iv_confirm.setOnClickListener(this);
        this.mPager.setOffscreenPageLimit(3);
        this.mPager.addOnPageChangeListener(new ViewPager.SimpleOnPageChangeListener() { // from class: com.vandenheste.klikr.view.RoomDetailActivity.2
            @Override // android.support.v4.view.ViewPager.SimpleOnPageChangeListener, android.support.v4.view.ViewPager.OnPageChangeListener
            public void onPageSelected(int position) {
                RoomDetailActivity.this.scrollPage(position);
            }

            @Override // android.support.v4.view.ViewPager.SimpleOnPageChangeListener, android.support.v4.view.ViewPager.OnPageChangeListener
            public void onPageScrollStateChanged(int state) {
                RoomDetailActivity.this.changePager(state);
            }
        });
        this.bottom.setOnLongClickListener(new View.OnLongClickListener() { // from class: com.vandenheste.klikr.view.RoomDetailActivity.3
            @Override // android.view.View.OnLongClickListener
            public boolean onLongClick(View v) {
                if (!RoomDetailActivity.this.enableEditor) {
                    RoomDetailActivity.this.enableEditor = true;
                    KLog.d(" enableEditor= " + RoomDetailActivity.this.enableEditor);
                    RoomDetailActivity.this.presenter.showItemEditor();
                    RoomDetailActivity.this.wheelView.enableEditor();
                }
                return true;
            }
        });
        this.wheelView.setWheelClickListener(new WheelView.WheelClickListener() { // from class: com.vandenheste.klikr.view.RoomDetailActivity.4
            @Override // com.vandenheste.klikr.widget.WheelView.WheelClickListener
            public void clickEvent(View view, int position) {
                KLog.d("position = " + position);
                RoomDetailActivity.this.showDeleteDialog(position);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void scrollPage(int position) {
        if (!this.justAdd) {
            this.presenter.setSendPin(false);
            this.switchTime = System.currentTimeMillis();
            long start = System.currentTimeMillis();
            if (this.canscroll) {
                if (this.currpos > position) {
                    this.currpos = position;
                    this.scrollDirection = 2;
                } else if (this.currpos < position) {
                    this.currpos = position;
                    this.scrollDirection = 1;
                }
            } else if (this.currpos > position) {
                this.currpos = position;
                this.scrollDirection = 1;
            } else if (this.currpos < position) {
                this.currpos = position;
                this.scrollDirection = 2;
            }
            String str = this.list.get(position).dev_mac;
            this.presenter.runBackgroundTask(this.runnable);
            refreshBackground(position);
            KLog.d("off = " + (System.currentTimeMillis() - start));
            if (this.scrollDirection == 1) {
                this.wheelView.smoothScrollToPrePage();
            } else {
                this.wheelView.smoothScrollToNextPage();
            }
            Log.d("BleControl", "addOnPageChangeListener switchTime:" + this.switchTime);
        }
    }

    private void scrollPager(int direction) {
        if (direction == 1) {
            if (this.currpos > 0) {
                this.currpos--;
            } else {
                this.currpos = this.list.size() - 1;
            }
            this.mPager.setCurrentItem(this.currpos);
            this.wheelView.smoothScrollToPrePage();
        } else if (direction == 2) {
            if (this.currpos < this.list.size() - 1) {
                this.currpos++;
            } else {
                this.currpos = 0;
            }
            this.mPager.setCurrentItem(this.currpos);
            this.wheelView.smoothScrollToNextPage();
        }
        refreshBackground(this.currpos);
    }

    private void speed() {
        try {
            Field mScroller = ViewPager.class.getDeclaredField("mScroller");
            mScroller.setAccessible(true);
            FixedSpeedScroller scroller = new FixedSpeedScroller(this.mPager.getContext());
            mScroller.set(this.mPager, scroller);
        } catch (IllegalAccessException e) {
        } catch (IllegalArgumentException e2) {
        } catch (NoSuchFieldException e3) {
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void changePager(int state) {
        this.currScrollState = state;
        if (this.previousState == 1 && state == 2) {
            this.canscroll = true;
        } else if (this.previousState == 2 && state == 0) {
            this.canscroll = true;
        } else if (this.previousState == 1 && state == 0) {
            if (this.list.size() >= 2) {
                if (!this.canscroll) {
                    if (this.currpos == 0) {
                        this.mPager.setCurrentItem(this.list.size() - 1, false);
                    } else if (this.currpos == this.list.size() - 1) {
                        this.mPager.setCurrentItem(0, false);
                    }
                }
            } else {
                return;
            }
        } else if (this.previousState == 0 && state == 1) {
            this.canscroll = false;
        }
        this.previousState = state;
    }

    @Override // com.vandenheste.klikr.view.BaseActivity
    public void initAdapter() {
    }

    private void initViewPager() {
        initFragment();
        this.pagerAdapter = new RoomPagerAdapter(getSupportFragmentManager(), this.fragList);
        this.mPager.setAdapter(this.pagerAdapter);
        this.currpos = getLastDevPos();
        initBottom();
    }

    private void initConnection() {
        if (this.list.size() > 0) {
            int lastDevPos = getLastDevPos();
            if (lastDevPos == 0) {
                refreshBackground(0);
                KLog.d("connect");
                this.currpos = 0;
                connectDevice();
                return;
            }
            this.currpos = getLastDevPos();
            this.mPager.setCurrentItem(this.currpos);
            refreshBackground(this.currpos);
            connectDevice();
            return;
        }
        BackgroundTools.transDark(this.ll_container);
    }

    private int getLastDevPos() {
        for (int i = 0; i < this.list.size(); i++) {
            DeviceListBean bean = this.list.get(i);
            if (bean.local_id.equals(this.lastDevLocal)) {
                return i;
            }
        }
        return 0;
    }

    private void refreshBackground(int position) {
        String background = this.list.get(position).background;
        int bgId = getResources().getIdentifier(background, "drawable", getPackageName());
        this.ll_container.setBackgroundResource(bgId);
        BackgroundTools.transDark(this.ll_container);
    }

    private void initFragment() {
        this.fragList.clear();
        for (int i = 0; i < this.list.size(); i++) {
            DeviceListBean temp = this.list.get(i);
            this.fragList.add(getFragment(temp.type_id, temp.local_id, i));
        }
    }

    private void initBottom() {
        int picId;
        this.bottom.removeAllViews();
        int len = this.list.size();
        Resources resources = getResources();
        String packageName = getPackageName();
        for (int i = 0; i < len; i++) {
            View view = this.inflater.inflate(R.layout.room_detail_list_item, (ViewGroup) null);
            ImageView iv_item = (ImageView) view.findViewById(R.id.iv_item);
            if (len > 1) {
                if (i == 0) {
                    int realPos = len - 1;
                    String img = this.list.get(realPos).dev_icon;
                    picId = resources.getIdentifier(img, "drawable", packageName);
                    view.setTag(Integer.valueOf(realPos));
                    KLog.d("img = " + img);
                    KLog.d("pos = " + view.getTag());
                } else {
                    int realPos2 = i - 1;
                    String img2 = this.list.get(realPos2).dev_icon;
                    picId = resources.getIdentifier(img2, "drawable", packageName);
                    view.setTag(Integer.valueOf(realPos2));
                    KLog.d("img = " + img2);
                    KLog.d("pos = " + view.getTag());
                }
            } else {
                picId = resources.getIdentifier(this.list.get(i).dev_icon, "drawable", packageName);
                view.setTag(Integer.valueOf(i));
            }
            iv_item.setImageResource(picId);
            this.bottom.addView(view);
        }
        this.wheelView.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() { // from class: com.vandenheste.klikr.view.RoomDetailActivity.6
            @Override // android.view.ViewTreeObserver.OnGlobalLayoutListener
            public void onGlobalLayout() {
                RoomDetailActivity.this.wheelView.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                if (RoomDetailActivity.this.currpos >= 0 && RoomDetailActivity.this.currpos <= RoomDetailActivity.this.list.size() - 1) {
                    RoomDetailActivity.this.wheelView.scrollToNextPag(RoomDetailActivity.this.currpos);
                }
            }
        });
        if (!this.enableEditor) {
            initAnimation();
        }
    }

    private Fragment getFragment(int dev_type, String dev_local, int position) {
        String mac = this.list.get(position).dev_mac;
        String name = MyResUtils.getFinalReplace(this, this.list.get(position).dev_name);
        int devType = this.list.get(position).type_id;
        switch (dev_type) {
            case 1:
            case 3:
            case 4:
            case 5:
            case 6:
            case 7:
            case 8:
            case 9:
            case 10:
            case 11:
                Fragment pane = SwitchFragment.newInstance(dev_type, dev_local, devType, mac, name);
                return pane;
            case 2:
                Fragment pane2 = AirConFragment.createFragment(this.list.get(position));
                return pane2;
            case 12:
                Fragment pane3 = OtherFragment.createFragment(dev_local, mac, name);
                return pane3;
            case 13:
                Fragment pane4 = AppleTvFragment.createFragment(dev_local, mac, name);
                return pane4;
            case 14:
                Fragment pane5 = AmazonFireFragment.createFragment(dev_local, mac, name);
                return pane5;
            case 15:
                Fragment pane6 = RokuFragment.createFragment(dev_local, mac, name);
                return pane6;
            default:
                return null;
        }
    }

    private void initAnimation() {
    }

    private void stopAnimation() {
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.iv_add /* 2131623947 */:
                if (System.currentTimeMillis() - this.lastClickTime >= 1500) {
                    this.lastClickTime = System.currentTimeMillis();
                    this.canscroll = true;
                    Intent intent = new Intent(this, (Class<?>) SelectDeviceTypeActivity.class);
                    intent.putExtra("room_local", this.room_local);
                    startActivity(intent);
                }
                break;
            case R.id.iv_cancel /* 2131623948 */:
                if (this.enableEditor) {
                    this.presenter.cancelDeletion();
                    this.wheelView.disableEditor();
                }
                break;
            case R.id.iv_confirm /* 2131623949 */:
                if (this.enableEditor) {
                    this.presenter.confirmDeletion(this.room_local);
                    this.wheelView.disableEditor();
                    initAnimation();
                }
                break;
            case R.id.iv_item1 /* 2131623951 */:
                finish();
                break;
        }
    }

    @Override // com.vandenheste.klikr.view.BaseActivity
    public void initPresenter() {
        this.presenter = new RoomDetailPresenter(this, this, this.list);
        this.readyDialog = new MessageDialog(this);
    }

    @Override // com.vandenheste.klikr.iview.IListView
    public void refreshList() {
    }

    @Override // android.support.v4.app.FragmentActivity, android.app.Activity
    protected void onResume() {
        super.onResume();
        this.presenter.setUsing(true);
        if (this.justAdd) {
            if (this.list != null) {
                if (this.list.size() > 1) {
                    this.presenter.sendPin(this.list.get(this.currpos).dev_mac);
                    this.mPager.setCurrentItem(this.currpos);
                    if (this.list.get(this.currpos).ir_type != 2) {
                        this.wheelView.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() { // from class: com.vandenheste.klikr.view.RoomDetailActivity.7
                            @Override // android.view.ViewTreeObserver.OnGlobalLayoutListener
                            public void onGlobalLayout() {
                                RoomDetailActivity.this.wheelView.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                                RoomDetailActivity.this.showReadyDialog();
                            }
                        });
                    }
                } else if (this.list.size() == 1) {
                    this.currpos = 0;
                    KLog.d("connect");
                    connectDevice();
                    this.presenter.sendPin(this.list.get(this.currpos).dev_mac);
                    if (this.list.get(this.currpos).ir_type != 2) {
                        this.wheelView.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() { // from class: com.vandenheste.klikr.view.RoomDetailActivity.8
                            @Override // android.view.ViewTreeObserver.OnGlobalLayoutListener
                            public void onGlobalLayout() {
                                RoomDetailActivity.this.wheelView.getViewTreeObserver().removeOnGlobalLayoutListener(this);
                                RoomDetailActivity.this.showReadyDialog();
                            }
                        });
                    }
                }
            }
            this.justAdd = false;
        }
    }

    @Override // android.support.v4.app.FragmentActivity, android.app.Activity
    protected void onPause() {
        super.onPause();
        KLog.d("pause");
        this.presenter.setUsing(false);
    }

    @Override // android.support.v4.app.FragmentActivity, android.app.Activity, android.view.KeyEvent.Callback
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == 4) {
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override // android.support.v4.app.FragmentActivity, android.app.Activity
    public void onBackPressed() {
        super.onBackPressed();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void connectDevice() {
        if (this.list != null && this.currpos >= 0 && this.currpos <= this.list.size() - 1) {
            String dev_mac = this.list.get(this.currpos).dev_mac;
            Log.d("BleControl", "RoomDetailActivity connectDevice:mac:" + dev_mac);
            if (!TextUtils.isEmpty(dev_mac)) {
                if (!BleControl.isConnectMac(dev_mac)) {
                    this.presenter.setIsConnected(false);
                    this.presenter.connectDevice(dev_mac);
                    this.presenter.setCurrDeviceMac(dev_mac);
                } else {
                    this.presenter.setCurrDeviceMac(dev_mac);
                    this.presenter.sendConnectStateEvent(dev_mac, 1);
                }
            }
        }
    }

    @Override // com.vandenheste.klikr.iview.IRoomDetailView
    public void enableItemEditor() {
        this.enableEditor = true;
        this.mPager.setScanScroll(false);
        this.iv_cancel.setVisibility(0);
        this.iv_confirm.setVisibility(0);
        this.iv_add.setVisibility(8);
        this.iv_home.setVisibility(8);
    }

    @Override // com.vandenheste.klikr.iview.IRoomDetailView
    public void disableItemEditor() {
        this.enableEditor = false;
        this.mPager.setScanScroll(true);
        this.iv_cancel.setVisibility(8);
        this.iv_confirm.setVisibility(8);
        this.iv_add.setVisibility(0);
        this.iv_home.setVisibility(0);
    }

    @Override // com.vandenheste.klikr.iview.IRoomDetailView
    public void lastItemListener(View v) {
    }

    @Override // com.vandenheste.klikr.iview.IRoomDetailView
    public void performanClick(int position) {
    }

    @Override // com.vandenheste.klikr.iview.IRoomDetailView
    public void panelClickListener(View v) {
    }

    @Override // com.vandenheste.klikr.iview.IRoomDetailView
    public void backUpList(List<DeviceListBean> list) {
        this.backup.clear();
        this.backup.addAll(list);
    }

    @Override // com.vandenheste.klikr.iview.IRoomDetailView
    public void recoverList(List<DeviceListBean> list) {
        list.clear();
        list.addAll(this.backup);
    }

    @Override // com.vandenheste.klikr.iview.IRoomDetailView
    public List<DeviceListBean> getDeleteList() {
        return this.deleleList;
    }

    @Override // com.vandenheste.klikr.iview.IRoomDetailView
    public void setCurrPos(int pos) {
        this.currpos = pos;
    }

    @Override // com.vandenheste.klikr.iview.IRoomDetailView
    public void refreshBottom() {
        this.wheelView.setInit(false);
        initBottom();
    }

    @Override // com.vandenheste.klikr.iview.IRoomDetailView
    public void recoverBottom() {
        this.wheelView.setInit(false);
        initBottom();
        this.wheelView.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() { // from class: com.vandenheste.klikr.view.RoomDetailActivity.9
            @Override // android.view.ViewTreeObserver.OnGlobalLayoutListener
            public void onGlobalLayout() {
                RoomDetailActivity.this.wheelView.getViewTreeObserver().removeOnGlobalLayoutListener(this);
            }
        });
    }

    @Override // com.vandenheste.klikr.iview.IRoomDetailView
    public void refreshAll() {
        this.wheelView.setInit(false);
        this.currpos = 0;
        initViewPager();
        if (this.list.size() > 0) {
            refreshBackground(0);
            connectDevice();
        } else {
            this.ll_container.setBackgroundResource(R.drawable.home_bg);
            BackgroundTools.transDark(this.ll_container);
        }
    }

    @Override // com.vandenheste.klikr.iview.IRoomDetailView
    public void showReadyDialog() {
        this.readyDialog.show(getString(R.string.learning_popup_finish_title), getString(R.string.learning_popup_finish_content));
    }

    @Override // com.vandenheste.klikr.iview.IRoomDetailView
    public void showErrorDialog(int msg) {
        this.readyDialog.show(getString(R.string.signup_popup_error_title), getString(msg));
    }

    @Override // com.vandenheste.klikr.iview.IRoomDetailView
    public void showLowBatteryDialog(String mac) {
        for (int i = 0; i < this.list.size(); i++) {
            DeviceListBean bean = this.list.get(i);
            if (bean.dev_mac.equalsIgnoreCase(mac)) {
                this.batteryDialog.show(bean.dev_name, this.roomName);
                return;
            }
        }
    }

    @Override // android.app.Activity, android.view.Window.Callback
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
    }

    public void onEventMainThread(final PaneEvent event) {
        KLog.d("RoomDetailPresenter", " currpos= " + this.currpos);
        if (this.currpos >= 0 && event != null) {
            this.presenter.runBackgroundTask(new Runnable() { // from class: com.vandenheste.klikr.view.RoomDetailActivity.10
                @Override // java.lang.Runnable
                public void run() {
                    RoomDetailActivity.this.presenter.sendCMD(event.keyId, ((DeviceListBean) RoomDetailActivity.this.list.get(RoomDetailActivity.this.currpos)).local_id, event.currCount, ((DeviceListBean) RoomDetailActivity.this.list.get(RoomDetailActivity.this.currpos)).dev_mac);
                }
            });
        }
    }

    public void onEventMainThread(UpdateFinishEvent event) {
        this.presenter.setUpdateFinish();
    }

    public void onEventMainThread(EditRemoteEvent event) {
        KLog.d("editRemote");
        editRemote();
    }

    public void onEventMainThread(VoiceControlEvent event) {
        if (this.currpos < this.list.size()) {
            Intent intent = new Intent(this, (Class<?>) VoiceControlActivity.class);
            intent.putExtra("fromRoom", true);
            startActivity(intent);
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
        }
    }

    public void onEventMainThread(AirconPaneEvent event) {
        if (!TextUtils.isEmpty(event.cmd)) {
            this.presenter.sendCMD(event.cmd, this.currpos, this.list.get(this.currpos).dev_mac);
        }
    }

    public void onEventMainThread(ConnectEvent event) {
        if (!TextUtils.isEmpty(event.macAddress)) {
            this.presenter.connectDevice(event.macAddress);
        } else {
            KLog.d("onEventMainThread connectDevice ");
            connectDevice();
        }
    }

    public void onEventMainThread(PauseEvent event) {
        if (this.currpos >= 0 && event != null) {
            KLog.d(" event.type = " + event.type);
            if (event.type == 0) {
                this.presenter.sendCMD(51, this.list.get(this.currpos).local_id, 0, this.list.get(this.currpos).dev_mac);
            } else if (event.type == 1) {
                this.presenter.sendCMD(12, this.list.get(this.currpos).local_id, 0, this.list.get(this.currpos).dev_mac);
            } else {
                this.presenter.sendCMD(8, this.list.get(this.currpos).local_id, 0, this.list.get(this.currpos).dev_mac);
            }
        }
    }

    public void onEventMainThread(AddDeviceEvent event) {
        if (event != null && event.type == 2) {
            this.wheelView.setInit(false);
            this.presenter.getData(this.room_local);
            initViewPager();
            this.justAdd = true;
            int pos = this.list.size() - 1;
            this.currpos = pos;
            this.presenter.setCurrDeviceMac(this.list.get(pos).dev_mac);
            refreshBackground(this.currpos);
        }
    }

    public void onEventMainThread(DeleteDeviceEvent event) {
        if (event != null) {
            MyDbUtils.deleteDeviceByLocal(this, event.local_id, this.email);
            MyDbUtils.deleteStudyCmdByDevice(this, event.local_id, this.email);
            this.wheelView.setInit(false);
            this.presenter.getData(this.room_local);
            if (this.list != null && this.list.size() == 1) {
                this.currpos = 0;
                KLog.d("connect");
                connectDevice();
            }
        }
    }

    public void onEventMainThread(CheckRoomOpen event) {
        EventBus.getDefault().post(new RoomOpenEvent());
    }

    private void editRemote() {
        Intent intent;
        if (this.currpos >= 0 && this.currpos < this.list.size()) {
            DeviceListBean bean = this.list.get(this.currpos);
            KLog.d("RoomDetailPresenter", " local_id = " + bean.local_id);
            if (bean.ir_type != 2) {
                intent = new Intent(this, (Class<?>) LearningActivity.class);
            } else {
                intent = new Intent(this, (Class<?>) SearchBrandActivity.class);
                intent.putExtra("bean", MyStrUtils.toJsonString(bean));
            }
            intent.putExtra("type", 1);
            intent.putExtra("dev_local", bean.local_id);
            intent.putExtra("ir_type", bean.ir_type);
            intent.putExtra("mac", bean.dev_mac);
            intent.putExtra("pinCode", bean.pin_code);
            startActivity(intent);
            this.presenter.changeConnection(bean.dev_mac);
        }
    }

    @Override // android.support.v7.app.AppCompatActivity, android.support.v4.app.FragmentActivity, android.app.Activity
    protected void onDestroy() {
        EventBus.getDefault().unregister(this);
        unregisterReceiver(this.mBatInfoReceiver);
        saveLastDevId();
        this.presenter.closeConnection();
        this.presenter.removeNotication();
        this.fragList.clear();
        this.backup.clear();
        this.list.clear();
        recycle();
        stopAnimation();
        super.onDestroy();
    }

    private void saveLastDevId() {
        if (this.currpos >= 0 && this.currpos < this.list.size()) {
            String dev_local = this.list.get(this.currpos).local_id;
            KLog.d("save = " + this.dev_id);
            MyDbUtils.updateRoomLastDevLocal(dev_local, this.room_local, this.email, this);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showDeleteDialog(int position) {
        createForgetDialog(position);
        this.dialog1.show();
        WindowManager.LayoutParams params = this.dialog1.getWindow().getAttributes();
        params.width = (int) (((double) PreferenceUtils.getScreenWidth(this)) * 0.85d);
        params.height = -2;
        this.dialog1.getWindow().setAttributes(params);
        this.showhint = true;
    }

    private void createForgetDialog(final int position) {
        View view = View.inflate(this, R.layout.delete_device_dialog, null);
        view.findViewById(R.id.btn_cancel).setOnClickListener(new View.OnClickListener() { // from class: com.vandenheste.klikr.view.RoomDetailActivity.11
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                RoomDetailActivity.this.dialog1.dismiss();
            }
        });
        view.findViewById(R.id.btn_confirm).setOnClickListener(new View.OnClickListener() { // from class: com.vandenheste.klikr.view.RoomDetailActivity.12
            @Override // android.view.View.OnClickListener
            public void onClick(View v) {
                RoomDetailActivity.this.dialog1.dismiss();
                RoomDetailActivity.this.deleteItem(position);
            }
        });
        this.dialog1 = new Dialog(this, R.style.mydialog);
        this.dialog1.setContentView(view);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void deleteItem(int position) {
        String dev_name = this.list.get(position).dev_name;
        KLog.d("dev = " + dev_name);
        this.deleleList.add(this.list.get(position));
        this.list.remove(position);
        refreshBottom();
    }

    private void recycle() {
        this.tv_title = null;
        this.presenter = null;
        this.list = null;
        this.ll_leftMenu = null;
        this.ll_rightMenu = null;
        this.iv_home = null;
        this.handler = null;
        this.deleleList = null;
        this.backup = null;
        this.roomName = null;
        this.mPager = null;
        this.pagerAdapter = null;
        this.fragList = null;
    }
}
