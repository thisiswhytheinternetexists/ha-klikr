package com.vandenheste.klikr.presenter;

import android.content.Intent;
import android.os.Build;
import android.text.TextUtils;
import com.parse.ParseException;
import com.parse.ParseUser;
import com.parse.SignUpCallback;
import com.vandenheste.klikr.R;
import com.vandenheste.klikr.event.LoginEvent;
import com.vandenheste.klikr.iview.ISignUpView;
import com.vandenheste.klikr.utils.MyStrUtils;
import com.vandenheste.klikr.utils.NetworkUtils;
import com.vandenheste.klikr.utils.PreferenceUtils;
import com.vandenheste.klikr.view.HomeActivity;
import com.vandenheste.klikr.view.SignUpActivity;
import com.vandenheste.klikr.view.dialog.LoadingBar;
import de.greenrobot.event.EventBus;
import java.util.Locale;

/* JADX INFO: loaded from: classes.dex */
public class SignUpPresenter {
    private SignUpActivity context;
    private ISignUpView iview;
    private LoadingBar loadingBar;

    public SignUpPresenter(ISignUpView iview, SignUpActivity context) {
        this.context = context;
        this.iview = iview;
        this.loadingBar = new LoadingBar(context);
    }

    public void showTermsPage() {
        this.iview.createTermsDialog();
        this.iview.showTermsDialog();
    }

    public void signUp() {
        if (TextUtils.isEmpty(this.iview.getName())) {
            this.iview.showMessage(R.string.signup_popup_error_name, true);
            this.iview.showNameError();
            return;
        }
        if (TextUtils.isEmpty(this.iview.getEmail()) || !MyStrUtils.isEmail(this.iview.getEmail())) {
            this.iview.showMessage(R.string.signup_popup_error_email, true);
            this.iview.showEmailError();
            return;
        }
        if (TextUtils.isEmpty(this.iview.getPassword()) || this.iview.getPassword().length() < 6) {
            this.iview.showMessage(R.string.signup_popup_error_shortpassword, true);
            this.iview.clearPwd();
            this.iview.showPwdError();
            return;
        }
        if (!NetworkUtils.isNetworkConnected(this.context)) {
            this.iview.showMessage(R.string.signup_popup_error_internet, true);
            return;
        }
        ParseUser user = new ParseUser();
        user.setUsername(this.iview.getEmail());
        user.setPassword(this.iview.getPassword());
        user.setEmail(this.iview.getEmail());
        user.put("fullName", this.iview.getName());
        String countryName = PreferenceUtils.getCountryName(this.context);
        if (!TextUtils.isEmpty(countryName)) {
            user.put("country", countryName);
        } else {
            String displayCountry = Locale.getDefault().getDisplayCountry(Locale.ENGLISH);
            user.put("country", displayCountry);
        }
        user.put("os", Build.VERSION.RELEASE);
        user.put("model", Build.MODEL);
        this.loadingBar.show();
        user.signUpInBackground(new SignUpCallback() { // from class: com.vandenheste.klikr.presenter.SignUpPresenter.1
            @Override // com.parse.ParseCallback1
            public void done(ParseException e) {
                SignUpPresenter.this.loadingBar.close();
                if (e == null) {
                    PreferenceUtils.saveEmailAddr(SignUpPresenter.this.context, SignUpPresenter.this.iview.getEmail());
                    SignUpPresenter.this.saveFirstName(SignUpPresenter.this.iview.getName());
                    Intent intent = new Intent(SignUpPresenter.this.context, (Class<?>) HomeActivity.class);
                    SignUpPresenter.this.context.startActivity(intent);
                    PreferenceUtils.saveIsLogin(SignUpPresenter.this.context, true);
                    EventBus.getDefault().post(new LoginEvent(0));
                    return;
                }
                if (e.getCode() == 203 || e.getCode() == 202) {
                    SignUpPresenter.this.iview.showMessage(R.string.email_taken, true);
                    SignUpPresenter.this.iview.showEmailError();
                } else if (e.getCode() == 100) {
                    SignUpPresenter.this.iview.showMessage(R.string.signup_popup_error_internet, true);
                }
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void saveFirstName(String name) {
        String[] split = name.split(" ");
        if (split.length == 2) {
            PreferenceUtils.saveFirstName(this.context, split[0]);
        } else if (split.length == 1) {
            PreferenceUtils.saveFirstName(this.context, name);
        }
    }
}
