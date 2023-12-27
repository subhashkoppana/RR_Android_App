package com.redrhino.rrgatekeeper.Services;

import android.app.NotificationManager;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.PixelFormat;
import android.media.MediaPlayer;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.os.Bundle;
import android.os.IBinder;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.analytics.FirebaseAnalytics;
import com.google.firebase.messaging.RemoteMessage;
import com.redrhino.rrgatekeeper.Activities.SplashActivity1;
import com.redrhino.rrgatekeeper.LocalPreferences.UserPrefs;
import com.redrhino.rrgatekeeper.R;
import com.redrhino.rrgatekeeper.Utils.Apputils;
import com.redrhino.rrgatekeeper.Utils.SharedPrefrenceData;
import com.redrhino.rrgatekeeper.WebUtils.ApiService;
import com.redrhino.rrgatekeeper.WebUtils.Apiclient;
import com.redrhino.rrgatekeeper.WebUtils.CallbackWithRetry;

import org.json.JSONObject;

import java.util.ArrayList;

import androidx.annotation.NonNull;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Response;


public class FloatingService extends Service {

    int count=0;
    ArrayList<Integer> notiids;
    ArrayList<View> mFloatingViews;
    ArrayList<WindowManager> mWindowManagers;
    ArrayList<RelativeLayout> temp_dialogs;
    ArrayList<String> sos_ids;
    BroadcastReceiver broadcastReceiver1 = new BroadcastReceiver() {

        @Override
        public void onReceive(Context arg0, Intent intent) {

            Log.d("FROM FLOAT SERVICE", "ONRECIEVE::.."+count );
            RelativeLayout temp_dialog1=temp_dialogs.get(temp_dialogs.size()-1);
            View mFloatingView1=mFloatingViews.get(mFloatingViews.size()-1);
            WindowManager mWindowManager1=mWindowManagers.get(mWindowManagers.size()-1);
            count--;
            if(count==0){
                SplashActivity1.player.stop();
                SplashActivity1.player=null;
                stopSelf();
            }
            temp_dialog1.setVisibility(View.GONE);
            if (mFloatingView1 != null)
                mWindowManager1.removeView(mFloatingView1);
            sos_ids.remove( (sos_ids.size()-1));
            temp_dialogs.remove( (temp_dialogs.size()-1));
            notiids.remove( (notiids.size()-1));
            mFloatingViews.remove( (mFloatingViews.size()-1));
            mWindowManagers.remove( (mWindowManagers.size()-1));



        }
    };
    public FloatingService() {
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {

        SharedPrefrenceData.setStringPreference(this, "GOTNOTIFICATION", "NO","FloatingService");
        WindowManager mWindowManager;
        View mFloatingView;
        String sos_id;
        RelativeLayout temp_dialog;
        FirebaseAnalytics mFirebaseAnalytics = FirebaseAnalytics.getInstance(this);
        count++;
        try {
            Bundle extras = intent.getExtras();
            if (extras != null) {
                RemoteMessage remoteMessage = (RemoteMessage) extras.getParcelable("remoteMessage");
                int notificationId =   extras.getInt("notificationId",-1);
                Bundle bundle = new Bundle();
                if (remoteMessage != null) {
                    bundle.putString("data", remoteMessage.getData().toString());
                    mFirebaseAnalytics.logEvent(FirebaseAnalytics.Event.SELECT_CONTENT, bundle);

                    mFloatingView = LayoutInflater.from(this).inflate(R.layout.dialog_emergency1, null);
                    int LAYOUT_FLAG;
                    final WindowManager.LayoutParams params;
                    if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.N_MR1) {
                        LAYOUT_FLAG = WindowManager.LayoutParams.TYPE_PRIORITY_PHONE;

                        params = new WindowManager.LayoutParams(
                                WindowManager.LayoutParams.MATCH_PARENT,
                                WindowManager.LayoutParams.MATCH_PARENT,
                                LAYOUT_FLAG,
                                0,
                                PixelFormat.TRANSLUCENT);
                    } else {
                        LAYOUT_FLAG = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY;

                        params = new WindowManager.LayoutParams(
                                WindowManager.LayoutParams.MATCH_PARENT,
                                WindowManager.LayoutParams.MATCH_PARENT,
                                LAYOUT_FLAG,
                                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED
                                        | WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
                                        | WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON  ,
                                PixelFormat.TRANSLUCENT);
                    }

                    //Add the view to the window.

                    //Specify the view position
                    params.gravity = Gravity.TOP | Gravity.START | Gravity.LEFT;
                    params.x = 0;
                    params.y = 100;
                    //Add the view to the window
                    mWindowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
                    if (mWindowManager != null) {
                        mWindowManager.addView(mFloatingView, params);

                        final TextView tv2_emergencydlg = mFloatingView.findViewById(R.id.tv2_emergencydlg);
                        final Button btn_emergencydlg = mFloatingView.findViewById(R.id.btn_emergencydlg);
                        temp_dialog = mFloatingView.findViewById(R.id.temp_dialog);


                        String block = remoteMessage.getData().get("block");
                        String property_number = remoteMessage.getData().get("property_number");

                        UserPrefs userPrefs = UserPrefs.getInstance(FloatingService.this);

                            if (block != null && !block.equals("null") && !block.equals(""))
                                tv2_emergencydlg.setText(String.format("SOS Alert received\n%s, %s", property_number, block));
                            else
                                tv2_emergencydlg.setText(String.format("SOS Alert received\n%s", property_number));


                        sos_id = remoteMessage.getData().get("sos_id");

                        Log.e("FROM FLOAT SERVICE", "SOSIDVAL::" + sos_id);
                        btn_emergencydlg.setId(mFloatingViews.size());
                        btn_emergencydlg.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                SharedPrefrenceData.setStringPreference(getApplicationContext(), "GOTNOTIFICATION", "NO", "FloatingService");
                                updateAlertStatus(mFloatingView,mWindowManager,temp_dialog,sos_ids.get(v.getId()), "Attended", Apputils.getPref(getString(R.string.pref_security_person_id), FloatingService.this));
                            }
                        });

                        startSound();
                        notiids.add(notificationId);
                        mFloatingViews.add(mFloatingView);
                        mWindowManagers.add(mWindowManager);
                        temp_dialogs.add(temp_dialog);
                        sos_ids.add(sos_id);
                    }


                }
                else {
                    bundle.putString("data", "no data");
                    mFirebaseAnalytics.logEvent(FirebaseAnalytics.Event.SELECT_CONTENT, bundle);
                    if(count==0){
                        SplashActivity1.player.stop();
                        SplashActivity1.player=null;
                        stopSelf();
                    }
                }

            }
        }catch (Exception e){
            Bundle bundle = new Bundle();
            bundle.putString("data_error", e.getMessage());
            mFirebaseAnalytics.logEvent(FirebaseAnalytics.Event.SELECT_CONTENT, bundle);
        }
        return super.onStartCommand(intent, flags, startId);
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        Log.d("FROM FLOAT SERVICE", "onCreate::.."+count );
        this.registerReceiver(broadcastReceiver1,new IntentFilter("close_service"));
        sos_ids = new ArrayList<>();
        notiids = new ArrayList<>();
        mFloatingViews = new ArrayList<>();
        mWindowManagers = new ArrayList<>();
        temp_dialogs = new ArrayList<>();

    }

    /**
     * Detect if the floating view is collapsed or expanded.
     *
     * @return true if the floating view is collapsed.
     */

    private void startSound() {
        System.out.println("fjkdnjkfdkjfnfd...."+SplashActivity1.player);
        if(SplashActivity1.player==null) {
            SplashActivity1.player = MediaPlayer.create(this, R.raw.emergency_alert);
            SplashActivity1.player.setLooping(true);
        }
            SplashActivity1.player.start();
    }
    public void updateAlertStatus(View mFloatingView,WindowManager mWindowManager,RelativeLayout temp_dialog,String sos_id, String status,String security_person_id) {
        ApiService apiService = Apiclient.getRetrofit().create(ApiService.class);

        temp_dialog.setVisibility(View.VISIBLE);
        Log.e("FROM FLOAT SERVICE", "UPDATE ALERT INPUT::" + sos_id + "_________" + status);
        Call<ResponseBody> call = apiService.alert_status(sos_id, status,security_person_id);
        call.enqueue(new CallbackWithRetry<ResponseBody>() {

            @Override
            public void onResponse(@NonNull Call<ResponseBody> call, @NonNull Response<ResponseBody> response) {
                System.out.println("fvjkfjfvjfvjfjfvjfv..."+count);
                count--;
                if(count==0){
                    SplashActivity1.player.stop();
                    SplashActivity1.player=null;
                    stopSelf();
                }

                if(notiids.get((notiids.size()-1))!=-1)
                    cancelNotification(notiids.get((notiids.size()-1)));
                temp_dialog.setVisibility(View.GONE);
                if (mFloatingView != null) mWindowManager.removeView(mFloatingView);
                temp_dialogs.remove( (temp_dialogs.size()-1));
                mFloatingViews.remove( (mFloatingViews.size()-1));
                notiids.remove( (notiids.size()-1));
                sos_ids.remove( (sos_ids.size()-1));
                mWindowManagers.remove( (mWindowManagers.size()-1));


                try {
                    String jsonstr = null;
                    if (response.body() != null) {
                        jsonstr = response.body().string();
                    }
                    Log.e("FROM FLOAT SERVICE", "UPDATE ALERT RESPONSE::" + jsonstr);
                    if (jsonstr != null) {

                        JSONObject jsonObject = new JSONObject(jsonstr);

                        String req_message = jsonObject.getString("message");
                        int req_status = jsonObject.getInt("status");
                        if (req_status == ApiService.REQUEST_SUCCESS)
                            Apputils.showToast(FloatingService.this,req_message);
                        else
                            Apputils.showToast(FloatingService.this,req_message);

                    } else
                        Apputils.showToast(FloatingService.this,"Something Went Wrong");

                } catch (Exception e) {
                    Apputils.showToast(FloatingService.this,"Something Went Wrong");
                    e.printStackTrace();
                }

            }

            @Override
            public void onFailedAfterRetry(Throwable t) {


                RelativeLayout temp_dialog1=temp_dialogs.get(temp_dialogs.size()-1);
                View mFloatingView1=mFloatingViews.get(mFloatingViews.size()-1);
                WindowManager mWindowManager1=mWindowManagers.get(mWindowManagers.size()-1);
                count--;
                if(count==0){
                    SplashActivity1.player.stop();
                    SplashActivity1.player=null;
                    stopSelf();
                }
                temp_dialog1.setVisibility(View.GONE);
                if (mFloatingView1 != null)
                    mWindowManager1.removeView(mFloatingView1);
                temp_dialogs.remove( (temp_dialogs.size()-1));
                mFloatingViews.remove( (mFloatingViews.size()-1));
                notiids.remove( (notiids.size()-1));
                sos_ids.remove( (sos_ids.size()-1));
                mWindowManagers.remove( (mWindowManagers.size()-1));


                Apputils.showToast(FloatingService.this,"Something Went Wrong");

            }
        });

    }

    public void cancelNotification(int notifyId) {
        if(notifyId!=-1) {
            NotificationManager nMgr = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            if (nMgr != null) {
                nMgr.cancel(notifyId);
            }
        }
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
    public void onFailure1(RelativeLayout temp_dialog) {
        temp_dialog.setVisibility(View.GONE);
        showToastMessage(getApplicationContext(), "Something went wrong. Please try again.");
    }

    public void onFailure1( String message,RelativeLayout temp_dialog) {
        temp_dialog.setVisibility(View.GONE);
        showToastMessage(getApplicationContext(), message);
    }

    public void showToastMessage(Context context, String message) {
        if (context != null) {
            if (message != null && !message.equals(""))
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
        }
    }


    @Override
    public void onDestroy() {
        this.unregisterReceiver(broadcastReceiver1);
        super.onDestroy();
    }
}