package com.redrhino.rrgatekeeper.ModelClasses.Responses;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class ModelPropertyList {

    public ModelPropertyList() {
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

        @SerializedName("property_unit_id")
        @Expose
        private String propertyUnitId;
        @SerializedName("property_number")
        @Expose
        private String propertyNumber;
        @SerializedName("block_department_name")
        @Expose
        private String block_department_name;

        public String getPropertyUnitId() {
            return propertyUnitId;
        }

        public void setPropertyUnitId(String propertyUnitId) {
            this.propertyUnitId = propertyUnitId;
        }

        public String getPropertyNumber() {
            return propertyNumber;
        }

        public void setPropertyNumber(String propertyNumber) {
            this.propertyNumber = propertyNumber;
        }

        public String getBlock_department_name() {
            return block_department_name;
        }

        public void setBlock_department_name(String block_department_name) {
            this.block_department_name = block_department_name;
        }
    }

}
