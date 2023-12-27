package com.redrhino.rrgatekeeper.ModelClasses.Responses;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class ModelResidentList {

    public ModelResidentList() {
    }
    @SerializedName("status")
    @Expose
    private Integer status;
    @SerializedName("message")
    @Expose
    private String message;
    @SerializedName("data")
    @Expose
    private List<Datum> data = null;
    @SerializedName("auth_token")
    @Expose
    private String auth_token;

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public List<Datum> getData() {
        return data;
    }

    public void setData(List<Datum> data) {
        this.data = data;
    }

    public String getAuth_token() {
        return auth_token;
    }

    public void setAuth_token(String auth_token) {
        this.auth_token = auth_token;
    }

    public class Datum {

        @SerializedName("resident_id")
        @Expose
        private String residentId;
        @SerializedName("resident_name")
        @Expose
        private String residentName;
        @SerializedName("block_department_name")
        @Expose
        private String blockDepartmentName;
        @SerializedName("property_number")
        @Expose
        private String propertyNumber;

        @SerializedName("is_minor")
        @Expose
        private String is_minor;
        public String getIs_minor() {
            return is_minor;
        }


        public String getResidentId() {
            return residentId;
        }

        public void setResidentId(String residentId) {
            this.residentId = residentId;
        }

        public String getResidentName() {
            return residentName;
        }

        public void setResidentName(String residentName) {
            this.residentName = residentName;
        }

        public String getBlockDepartmentName() {
            return blockDepartmentName;
        }

        public void setBlockDepartmentName(String blockDepartmentName) {
            this.blockDepartmentName = blockDepartmentName;
        }

        public String getPropertyNumber() {
            return propertyNumber;
        }

        public void setPropertyNumber(String propertyNumber) {
            this.propertyNumber = propertyNumber;
        }

    }

}
