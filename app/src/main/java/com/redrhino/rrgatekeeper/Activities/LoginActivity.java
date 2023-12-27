package com.redrhino.rrgatekeeper.Activities;

import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.method.DigitsKeyListener;
import android.text.method.KeyListener;
import android.text.method.PasswordTransformationMethod;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;

import com.google.firebase.messaging.RemoteMessage;
import com.hbb20.CountryCodePicker;
import com.redrhino.rrgatekeeper.BaseActivity;
import com.redrhino.rrgatekeeper.ModelClasses.Requests.LoginRequest;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.LoginResponse;
import com.redrhino.rrgatekeeper.R;
import com.redrhino.rrgatekeeper.ServerResponses.LoginInteractor;
import com.redrhino.rrgatekeeper.Utils.Apputils;
import com.redrhino.rrgatekeeper.Utils.CustomEditText;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

public class LoginActivity extends BaseActivity implements LoginInteractor.LoginListener {

    String TAG = this.getClass().getSimpleName();

    @BindView(R.id.btn_login)
    Button btn_login;

    @BindView(R.id.tv_forgotpswrd)
    TextView tv_forgotpswrd;

    @BindView(R.id.et_idmob_login)
    CustomEditText et_idmob_login;

    @BindView(R.id.et_password_login)
    CustomEditText et_pswrd_login;

    Dialog forgetPasswordDialogue;

    @BindView(R.id.iv_visibilty)
    ImageButton iv_visibilty;


    LoginRequest loginRequest;
    LoginInteractor loginInteractor;
    boolean visibltytoggle = false;
    String isidormobile = "mobile number";
    KeyListener keyListener;
    @BindView(R.id.tv2_login)
    TextView tv2_login;


    @BindView(R.id.ccp_login)
    CountryCodePicker ccp_login;

    @BindView(R.id.view_login)
    View view_login;

