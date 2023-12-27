package com.redrhino.rrgatekeeper.ModelClasses.Responses;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class ModelMaterialInList {

    public ModelMaterialInList() {
    }
    @SerializedName("status")
    @Expose
    private Integer status;
    @SerializedName("message")
    @Expose
    private String message;
    @SerializedName("data")
    @Expose
    private List<ModelMaterialInList.Datum> data = null;
    @SerializedName("auth_token")
    @Expose
    private String auth_token;


    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public List<ModelMaterialInList.Datum> getData() {
        return data;
    }

    public void setData(List<ModelMaterialInList.Datum> data) {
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

        @SerializedName("resident_name")
        @Expose
        private String residentName;
        @SerializedName("staff_name")
        @Expose
        private String staff_name;
        @SerializedName("vehicle_no")
        @Expose
        private String vehicleNo;
        @SerializedName("material_carrying")
        @Expose
        private String materialCarrying;

        private String out_person;
        @SerializedName("picture")
        private String picture;


        private String site_admin_approved;

        public String getDocument_id() {
            return document_id;
        }

        public void setDocument_id(String document_id) {
            this.document_id = document_id;
        }

        public void setRequest_id(String request_id) {
            this.request_id = request_id;
        }

        @SerializedName("document_id")
        @Expose
        private String document_id;

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        @SerializedName("status")
        @Expose
        private String status;


        public String getRequest_id() {
            return request_id;
        }

        @SerializedName("request_id")
        @Expose
        private String request_id;

        public String getResidentName() {
            return residentName;
        }

        public void setResidentName(String residentName) {
            this.residentName = residentName;
        }

        public String getVehicleNo() {
            return vehicleNo;
        }

        public void setVehicleNo(String vehicleNo) {
            this.vehicleNo = vehicleNo;
        }

        public String getMaterialCarrying() {
            return materialCarrying;
        }

        public void setMaterialCarrying(String materialCarrying) {
            this.materialCarrying = materialCarrying;
        }

        public String getStaff_name() {
            return staff_name;
        }

        public void setStaff_name(String staff_name) {
            this.staff_name = staff_name;
        }

        public String getSite_admin_approved() {
            return site_admin_approved;
        }

        public void setSite_admin_approved(String site_admin_approved) {
            this.site_admin_approved = site_admin_approved;
        }

        public String getOut_person() {
            return out_person;
        }

        public void setOut_person(String out_person) {
            this.out_person = out_person;
        }

        public String getPicture() {
            return picture;
        }

        public void setPicture(String picture) {
            this.picture = picture;
        }
    }

}
