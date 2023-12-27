package com.redrhino.rrgatekeeper.Activities;

import android.content.Intent;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Toast;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.iid.FirebaseInstanceId;
import com.google.firebase.iid.InstanceIdResult;
import com.google.firebase.messaging.RemoteMessage;
import com.redrhino.rrgatekeeper.BaseActivity;
import com.redrhino.rrgatekeeper.R;
import com.redrhino.rrgatekeeper.Utils.Apputils;
import com.redrhino.rrgatekeeper.Utils.SharedPreference;
import com.redrhino.rrgatekeeper.Utils.SharedPrefrenceData;

import androidx.annotation.NonNull;


public class SplashActivity1 extends BaseActivity {

    String TAG = this.getClass().getSimpleName();
    public static MediaPlayer player;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (!Settings.canDrawOverlays(this)) {
                Apputils.Singlebuttondialog(SplashActivity1.this, "Please Enable Screen overlay permission to get SOS alerts", new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                Uri.parse("package:" + getPackageName()));
                        startActivityForResult(intent, 1111);
                    }
                });
            } else {
                notifications();
            }
        } else {
            notifications();
        }
    }


    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == 1111) {
            notifications();
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                if (!Settings.canDrawOverlays(this)) {
                    Toast.makeText(getApplicationContext(), "Permission Denied to show alert", Toast.LENGTH_SHORT).show();
                }
            }
        }
        super.onActivityResult(requestCode, resultCode, data);
    }

    private void init() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Window window = getWindow();
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(getResources().getColor(R.color.colorwhite));
        }
        getfirebasetoken();
    }


    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        getfirebasetoken();
    }


    public void getfirebasetoken() {
        if (isNetworkConnected()) {
            FirebaseInstanceId.getInstance().getInstanceId().addOnCompleteListener(new OnCompleteListener<InstanceIdResult>() {
                @Override
                public void onComplete(@NonNull Task<InstanceIdResult> task) {
                    if (!task.isSuccessful()) {
                        Log.e(TAG, "getInstanceId failed", task.getException());
                        return;
                    }
                    String str_token = task.getResult().getToken();
                    Log.e(TAG, "FIREBASE TOKEN RECEIVED" + str_token);
                    userPrefs.setDeviceToken(str_token);
                }
            });

            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (userPrefs.getLoggedIn()) {
                        Intent intent = new Intent(SplashActivity1.this, HomepageActivity.class);
                        if (value != null)
                            intent.putExtra("remoteMessage", value);
                        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(intent);
                        finish();
                    } else {
                        Intent intent = new Intent(SplashActivity1.this, LoginActivity.class);
                        if (value != null)
                            intent.putExtra("remoteMessage", value);
                        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(intent);
                        finish();
                    }
                }
            }, 2000);
        } else {
            Apputils.Singlebuttondialog(SplashActivity1.this, "Please check your Network Connection", new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    finish();
                }
            });
        }
    }
    RemoteMessage value = null;

    private void notifications() {
        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            boolean hasvalues = false;
            for (String key : extras.keySet()) {
                Object value1 = extras.get(key);
                if (value1 != null && value1.toString().equalsIgnoreCase("com.redrhino.rrgatekeeper")) {
                    SharedPrefrenceData.setStringPreference(getApplicationContext(), "GOTNOTIFICATION", "YES");
                    hasvalues = true;
                }
            }
            if (hasvalues) {
                value = new RemoteMessage(extras);
                if (value != null)
                    Log.e(TAG, "FIREBASE PAYLOAD SSSSSS::" + value.getData().toString() + "....");

                if (value.getData().get("type").equalsIgnoreCase("unplanned_guest_authentication")
                        || value.getData().get("type").equalsIgnoreCase("planned_guest_authentication"))
                {
                    Log.e("bvfhbvhfbvbfv","hbvgfhbvhfbv "+value.getData().get("visitor_id"));
                    SharedPreference.setStringPreference(this,"VISITOR_ID", value.getData().get("visitor_id"));
                }

            }
        }
        init();
    }

}
