package com.redrhino.rrgatekeeper.ModelClasses.Responses;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class ModelChildSateyList {
    public ModelChildSateyList() {
    }
    @SerializedName("status")
    @Expose
    private Integer status;
    @SerializedName("data")
    @Expose
    private List<Datum> data = null;
    @SerializedName("auth_token")
    @Expose
    private String auth_token;
    @SerializedName("message")
    @Expose
    private String message;

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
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

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public class Datum {

        @SerializedName("child_safety_id")
        @Expose
        private String childSafetyId;
        @SerializedName("closed_time")
        @Expose
        private String closed_time;
        @SerializedName("gate_status")
        @Expose
        private String gate_status;
        @SerializedName("accompanied_with")
        @Expose
        private String accompaniedWith;
        @SerializedName("child_name")
        @Expose
        private String childName;
        @SerializedName("message")
        @Expose
        private String message;
        @SerializedName("date")
        @Expose
        private String date;
        @SerializedName("created_time")
        @Expose
        private String createdTime;

        private String childDetail;

        public String getAuth_status() {
            return auth_status;
        }

        @SerializedName("auth_status")
        @Expose
        private String auth_status;

        @SerializedName("block_department_name")
        @Expose
        private String block_department_name;

        public String getBlock_department_name() {
            return block_department_name;
        }

        public String getProperty_number() {
            return property_number;
        }

        @SerializedName("property_number")
        @Expose
        private String property_number;

        public String getChildSafetyId() {
            return childSafetyId;
        }

        public void setChildSafetyId(String childSafetyId) {
            this.childSafetyId = childSafetyId;
        }

        public String getAccompaniedWith() {
            return accompaniedWith;
        }

        public void setAccompaniedWith(String accompaniedWith) {
            this.accompaniedWith = accompaniedWith;
        }

        public String getChildName() {
            return childName;
        }

        public void setChildName(String childName) {
            this.childName = childName;
        }

        public String getMessage() {
            return message;
        }

        public void setMessage(String message) {
            this.message = message;
        }

        public String getDate() {
            return date;
        }

        public void setDate(String date) {
            this.date = date;
        }

        public String getCreatedTime() {
            return createdTime;
        }

        public void setCreatedTime(String createdTime) {
            this.createdTime = createdTime;
        }

        public String getChildDetail() {
            return childDetail;
        }

        public void setChildDetail(String childDetail) {
            this.childDetail = childDetail;
        }

        public String getGate_status() {
            return gate_status;
        }

        public void setGate_status(String gate_status) {
            this.gate_status = gate_status;
        }

        public String getClosed_time() {
            return closed_time;
        }

        public void setClosed_time(String closed_time) {
            this.closed_time = closed_time;
        }
    }
}
