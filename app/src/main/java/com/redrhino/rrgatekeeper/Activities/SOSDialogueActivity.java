package com.redrhino.rrgatekeeper.Activities;


import android.app.NotificationManager;
import android.app.ProgressDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.AssetFileDescriptor;
import android.media.MediaPlayer;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.redrhino.rrgatekeeper.LocalPreferences.UserPrefs;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.LoginResponse;
import com.redrhino.rrgatekeeper.R;
import com.redrhino.rrgatekeeper.Utils.Apputils;
import com.redrhino.rrgatekeeper.WebUtils.ApiService;
import com.redrhino.rrgatekeeper.WebUtils.Apiclient;
import com.redrhino.rrgatekeeper.WebUtils.CallbackWithRetry;

import org.json.JSONObject;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import butterknife.BindView;
import butterknife.ButterKnife;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Response;

public class SOSDialogueActivity extends AppCompatActivity {
    private String propertyNumber="",block="",sos_id="";
    private final String TAG = this.getClass().getSimpleName();
    ProgressDialog progressDialog;
    @BindView(R.id.tv2_emergencydlg)
    TextView tv2_emergencydlg;

    @BindView(R.id.btn_emergencydlg)
    Button btn_emergencydlg;
    public static UserPrefs userPrefs;
    public LoginResponse loginResponse;
    private boolean receiversRegistered;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.dialog_emergency);
        this.setFinishOnTouchOutside(false);
        userPrefs = UserPrefs.getInstance(SOSDialogueActivity.this);
        if (!receiversRegistered) {
            registerReceiver(broadcastReceiver, new IntentFilter("finish_activity"));
            receiversRegistered = true;
        }
        Init();
    }


    @Override
    protected void onResume() {
        if (!receiversRegistered) {
            registerReceiver(broadcastReceiver, new IntentFilter("finish_activity"));
            receiversRegistered = true;
        }
        super.onResume();
    }

    @Override
    protected void onRestart() {
        if (!receiversRegistered) {
            registerReceiver(broadcastReceiver, new IntentFilter("finish_activity"));
            receiversRegistered = true;
        }
        super.onRestart();
    }

    @Override
    protected void onStop() {
        super.onStop();

        if (receiversRegistered) {
            unregisterReceiver(broadcastReceiver);
            receiversRegistered = false;
        }
    }
    int notiid;
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (receiversRegistered) {
            unregisterReceiver(broadcastReceiver);
            receiversRegistered = false;
        }
    }

    BroadcastReceiver broadcastReceiver = new BroadcastReceiver() {

        @Override
        public void onReceive(Context arg0, Intent intent) {
            String action = intent.getAction();
            if (action.equals("finish_activity")) {
                finish();
            }
        }
    };
    private void Init() {
        loginResponse = userPrefs.getLoginResponse();
        progressDialog = new ProgressDialog(SOSDialogueActivity.this, R.style.DatePickerDialogTheme);
        ButterKnife.bind(this);
        Bundle b=getIntent().getExtras();
        if(b!=null){
            String block = b.getString("block");
            String property_number = b.getString("property_number");



                if (block != null && !block.equals("null") && !block.equals(""))
                    tv2_emergencydlg.setText(String.format("SOS Alert received\n%s, %s", property_number, block));
                else
                    tv2_emergencydlg.setText(String.format("SOS Alert received\n%s", property_number));

            sos_id=b.getString("sos_id");
            notiid=b.getInt("notiid",-1);
        }

        btn_emergencydlg.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                updateAlertStatus(sos_id,"Attended",Apputils.getPref(getString(R.string.pref_security_person_id),SOSDialogueActivity.this));
            }
        });

        startSound("emergency_alert.mp3");
    }
    public void cancelNotification(int notifyId) {
        if(notifyId!=-1) {
            NotificationManager nMgr = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            if (nMgr != null) {
                nMgr.cancel(notifyId);
            }
        }
    }
    public void showProgress(String message) {

        progressDialog.setMessage(message);
        progressDialog.setProgressStyle(ProgressDialog.STYLE_SPINNER);
        progressDialog.setCancelable(false);
        progressDialog.setCanceledOnTouchOutside(false);
        progressDialog.show();
    }

    public void hideProgress() {

        progressDialog.dismiss();
    }


    public void updateAlertStatus(String sos_id, String status,String security_person_id) {
            ApiService apiService = Apiclient.getRetrofit().create(ApiService.class);
            showProgress("Please wait...");
            Log.e(TAG, "UPDATE ALERT INPUT::" + sos_id + "_________" + status);
            Call<ResponseBody> call = apiService.alert_status(sos_id, status,security_person_id);
            call.enqueue(new CallbackWithRetry<ResponseBody>() {

                @Override
                public void onResponse(@NonNull Call<ResponseBody> call, @NonNull Response<ResponseBody> response) {
                    cancelNotification(notiid);
                    hideProgress();
                    try {
                        String jsonstr = response.body().string();
                        Log.e(TAG, "UPDATE ALERT RESPONSE::" + jsonstr);
                        if (jsonstr != null) {

                            JSONObject jsonObject = new JSONObject(jsonstr);
                            if(!jsonObject.getString("auth_token").equals(userPrefs.getLoginResponse().getAuth_token())){
                                SplashActivity1.player.stop();

                                    logout(loginResponse.getData().getSecurity_person_id());


                            }
                            String req_message = jsonObject.getString("message");
                            int req_status = jsonObject.getInt("status");
                            if (req_status == ApiService.REQUEST_SUCCESS) {
                                SplashActivity1.player.stop();
                                finish();
                                Apputils.showToast(SOSDialogueActivity.this,req_message);
                            }
                        } else {

                        }
                    } catch (Exception e) {
                        e.printStackTrace();

                    }

                }

                @Override
                public void onFailedAfterRetry(Throwable t) {
                    cancelNotification(notiid);
                    hideProgress();

                }
            });

    }


    public boolean isNetworkConnected() {

        ConnectivityManager connectivityManager = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        if (connectivityManager != null) {

            NetworkInfo networkInfo = connectivityManager.getActiveNetworkInfo();
            return networkInfo != null && networkInfo.isConnected();
        } else {

            return false;
        }
    }

    public void logout(String security_person_id) {

        hideProgress();
        if (isNetworkConnected()) {
            Toast.makeText(SOSDialogueActivity.this, "Invalid session or Session Expired", Toast.LENGTH_SHORT).show();
            userPrefs.clearPreferences();
            Intent login = new Intent(SOSDialogueActivity.this, LoginActivity.class);
            login.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(login);
            finish();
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

    public void showToastMessage(Context context, String message) {

        if (context != null) {

            if (message != null || !message.equals("")) {

                Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public void onBackPressed() {

    }

    private void startSound(String filename) {
        AssetFileDescriptor afd = null;/*
        try {
            afd = getResources().getAssets().openFd(filename);
        } catch (IOException e) {
            e.printStackTrace();
        }
        SplashActivity1.player = new MediaPlayer();
        try {
            assert afd != null;
            SplashActivity1.player.setDataSource(afd.getFileDescriptor(), afd.getStartOffset(), afd.getLength());
        } catch (IOException e) {
            e.printStackTrace();
        }
        try {
            SplashActivity1.player.prepare();
        } catch (IOException e) {
            e.printStackTrace();
        }*/

        SplashActivity1.player = MediaPlayer.create(this, R.raw.emergency_alert);
        SplashActivity1.player.setLooping(true);
//        SplashActivity1.player.setLooping(true);
        /*
        SplashActivity1.player.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {

            @Override
            public void onCompletion(MediaPlayer mp) {
                SplashActivity1.player.start();
            }

        });*/

        SplashActivity1.player.start();
    }
}
