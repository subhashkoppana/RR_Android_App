package com.redrhino.rrgatekeeper.ModelClasses.Responses;

import com.google.gson.annotations.SerializedName;
import com.redrhino.rrgatekeeper.ModelClasses.ResidentDirectory;

import java.util.List;

public class ResidentDirectoryResponse {

    public ResidentDirectoryResponse() {
    }
    @SerializedName("status")
    private int status;

    @SerializedName("message")
    private String message;

    @SerializedName("auth_token")
    private String auth_token;

    @SerializedName("data")
    private List<ResidentDirectory> data;

    private String show_call_button;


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

    public List<ResidentDirectory> getData() {
        return data;
    }

    public void setData(List<ResidentDirectory> data) {
        this.data = data;
    }

    public String getAuth_token() {
        return auth_token;
    }

    public void setAuth_token(String auth_token) {
        this.auth_token = auth_token;
    }

    public String getShow_call_button() {
        return show_call_button;
    }

    public void setShow_call_button(String show_call_button) {
        this.show_call_button = show_call_button;
    }
}
