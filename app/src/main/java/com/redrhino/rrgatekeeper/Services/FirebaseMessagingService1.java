package com.redrhino.rrgatekeeper.Services;

import android.app.ActivityManager;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.Settings;
import android.util.Log;
import android.widget.Toast;

import com.google.firebase.messaging.RemoteMessage;
import com.redrhino.rrgatekeeper.Activities.HomepageActivity;
import com.redrhino.rrgatekeeper.Activities.LoginActivity;
import com.redrhino.rrgatekeeper.LocalPreferences.UserPrefs;
import com.redrhino.rrgatekeeper.R;
import com.redrhino.rrgatekeeper.Utils.Apputils;
import com.redrhino.rrgatekeeper.Utils.Constants;
import com.redrhino.rrgatekeeper.Utils.SharedPreference;
import com.redrhino.rrgatekeeper.Utils.SharedPrefrenceData;

import java.util.List;
import java.util.Random;
import java.util.concurrent.ExecutionException;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;

public class FirebaseMessagingService1 extends com.google.firebase.messaging.FirebaseMessagingService {

    public final String TAG = this.getClass().getSimpleName();

    public static UserPrefs userPrefs;
    boolean mforegroud;

    @Override
    public void onMessageReceived(@NonNull RemoteMessage remoteMessage) {

        System.out.println("onMessageReceived" + remoteMessage.getData().toString());
        super.onMessageReceived(remoteMessage);

        try {
            mforegroud = new ForegroundCheckTask().execute(getApplicationContext()).get();
        } catch (ExecutionException | InterruptedException e) {
            e.printStackTrace();
        }
        
        int notificationId = new Random().nextInt(60000);


        try {

            userPrefs = UserPrefs.getInstance(this);
            if (remoteMessage.getData().size() > 0) {

                if (remoteMessage.getData().get("type") != null) {
                    if (remoteMessage.getData().get("type").equalsIgnoreCase("sos")) {
                        if (!mforegroud) {
                            if (Build.VERSION.SDK_INT >= 23) {
                                if (!Settings.canDrawOverlays(this)) {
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
                                }
                            } else {
                                Intent i = new Intent(getApplicationContext(), FloatingService.class);
                                i.putExtra("remoteMessage", remoteMessage);
                                i.putExtra("notificationId", notificationId);
                                SharedPrefrenceData.setStringPreference(getApplicationContext(), "GOTNOTIFICATION", "NO", "Firemessage");
                                startService(i);
                            }


                        }
                        SharedPrefrenceData.setStringPreference(getApplicationContext(), "GOTNOTIFICATION", "YES", "Firemessage");
                        handlemessage(notificationId, remoteMessage, remoteMessage.getData().get("title"), remoteMessage.getData().get("body"), remoteMessage.getData().toString());

                    } else {

                        SharedPrefrenceData.setStringPreference(getApplicationContext(), "GOTNOTIFICATION", "YES", "Firemessage");
                        handlemessage(notificationId, remoteMessage, remoteMessage.getData().get("title"), remoteMessage.getData().get("body"), remoteMessage.getData().toString());

                    }

                    if (remoteMessage.getData().get("type").equalsIgnoreCase("sos_response")) {
                        Intent intent11 = new Intent("close_service");
                        sendBroadcast(intent11);
                    }

                    SharedPreference.setStringPreference(this, "VISITOR_ID", remoteMessage.getData().get("visitor_id"));

                    Intent brodCast = new Intent();
                    brodCast.putExtra("notificationId", notificationId);
                    brodCast.putExtra("type", remoteMessage.getData().get("type"));
                    brodCast.putExtra("action", remoteMessage.getData().get("action"));
                    brodCast.putExtra("remoteMessage", remoteMessage);
                    brodCast.setAction(Constants.FOREGROUND_NOTIFICATION);
                    sendBroadcast(brodCast);
                } else {
                    SharedPrefrenceData.setStringPreference(getApplicationContext(), "GOTNOTIFICATION", "NO", "Firemessage");
                    handlemessage(notificationId, remoteMessage, remoteMessage.getData().get("title"), remoteMessage.getData().get("body"), remoteMessage.getData().toString());
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }


    }

    private void handlemessage(int notificationId, RemoteMessage remoteMessage, String notiftitle, String notifbody, String jsonstr) {

        Log.e(TAG, "FIREBASE PAYLOAD:: title: " + notiftitle + " body: " + notifbody + " json: " + jsonstr + "...." + notificationId);
        Log.d("UserTitle", "UserTitle" + notiftitle);
        NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        if (notificationManager != null) {

            Intent intent;

            if (userPrefs.getLoggedIn()) {
                intent = new Intent(this, HomepageActivity.class);
            } else {
                intent = new Intent(this, LoginActivity.class);
            }

            intent.putExtra("notificationId", notificationId);
            intent.putExtra("remoteMessage", remoteMessage);

            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            PendingIntent pendingIntent = PendingIntent.getActivity(this, (int) System.currentTimeMillis() /* REQUEST_CODE */, intent, PendingIntent.FLAG_UPDATE_CURRENT);
            NotificationCompat.Builder builder = new NotificationCompat.Builder(FirebaseMessagingService1.this, "REDRHINO_GATEKEEPER_2020");
            builder.setContentTitle(Apputils.isEmpty(notiftitle) ? getResources().getString(R.string.notificationtitle) : notiftitle);
            builder.setContentText(notifbody);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                builder.setSmallIcon(R.drawable.app_logowhite);
                builder.setColor(getResources().getColor(R.color.colorPrimary));
            } else {
                builder.setSmallIcon(R.drawable.ic_notifications_red_24dp);
            }
            builder.setColor(getResources().getColor(R.color.colorPrimary));
            builder.setContentIntent(pendingIntent);
            builder.setAutoCancel(true);
            builder.setBadgeIconType(NotificationCompat.BADGE_ICON_SMALL);
            builder.setDefaults(NotificationCompat.DEFAULT_ALL);
            builder.setPriority(Notification.PRIORITY_HIGH);  // for overlay notification when app is in foreground
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

                NotificationChannel channel = new NotificationChannel("REDRHINO_GATEKEEPER_2020", "REDRHINO", NotificationManager.IMPORTANCE_HIGH);// for overlay notification above screen
                notificationManager.createNotificationChannel(channel);
            }
            notificationManager.notify(notificationId, builder.build());

        }


    }


    public class ForegroundCheckTask extends AsyncTask<Context, Void, Boolean> {

        @Override
        protected Boolean doInBackground(Context... params) {
            final Context context = params[0].getApplicationContext();
            return isAppOnForeground(context);
        }

        private boolean isAppOnForeground(Context context) {
            ActivityManager activityManager = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
            List<ActivityManager.RunningAppProcessInfo> appProcesses = activityManager.getRunningAppProcesses();
            if (appProcesses == null) {
                return false;
            }
            final String packageName = context.getPackageName();
            for (ActivityManager.RunningAppProcessInfo appProcess : appProcesses) {
                if (appProcess.importance == ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND && appProcess.processName.equals(packageName)) {
                    return true;
                }
            }
            return false;
        }
    }


}

