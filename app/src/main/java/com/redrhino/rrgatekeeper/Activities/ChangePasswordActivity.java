package com.redrhino.rrgatekeeper.Activities;


import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Dialog;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Matrix;
import android.graphics.drawable.Drawable;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.provider.Settings;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.method.PasswordTransformationMethod;
import android.util.Log;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import com.google.firebase.messaging.RemoteMessage;
import com.redrhino.rrgatekeeper.BaseActivity;
import com.redrhino.rrgatekeeper.R;
import com.redrhino.rrgatekeeper.ServerResponses.UpdatePasswordInteractor;
import com.redrhino.rrgatekeeper.Services.FloatingService;
import com.redrhino.rrgatekeeper.Utils.Apputils;
import com.redrhino.rrgatekeeper.Utils.Constants;
import com.redrhino.rrgatekeeper.Utils.CustomEditText;
import com.redrhino.rrgatekeeper.Utils.SharedPrefrenceData;
import com.redrhino.rrgatekeeper.WebUtils.ApiService;
import com.redrhino.rrgatekeeper.WebUtils.Apiclient;
import com.redrhino.rrgatekeeper.WebUtils.CallbackWithRetry;

import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.mime.HttpMultipartMode;
import org.apache.http.entity.mime.MultipartEntityBuilder;
import org.apache.http.entity.mime.content.FileBody;
import org.apache.http.entity.mime.content.StringBody;

import org.apache.http.impl.client.DefaultHttpClient;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.core.graphics.drawable.RoundedBitmapDrawable;
import androidx.core.graphics.drawable.RoundedBitmapDrawableFactory;
import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Response;

public class ChangePasswordActivity extends BaseActivity implements UpdatePasswordInteractor.UpdatePasswordListener {

    @BindView(R.id.ib_close_toolbar2)
    ImageButton ib_close_toolbar2;


    @BindView(R.id.ib_back_toolbar2)
    ImageButton ib_back_toolbar2;

    @BindView(R.id.tv_title_toolbar2)
    TextView tv_title_toolbar2;

    @BindView(R.id.et_curent_changepswrd)
    CustomEditText et_curent_changepswrd;

    @BindView(R.id.et_new_changepswrd)
    CustomEditText et_new_changepswrd;

    @BindView(R.id.et_confirm_changepswrd)
    CustomEditText et_confirm_changepswrd;


    @BindView(R.id.iv_visibilty2)
    ImageButton iv_visibilty2;

    @BindView(R.id.iv_visibilty)
    ImageButton iv_visibilty;


