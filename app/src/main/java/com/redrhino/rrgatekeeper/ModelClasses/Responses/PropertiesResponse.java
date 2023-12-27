package com.redrhino.rrgatekeeper.ModelClasses.Responses;

import com.google.gson.annotations.SerializedName;
import com.redrhino.rrgatekeeper.ModelClasses.Property;

import java.util.List;

public class PropertiesResponse {

    public PropertiesResponse() {
    }
    @SerializedName("status")
    private int status;

    @SerializedName("message")
    private String message;

    @SerializedName("auth_token")
    private String auth_token;

    @SerializedName("data")
    private List<Property> data;


    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public List<Property> getData() {
        return data;
    }

    public void setData(List<Property> data) {
        this.data = data;
    }

    public String getAuth_token() {
        return auth_token;
    }

    public void setAuth_token(String auth_token) {
        this.auth_token = auth_token;
    }
}
