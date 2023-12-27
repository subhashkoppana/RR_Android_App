package com.redrhino.rrgatekeeper.ModelClasses;

import com.google.gson.annotations.SerializedName;

public class QRData {

    public QRData() {
    }
    @SerializedName("id")
    private String id;

    @SerializedName("property_name")
    private String property_name;

    @SerializedName("vehicle_number")
    private String vehicle_number;

    @SerializedName("help_role_id")
    private String help_role_id;

    @SerializedName("name")
    private String name;

    @SerializedName("picture")
    private String picture;

    @SerializedName("country_code")
    private String country_code;

    @SerializedName("mobile")
    private String mobile;

    @SerializedName("domestic_end_date")
    private String domestic_end_date;

    @SerializedName("role")
    private String role;

    @SerializedName("property_number")
    private String property_number;

    @SerializedName("block_name")
    private String block_name;

    @SerializedName("display")
    private String display;

    @SerializedName("properties")
    private String properties ;


    public String getProperties() {
        return properties;
    }

    public void setProperties(String properties) {
        this.properties = properties;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }


    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getHelp_role_id() {
        return help_role_id;
    }

    public void setHelp_role_id(String help_role_id) {
        this.help_role_id = help_role_id;
    }

    public String getPicture() {
        return picture;
    }

    public void setPicture(String picture) {
        this.picture = picture;
    }

    public String getCountry_code() {
        return country_code;
    }

    public void setCountry_code(String country_code) {
        this.country_code = country_code;
    }

    public String getDomestic_end_date() {
        return domestic_end_date;
    }

    public void setDomestic_end_date(String domestic_end_date) {
        this.domestic_end_date = domestic_end_date;
    }

    public String getVehicle_number() {
        return vehicle_number;
    }

    public void setVehicle_number(String vehicle_number) {
        this.vehicle_number = vehicle_number;
    }

    public String getProperty_number() {
        return property_number;
    }

    public void setProperty_number(String property_number) {
        this.property_number = property_number;
    }

    public String getBlock_name() {
        return block_name;
    }

    public void setBlock_name(String block_name) {
        this.block_name = block_name;
    }

    public String getDisplay() {
        return display;
    }

    public void setDisplay(String display) {
        this.display = display;
    }

    public String getProperty_name() {
        return property_name;
    }

    public void setProperty_name(String property_name) {
        this.property_name = property_name;
    }
}