    UpdatePasswordInteractor updatePasswordInteractor;
    private boolean visibltytoggle = false;
    private boolean visibltytoggle1 = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change_password);
        setReferences();
    }

    private void setReferences() {

        ButterKnife.bind(this);
        ib_close_toolbar2.setVisibility(View.GONE);
        ib_back_toolbar2.setVisibility(View.VISIBLE);
        tv_title_toolbar2.setText(getString(R.string.changepswrd));
        updatePasswordInteractor = new UpdatePasswordInteractor(this);
        updatePasswordInteractor.setListener(this);

        bottomSheetDialog = new BottomSheetDialog(ChangePasswordActivity.this);
        bottomSheetDialog.setContentView(R.layout.bottomsheetlyt);
        TextView tv_cam = bottomSheetDialog.findViewById(R.id.textView1);
        TextView tv_gallry = bottomSheetDialog.findViewById(R.id.textView2);
        tv_gallry.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                if (bottomSheetDialog != null) {

                    bottomSheetDialog.dismiss();
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {

                    checkpermission();

                } else {

                    opengallery();
                }
            }
        });

        tv_cam.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                if (bottomSheetDialog != null) {

                    bottomSheetDialog.dismiss();
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {

                    checkCamerapermission();

                } else {

                    openCam();
                }
            }
        });
        iv_visibilty.setVisibility(View.GONE);
        et_new_changepswrd.setTransformationMethod(new PasswordTransformationMethod());
        et_new_changepswrd.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

                String text = et_new_changepswrd.getText().toString();
                if (text.length() > 0) {
                    iv_visibilty.setVisibility(View.VISIBLE);
                } else {
                    iv_visibilty.setVisibility(View.GONE);
                }

                if (text.startsWith(" ")) {
                    et_new_changepswrd.setText(text.trim());
                }

                if (text.length() > 0 && text.endsWith(" ")) {
                    et_new_changepswrd.setText(text.trim());
                    et_new_changepswrd.setSelection(text.length() - 1);
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });

        et_curent_changepswrd.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

                String text = et_curent_changepswrd.getText().toString();
                if (text.startsWith(" ")) {
                    et_curent_changepswrd.setText(text.trim());
                }

                if (text.length() > 0 && text.endsWith(" ")) {
                    et_curent_changepswrd.setText(text.trim());
                    et_curent_changepswrd.setSelection(text.length() - 1);
                }

                if (text.length() > 0) {
                    iv_visibilty2.setVisibility(View.VISIBLE);
                } else {
                    iv_visibilty2.setVisibility(View.GONE);
                }

            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });
        et_confirm_changepswrd.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

                String text = et_confirm_changepswrd.getText().toString();
                if (text.startsWith(" ")) {
                    et_confirm_changepswrd.setText(text.trim());
                }

                if (text.length() > 0 && text.endsWith(" ")) {
                    et_confirm_changepswrd.setText(text.trim());
                    et_confirm_changepswrd.setSelection(text.length() - 1);
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });
    }

    @OnClick(R.id.ib_back_toolbar2)
    public void nav_back() {

        finish();
    }

    @OnClick(R.id.btn_submit_changepswrd)
    public void sumbitdata() {

        String current_pswrd = et_curent_changepswrd.getText().toString();
        String new_pswrd = et_new_changepswrd.getText().toString();
        String confirm_pswrd = et_confirm_changepswrd.getText().toString();
        if (TextUtils.isEmpty(current_pswrd)) {

            showToastMessage(this, getString(R.string.enter_currentpassword));
            et_curent_changepswrd.requestFocus();

        } else if (TextUtils.isEmpty(new_pswrd)) {

            showToastMessage(this, getString(R.string.enter_newpassword));
            et_new_changepswrd.requestFocus();


        } else if (!Apputils.getInstance().checkPassword(new_pswrd)) {

            showToastMessage(this, getString(R.string.enter_8digitpassword));
            et_new_changepswrd.requestFocus();
            et_new_changepswrd.setSelection(new_pswrd.length());


        } else if (TextUtils.isEmpty(confirm_pswrd)) {

            showToastMessage(this, getString(R.string.enter_cpassword));
            et_confirm_changepswrd.requestFocus();

        } else if (!new_pswrd.matches(confirm_pswrd)) {

            showToastMessage(this, "Confirm Password is not matched");
            et_confirm_changepswrd.requestFocus();
            et_confirm_changepswrd.setSelection(confirm_pswrd.length());

        } else {

            et_new_changepswrd.setText("");
            et_curent_changepswrd.setText("");
            et_confirm_changepswrd.setText("");
            et_new_changepswrd.clearFocus();
            et_curent_changepswrd.clearFocus();
            et_confirm_changepswrd.clearFocus();
            showProgress("Please wait.....");
            if(getIntent().getExtras().getString("from").equals("firsttimelogin")){

                updatePasswordInteractor.updatePassword(getIntent().getExtras().getString("from"),
                        getIntent().getExtras().getString("security_personid"),
                        current_pswrd,
                        confirm_pswrd,
                        this, getIntent().getExtras().getString("authtoken"));
            }else {
                updatePasswordInteractor.updatePassword(getIntent().getExtras().getString("from"),
                        userPrefs.getLoginResponse().getData().getSecurity_person_id(),
                        current_pswrd,
                        confirm_pswrd,
                        this, userPrefs.getLoginResponse().getAuth_token());
            }
        }

    }

    @OnClick(R.id.iv_visibilty)
    public void toggleVisibility() {

        String str_pswrd = et_new_changepswrd.getText().toString();
        if (!str_pswrd.isEmpty()) {

            if (!visibltytoggle) {

                iv_visibilty.setImageResource(R.drawable.ic_visibility_off);
                et_new_changepswrd.setTransformationMethod(null);
                et_new_changepswrd.setSelection(str_pswrd.length());
                visibltytoggle = true;

            } else {

                iv_visibilty.setImageResource(R.drawable.ic_visibility);
                et_new_changepswrd.setTransformationMethod(new PasswordTransformationMethod());
                et_new_changepswrd.setSelection(str_pswrd.length());
                visibltytoggle = false;
            }
        }
    }

    @OnClick(R.id.iv_visibilty2)
    public void toggleVisibility2() {

        String str_pswrd = et_curent_changepswrd.getText().toString();
        if (!str_pswrd.isEmpty()) {

            if (!visibltytoggle1) {

                iv_visibilty2.setImageResource(R.drawable.ic_visibility_off);
                et_curent_changepswrd.setTransformationMethod(null);
                et_curent_changepswrd.setSelection(str_pswrd.length());
                visibltytoggle1 = true;

            } else {

                iv_visibilty2.setImageResource(R.drawable.ic_visibility);
                et_curent_changepswrd.setTransformationMethod(new PasswordTransformationMethod());
                et_curent_changepswrd.setSelection(str_pswrd.length());
                visibltytoggle1 = false;
            }
        }
    }

    @Override
    public void onFailure() {

        hideProgress();
        showToastMessage(this, "Something went wrong. Please try again.");
    }

    @Override
    public void onFailure(String message) {

        hideProgress();
        showToastMessage(this, message);
    }

    @Override
    public void updatePassword(String from,String message) {

        hideProgress();
        showToastMessage(this, message);
        finish();
    }

    private boolean receiversRegistered;
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (receiversRegistered) {
            try {
                    unregisterReceiver(mFroregroundNotification);
                }catch (Exception e){}
        }
    }
    @Override
    protected void onRestart() {
        registerReceivers();
        super.onRestart();
    }
    @Override
    protected void onResume() {
        super.onResume();
        registerReceivers();
    }
    @Override
    protected void onStop() {
        super.onStop();
        if (receiversRegistered) {
            try {
                    unregisterReceiver(mFroregroundNotification);
                }catch (Exception e){}
            receiversRegistered = false;
        }
    }
    public void registerReceivers() {
        // Only register if not already registered
        if (!receiversRegistered) {
            registerReceiver(mFroregroundNotification, new IntentFilter(Constants.FOREGROUND_NOTIFICATION));
            receiversRegistered = true;
        }
    }

    private BroadcastReceiver mFroregroundNotification = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            try {
                if (intent != null) {
                    String action = intent.getAction();
                    Bundle extras = intent.getExtras();
                    RemoteMessage remoteMessage = (RemoteMessage) extras.getParcelable("remoteMessage");
                    int notificationId =   extras.getInt("notificationId",-1);
                    if (action.equalsIgnoreCase(Constants.FOREGROUND_NOTIFICATION)) {

                        if (SharedPrefrenceData.getStringPreference(ChangePasswordActivity.this, "GOTNOTIFICATION") != null &&
                                SharedPrefrenceData.getStringPreference(ChangePasswordActivity.this, "GOTNOTIFICATION").equalsIgnoreCase("YES")) {

                            String notitype = remoteMessage.getData().get("type");
                            if (notitype.equalsIgnoreCase("unplanned_guest_authentication")
                                    || notitype.equalsIgnoreCase("planned_guest_authentication")) {
                                SharedPrefrenceData.setStringPreference(ChangePasswordActivity.this, "GOTNOTIFICATION", "NO","ChangePasswordActivity");
                                if (intent.getExtras().getString("action").equalsIgnoreCase("Accepted")) {
                                    seekAcceptedDialoge(true,remoteMessage, notificationId);
                                } else if (intent.getExtras().getString("action").equalsIgnoreCase("Rejected")) {
                                    seekRejectedDialoge(true,remoteMessage, notificationId);
                                }
                            } else if (notitype.equalsIgnoreCase("child_authentication")
                                    || notitype.equalsIgnoreCase("child_safety")) {
                                SharedPrefrenceData.setStringPreference(ChangePasswordActivity.this, "GOTNOTIFICATION", "NO","ChangePasswordActivity");
                                if (remoteMessage.getData().get("action").equalsIgnoreCase("Accepted")) {
                                    seekChildAcceptedDialoge(true,remoteMessage, notificationId);
                                } else if (remoteMessage.getData().get("action").equalsIgnoreCase("Rejected")) {
                                    seekChildRejectedDialoge(true,remoteMessage, notificationId);
                                }
                            } else if (notitype.equalsIgnoreCase("sos")) {
                                if (Build.VERSION.SDK_INT >= 23) {
                                if (!Settings.canDrawOverlays(ChangePasswordActivity.this)) {
                                    Handler handler = new Handler(Looper.getMainLooper());
                                    handler.post(new Runnable() {
                                        public void run() {
                                            Toast.makeText(getApplicationContext(), "Permission Denied to show alert", Toast.LENGTH_SHORT).show();
                                        }
                                    });
                                } else {
                                    Intent i = new Intent(getApplicationContext(), FloatingService.class);
                                    i.putExtra("remoteMessage", remoteMessage);
                                    i.putExtra("notificationId", notificationId);
                                    SharedPrefrenceData.setStringPreference(getApplicationContext(), "GOTNOTIFICATION", "NO", "Firemessage");
                                    startService(i);
                                } } else {
                                    Intent i = new Intent(getApplicationContext(), FloatingService.class);
                                    i.putExtra("remoteMessage", remoteMessage);
                                    i.putExtra("notificationId", notificationId);
                                    SharedPrefrenceData.setStringPreference(getApplicationContext(), "GOTNOTIFICATION", "NO", "Firemessage");
                                    startService(i);
                                }


                            } else if (notitype.equalsIgnoreCase("sos_response")) {
                                SharedPrefrenceData.setStringPreference(ChangePasswordActivity.this, "GOTNOTIFICATION", "NO","ChangePasswordActivity");
                            } else if (notitype.equalsIgnoreCase("material_out")) {
                                SharedPrefrenceData.setStringPreference(ChangePasswordActivity.this, "GOTNOTIFICATION", "NO","ChangePasswordActivity");
                                Intent intent11 = new Intent("material_out_refresh");
                                sendBroadcast(intent11);
                            }

                        }


                    }}
            } catch(Exception e){
                e.printStackTrace();
            }
        }
    };


    @Override
    protected void onPause() {
        super.onPause();
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                if (receiversRegistered) {
                    try {
                    unregisterReceiver(mFroregroundNotification);
                }catch (Exception e){}
                    receiversRegistered = false;
                }
            }}, 1000);
    }
    String visitor_id,visitor_type,body, resident_name,child_name,guest_name, guest_mobile, property_number, block_name;

    BottomSheetDialog bottomSheetDialog;
    String select_imgpath = "";
    File tempPhoto;
    private Uri photoURI;
    Bitmap bitmap;

    public static final int PERMISSIONS_REQ_WRITE__STORAGE = 445;
    public static final int REQ_GALLERY = 446;

    public static final int PERMISSIONS_REQ_CAMERA = 447;
    public static final int REQ_CAMERA = 448;
    private FrameLayout framePhoto;
    private ImageView imgPhoto;
    private File imageFile;
    TextView authorized_person;
    Button btn_accept, btn_reject;
    String reason;
    TextView name, tv3_checkmaildlg,mobile, address;
    ImageView rejected_img;




    private void seekAcceptedDialoge(Boolean isDirect,RemoteMessage remoteMessage,int notificationId ) {

        Dialog dialog = Apputils.getInstance().displayDialog(ChangePasswordActivity.this, R.layout.seek_authorization_confirm_dialog);

        visitor_id = remoteMessage.getData().get("visitor_id");
        visitor_type = remoteMessage.getData().get("visitor_type");
        body = remoteMessage.getData().get("body");
        child_name = remoteMessage.getData().get("child_name");
        guest_name = remoteMessage.getData().get("guest_name");
        resident_name = remoteMessage.getData().get("resident_name");
        guest_mobile = remoteMessage.getData().get("guest_mobile");
        property_number = remoteMessage.getData().get("property_number");
        block_name = remoteMessage.getData().get("block_name");
        dialog.setCancelable(false);


        authorized_person = dialog.findViewById(R.id.tv1_action);

        tv3_checkmaildlg = dialog.findViewById(R.id.tv3_checkmaildlg);
        name = dialog.findViewById(R.id.tv2_name);
        mobile = dialog.findViewById(R.id.tv4_mobile);
        address = dialog.findViewById(R.id.tv_message);
        btn_accept = dialog.findViewById(R.id.btn_checkmaildlg);
        name.setVisibility(View.VISIBLE);
        mobile.setVisibility(View.VISIBLE);



        authorized_person.setText(" Visit request accepted by ");
        name.setText(resident_name);
        mobile.setText(guest_name);
        address.setText(guest_mobile);
        if (block_name != null && !block_name.equals("null") && !block_name.equals(""))
            tv3_checkmaildlg.setText(String.format("%s, %s", property_number, block_name));
        else
            tv3_checkmaildlg.setText(String.format("%s", property_number));


        btn_accept.setText("Ok");

        btn_accept.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(notificationId!=-1)
                    cancelNotification(notificationId);
                dialog.dismiss();
            }
        });
        if (visitor_type != null)
            if(!Apputils.issecondarysecuritylocation(ChangePasswordActivity.this))
            if (visitor_type.equals("planned")) {
                CustomEditText et_vehicleno_guestvstr = dialog.findViewById(R.id.et_vehicleno_guestvstr);
                CustomEditText et_temp_guestvstr = dialog.findViewById(R.id.et_temp_guestvstr);
                CustomEditText et_visual_guestvstr = dialog.findViewById(R.id.et_visual_guestvstr);
                et_vehicleno_guestvstr.setFilters(new InputFilter[]{new InputFilter.AllCaps()});
                ConstraintLayout secondlayout = dialog.findViewById(R.id.secondlayout);
                ConstraintLayout firstlayout = dialog.findViewById(R.id.firstlayout);
                framePhoto = dialog.findViewById(R.id.frame_photo);
                imgPhoto = dialog.findViewById(R.id.img_photo);
                ImageView imgClose = dialog.findViewById(R.id.img_close);
                Button btn_FPdlg1 = dialog.findViewById(R.id.btn_checkmaildlg1);
                ConstraintLayout constUploadphoto = dialog.findViewById(R.id.const_uploadphoto);
                imgClose.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        framePhoto.setVisibility(View.GONE);
                        imgPhoto.setImageBitmap(null);
                    }
                });

                constUploadphoto.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {

                        bottomSheetDialog.show();

                    }
                });

                btn_accept.setText("PROCEED");
                btn_accept.setOnClickListener(view -> {
                    firstlayout.setVisibility(View.GONE);
                    secondlayout.setVisibility(View.VISIBLE);
                });
                btn_FPdlg1.setOnClickListener(view -> {

                    String vehicle_no = et_vehicleno_guestvstr.getText().toString();
                    String visual = et_visual_guestvstr.getText().toString();
                    String temp = et_temp_guestvstr.getText().toString();
                    if (framePhoto.getVisibility() == View.VISIBLE) {


                        if (!TextUtils.isEmpty(vehicle_no) && vehicle_no.length() > 0 && !Apputils.getInstance().checkVehicleRegno(vehicle_no)) {
                            et_vehicleno_guestvstr.setSelection(et_vehicleno_guestvstr.getText().length());
                            showToastMessage(ChangePasswordActivity.this, "Please enter valid vehicle number");
                        } else {

                            dialog.dismiss();
                            showProgress("Please wait....");
                            new ChangePasswordActivity.SubmitVisitorDetailsRequest(notificationId,visitor_id
                                    , vehicle_no
                                    ,  userPrefs.getLoginResponse().getData().getSecurity_person_id()
                            ,temp
                            ,visual).execute();

                        }
                    } else {
                        Toast.makeText(ChangePasswordActivity.this, "Please Upload Picture", Toast.LENGTH_SHORT).show();
                    }
                });


            }


    }
    private void seekChildAcceptedDialoge(Boolean isDirect,RemoteMessage remoteMessage,int notificationId ) {

        Dialog dialog = Apputils.getInstance().displayDialog(ChangePasswordActivity.this, R.layout.seek_authorization_confirm_dialog);

        visitor_id = remoteMessage.getData().get("visitor_id");
        visitor_type = remoteMessage.getData().get("visitor_type");
        body = remoteMessage.getData().get("body");
        child_name = remoteMessage.getData().get("child_name");
        guest_name = remoteMessage.getData().get("guest_name");
        resident_name = remoteMessage.getData().get("resident_name");
        guest_mobile = remoteMessage.getData().get("guest_mobile");
        property_number = remoteMessage.getData().get("property_number");
        block_name = remoteMessage.getData().get("block_name");
        dialog.setCancelable(false);


        authorized_person = dialog.findViewById(R.id.tv1_action);

        tv3_checkmaildlg = dialog.findViewById(R.id.tv3_checkmaildlg);
        name = dialog.findViewById(R.id.tv2_name);
        mobile = dialog.findViewById(R.id.tv4_mobile);
        address = dialog.findViewById(R.id.tv_message);
        btn_accept = dialog.findViewById(R.id.btn_checkmaildlg);
        name.setVisibility(View.VISIBLE);
        mobile.setVisibility(View.VISIBLE);

        authorized_person.setText(" Child exit approved by ");
        name.setText(resident_name);

            if (block_name != null && !block_name.equals("null") && !block_name.equals(""))
                tv3_checkmaildlg.setText(String.format("%s, %s", property_number, block_name));
            else
                tv3_checkmaildlg.setText(String.format("%s", property_number));

        mobile.setText(String.format("Child name : %s", child_name));

        address.setVisibility(View.GONE);


        btn_accept.setText("Ok");

        btn_accept.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(notificationId!=-1)
                    cancelNotification(notificationId);
                dialog.dismiss();
            }
        });


    }
    private void seekRejectedDialoge(Boolean isDirect1,RemoteMessage remoteMessage,int noti) {
        Dialog dialog = Apputils.getInstance().displayDialog(ChangePasswordActivity.this, R.layout.seek_authorization_confirm_dialog);

        body = remoteMessage.getData().get("body");
        reason = remoteMessage.getData().get("reason");
        guest_name = remoteMessage.getData().get("guest_name");
        block_name = remoteMessage.getData().get("block_name");
        property_number = remoteMessage.getData().get("property_number");
        resident_name = remoteMessage.getData().get("resident_name");
        child_name = remoteMessage.getData().get("child_name");

        authorized_person = dialog.findViewById(R.id.tv1_action);
//        authorized_person.setText(body);
        name = dialog.findViewById(R.id.tv2_name);
        tv3_checkmaildlg = dialog.findViewById(R.id.tv3_checkmaildlg);
        mobile = dialog.findViewById(R.id.tv4_mobile);
        address = dialog.findViewById(R.id.tv_message);
        rejected_img = dialog.findViewById(R.id.iv_checkmaildlg);
        btn_reject = dialog.findViewById(R.id.btn_checkmaildlg);
        btn_reject.setText("Close");
        rejected_img.setImageResource(R.drawable.ic_passcode_rejected);




        authorized_person.setText("Visit request declined by ");
        name.setVisibility(View.VISIBLE);
        tv3_checkmaildlg.setVisibility(View.VISIBLE);

        name.setText(resident_name);
        tv3_checkmaildlg.setText(reason);


        mobile.setVisibility(View.GONE);
        address.setVisibility(View.GONE);
        btn_reject.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if(noti!=-1)
                    cancelNotification(noti);
                dialog.dismiss();
            }
        });


    }
    private void seekChildRejectedDialoge(Boolean isDirect1,RemoteMessage remoteMessage,int noti) {
        Dialog dialog = Apputils.getInstance().displayDialog(ChangePasswordActivity.this, R.layout.seek_authorization_confirm_dialog);

        body = remoteMessage.getData().get("body");
        reason = remoteMessage.getData().get("reason");
        guest_name = remoteMessage.getData().get("guest_name");
        block_name = remoteMessage.getData().get("block_name");
        property_number = remoteMessage.getData().get("property_number");
        resident_name = remoteMessage.getData().get("resident_name");
        child_name = remoteMessage.getData().get("child_name");

        authorized_person = dialog.findViewById(R.id.tv1_action);
//        authorized_person.setText(body);
        name = dialog.findViewById(R.id.tv2_name);
        tv3_checkmaildlg = dialog.findViewById(R.id.tv3_checkmaildlg);
        mobile = dialog.findViewById(R.id.tv4_mobile);
        address = dialog.findViewById(R.id.tv_message);
        rejected_img = dialog.findViewById(R.id.iv_checkmaildlg);
        btn_reject = dialog.findViewById(R.id.btn_checkmaildlg);
        btn_reject.setText("Close");
        rejected_img.setImageResource(R.drawable.ic_passcode_rejected);

        authorized_person.setText("Child exit declined by");
        name.setVisibility(View.VISIBLE);
        mobile.setVisibility(View.VISIBLE);
        name.setText(resident_name);

            if (block_name != null && !block_name.equals("null") && !block_name.equals(""))
                tv3_checkmaildlg.setText(String.format("%s, %s", property_number, block_name));
            else
                tv3_checkmaildlg.setText(String.format("%s", property_number));


        mobile.setText(String.format("Child name : %s", child_name));
        btn_reject.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(noti!=-1)
                    cancelNotification(noti);
                if (isDirect1) {
                    Intent intent11 = new Intent("refresh_child_list");
                    sendBroadcast(intent11);
                }
                dialog.dismiss();
            }
        });
        address.setVisibility(View.GONE);



    }


    public void cancelNotification(int notifyId) {
        if(notifyId!=-1) {
            NotificationManager nMgr = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            if (nMgr != null) {
                nMgr.cancel(notifyId);
            }
        }
    }

    public class SubmitVisitorDetailsRequest extends AsyncTask<String, String, String> {
        String visitor_id, vehicle_no, security_person_id,visual_appearance,temperature;
        int noti;
        public SubmitVisitorDetailsRequest(int noti,String visitor_id, String vehicle_no
                , String security_person_id, String temperature, String visual_appearance) {
            this.noti = noti;
            this.visitor_id = visitor_id;
            this.vehicle_no = vehicle_no;
            this.security_person_id = security_person_id;
            this.visual_appearance = visual_appearance;
            this.temperature = temperature;
        }

        @Override
        protected void onPreExecute() {
            // TODO Auto-generated method stub
            super.onPreExecute();
        }

        @SuppressLint("WrongThread")
        @Override
        protected String doInBackground(String... params) {

            String uploadresponse = "";


            HttpClient httpClient = new DefaultHttpClient();
            HttpPost postRequest = new HttpPost(Apiclient.BASE_URL + "submit_visitor_details");

            MultipartEntityBuilder reqEntity = MultipartEntityBuilder.create();
            reqEntity.setMode(HttpMultipartMode.BROWSER_COMPATIBLE);

            try {

                File file = new File(select_imgpath);

                FileBody fileBody = new FileBody(file); //image should be a String

                reqEntity.addPart("picture", fileBody);

                reqEntity.addPart("visitor_id", new StringBody(visitor_id, ContentType.TEXT_PLAIN));
                if (vehicle_no!=null && !vehicle_no.equals("null") && !vehicle_no.equals(""))
                    reqEntity.addPart("vehicle_number", new StringBody(vehicle_no, ContentType.TEXT_PLAIN));
                reqEntity.addPart("security_person_id", new StringBody(security_person_id, ContentType.TEXT_PLAIN));
                if (temperature!=null && !temperature.equals("null"))
                reqEntity.addPart("temperature", new StringBody(temperature, ContentType.TEXT_PLAIN));
                if (visual_appearance!=null && !visual_appearance.equals("null"))
                reqEntity.addPart("visual_appearance", new StringBody(visual_appearance, ContentType.TEXT_PLAIN));

                HttpEntity entity = (HttpEntity) reqEntity.build();

                postRequest.setEntity(entity);
                HttpResponse response = (HttpResponse) httpClient.execute(postRequest);
                BufferedReader reader = new BufferedReader(new InputStreamReader(response.getEntity().getContent(), "UTF-8"));
                String sResponse;
                StringBuilder s = new StringBuilder();

                while ((sResponse = reader.readLine()) != null) {
                    s = s.append(sResponse);
                }
                uploadresponse = "" + s;
            } catch (Exception e) {
                Log.e(e.getClass().getName(), e.getMessage());
            }

            return uploadresponse;
        }
        @Override
        protected void onPostExecute(String result) {
            // TODO Auto-generated method stub
            hideProgress();

            try{
                if(!result.equals("")) {
                    JSONObject jsonObject = new JSONObject(result);
                    if (!jsonObject.getString("auth_token").equals(userPrefs.getLoginResponse().getAuth_token())) {

                            logout(userPrefs.getLoginResponse().getData().getSecurity_person_id());

                    } else {
                        if(jsonObject.getInt("status") == 200) {
                            show_gateselectn_succeed();
                            if(noti!=-1)
                                cancelNotification(noti);
                        }
                        else
                            show_gateselectn_succeed(jsonObject.getString("message"));
                    }
                }else{
                    invalidPasscode("Something went wrong. Please try again.");
                }
            }catch (Exception e){
                invalidPasscode("Something went wrong. Please try again.");
                e.printStackTrace();
            }

            super.onPostExecute(result);
        }
    }

    public void logout(String security_person_id) {
        hideProgress();
        showProgress("Please wait...");
        if (isNetworkConnected()) {

            ApiService apiService = Apiclient.getRetrofit().create(ApiService.class);
            Call<ResponseBody> call = apiService.logout(security_person_id);
            call.enqueue(new CallbackWithRetry<ResponseBody>() {

                @Override
                public void onResponse(@NonNull Call<ResponseBody> call, @NonNull Response<ResponseBody> response) {
                    hideProgress();
                    try {
                        String jsonstr = response.body().string();
                        if (jsonstr != null) {

                            JSONObject jsonObject = new JSONObject(jsonstr);
                            String req_message = jsonObject.getString("message");
                            int req_status = jsonObject.getInt("status");
                            if (req_status == ApiService.REQUEST_SUCCESS) {
                                Toast.makeText(ChangePasswordActivity.this, req_message, Toast.LENGTH_SHORT).show();
                                userPrefs.clearPreferences();
                                Intent login = new Intent(ChangePasswordActivity.this, LoginActivity.class);
                                login.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                startActivity(login);
                                finish();
                            } else{
                                onFailure1( req_message);
                            }

                        } else {
                            onFailure1();
                        }

                    } catch (Exception e) {


                        e.printStackTrace();
                        onFailure1();
                    }

                }

                @Override
                public void onFailedAfterRetry(Throwable t) {

                    hideProgress();
                    onFailure1();
                }
            });
        } else {

            hideProgress();
            onFailure1("Please check your Network connection");
        }

    }

    public void onFailure1() {

        hideProgress();
        showToastMessage(getApplicationContext(), "Something went wrong. Please try again.");
    }

    public void onFailure1( String message) {

        hideProgress();
        showToastMessage(getApplicationContext(), message);
    }
    private void invalidPasscode(String message) {

        Dialog dialog = Apputils.getInstance().displayDialog(ChangePasswordActivity.this, R.layout.passcode_invaliddialog);
        Button btn_invalidpscoddlg = dialog.findViewById(R.id.btn1_invalidpscoddlg);
        TextView tv1_invalidpscoddlg = dialog.findViewById(R.id.tv1_invalidpscoddlg);
        tv1_invalidpscoddlg.setText(message);
        btn_invalidpscoddlg.setOnClickListener(view -> {
            dialog.dismiss();

        });
    }
    private void show_gateselectn_succeed() {
        Dialog dialog = Apputils.getInstance().displayDialog(ChangePasswordActivity.this, R.layout.checkemail_dialog);
        TextView textView = dialog.findViewById(R.id.tv2_checkmaildlg);
//        textView.setText(message);
        textView.setVisibility(View.GONE);
        Button btn_FPdlg = dialog.findViewById(R.id.btn_checkmaildlg);
        btn_FPdlg.setOnClickListener(view -> {
            dialog.dismiss();
        });
    }
    private void show_gateselectn_succeed(String message) {
        Dialog dialog = Apputils.getInstance().displayDialog(ChangePasswordActivity.this, R.layout.checkemail_dialog);
        TextView textView = dialog.findViewById(R.id.tv2_checkmaildlg);
        textView.setText(message);
        Button btn_FPdlg = dialog.findViewById(R.id.btn_checkmaildlg);
        btn_FPdlg.setOnClickListener(view -> {
            dialog.dismiss();
        });
    }

    private void checkpermission() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (ContextCompat.checkSelfPermission(ChangePasswordActivity.this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {

                requestPermissions(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, PERMISSIONS_REQ_WRITE__STORAGE);
            } else {

                opengallery();
            }
        }
    }


    private void opengallery() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        startActivityForResult(intent, REQ_GALLERY);
    }

    private void checkCamerapermission() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (ContextCompat.checkSelfPermission(ChangePasswordActivity.this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED
                    || ContextCompat.checkSelfPermission(ChangePasswordActivity.this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED
                    || ContextCompat.checkSelfPermission(ChangePasswordActivity.this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {

                requestPermissions(new String[]{Manifest.permission.CAMERA, Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.READ_EXTERNAL_STORAGE}, PERMISSIONS_REQ_CAMERA);

            } else {

                openCam();
            }
        }
    }

    private void openCam() {

        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (takePictureIntent.resolveActivity(getPackageManager()) != null) {
            File photoFile = null;
            try {
                photoFile = createImageFile();
                tempPhoto = photoFile;
            } catch (IOException ex) {
                // Error occurred while creating the File
            }
            // Continue only if the File was successfully created
            if (photoFile != null) {
                photoURI = FileProvider.getUriForFile(ChangePasswordActivity.this, "com.redrhino.rrgatekeeper.fileprovider", photoFile);
                tempPhoto = photoFile;
                takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI);
                startActivityForResult(takePictureIntent, REQ_CAMERA);
            }
        }
    }

    private File createImageFile() throws IOException {
        // Create an image file name
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String imageFileName = "RESIDENT_" + timeStamp + "_" + System.currentTimeMillis();
        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        File image = File.createTempFile(
                imageFileName,  /* prefix */
                ".jpg",         /* suffix */
                storageDir      /* directory */
        );

        select_imgpath = image.getAbsolutePath();
        return image;
    }

    private static Bitmap rotateImageIfRequired(Bitmap img, File selectedImage) throws IOException {

        ExifInterface ei = new ExifInterface(selectedImage.getAbsolutePath());
        int orientation = ei.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);

        switch (orientation) {
            case ExifInterface.ORIENTATION_ROTATE_90:
                return rotateImage(img, 90);
            case ExifInterface.ORIENTATION_ROTATE_180:
                return rotateImage(img, 180);
            case ExifInterface.ORIENTATION_ROTATE_270:
                return rotateImage(img, 270);
            default:
                return img;
        }
    }

    private static Bitmap rotateImage(Bitmap img, int degree) {
        Matrix matrix = new Matrix();
        matrix.postRotate(degree);
        Bitmap rotatedImg = Bitmap.createBitmap(img, 0, 0, img.getWidth(), img.getHeight(), matrix, true);
        img.recycle();
        return rotatedImg;
    }


    private void bitmapToFile(Bitmap bitmap, String name) {
        File filesDir = getFilesDir();
        imageFile = new File(filesDir, name + ".jpg");

        OutputStream os;
        try {
            os = new FileOutputStream(imageFile);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, os);
            os.flush();
            os.close();
        } catch (Exception e) {
            Log.e(getClass().getSimpleName(), "Error writing bitmap", e);
        }

    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {

        if (requestCode == REQ_GALLERY) {

            if (resultCode == RESULT_OK) {

                try {
                    Uri imageuri = data.getData();
                    bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), imageuri);
 String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
                    String imageFileName = "RESIDENT_" + timeStamp + "_" + System.currentTimeMillis();
                    bitmapToFile(bitmap,imageFileName);

                    FileOutputStream out;
                    File file_file = createImageFile();
                    Bitmap cmprsbitmap = Bitmap.createScaledBitmap(bitmap, 200, 200, true);
//                    cmprsbitmap = rotateImageIfRequired(cmprsbitmap, file_file);

                    try {
                        out = new FileOutputStream(file_file);
                        cmprsbitmap.compress(Bitmap.CompressFormat.JPEG, 100, out);
                        out.close();


                        RoundedBitmapDrawable dr = RoundedBitmapDrawableFactory.create(getResources(), cmprsbitmap);
                        dr.setCircular(false);
                        dr.setCornerRadius(5.0f);

                        framePhoto.setVisibility(View.VISIBLE);
//                        imgPhoto.setImageDrawable(dr);
                        Glide.with(ChangePasswordActivity.this).load(cmprsbitmap).placeholder(android.R.color.transparent)
                                .error(android.R.color.transparent).addListener(new RequestListener<Drawable>() {
                            @Override
                            public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<Drawable> target, boolean isFirstResource) {

                                Log.e("GLIDE Exception", e.getMessage());
                                return false;
                            }

                            @Override
                            public boolean onResourceReady(Drawable resource, Object model, Target<Drawable> target, DataSource dataSource, boolean isFirstResource) {

                                return false;
                            }

                        }).into(imgPhoto);

                    } catch (FileNotFoundException e) {
                        e.printStackTrace();
                    }


                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        } else if (requestCode == REQ_CAMERA) {

            if (resultCode == RESULT_OK) {

                File file = new File(select_imgpath);
                try {
                    bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), Uri.fromFile(file));
                    if (bitmap != null) {

                        FileOutputStream out;
                        Bitmap cmprsbitmap = Bitmap.createScaledBitmap(bitmap, 200, 200, true);
//                        cmprsbitmap = rotateImageIfRequired(cmprsbitmap, file);
                        try {
                            out = new FileOutputStream(file);
                            cmprsbitmap.compress(Bitmap.CompressFormat.JPEG, 100, out);
                            out.close();



                            RoundedBitmapDrawable dr = RoundedBitmapDrawableFactory.create(getResources(), cmprsbitmap);
                            dr.setCircular(false);
                            dr.setCornerRadius(5.0f);
                            framePhoto.setVisibility(View.VISIBLE);
//                            imgPhoto.setImageDrawable(dr);
                            Glide.with(ChangePasswordActivity.this).load(cmprsbitmap).placeholder(android.R.color.transparent)
                                    .error(android.R.color.transparent).addListener(new RequestListener<Drawable>() {
                                @Override
                                public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<Drawable> target, boolean isFirstResource) {

                                    Log.e("GLIDE Exception", e.getMessage());
                                    return false;
                                }

                                @Override
                                public boolean onResourceReady(Drawable resource, Object model, Target<Drawable> target, DataSource dataSource, boolean isFirstResource) {

                                    return false;
                                }

                            }).into(imgPhoto);
                        } catch (FileNotFoundException e) {
                            e.printStackTrace();
                        }

                        Log.e("add package", "SELECTED IMAGE PATH" + select_imgpath);
                        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                    }

                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }

        super.onActivityResult(requestCode,resultCode,data);
    }

}
