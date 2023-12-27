package com.redrhino.rrgatekeeper.ModelClasses.Responses;

import com.google.gson.annotations.SerializedName;
import com.redrhino.rrgatekeeper.ModelClasses.Visitor;


import java.util.List;

public class VisitorsResponse {


    public VisitorsResponse() {
    }
    @SerializedName("status")
    private int status;

    @SerializedName("message")
    private String message;

    @SerializedName("auth_token")
    private String auth_token;

    @SerializedName("data")
    private List<Visitor> data;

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

    public List<Visitor> getData() {
        return data;
    }

    public void setData(List<Visitor> data) {
        this.data = data;
    }


    public String getAuth_token() {
        return auth_token;
    }

    public void setAuth_token(String auth_token) {
        this.auth_token = auth_token;
    }
}
