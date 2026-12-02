package com.vandenheste.klikr.view;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.TextView;
import butterknife.ButterKnife;
import butterknife.InjectView;
import com.etek.bluetoothlib.util.KLog;
import com.parse.ParseUser;
import com.vandenheste.klikr.R;
import com.vandenheste.klikr.event.LogoutEvent;
import com.vandenheste.klikr.utils.BackgroundTools;
import com.vandenheste.klikr.utils.NetworkUtils;
import com.vandenheste.klikr.utils.PreferenceUtils;
import com.vandenheste.klikr.utils.constant.Constant;
import com.vandenheste.klikr.utils.parsetask.GetInfoTask;
import com.vandenheste.klikr.utils.thread.MyAsync;
import com.vandenheste.klikr.view.dialog.DialogBuilder;
import com.vandenheste.klikr.view.dialog.LoadingBar;
import com.vandenheste.klikr.view.dialog.MessageDialog;
import com.vandenheste.klikr.view.dialog.MsgNoTitleDialog;
import com.vandenheste.klikr.widget.DrawableToggle;
import com.zhy.android.percent.support.PercentRelativeLayout;
import de.greenrobot.event.EventBus;

/* JADX INFO: loaded from: classes.dex */
public class SettingActivity extends BaseActivity {
    private GetInfoTask getInfoTask;
    private Handler handler;

    @InjectView(R.id.left_menu)
    ImageView leftMenu;

    @InjectView(R.id.ll_container)
    LinearLayout llContainer;
    private LoadingBar loadingBar;
    private boolean logout;
    private MessageDialog messageDialog;
    private MsgNoTitleDialog msgNoTitleDialog;

    @InjectView(R.id.rb_tempC)
    RadioButton rb_tempC;

    @InjectView(R.id.rb_tempF)
    RadioButton rb_tempF;

    @InjectView(R.id.right_menu)
    ImageView rightMenu;

    @InjectView(R.id.rl_help)
    PercentRelativeLayout rlHelp;

    @InjectView(R.id.rl_logout)
    PercentRelativeLayout rlLogout;

    @InjectView(R.id.rl_rate)
    PercentRelativeLayout rlRate;

    @InjectView(R.id.rl_report)
    PercentRelativeLayout rlReport;

    @InjectView(R.id.rl_terms)
    PercentRelativeLayout rlTerms;

    @InjectView(R.id.rl_version)
    PercentRelativeLayout rlVersion;

    @InjectView(R.id.set_mute)
    DrawableToggle setMute;

    @InjectView(R.id.set_pause)
    DrawableToggle setPause;

    @InjectView(R.id.set_voice)
    DrawableToggle setVoice;
    private AlertDialog syncDialog;
    private Dialog termsDialog;

    @InjectView(R.id.tv_title)
    TextView tvTitle;

