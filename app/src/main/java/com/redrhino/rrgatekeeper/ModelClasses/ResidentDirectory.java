package com.redrhino.rrgatekeeper.ModelClasses;

import com.google.gson.annotations.SerializedName;

public class ResidentDirectory {

    public ResidentDirectory() {
    }
    @SerializedName("resident_id")
    private String resident_id;

    @SerializedName("resident_name")
    private String resident_name;

    @SerializedName("show_name")
    private String show_name;


    @SerializedName("resident_mobile")
    private String resident_mobile;

    @SerializedName("block_department_name")
    private String block_department_name;

    @SerializedName("property_number")
    private String property_number;

    @SerializedName("resident_type")
    private String resident_type;

    @SerializedName("country_code")
    private String country_code;

    @SerializedName("is_approved")
    private String is_approved;

    @SerializedName("resident_profile_picture")
    private String resident_profile_picture;

    @SerializedName("country_short_name")
    private String country_short_name;

    @SerializedName("resident_email")
    private String resident_email;

    @SerializedName("valid_from")
    private String valid_from;

    @SerializedName("valid_to")
    private String valid_to;

    @SerializedName("qr_code")
    private String qr_code;

    @SerializedName("site_id")
    private String site_id;


    @SerializedName("block_department_id")
    private String block_department_id;

    @SerializedName("property_unit_id")
    private String property_unit_id;

    @SerializedName("site_name")
    private String site_name;

    @SerializedName("is_minor")
    private String is_minor;


    @SerializedName("status")
    private String status;


    public String getResident_profile_picture() {
        return resident_profile_picture;
    }

    public void setResident_profile_picture(String resident_profile_picture) {
        this.resident_profile_picture = resident_profile_picture;
    }

    public String getCountry_short_name() {
        return country_short_name;
    }

    public void setCountry_short_name(String country_short_name) {
        this.country_short_name = country_short_name;
    }

    public String getResident_email() {
        return resident_email;
    }

    public void setResident_email(String resident_email) {
        this.resident_email = resident_email;
    }

    public String getValid_from() {
        return valid_from;
    }

    public void setValid_from(String valid_from) {
        this.valid_from = valid_from;
    }

    public String getValid_to() {
        return valid_to;
    }

    public void setValid_to(String valid_to) {
        this.valid_to = valid_to;
    }

    public String getQr_code() {
        return qr_code;
    }

    public void setQr_code(String qr_code) {
        this.qr_code = qr_code;
    }

    public String getSite_id() {
        return site_id;
    }

    public void setSite_id(String site_id) {
        this.site_id = site_id;
    }

    public String getBlock_department_id() {
        return block_department_id;
    }

    public void setBlock_department_id(String block_department_id) {
        this.block_department_id = block_department_id;
    }

    public String getProperty_unit_id() {
        return property_unit_id;
    }

    public void setProperty_unit_id(String property_unit_id) {
        this.property_unit_id = property_unit_id;
    }

    public String getSite_name() {
        return site_name;
    }

    public void setSite_name(String site_name) {
        this.site_name = site_name;
    }

    public String getIs_minor() {
        return is_minor;
    }

    public void setIs_minor(String is_minor) {
        this.is_minor = is_minor;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getResident_type() {
        return resident_type;
    }

    public void setResident_type(String resident_type) {
        this.resident_type = resident_type;
    }

    public String getCountry_code() {
        return country_code;
    }

    public void setCountry_code(String country_code) {
        this.country_code = country_code;
    }

    public String getResident_id() {
        return resident_id;
    }

    public void setResident_id(String resident_id) {
        this.resident_id = resident_id;
    }

    public String getResident_name() {
        return resident_name;
    }

    public void setResident_name(String resident_name) {
        this.resident_name = resident_name;
    }

    public String getResident_mobile() {
        return resident_mobile;
    }

    public void setResident_mobile(String resident_mobile) {
        this.resident_mobile = resident_mobile;
    }

    public String getBlock_department_name() {
        return block_department_name;
    }

    public void setBlock_department_name(String block_department_name) {
        this.block_department_name = block_department_name;
    }

    public String getProperty_number() {
        return property_number;
    }

    public void setProperty_number(String property_number) {
        this.property_number = property_number;
    }

    public String getIs_approved() {
        return is_approved;
    }

    public void setIs_approved(String is_approved) {
        this.is_approved = is_approved;
    }


    public String getShow_name() {
        return show_name;
    }

    public void setShow_name(String show_name) {
        this.show_name = show_name;
    }
}
