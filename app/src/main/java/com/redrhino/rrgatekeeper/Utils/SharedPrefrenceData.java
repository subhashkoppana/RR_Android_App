package com.redrhino.rrgatekeeper.Utils;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;

public class SharedPrefrenceData {

    public static String getStringPreference(Context context, String key) {
        String value = null;
        if (context != null) {

            SharedPreferences preferences = context.getSharedPreferences("NOTI_DATA", Activity.MODE_PRIVATE);
            if (preferences != null) {
                value = preferences.getString(key, null);
            }
        }

        return value;
    }

    public static boolean setStringPreference(Context context, String key, String value,String from) {
        System.out.println("njvnjfvfdnjfmkjvjiof......."+key+"......."+value+"......"+from);
        if (context != null) {
            SharedPreferences preferences = context.getSharedPreferences("NOTI_DATA", Activity.MODE_PRIVATE);
            if (preferences != null && !TextUtils.isEmpty(key)) {
                SharedPreferences.Editor editor = preferences.edit();
                editor.putString(key, value);
                return editor.commit();
            }
        }

        return false;
    }
    public static boolean setStringPreference(Context context, String key, String value) {
        if (context != null) {
            SharedPreferences preferences = context.getSharedPreferences("NOTI_DATA", Activity.MODE_PRIVATE);
            if (preferences != null && !TextUtils.isEmpty(key)) {
                SharedPreferences.Editor editor = preferences.edit();
                editor.putString(key, value);
                return editor.commit();
            }
        }

        return false;
    }
}


