package com.redrhino.rrgatekeeper.ModelClasses;

import com.google.gson.annotations.SerializedName;

public class Profile {

    public Profile() {
    }
    @SerializedName("resident_dial")
    private Boolean resident_dial;
    public Boolean getResident_dial() {
        return resident_dial;
    }

    public void setResident_dial(Boolean resident_dial) {
        this.resident_dial = resident_dial;
    }
    @SerializedName("security_person_id")
    private String security_person_id;

    @SerializedName("picture")
    private String picture;

    public String getSite_logo() {
        return site_logo;
    }

    @SerializedName("site_logo")
    private String site_logo;

    @SerializedName("secure_id")
    private String secure_id;

    @SerializedName("name")
    private String name;

    @SerializedName("mobile")
    private String mobile;

    @SerializedName("email")
    private String email;

    @SerializedName("company_name")
    private String company_name;

    @SerializedName("vehicle_number")
    private String vehicle_number;

    @SerializedName("qr_code")
    private String qr_code;

    @SerializedName("site_type")
    private String site_type;

    @SerializedName("user_field")
    private String user_field;

    @SerializedName("second_level_name")
    private String second_level_name;

    @SerializedName("first_level_name")
    private String first_level_name;

    @SerializedName("auth_token")
    private String auth_token;


    @SerializedName("default_country_code")
    private String default_country_code;



    @SerializedName("is_password_updated")
    private String is_password_updated;

    public String getCountry_code() {
        return country_code;
    }

    public void setCountry_code(String country_code) {
        this.country_code = country_code;
    }

    @SerializedName("country_code")
    private String country_code;

    @SerializedName("site_id")
    private String site_id;

    @SerializedName("site_name")
    private String site_name;

    @SerializedName("site_address")
    private String site_address;

    public String getSecurity_person_id() {
        return security_person_id;
    }

    public void setSecurity_person_id(String security_person_id) {
        this.security_person_id = security_person_id;
    }

    public String getPicture() {
        return picture;
    }

    public void setPicture(String picture) {
        this.picture = picture;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getCompany_name() {
        return company_name;
    }

    public void setCompany_name(String company_name) {
        this.company_name = company_name;
    }

    public String getVehicle_number() {
        return vehicle_number;
    }

    public void setVehicle_number(String vehicle_number) {
        this.vehicle_number = vehicle_number;
    }

    public String getQr_code() {
        return qr_code;
    }

    public void setQr_code(String qr_code) {
        this.qr_code = qr_code;
    }

    public String getSite_name() {
        return site_name;
    }

    public void setSite_name(String site_name) {
        this.site_name = site_name;
    }

    public String getSite_id() {
        return site_id;
    }

    public void setSite_id(String site_id) {
        this.site_id = site_id;
    }

    public String getSite_address() {
        return site_address;
    }

    public void setSite_address(String site_address) {
        this.site_address = site_address;
    }
    public String getSite_type() {
        return site_type;
    }

    public void setSite_type(String site_type) {
        this.site_type = site_type;
    }

    public String getAuth_token() {
        return auth_token;
    }

    public void setAuth_token(String auth_token) {
        this.auth_token = auth_token;
    }

    public String getIs_password_updated() {
        return is_password_updated;
    }

    public void setIs_password_updated(String is_password_updated) {
        this.is_password_updated = is_password_updated;
    }

    public String getUser_field() {
        return user_field;
    }

    public void setUser_field(String user_field) {
        this.user_field = user_field;
    }

    public String getSecond_level_name() {
        return second_level_name;
    }

    public void setSecond_level_name(String second_level_name) {
        this.second_level_name = second_level_name;
    }

    public String getFirst_level_name() {
        return first_level_name;
    }

    public void setFirst_level_name(String first_level_name) {
        this.first_level_name = first_level_name;
    }

    public String getDefault_country_code() {
        return default_country_code;
    }

    public void setDefault_country_code(String default_country_code) {
        this.default_country_code = default_country_code;
    }

    public String getSecure_id() {
        return secure_id;
    }

    public void setSecure_id(String secure_id) {
        this.secure_id = secure_id;
    }
}