    @InjectView(R.id.tv_sync)
    TextView tv_sync;
    private int unit;
    private View.OnClickListener toggleListener = new View.OnClickListener() { // from class: com.vandenheste.klikr.view.SettingActivity.2
        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            DrawableToggle toggle = (DrawableToggle) view;
            boolean checked = toggle.isChecked();
            KLog.d(" checked = " + checked);
            switch (view.getId()) {
                case R.id.set_pause /* 2131624317 */:
                    if (checked) {
                        PreferenceUtils.savePauseState(SettingActivity.this, true);
                    } else {
                        PreferenceUtils.savePauseState(SettingActivity.this, false);
                    }
                    break;
                case R.id.set_mute /* 2131624318 */:
                    if (checked) {
                        PreferenceUtils.saveMuteState(SettingActivity.this, true);
                    } else {
                        PreferenceUtils.saveMuteState(SettingActivity.this, false);
                    }
                    break;
                case R.id.set_voice /* 2131624319 */:
                    if (checked) {
                        PreferenceUtils.saveIsEnableVoiceControl(SettingActivity.this, true);
                    } else {
                        PreferenceUtils.saveIsEnableVoiceControl(SettingActivity.this, false);
                    }
                    break;
            }
        }
    };
    Runnable cancel = new Runnable() { // from class: com.vandenheste.klikr.view.SettingActivity.5
        @Override // java.lang.Runnable
        public void run() {
            SettingActivity.this.loadingBar.setCancelable(true);
        }
    };

    @Override // com.vandenheste.klikr.view.BaseActivity
    public void initPresenter() {
        String email = PreferenceUtils.getEmailAddr(this);
        this.getInfoTask = new GetInfoTask(this, email);
        this.messageDialog = new MessageDialog(this);
        this.loadingBar = new LoadingBar(this);
        this.loadingBar.setCancelable(false);
    }

    @Override // com.vandenheste.klikr.view.BaseActivity
    public void initView() {
        setContentView(R.layout.activity_setting);
        ButterKnife.inject(this);
        this.tvTitle.setText(R.string.settings_title);
        this.leftMenu.setImageResource(R.drawable.back_icon);
        this.leftMenu.setBackgroundResource(R.drawable.back_btn);
        BackgroundTools.transDark(this.llContainer);
        boolean muteState = PreferenceUtils.getMuteState(this);
        boolean pauseState = PreferenceUtils.getPauseState(this);
        boolean enableVoice = PreferenceUtils.getIsEnableVoiceControl(this);
        this.setPause.setChecked(pauseState);
        this.setMute.setChecked(muteState);
        this.setVoice.setChecked(enableVoice);
        this.handler = new Handler();
        this.unit = PreferenceUtils.getTemperatureUnit(this);
        if (this.unit == 0) {
            this.rb_tempC.setChecked(false);
            this.rb_tempF.setChecked(true);
        } else {
            this.rb_tempC.setChecked(true);
            this.rb_tempF.setChecked(false);
        }
    }

    @Override // com.vandenheste.klikr.view.BaseActivity
    public void initActionBar() {
    }

    @Override // com.vandenheste.klikr.view.BaseActivity
    public void initListener() {
        this.leftMenu.setOnClickListener(this);
        this.rlLogout.setOnClickListener(this);
        this.rlVersion.setOnClickListener(this);
        this.setPause.setOnClickListener(this.toggleListener);
        this.setMute.setOnClickListener(this.toggleListener);
        this.setVoice.setOnClickListener(this.toggleListener);
        this.rb_tempC.setOnClickListener(this);
        this.rb_tempF.setOnClickListener(this);
        this.rlTerms.setOnClickListener(this);
        this.rlRate.setOnClickListener(this);
        this.rlReport.setOnClickListener(this);
        this.rlHelp.setOnClickListener(this);
        this.tv_sync.setOnClickListener(this);
    }

    private void logout() {
        if (!this.logout) {
            this.logout = true;
            this.loadingBar.show();
            MyAsync.start(new MyAsync.MyTask() { // from class: com.vandenheste.klikr.view.SettingActivity.1
                @Override // com.vandenheste.klikr.utils.thread.MyAsync.MyTask
                public void background() {
                    ParseUser currentUser = ParseUser.getCurrentUser();
                    if (currentUser != null) {
                        ParseUser.logOut();
                        PreferenceUtils.saveFirstName(SettingActivity.this.getApplicationContext(), "");
                        PreferenceUtils.saveEmailAddr(SettingActivity.this.getApplicationContext(), "");
                    } else {
                        PreferenceUtils.saveEmailAddr(SettingActivity.this.getApplicationContext(), "");
                        PreferenceUtils.saveFirstName(SettingActivity.this.getApplicationContext(), "");
                    }
                    PreferenceUtils.savePinCode(SettingActivity.this.getApplicationContext(), "");
                }

                @Override // com.vandenheste.klikr.utils.thread.MyAsync.MyTask
                public void mainThread() {
                    SettingActivity.this.loadingBar.close();
                    Intent intent = new Intent(SettingActivity.this, (Class<?>) MainActivity.class);
                    SettingActivity.this.startActivity(intent);
                    EventBus.getDefault().post(new LogoutEvent());
                    SettingActivity.this.finish();
                }
            });
        }
    }

    @Override // com.vandenheste.klikr.view.BaseActivity
    public void initAdapter() {
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View v) {
        switch (v.getId()) {
            case R.id.left_menu /* 2131624083 */:
                finish();
                break;
            case R.id.btn_confirm /* 2131624245 */:
                if (this.syncDialog != null && this.syncDialog.isShowing()) {
                    this.syncDialog.dismiss();
                    if (!NetworkUtils.isNetworkConnected(this)) {
                        showMessage(R.string.connection_fail);
                    } else {
                        syncData();
                    }
                    break;
                }
                break;
            case R.id.btn_cancel /* 2131624246 */:
                if (this.syncDialog != null && this.syncDialog.isShowing()) {
                    this.syncDialog.dismiss();
                    break;
                }
                break;
            case R.id.rb_tempC /* 2131624305 */:
                this.unit = 1;
                refreshUnit();
                break;
            case R.id.rb_tempF /* 2131624306 */:
                this.unit = 0;
                refreshUnit();
                break;
            case R.id.rl_help /* 2131624311 */:
                Uri uri = Uri.parse(Constant.HELP_URL);
                Intent intent = new Intent("android.intent.action.VIEW", uri);
                startActivity(intent);
                break;
            case R.id.rl_report /* 2131624312 */:
                Intent data = new Intent("android.intent.action.SENDTO");
                data.setData(Uri.parse("mailto:support@klikr.mobi"));
                data.putExtra("android.intent.extra.SUBJECT", getString(R.string.settings_report));
                String version = getString(R.string.ac_email_content1);
                data.putExtra("android.intent.extra.TEXT", version.replace("{os}", Build.VERSION.RELEASE).replace("{model}", Build.MODEL).replace("{version}", Constant.APP_VERSION));
                startActivity(data);
                break;
            case R.id.rl_rate /* 2131624313 */:
                Intent intent2 = new Intent("android.intent.action.VIEW", Uri.parse("market://details?id=com.vandenheste.klikr"));
                startActivity(intent2);
                break;
            case R.id.rl_version /* 2131624314 */:
                Intent intent3 = new Intent(this, (Class<?>) VersionActivity.class);
                startActivity(intent3);
                break;
            case R.id.rl_terms /* 2131624315 */:
                Uri uri2 = Uri.parse(Constant.TERMS_URL);
                Intent intent4 = new Intent("android.intent.action.VIEW", uri2);
                startActivity(intent4);
                break;
            case R.id.rl_logout /* 2131624316 */:
                logout();
                break;
            case R.id.tv_sync /* 2131624320 */:
                showSyncDialog();
                break;
        }
    }

    private void refreshUnit() {
    }

    @Override // android.support.v7.app.AppCompatActivity, android.support.v4.app.FragmentActivity, android.app.Activity
    protected void onDestroy() {
        PreferenceUtils.saveTemperatureUnit(this, this.unit);
        this.getInfoTask.setCancel(true);
        super.onDestroy();
    }

    public void createTermsDialog() {
        View v = View.inflate(this, R.layout.terms_of_use_page, null);
        TextView tv_close = (TextView) v.findViewById(R.id.tv_close);
        tv_close.setOnClickListener(new View.OnClickListener() { // from class: com.vandenheste.klikr.view.SettingActivity.3
            @Override // android.view.View.OnClickListener
            public void onClick(View v2) {
                if (SettingActivity.this.termsDialog != null) {
                    SettingActivity.this.termsDialog.dismiss();
                }
            }
        });
        this.termsDialog = new Dialog(this, R.style.loadingDialog);
        this.termsDialog.setContentView(v);
        WindowManager.LayoutParams params = this.termsDialog.getWindow().getAttributes();
        params.width = PreferenceUtils.getScreenWidth(this);
        params.height = -1;
        this.termsDialog.getWindow().setAttributes(params);
    }

    private void showSyncDialog() {
        if (this.syncDialog == null) {
            this.syncDialog = DialogBuilder.createSyncDialog(this, this);
        }
        this.syncDialog.show();
    }

    public void showTermsDialog() {
        if (this.termsDialog == null) {
            createTermsDialog();
        }
        this.termsDialog.show();
    }

    public void showMessage(int id) {
        if (this.messageDialog == null) {
            this.messageDialog = new MessageDialog(this);
        }
        this.messageDialog.show(getString(R.string.signup_popup_error_title), getString(id));
    }

    public void showMessageNoContent(int id) {
        if (this.msgNoTitleDialog == null) {
            this.msgNoTitleDialog = new MsgNoTitleDialog(this);
        }
        this.msgNoTitleDialog.show(getString(id));
    }

    private void syncData() {
        this.loadingBar.show();
        this.handler.postDelayed(this.cancel, 45000L);
        MyAsync.start(new MyAsync.MyTask() { // from class: com.vandenheste.klikr.view.SettingActivity.4
            @Override // com.vandenheste.klikr.utils.thread.MyAsync.MyTask
            public void background() {
                SettingActivity.this.getInfoTask.start();
            }

            @Override // com.vandenheste.klikr.utils.thread.MyAsync.MyTask
            public void mainThread() {
                SettingActivity.this.loadingBar.close();
                SettingActivity.this.showMessageNoContent(R.string.sync_complete);
            }
        });
    }

    @Override // com.vandenheste.klikr.view.BaseActivity, android.support.v7.app.AppCompatActivity, android.support.v4.app.FragmentActivity, android.support.v4.app.BaseFragmentActivityDonut, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ButterKnife.inject(this);
    }
}
