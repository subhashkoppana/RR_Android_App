package com.redrhino.rrgatekeeper;

import android.app.Application;
import android.content.ComponentName;
import android.content.pm.PackageManager;
import android.provider.Settings;

import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.LifecycleObserver;
import androidx.lifecycle.OnLifecycleEvent;
import androidx.lifecycle.ProcessLifecycleOwner;

import com.redrhino.rrgatekeeper.LocalPreferences.UserPrefs;
import com.redrhino.rrgatekeeper.Services.FirebaseMessagingService1;

public class BaseApplication extends Application implements LifecycleObserver {

    UserPrefs userPrefs;

    public static boolean isActivityVisible() {
        return activityVisible;
    }


    private static boolean activityVisible;
    @Override
    public void onCreate() {

        super.onCreate();
        String str_deviceid = Settings.Secure.getString(getApplicationContext().getContentResolver(), Settings.Secure.ANDROID_ID);
        userPrefs = UserPrefs.getInstance(BaseApplication.this);
        userPrefs.setUserDeviceId(str_deviceid);
        ProcessLifecycleOwner.get().getLifecycle().addObserver(this);

        ComponentName componentName = new ComponentName(this, FirebaseMessagingService1.class);
        getPackageManager().setComponentEnabledSetting(componentName, PackageManager.COMPONENT_ENABLED_STATE_ENABLED,
                PackageManager.DONT_KILL_APP);
    }
    @OnLifecycleEvent(Lifecycle.Event.ON_STOP)
    public void onAppBackgrounded() {
        //App in background
        activityVisible=false;
    }

    @OnLifecycleEvent(Lifecycle.Event.ON_START)
    public void onAppForegrounded() {
        // App in foreground
        activityVisible=true;
    }
}
