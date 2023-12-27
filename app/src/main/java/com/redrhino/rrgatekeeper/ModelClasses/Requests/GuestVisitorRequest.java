package com.redrhino.rrgatekeeper.ModelClasses.Requests;

import com.google.gson.annotations.SerializedName;

import okhttp3.MultipartBody;

public class GuestVisitorRequest {

    public GuestVisitorRequest() {
    }
    @SerializedName("security_person_id")
    private String security_person_id;

    @SerializedName("site_id")
    private String site_id;

    @SerializedName("resident_id")
    private String resident_id;

    @SerializedName("visitor_name")
    private String visitor_name;

    @SerializedName("visitor_mobile")
    private String visitor_mobile;

    @SerializedName("purpose_of_visit")
    private String purpose_of_visit;

    @SerializedName("vehicle_number")
    private String vehicle_number;

    @SerializedName("govt_approved_identity_number")
    private String govt_approved_identity_number;

    @SerializedName("country_code")
    private String country_code;

    @SerializedName("temperature")
    private String temperature;

    @SerializedName("visual_appearance")
    private String visual_appearance;

    @SerializedName("picture")
    private MultipartBody.Part picture;

    @SerializedName("flag")
    private String flag;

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

    public String getResident_id() {
        return resident_id;
    }

    public void setResident_id(String resident_id) {
        this.resident_id = resident_id;
    }

    public String getVisitor_name() {
        return visitor_name;
    }

    public void setVisitor_name(String visitor_name) {
        this.visitor_name = visitor_name;
    }

    public String getVisitor_mobile() {
        return visitor_mobile;
    }

    public void setVisitor_mobile(String visitor_mobile) {
        this.visitor_mobile = visitor_mobile;
    }

    public String getPurpose_of_visit() {
        return purpose_of_visit;
    }

    public void setPurpose_of_visit(String purpose_of_visit) {
        this.purpose_of_visit = purpose_of_visit;
    }

    public String getVehicle_number() {
        return vehicle_number;
    }

    public void setVehicle_number(String vehicle_number) {
        this.vehicle_number = vehicle_number;
    }

    public String getGovt_approved_identity_number() {
        return govt_approved_identity_number;
    }

    public void setGovt_approved_identity_number(String govt_approved_identity_number) {
        this.govt_approved_identity_number = govt_approved_identity_number;
    }

    public String getCountry_code() {
        return country_code;
    }

    public void setCountry_code(String country_code) {
        this.country_code = country_code;
    }

    public MultipartBody.Part getPicture() {
        return picture;
    }

    public void setPicture(MultipartBody.Part picture) {
        this.picture = picture;
    }

    public String getTemperature() {
        return temperature;
    }

    public void setTemperature(String temperature) {
        this.temperature = temperature;
    }

    public String getVisual_appearance() {
        return visual_appearance;
    }

    public void setVisual_appearance(String visual_appearance) {
        this.visual_appearance = visual_appearance;
    }

    public String getFlag() {
        return flag;
    }

    public void setFlag(String flag) {
        this.flag = flag;
    }
}
