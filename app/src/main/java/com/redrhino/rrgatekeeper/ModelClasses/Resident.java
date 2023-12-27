package com.redrhino.rrgatekeeper.ModelClasses;

import com.google.gson.annotations.SerializedName;

public class Resident {

    public Resident() {
    }
    @SerializedName("id")
    private String id;

    @SerializedName("name")
    private String name;

    @SerializedName("email")
    private String email;

    @SerializedName("mobile")
    private String mobile;

    @SerializedName("role")
    private String role;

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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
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

    public static class Property1 {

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
}
