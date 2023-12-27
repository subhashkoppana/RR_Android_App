package com.redrhino.rrgatekeeper.ModelClasses;

import com.google.gson.annotations.SerializedName;

public class ResidentDetails {

    public ResidentDetails() {
    }
    @SerializedName("resident_id")
    private String resident_id;

    @SerializedName("resident_name")
    private String resident_name;

    @SerializedName("block_department_name")
    private String block_department_name;

    @SerializedName("property_number")
    private String property_number;

    @SerializedName("is_minor")
    private String is_minor;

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

    public String getIs_minor() {
        return is_minor;
    }

    public void setIs_minor(String is_minor) {
        this.is_minor = is_minor;
    }
}
