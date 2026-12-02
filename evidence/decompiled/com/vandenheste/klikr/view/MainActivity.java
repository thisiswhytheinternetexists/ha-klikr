package com.vandenheste.klikr.view;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentSender;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import com.etek.bluetoothlib.util.KLog;
import com.facebook.AccessToken;
import com.facebook.GraphRequest;
import com.facebook.GraphResponse;
import com.facebook.share.internal.ShareConstants;
import com.google.android.gms.auth.GoogleAuthException;
import com.google.android.gms.auth.GoogleAuthUtil;
import com.google.android.gms.auth.UserRecoverableAuthException;
import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.GooglePlayServicesUtil;
import com.google.android.gms.common.Scopes;
import com.google.android.gms.common.api.GoogleApiClient;
import com.google.android.gms.common.api.Scope;
import com.google.android.gms.plus.Plus;
import com.google.android.gms.plus.model.people.Person;
import com.parse.LogInCallback;
import com.parse.ParseException;
import com.parse.ParseFacebookUtils;
import com.parse.ParseObject;
import com.parse.ParseUser;
import com.parse.SaveCallback;
import com.parse.SignUpCallback;
import com.vandenheste.klikr.R;
import com.vandenheste.klikr.event.LoginEvent;
import com.vandenheste.klikr.iview.IMainView;
import com.vandenheste.klikr.presenter.MainPresenter;
import com.vandenheste.klikr.utils.BackgroundTools;
import com.vandenheste.klikr.utils.NetworkUtils;
import com.vandenheste.klikr.utils.PreferenceUtils;
import com.vandenheste.klikr.utils.constant.Constant;
import com.vandenheste.klikr.view.dialog.LoadingBar;
import com.vandenheste.klikr.view.dialog.MessageDialog;
import com.zhy.android.percent.support.PercentRelativeLayout;
import de.greenrobot.event.EventBus;
import java.io.IOException;
import java.util.Arrays;
import org.json.JSONException;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class MainActivity extends BaseActivity implements IMainView, GoogleApiClient.ConnectionCallbacks, GoogleApiClient.OnConnectionFailedListener {
    private AlertDialog alertDialog;
    private Button btn_signin;
    private Button btn_signup;
    private String email;
    private LinearLayout ll_facebook;
    private LinearLayout ll_google;
    private LoadingBar loadingBar;
    private GoogleApiClient mGoogleApiClient;
    private MessageDialog messageDialog;
    private MainPresenter presenter;
    private PercentRelativeLayout rl_container;
    private Dialog termsDialog;
    private TextView tv_logo;
    private TextView tv_terms;
    private final String TAG = "MainActivity";
    private final int RC_SIGN_IN = 9001;
    private final String KEY_IS_RESOLVING = "is_resolving";
    private final String KEY_SHOULD_RESOLVE = "should_resolve";
    private boolean mIsResolving = false;
    private boolean mShouldResolve = false;
    private final int GET_TOKEN = 666;
    private View.OnClickListener clickListener = new View.OnClickListener() { // from class: com.vandenheste.klikr.view.MainActivity.1
        @Override // android.view.View.OnClickListener
        public void onClick(View v) {
            switch (v.getId()) {
                case R.id.sign_in_button /* 2131624252 */:
                    MainActivity.this.mShouldResolve = true;
                    MainActivity.this.mGoogleApiClient.connect();
                    if (MainActivity.this.alertDialog != null) {
                        MainActivity.this.alertDialog.dismiss();
                    }
                    break;
            }
        }
    };
    private Handler handler = new Handler(new Handler.Callback() { // from class: com.vandenheste.klikr.view.MainActivity.5
        @Override // android.os.Handler.Callback
        public boolean handleMessage(Message msg) {
            if (MainActivity.this.mGoogleApiClient != null && Plus.PeopleApi != null) {
                Person currentPerson = Plus.PeopleApi.getCurrentPerson(MainActivity.this.mGoogleApiClient);
                if (currentPerson != null) {
                    final String email = Plus.AccountApi.getAccountName(MainActivity.this.mGoogleApiClient);
                    final String displayName = currentPerson.getDisplayName();
                    String id = currentPerson.getId();
                    KLog.d("email = " + email);
                    KLog.d("displayName = " + displayName);
                    KLog.d("id = " + id);
                    if (msg.obj != null) {
                        String userName = "googleplus" + id;
                        ParseUser user = new ParseUser();
                        user.setUsername(userName);
                        user.setPassword(id);
                        user.setEmail(email);
                        user.put("fullName", displayName);
                        user.signUpInBackground(new SignUpCallback() { // from class: com.vandenheste.klikr.view.MainActivity.5.1
                            @Override // com.parse.ParseCallback1
                            public void done(ParseException e) {
                                MainActivity.this.loadingBar.close();
                                if (e == null) {
                                    PreferenceUtils.saveEmailAddr(MainActivity.this, email);
                                    MainActivity.this.saveFirstName(displayName);
                                    Intent intent = new Intent(MainActivity.this, (Class<?>) HomeActivity.class);
                                    MainActivity.this.startActivity(intent);
                                    PreferenceUtils.saveIsLogin(MainActivity.this.getApplicationContext(), true);
                                    MainActivity.this.finish();
                                    EventBus.getDefault().post(new LoginEvent(0));
                                    return;
                                }
                                if (e.getCode() == 203 || e.getCode() == 202) {
                                    PreferenceUtils.saveEmailAddr(MainActivity.this, email);
                                    MainActivity.this.saveFirstName(displayName);
                                    Intent intent2 = new Intent(MainActivity.this, (Class<?>) HomeActivity.class);
                                    MainActivity.this.startActivity(intent2);
                                    PreferenceUtils.saveIsLogin(MainActivity.this.getApplicationContext(), true);
                                    MainActivity.this.finish();
                                    return;
                                }
                                if (e.getCode() == 100) {
                                    MainActivity.this.showHint(MainActivity.this.getString(R.string.email_signin_popup_error_internet));
                                }
                            }
                        });
                    }
                } else {
                    MainActivity.this.showHint(MainActivity.this.getString(R.string.email_signin_popup_error_internet));
                }
            }
            return false;
        }
    });

    @Override // com.vandenheste.klikr.view.BaseActivity, android.support.v7.app.AppCompatActivity, android.support.v4.app.FragmentActivity, android.support.v4.app.BaseFragmentActivityDonut, android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (savedInstanceState != null) {
            this.mIsResolving = savedInstanceState.getBoolean("is_resolving");
            this.mShouldResolve = savedInstanceState.getBoolean("should_resolve");
        }
        createGoogleApi();
    }

    private void createGoogleApi() {
        if (this.mGoogleApiClient == null) {
            this.mGoogleApiClient = new GoogleApiClient.Builder(this).addConnectionCallbacks(this).addOnConnectionFailedListener(this).addApi(Plus.API).addScope(new Scope(Scopes.PROFILE)).build();
        }
    }

    @Override // com.vandenheste.klikr.view.BaseActivity
    public void initView() {
        EventBus.getDefault().register(this);
        setContentView(R.layout.activity_main);
        this.rl_container = (PercentRelativeLayout) find(R.id.rl_container);
        this.tv_terms = (TextView) find(R.id.tv_terms);
        this.btn_signin = (Button) find(R.id.btn_signin);
        this.btn_signup = (Button) find(R.id.btn_signup);
        this.ll_facebook = (LinearLayout) find(R.id.ll_facebook);
        this.ll_google = (LinearLayout) find(R.id.ll_google);
        this.loadingBar = new LoadingBar(this);
        BackgroundTools.transDark(this.rl_container);
    }

    @Override // com.vandenheste.klikr.view.BaseActivity
    public void initListener() {
        this.btn_signin.setOnClickListener(this);
        this.btn_signup.setOnClickListener(this);
        this.tv_terms.setOnClickListener(this);
        this.ll_facebook.setOnClickListener(this);
        this.ll_google.setOnClickListener(this);
    }

    @Override // com.vandenheste.klikr.view.BaseActivity
    public void initAdapter() {
    }

    private void showGoogleDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View view = LayoutInflater.from(this).inflate(R.layout.google_plus, (ViewGroup) null);
        view.findViewById(R.id.sign_in_button).setOnClickListener(this.clickListener);
        builder.setView(view);
        this.alertDialog = builder.create();
        this.alertDialog.show();
    }

    public void showMessage(int id) {
        if (this.messageDialog == null) {
            this.messageDialog = new MessageDialog(this);
        }
        this.messageDialog.show(getString(R.string.signup_popup_error_title), getString(id));
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.ll_facebook /* 2131624120 */:
                if (!NetworkUtils.isNetworkConnected(this)) {
                    showMessage(R.string.email_signin_popup_error_internet);
                } else {
                    ParseFacebookUtils.logInWithReadPermissionsInBackground(this, Arrays.asList("email", "public_profile"), new LogInCallback() { // from class: com.vandenheste.klikr.view.MainActivity.2
                        @Override // com.parse.ParseCallback2
                        public void done(ParseUser user, ParseException e) {
                            if (user == null) {
                                MainActivity.this.loadingBar.close();
                                Log.d("MyApp", "Uh oh. The user cancelled the Facebook login.");
                                if (e != null && e.getCode() == 100) {
                                    MainActivity.this.showMessage(R.string.email_signin_popup_error_internet);
                                    return;
                                }
                                return;
                            }
                            if (user.isNew()) {
                                MainActivity.this.loadingBar.close();
                                Log.d("MyApp", "User signed up and logged in through Facebook!");
                                MainActivity.this.getFacebookInfo(user, true);
                            } else {
                                MainActivity.this.loadingBar.close();
                                MainActivity.this.getFacebookInfo(user, false);
                                Log.d("MyApp", "User logged in through Facebook!");
                            }
                        }
                    });
                }
                break;
            case R.id.ll_google /* 2131624122 */:
                if (!NetworkUtils.isNetworkConnected(this)) {
                    showMessage(R.string.email_signin_popup_error_internet);
                } else {
                    this.mShouldResolve = true;
                    this.mGoogleApiClient.connect();
                }
                break;
            case R.id.tv_terms /* 2131624126 */:
                Uri uri = Uri.parse(Constant.TERMS_URL);
                Intent intent = new Intent("android.intent.action.VIEW", uri);
                startActivity(intent);
                break;
            case R.id.btn_signup /* 2131624127 */:
                Intent intent2 = new Intent(this, (Class<?>) SignUpActivity.class);
                startActivity(intent2);
                break;
            case R.id.btn_signin /* 2131624128 */:
                Intent intent3 = new Intent(this, (Class<?>) SignInActivity.class);
                startActivity(intent3);
                break;
            case R.id.sign_in_button /* 2131624252 */:
                if (!NetworkUtils.isNetworkConnected(this)) {
                    showMessage(R.string.email_signin_popup_error_internet);
                } else {
                    this.mShouldResolve = true;
                    this.mGoogleApiClient.connect();
                }
                break;
        }
    }

    @Override // com.vandenheste.klikr.view.BaseActivity
    public void initPresenter() {
        this.presenter = new MainPresenter(this);
    }

    @Override // com.vandenheste.klikr.iview.IMainView
    public void createTermsDialog() {
        View v = View.inflate(this, R.layout.terms_of_use_page, null);
        TextView tv_close = (TextView) v.findViewById(R.id.tv_close);
        tv_close.setOnClickListener(new View.OnClickListener() { // from class: com.vandenheste.klikr.view.MainActivity.3
            @Override // android.view.View.OnClickListener
            public void onClick(View v2) {
                MainActivity.this.termsDialog.dismiss();
            }
        });
        this.termsDialog = new Dialog(this, R.style.loadingDialog);
        this.termsDialog.setContentView(v);
        WindowManager.LayoutParams params = this.termsDialog.getWindow().getAttributes();
        params.width = PreferenceUtils.getScreenWidth(this);
        params.height = -1;
        this.termsDialog.getWindow().setAttributes(params);
    }

    @Override // com.vandenheste.klikr.iview.IMainView
    public void showTermsDialog() {
        if (this.termsDialog == null) {
            createTermsDialog();
        }
        this.termsDialog.show();
    }

    @Override // com.vandenheste.klikr.view.BaseActivity
    public void initActionBar() {
    }

    public void onEventMainThread(LoginEvent event) {
        if (event.type == 0) {
            finish();
        }
    }

    @Override // android.support.v7.app.AppCompatActivity, android.support.v4.app.FragmentActivity, android.app.Activity
    protected void onDestroy() {
        EventBus.getDefault().unregister(this);
        super.onDestroy();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void getFacebookInfo(final ParseUser user, final boolean isNew) {
        GraphRequest request = GraphRequest.newMeRequest(AccessToken.getCurrentAccessToken(), new GraphRequest.GraphJSONObjectCallback() { // from class: com.vandenheste.klikr.view.MainActivity.4
            @Override // com.facebook.GraphRequest.GraphJSONObjectCallback
            public void onCompleted(JSONObject jsonObject, GraphResponse graphResponse) {
                try {
                    KLog.d("jsonObject = " + jsonObject.toString());
                    if (jsonObject.toString().contains("email")) {
                        MainActivity.this.email = jsonObject.getString("email");
                    } else {
                        MainActivity.this.email = jsonObject.getString(ShareConstants.WEB_DIALOG_PARAM_ID);
                    }
                    final String first_name = jsonObject.getString("first_name");
                    String last_name = jsonObject.getString("last_name");
                    KLog.d("MyApp", "email = " + MainActivity.this.email);
                    String name = first_name + " " + last_name;
                    user.put("fullName", name);
                    user.put("email", MainActivity.this.email);
                    KLog.d(first_name + "- " + last_name);
                    if (!isNew) {
                        PreferenceUtils.saveEmailAddr(MainActivity.this, MainActivity.this.email);
                        PreferenceUtils.saveFirstName(MainActivity.this, first_name);
                        MainActivity.this.logined();
                        return;
                    }
                    user.saveInBackground(new SaveCallback() { // from class: com.vandenheste.klikr.view.MainActivity.4.1
                        @Override // com.parse.ParseCallback1
                        public void done(ParseException e) {
                            if (e == null) {
                                if (!TextUtils.isEmpty(MainActivity.this.email)) {
                                    PreferenceUtils.saveEmailAddr(MainActivity.this, MainActivity.this.email);
                                }
                                PreferenceUtils.saveFirstName(MainActivity.this, first_name);
                                MainActivity.this.logined();
                            }
                        }
                    });
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        });
        Bundle parameters = new Bundle();
        parameters.putString(GraphRequest.FIELDS_PARAM, "email,first_name,last_name");
        request.setParameters(parameters);
        request.executeAsync();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void saveFirstName(String name) {
        String[] split = name.split(" ");
        if (split.length == 2) {
            PreferenceUtils.saveFirstName(this, split[0]);
        } else if (split.length == 1) {
            PreferenceUtils.saveFirstName(this, name);
        } else if (split.length > 0) {
            PreferenceUtils.saveFirstName(this, split[0]);
        }
    }

    @Override // android.support.v4.app.FragmentActivity, android.app.Activity
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        boolean b = ParseFacebookUtils.onActivityResult(requestCode, resultCode, data);
        Log.d("MyApp", "requestCode = " + requestCode);
        Log.d("MyApp", "resultCode = " + resultCode);
        if (requestCode == 166 && resultCode == -1 && b) {
            this.loadingBar.show();
        }
        Log.d("MainActivity", "onActivityResult:" + requestCode + ":" + resultCode + ":" + data);
        if (requestCode == 9001) {
            if (resultCode != -1) {
                this.mShouldResolve = false;
            }
            this.mIsResolving = false;
            this.mGoogleApiClient.connect();
        }
        if (requestCode == 666 && resultCode == -1) {
            Bundle extra = data.getExtras();
            String oneTimeToken = extra.getString("authtoken");
            KLog.d("oneTimeToken = " + oneTimeToken);
            Message msg = Message.obtain();
            msg.obj = oneTimeToken;
            this.handler.sendMessage(msg);
        }
    }

    public void showHint(String content) {
        Toast.makeText(this, content, 1).show();
    }

    private void googleSignUp(final String email, String displayName, String token) {
        ParseObject gameScore = new ParseObject("GooglePlus");
        gameScore.put("email", email);
        gameScore.put("fullName", displayName);
        gameScore.put("token", token);
        gameScore.saveInBackground(new SaveCallback() { // from class: com.vandenheste.klikr.view.MainActivity.6
            @Override // com.parse.ParseCallback1
            public void done(ParseException e) {
                MainActivity.this.loadingBar.close();
                if (e == null) {
                    PreferenceUtils.saveEmailAddr(MainActivity.this, email);
                    MainActivity.this.logined();
                } else {
                    KLog.d("code = " + e.getCode() + ", msg = " + e.getMessage());
                    switch (e.getCode()) {
                        case 100:
                            MainActivity.this.showHint(MainActivity.this.getString(R.string.email_signin_popup_error_internet));
                            break;
                    }
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void logined() {
        Intent intent = new Intent(this, (Class<?>) HomeActivity.class);
        startActivity(intent);
        finish();
    }

    @Override // com.google.android.gms.common.api.GoogleApiClient.ConnectionCallbacks
    public void onConnected(Bundle bundle) {
        Log.d("MainActivity", "onConnected:" + bundle);
        this.loadingBar.show();
        new Thread(new Runnable() { // from class: com.vandenheste.klikr.view.MainActivity.7
            @Override // java.lang.Runnable
            public void run() {
                String accountname = Plus.AccountApi.getAccountName(MainActivity.this.mGoogleApiClient);
                String accessToken = null;
                try {
                    accessToken = GoogleAuthUtil.getToken(MainActivity.this, accountname, "oauth2:https://www.googleapis.com/auth/plus.login https://www.googleapis.com/auth/plus.profile.emails.read");
                    Message msg = Message.obtain();
                    msg.obj = accessToken;
                    MainActivity.this.handler.sendMessage(msg);
                } catch (UserRecoverableAuthException userAuthEx) {
                    MainActivity.this.startActivityForResult(userAuthEx.getIntent(), 666);
                } catch (GoogleAuthException e) {
                    e.printStackTrace();
                } catch (IOException e2) {
                    e2.printStackTrace();
                }
                KLog.d("accessToken = " + accessToken);
            }
        }).start();
    }

    @Override // com.google.android.gms.common.api.GoogleApiClient.ConnectionCallbacks
    public void onConnectionSuspended(int i) {
        Log.w("MainActivity", "onConnectionSuspended:" + i);
        this.loadingBar.close();
    }

    @Override // com.google.android.gms.common.api.GoogleApiClient.OnConnectionFailedListener
    public void onConnectionFailed(ConnectionResult connectionResult) {
        Log.d("MainActivity", "onConnectionFailed:" + connectionResult);
        this.loadingBar.close();
        if (!this.mIsResolving && this.mShouldResolve) {
            if (connectionResult.hasResolution()) {
                try {
                    connectionResult.startResolutionForResult(this, 9001);
                    this.mIsResolving = true;
                    return;
                } catch (IntentSender.SendIntentException e) {
                    Log.e("MainActivity", "Could not resolve ConnectionResult.", e);
                    this.mIsResolving = false;
                    this.mGoogleApiClient.connect();
                    return;
                }
            }
            showErrorDialog(connectionResult);
        }
    }

    private void showErrorDialog(ConnectionResult connectionResult) {
        int errorCode = connectionResult.getErrorCode();
        if (GooglePlayServicesUtil.isUserRecoverableError(errorCode)) {
            GooglePlayServicesUtil.getErrorDialog(errorCode, this, 9001, new DialogInterface.OnCancelListener() { // from class: com.vandenheste.klikr.view.MainActivity.8
                @Override // android.content.DialogInterface.OnCancelListener
                public void onCancel(DialogInterface dialog) {
                    MainActivity.this.mShouldResolve = false;
                }
            }).show();
            return;
        }
        String errorString = "Google Play Services Error: " + errorCode;
        Toast.makeText(this, errorString, 0).show();
        this.mShouldResolve = false;
    }

    @Override // android.support.v4.app.FragmentActivity, android.app.Activity
    protected void onStart() {
        super.onStart();
    }

    @Override // android.support.v7.app.AppCompatActivity, android.support.v4.app.FragmentActivity, android.app.Activity
    protected void onStop() {
        super.onStop();
        if (this.mGoogleApiClient != null) {
            this.mGoogleApiClient.disconnect();
        }
    }

    @Override // android.support.v4.app.FragmentActivity, android.app.Activity
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean("is_resolving", this.mIsResolving);
        outState.putBoolean("should_resolve", this.mIsResolving);
    }
}
