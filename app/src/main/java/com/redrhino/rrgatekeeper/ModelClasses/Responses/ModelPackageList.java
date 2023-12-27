package com.redrhino.rrgatekeeper.ModelClasses.Responses;

import com.google.gson.annotations.Expose;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class ModelPackageList {
    public ModelPackageList() {
    }
    @SerializedName("status")
    @Expose
    private Integer status;
    @SerializedName("auth_token")
    private String auth_token;
    @SerializedName("message")
    private String message;
    @SerializedName("data")
    @Expose
    private List<Datum> data = null;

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

        @SerializedName("company_name")
        @Expose
        private String companyName;
        @SerializedName("no_of_items")
        @Expose
        private String noOfItems;
        @SerializedName("type_of_item")
        @Expose
        private String typeOfItem;
        @SerializedName("resident_name")
        @Expose
        private String residentName;
        @SerializedName("block_department_name")
        @Expose
        private String blockDepartmentName;
        @SerializedName("property_unit_id")
        @Expose
        private String propertyUnitId;
        @SerializedName("property_number")
        @Expose
        private String propertyNumber;
        @SerializedName("status")
        @Expose
        private String status;
        @SerializedName("picture")
        @Expose
        private String picture;

        private String propertyDetails;

        public String getResident_package_id() {
            return resident_package_id;
        }

        @SerializedName("resident_package_id")
        @Expose
        private String resident_package_id;

        public String getOut_time() {
            return out_time;
        }

        public String getIn_time() {
            return in_time;
        }

        @SerializedName("out_time")
        @Expose
        private String out_time;
        @SerializedName("in_time")
        @Expose
        private String in_time;

        public String getCompanyName() {
            return companyName;
        }

        public void setCompanyName(String companyName) {
            this.companyName = companyName;
        }

        public String getNoOfItems() {
            return noOfItems;
        }

        public void setNoOfItems(String noOfItems) {
            this.noOfItems = noOfItems;
        }

        public String getTypeOfItem() {
            return typeOfItem;
        }

        public void setTypeOfItem(String typeOfItem) {
            this.typeOfItem = typeOfItem;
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

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public String getPicture() {
            return picture;
        }

        public void setPicture(String picture) {
            this.picture = picture;
        }

        public void setOut_time(String out_time) {
            this.out_time = out_time;
        }

        public void setIn_time(String in_time) {
            this.in_time = in_time;
        }

        public String getPropertyDetails() {
            return propertyDetails;
        }

        public void setPropertyDetails(String propertyDetails) {
            this.propertyDetails = propertyDetails;
        }
    }
}
