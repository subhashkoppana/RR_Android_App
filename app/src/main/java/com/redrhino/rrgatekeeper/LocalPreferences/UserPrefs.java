package com.redrhino.rrgatekeeper.LocalPreferences;

import android.app.Activity;
import android.content.Context;
import android.content. SharedPreferences;

import com.google.gson.Gson;
import com.redrhino.rrgatekeeper.ModelClasses.Profile;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.LoginResponse;

public class UserPrefs {

    private static UserPrefs userPrefs;
    private static UserPrefs devicePrefs;
    private static final String DEVICE_PREF_NAME = "REDRHINO_DEVICE_PREFERENCES";
    private SharedPreferences devicesharedPreferences;
    private SharedPreferences.Editor deviceeditor;

    private static final String PREF_NAME = "REDRHINO_SECURITY_STAFF_PREFERENCES";
    private SharedPreferences sharedPreferences;
    private SharedPreferences.Editor editor;

    private UserPrefs(Context mContext) {

        devicesharedPreferences = mContext.getSharedPreferences(DEVICE_PREF_NAME, Activity.MODE_PRIVATE);
        deviceeditor = devicesharedPreferences.edit();

        sharedPreferences = mContext.getSharedPreferences(PREF_NAME, Activity.MODE_PRIVATE);
        editor = sharedPreferences.edit();
    }

    public static synchronized UserPrefs getInstance(Context mContext) {
            if (userPrefs == null) {

                userPrefs = new UserPrefs(mContext);
            }
            return userPrefs;

    }

    public static synchronized UserPrefs getInstance1(Context mContext) {

            return new UserPrefs(mContext);

    }




    public void clearPreferences(){

        editor.putBoolean("isLoggedIn", false).apply();
        editor.clear();
        editor.apply();

    }


    public void setLoggedIn(boolean loggedIn) {

        editor.putBoolean("isLoggedIn", loggedIn).apply();
    }

    public boolean getLoggedIn() {

        return sharedPreferences.getBoolean("isLoggedIn", false);

    }
    public void setUserDeviceId(String deviceId) {

        deviceeditor.putString("USER_DEVICEID", deviceId).apply();
    }

    public String getUserDeviceId() {

        return devicesharedPreferences.getString("USER_DEVICEID", "");

    }


    public void setDeviceToken(String deviceToken) {

        deviceeditor.putString("DEVICE_TOKEN", deviceToken).apply();
    }

    public String getDeviceToken() {

        return devicesharedPreferences.getString("DEVICE_TOKEN", "");
    }


    public void setGateSelected(boolean gateSelected) {

        editor.putBoolean("GATE_SELECTED", gateSelected).apply();
    }

    public boolean getGateSelected() {

        return sharedPreferences.getBoolean("GATE_SELECTED", false);
    }


    public void setLoginResponse(LoginResponse loginResponse) {

        String logindata = new Gson().toJson(loginResponse);
        editor.putString("LOGIN_RESPONSE", logindata).apply();
    }

    public LoginResponse getLoginResponse() {

        String logindata = sharedPreferences.getString("LOGIN_RESPONSE", null);
        return new Gson().fromJson(logindata, LoginResponse.class);
    }

    public void setProfile(Profile profile) {

        String str_profile = new Gson().toJson(profile);
        editor.putString("profile", str_profile).apply();
    }

    public Profile getProfile() {

        String str_profile = sharedPreferences.getString("profile", null);
        return new Gson().fromJson(str_profile, Profile.class);
    }


    public void setAutoStart(Boolean isauto) {

        editor.putBoolean("rr_autostart", isauto).apply();
    }

    public Boolean getAutoStart() {

        Boolean str_profile = sharedPreferences.getBoolean("rr_autostart",false);
        return str_profile;
    }

    public void setuserdata(LoginResponse loginResponse) {

        String user_data = new Gson().toJson(loginResponse);
        editor.putString("USERPROFILE", user_data).apply();
    }

    public LoginResponse getuserdata() {

        String user_data = sharedPreferences.getString("USERPROFILE", null);
        return new Gson().fromJson(user_data, LoginResponse.class);
    }



}

