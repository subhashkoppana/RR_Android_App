package com.redrhino.rrgatekeeper.ModelClasses.Requests;

import com.google.gson.annotations.SerializedName;

public class RoasterCheckRequest {

    public RoasterCheckRequest() {
    }
    @SerializedName("security_person_id")
    private String security_person_id;

    @SerializedName("location_id")
    private String location_id;

    public String getSecurity_person_id() {
        return security_person_id;
    }

    public void setSecurity_person_id(String security_person_id) {
        this.security_person_id = security_person_id;
    }

    public String getLocation_id() {
        return location_id;
    }

    public void setLocation_id(String location_id) {
        this.location_id = location_id;
    }

}
