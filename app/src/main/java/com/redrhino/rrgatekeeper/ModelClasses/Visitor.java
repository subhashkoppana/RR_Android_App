package com.redrhino.rrgatekeeper.ModelClasses;

import com.google.gson.annotations.SerializedName;

public class Visitor {

    public Visitor() {
    }
    @SerializedName("visitor_id")
    private String visitor_id;

    @SerializedName("role")
    private String role;

    @SerializedName("property_number")
    private String property_number;

    @SerializedName("govt_id_number")
    private String govt_id_number;

    @SerializedName("visitor_name")
    private String visitor_name;

    @SerializedName("country_code")
    private String country_code;

    @SerializedName("visitor_mobile")
    private String visitor_mobile;

    @SerializedName("entry_id")
    private String entry_id;

    @SerializedName("vehicle_number")
    private String vehicle_number;

    @SerializedName("picture")
    private String picture;

    @SerializedName("entry_time")
    private String entry_time;

    @SerializedName("exit_time")
    private String exit_time;

    @SerializedName("block_department_name")
    private String block_department_name;

    @SerializedName("status")
    private String status;

    @SerializedName("resident_name")
    private String resident_name;

    @SerializedName("invite_id")
    private String invite_id;

    public String getCountry_code() {
        return country_code;
    }

    public void setCountry_code(String country_code) {
        this.country_code = country_code;
    }

    public String getBlock_department_name() {
        return block_department_name;
    }

    public void setBlock_department_name(String block_department_name) {
        this.block_department_name = block_department_name;
    }

    public String getVisitor_id() {
        return visitor_id;
    }

    public void setVisitor_id(String visitor_id) {
        this.visitor_id = visitor_id;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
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


    public String getVehicle_number() {
        return vehicle_number;
    }

    public void setVehicle_number(String vehicle_number) {
        this.vehicle_number = vehicle_number;
    }

    public String getPicture() {
        return picture;
    }

    public void setPicture(String picture) {
        this.picture = picture;
    }

    public String getEntry_time() {
        return entry_time;
    }

    public void setEntry_time(String entry_time) {
        this.entry_time = entry_time;
    }

    public String getExit_time() {
        return exit_time;
    }

    public void setExit_time(String exit_time) {
        this.exit_time = exit_time;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getProperty_number() {
        return property_number;
    }

    public void setProperty_number(String property_number) {
        this.property_number = property_number;
    }


    public String getEntry_id() {
        return entry_id;
    }

    public void setEntry_id(String entry_id) {
        this.entry_id = entry_id;
    }

    public String getGovt_id_number() {
        return govt_id_number;
    }

    public void setGovt_id_number(String govt_id_number) {
        this.govt_id_number = govt_id_number;
    }

    public String getResident_name() {
        return resident_name;
    }

    public void setResident_name(String resident_name) {
        this.resident_name = resident_name;
    }


    public String getInvite_id() {
        return invite_id;
    }

    public void setInvite_id(String invite_id) {
        this.invite_id = invite_id;
    }
}
