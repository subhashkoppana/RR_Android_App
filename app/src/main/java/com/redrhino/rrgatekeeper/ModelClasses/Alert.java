package com.redrhino.rrgatekeeper.ModelClasses;

import com.google.gson.annotations.SerializedName;

public class Alert {


    public Alert() {
    }
    @SerializedName("sos_id")
    private String sos_id;

    @SerializedName("resident_name")
    private String resident_name;

    @SerializedName("property_number")
    private String property_number;

    @SerializedName("block_department_name")
    private String block_department_name;

    @SerializedName("created_time")
    private String created_time;

    @SerializedName("status")
    private String status;

    public String getSos_id() {
        return sos_id;
    }

    public void setSos_id(String sos_id) {
        this.sos_id = sos_id;
    }

    public String getResident_name() {
        return resident_name;
    }

    public void setResident_name(String resident_name) {
        this.resident_name = resident_name;
    }

    public String getProperty_number() {
        return property_number;
    }

    public void setProperty_number(String property_number) {
        this.property_number = property_number;
    }

    public String getBlock_department_name() {
        return block_department_name;
    }

    public void setBlock_department_name(String block_department_name) {
        this.block_department_name = block_department_name;
    }

    public String getCreated_time() {
        return created_time;
    }

    public void setCreated_time(String created_time) {
        this.created_time = created_time;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
