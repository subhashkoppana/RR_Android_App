package com.redrhino.rrgatekeeper.ModelClasses;

import com.google.gson.annotations.SerializedName;

public class Property {

    public Property() {
    }

    @SerializedName("property_unit_id")
    private String property_unit_id;

    @SerializedName("property_number")
    private String property_number;

    @SerializedName("block_department_name")
    private String block_department_name;

    public String getProperty_unit_id() {
        return property_unit_id;
    }

    public void setProperty_unit_id(String property_unit_id) {
        this.property_unit_id = property_unit_id;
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
}
