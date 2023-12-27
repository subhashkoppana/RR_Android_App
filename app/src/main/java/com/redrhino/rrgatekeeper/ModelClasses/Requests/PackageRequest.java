package com.redrhino.rrgatekeeper.ModelClasses.Requests;

import com.google.gson.annotations.SerializedName;

import okhttp3.MultipartBody;

public class PackageRequest {

    public PackageRequest() {
    }
    @SerializedName("picture")
    private MultipartBody.Part picture;

    @SerializedName("resident_id")
    private String resident_id;

    @SerializedName("security_person_id")
    private String security_person_id;

    @SerializedName("company_name")
    private String company_name;

    @SerializedName("no_of_items")
    private String no_of_items;

    @SerializedName("type_of_item")
    private String type_of_item;

    @SerializedName("delivered_to")
    private String delivered_to;


    public String getSecurity_person_id() {
        return security_person_id;
    }

    public void setSecurity_person_id(String security_person_id) {
        this.security_person_id = security_person_id;
    }

    public String getCompany_name() {
        return company_name;
    }

    public void setCompany_name(String company_name) {
        this.company_name = company_name;
    }

    public String getNo_of_items() {
        return no_of_items;
    }

    public void setNo_of_items(String no_of_items) {
        this.no_of_items = no_of_items;
    }

    public String getType_of_item() {
        return type_of_item;
    }

    public void setType_of_item(String type_of_item) {
        this.type_of_item = type_of_item;
    }

    public String getResident_id() {
        return resident_id;
    }

    public void setResident_id(String resident_id) {
        this.resident_id = resident_id;
    }

    public MultipartBody.Part getPicture() {
        return picture;
    }

    public void setPicture(MultipartBody.Part picture) {
        this.picture = picture;
    }

    public String getDelivered_to() {
        return delivered_to;
    }

    public void setDelivered_to(String delivered_to) {
        this.delivered_to = delivered_to;
    }
}
