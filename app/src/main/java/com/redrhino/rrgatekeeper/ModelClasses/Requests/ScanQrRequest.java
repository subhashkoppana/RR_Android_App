package com.redrhino.rrgatekeeper.ModelClasses.Requests;

import com.google.gson.annotations.SerializedName;

public class ScanQrRequest {

    public ScanQrRequest() {
    }
    @SerializedName("security_person_id")
    private String security_person_id;

    @SerializedName("site_id")
    private String site_id;

    @SerializedName("role_id")
    private String role_id;

    @SerializedName("user_id")
    private String user_id;

    @SerializedName("type")
    private String type;

    @SerializedName("sticker_number")
    private String sticker_number;

    @SerializedName("location_id")
    private String location_id;

    public String getSecurity_person_id() {
        return security_person_id;
    }

    public void setSecurity_person_id(String security_person_id) {
        this.security_person_id = security_person_id;
    }

    public String getSite_id() {
        return site_id;
    }

    public void setSite_id(String site_id) {
        this.site_id = site_id;
    }

    public String getRole_id() {
        return role_id;
    }

    public void setRole_id(String role_id) {
        this.role_id = role_id;
    }

    public String getUser_id() {
        return user_id;
    }

    public void setUser_id(String user_id) {
        this.user_id = user_id;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getSticker_number() {
        return sticker_number;
    }

    public void setSticker_number(String sticker_number) {
        this.sticker_number = sticker_number;
    }

    public String getLocation_id() {
        return location_id;
    }

    public void setLocation_id(String location_id) {
        this.location_id = location_id;
    }
}
