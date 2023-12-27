package com.redrhino.rrgatekeeper.ModelClasses.Requests;

import com.google.gson.annotations.SerializedName;

import okhttp3.MultipartBody;

public class ServiceAgentRequest {

    public ServiceAgentRequest() {
    }
    @SerializedName("security_person_id")
    private String security_person_id;

    @SerializedName("site_id")
    private String site_id;

    @SerializedName("name")
    private String name;

    @SerializedName("company")
    private String company;

    @SerializedName("mobile")
    private String mobile;

    @SerializedName("property_ids")
    private String property_ids;

    @SerializedName("purpose_of_visit")
    private String purpose_of_visit;

    @SerializedName("vehicle_number")
    private String vehicle_number;

    @SerializedName("country_code")
    private String country_code;

    @SerializedName("picture")
    private MultipartBody.Part picture;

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

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCompany() {
        return company;
    }

    public void setCompany(String company) {
        this.company = company;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getProperty_ids() {
        return property_ids;
    }

    public void setProperty_ids(String property_ids) {
        this.property_ids = property_ids;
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

    public MultipartBody.Part getPicture() {
        return picture;
    }

    public void setPicture(MultipartBody.Part picture) {
        this.picture = picture;
    }

    public String getCountry_code() {
        return country_code;
    }

    public void setCountry_code(String country_code) {
        this.country_code = country_code;
    }
}