    @BindView(R.id.tv_toggle_login)
    TextView tv_toggle_login;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login_);
        setReferences();
    }

    private void setReferences() {

        ButterKnife.bind(this);
        loginRequest = new LoginRequest();
        loginInteractor = new LoginInteractor(LoginActivity.this);
        loginInteractor.setListener(this);
        ccp_login.registerCarrierNumberEditText(et_idmob_login); // enable autoformating in xml for checking validation of full number

        ccp_login.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                hideKeypad(LoginActivity.this);
                et_idmob_login.clearFocus();
                et_pswrd_login.clearFocus();
            }
        });
        ccp_login.setDialogEventsListener(new CountryCodePicker.DialogEventsListener() {
            @Override
            public void onCcpDialogOpen(Dialog dialog) {
                hideKeypad(LoginActivity.this);
                et_idmob_login.clearFocus();
                et_pswrd_login.clearFocus();
                EditText et = dialog.findViewById(R.id.editText_search);
                et.requestFocus();
                et.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
                showKeypad(LoginActivity.this);
            }

            @Override
            public void onCcpDialogDismiss(DialogInterface dialogInterface) {
                //your code
            }

            @Override
            public void onCcpDialogCancel(DialogInterface dialogInterface) {
                //your code
            }
        });

        iv_visibilty.setVisibility(View.GONE);
        et_pswrd_login.setTransformationMethod(new PasswordTransformationMethod());
        et_pswrd_login.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

                String text = et_pswrd_login.getText().toString();
                if (text.length() > 0) {
                    iv_visibilty.setVisibility(View.VISIBLE);
                } else {
                    iv_visibilty.setVisibility(View.GONE);
                }

                if (text.startsWith(" ")) {
                    et_pswrd_login.setText(text.trim());
                }

                if (text.length() > 0 && text.endsWith(" ")) {
                    et_pswrd_login.setText(text.trim());
                    et_pswrd_login.setSelection(text.length() - 1);
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });


        et_idmob_login.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

                String text = et_idmob_login.getText().toString();
                if (text.startsWith(" ")) {
                    et_idmob_login.setText(text.trim());
                }
                if (text.length() > 0 && text.endsWith(" ")) {
                    et_idmob_login.setText(text.trim());
                    et_idmob_login.setSelection(text.length() - 1);
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });

        keyListener = et_idmob_login.getKeyListener();// save inputtype as text
        //et_emailmob_login.setFilters(new InputFilter[]{new InputFilter.LengthFilter(13)});
        et_idmob_login.setKeyListener(DigitsKeyListener.getInstance("0123456789- ")); // inputtype as digits


        ccp_login.setOnCountryChangeListener(new CountryCodePicker.OnCountryChangeListener() {
            @Override
            public void onCountrySelected() {
                et_idmob_login.requestFocus();
            }
        });

        et_idmob_login.setOnFocusChangeListener(new View.OnFocusChangeListener() {

            @Override
            public void onFocusChange(View v, boolean hasFocus) {

                if(et_idmob_login.hasFocus()){

                    //et1.setCursorVisible(true);
                    et_idmob_login.setActivated(true);
                    et_idmob_login.setPressed(true);

                }
            }
        });
    }

    @OnClick(R.id.tv_toggle_login)
    public void toggle_login() {

        String mobile_hardcode = "Mobile Number";
        String id_hardcode = "ID Number";

        if (isidormobile.equalsIgnoreCase("mobile number")) {

            et_idmob_login.setInputType(InputType.TYPE_CLASS_PHONE);
            tv2_login.setText(id_hardcode);
            et_idmob_login.setKeyListener(DigitsKeyListener.getInstance("0123456789"));//already saved inputtype as text
            isidormobile = "ID Number";
            ccp_login.setVisibility(View.GONE);
            view_login.setVisibility(View.GONE);
            tv_toggle_login.setText(getResources().getString(R.string.usemobile));
            et_idmob_login.setText("");
            et_pswrd_login.setText("");
            et_idmob_login.requestFocus();
            et_idmob_login.setFilters(new InputFilter[]{new InputFilter.LengthFilter(9)});

        } else {

            et_idmob_login.setInputType(InputType.TYPE_CLASS_PHONE);
            tv2_login.setText(mobile_hardcode);
            isidormobile = "mobile number";
            et_idmob_login.setKeyListener(DigitsKeyListener.getInstance("0123456789- "));// inputtype as digits
            ccp_login.setVisibility(View.VISIBLE);
            view_login.setVisibility(View.VISIBLE);
            et_idmob_login.setText("");
            et_pswrd_login.setText("");
            et_idmob_login.requestFocus();
            tv_toggle_login.setText(getResources().getString(R.string.useid));

        }

    }


    @OnClick(R.id.iv_visibilty)
    public void toggleVisibility() {

        String str_pswrd = et_pswrd_login.getText().toString();
        if (!str_pswrd.isEmpty()) {

            if (!visibltytoggle) {

                iv_visibilty.setImageResource(R.drawable.ic_visibility_off);
                et_pswrd_login.setTransformationMethod(null);
                et_pswrd_login.setSelection(str_pswrd.length());
                visibltytoggle = true;

            } else {

                iv_visibilty.setImageResource(R.drawable.ic_visibility);
                et_pswrd_login.setTransformationMethod(new PasswordTransformationMethod());
                et_pswrd_login.setSelection(str_pswrd.length());
                visibltytoggle = false;
            }
        }
    }

    @OnClick(R.id.btn_login)
    public void login() {

        hideKeypad(LoginActivity.this);
        String str_idormob = et_idmob_login.getText().toString();
        String str_passwrd = et_pswrd_login.getText().toString();

        if (TextUtils.isEmpty(str_idormob)) {
            if (isidormobile.equalsIgnoreCase("mobile number")) {
                Apputils.showToast(LoginActivity.this,getString(R.string.error_entermobile));
            }else{
                Apputils.showToast(LoginActivity.this,"Please enter ID Number");
            }

        } else if (str_idormob.length() > 0 && isidormobile.equals("ID Number")
                && !Apputils.isValidIdno(str_idormob)) {

            showToastMessage(getApplicationContext(), "Please enter valid ID Number");
            et_idmob_login.requestFocus();
            et_idmob_login.setSelection(str_idormob.length());

        }
        else if (str_idormob.length() > 0
                && isidormobile.equals("mobile number") && !ccp_login.isValidFullNumber()
        ) {

            showToastMessage(getApplicationContext(), "Please enter valid mobile number");
            et_idmob_login.requestFocus();
            et_idmob_login.setSelection(str_idormob.length());
        } else if (TextUtils.isEmpty(str_passwrd)) {

            Apputils.showToast(LoginActivity.this,getString(R.string.error_enterpassword));

        } else {

            et_idmob_login.clearFocus();
            et_pswrd_login.clearFocus();
            showProgress("Please wait...");
            loginRequest=new LoginRequest();

          //  Toast.makeText(LoginActivity.this,str_idormob,Toast.LENGTH_SHORT).show();

            if (isidormobile.equalsIgnoreCase("mobile number")) {

                if (str_idormob.contains(" ")) {
                    str_idormob = str_idormob.replace(" ", "");
                } else if (str_idormob.contains("-")) {
                    str_idormob = str_idormob.replace("-", "");
                }

                loginRequest.setMobile_code(ccp_login.getSelectedCountryCode());
                loginRequest.setMobile(str_idormob);
            }else{
                loginRequest.setSecure_id (str_idormob);
            }

            loginRequest.setPassword(str_passwrd);
            loginRequest.setDevice_id(userPrefs.getUserDeviceId());
            loginRequest.setDevice_token(userPrefs.getDeviceToken());

            Log.e("Device_token","Device_token"+userPrefs.getDeviceToken());

            loginInteractor.login(loginRequest);
        }


    }

    @OnClick(R.id.tv_forgotpswrd)
    public void showforgtpswrddialog() {

        forgetPasswordDialogue = Apputils.getInstance().displayDialog(LoginActivity.this, R.layout.forgtpswrd_dialog);
        CustomEditText et_idmob_FPdlg = forgetPasswordDialogue.findViewById(R.id.et_emailmob_FPdlg);
        ImageButton ib_close_FPdlg = forgetPasswordDialogue.findViewById(R.id.ib_close_FPdlg);
        Button btn_FPdlg = forgetPasswordDialogue.findViewById(R.id.btn_FPdlg);
       // et_idmob_FPdlg.setText("mastanraok.versatilemobitech@gmail.com");
        ib_close_FPdlg.setOnClickListener(view -> {

            forgetPasswordDialogue.dismiss();
        });
        et_idmob_FPdlg.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

                String text = et_idmob_FPdlg.getText().toString();
                if (text.startsWith(" ")) {
                    et_idmob_FPdlg.setText(text.trim());
                }
                if (text.length() > 0 && text.endsWith(" ")) {
                    et_idmob_FPdlg.setText(text.trim());
                    et_idmob_FPdlg.setSelection(text.length() - 1);
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });
        btn_FPdlg.setOnClickListener(view -> {

            hideKeypad(LoginActivity.this);
            String user_id = et_idmob_FPdlg.getText().toString();
            if (TextUtils.isEmpty(user_id)) {

                Apputils.showToast(LoginActivity.this,"Please enter Email ID");


            }
            else if (!Apputils.getInstance().isValidEmail(user_id)) {


                Apputils.showToast(LoginActivity.this,"Please enter valid Email ID");
            }
            else {


                showProgress("Please wait while validating.....");
                loginInteractor.forgotPassword(user_id,forgetPasswordDialogue);
            }
        });
    }


    public void showforgtpswrd_successdialog(String message) {

        Dialog dialog = Apputils.getInstance().displayDialog(LoginActivity.this, R.layout.checkemail_dialog);
        Button btn_FPdlg = dialog.findViewById(R.id.btn_checkmaildlg);
        TextView tv2_checkmaildlg = dialog.findViewById(R.id.tv2_checkmaildlg);
        tv2_checkmaildlg.setText("Password reset link will be sent");
        btn_FPdlg.setOnClickListener(view -> {

            dialog.dismiss();

        });
    }

    @Override
    public void onFailure() {

        hideProgress();
        showToastMessage(getApplicationContext(), "Something went wrong. Please try again.");
    }

    @Override
    public void onFailure(String message) {

        hideProgress();
        showToastMessage(getApplicationContext(), message);
    }

    @Override
    public void bindUserInfo(LoginResponse loginResponse) {

        hideProgress();
        userPrefs.setLoggedIn(true);
        userPrefs.setLoginResponse(loginResponse);

        Intent intent = new Intent(this, HomepageActivity.class);
        Bundle extras = getIntent().getExtras();
        if(extras !=null) {
            RemoteMessage value = (RemoteMessage) extras.getParcelable("remoteMessage");
            int notificationId = extras.getInt("notificationId",-1);
            if (value != null)
                intent.putExtra("remoteMessage", value);

                intent.putExtra("notificationId", value);
        }
        startActivity(intent);
        finish();
    }

    @Override
    public void onValidateEmail(String message) {
        hideProgress();
        showforgtpswrd_successdialog(message);
    }
}
