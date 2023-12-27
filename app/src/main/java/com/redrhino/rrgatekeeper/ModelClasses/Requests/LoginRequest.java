package com.redrhino.rrgatekeeper.ModelClasses.Requests;

import com.google.gson.annotations.SerializedName;

public class LoginRequest {

    public LoginRequest() {
    }
    @SerializedName("username")
    private String username;

    @SerializedName("password")
    private String password;

    @SerializedName("device_id")
    private String device_id;

    @SerializedName("device_token")
    private String device_token;

    @SerializedName("secure_id")
    private String secure_id;

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getMobile_code() {
        return mobile_code;
    }

    public void setMobile_code(String mobile_code) {
        this.mobile_code = mobile_code;
    }


    @SerializedName("mobile")
    private String mobile;

    @SerializedName("mobile_code")
    private String mobile_code;


    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getDevice_id() {
        return device_id;
    }

    public void setDevice_id(String device_id) {
        this.device_id = device_id;
    }

    public String getDevice_token() {
        return device_token;
    }

    public void setDevice_token(String device_token) {
        this.device_token = device_token;
    }

    public String getSecure_id() {
        return secure_id;
    }

    public void setSecure_id(String secure_id) {
        this.secure_id = secure_id;
    }
}
