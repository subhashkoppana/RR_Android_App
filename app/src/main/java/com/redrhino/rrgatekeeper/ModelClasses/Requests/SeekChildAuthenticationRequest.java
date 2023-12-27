package com.redrhino.rrgatekeeper.ModelClasses.Requests;

import com.google.gson.annotations.SerializedName;


public class SeekChildAuthenticationRequest {


    public SeekChildAuthenticationRequest() {
    }
    @SerializedName("security_person_id")
    private String security_person_id;

    @SerializedName("resident_id")
    private String resident_id;

    @SerializedName("location_name")
    private String location_name;

    @SerializedName("child_id")
    private String child_id;

    @SerializedName("property_unit_id")
    private String property_unit_id;

    @SerializedName("accompanied_with")
    private String accompanied_with;

    @SerializedName("description")
    private String description;

    @SerializedName("site_id")
    private String site_id;


    public String getResident_id() {
        return resident_id;
    }

    public void setResident_id(String resident_id) {
        this.resident_id = resident_id;
    }

    public String getLocation_name() {
        return location_name;
    }

    public void setLocation_name(String location_name) {
        this.location_name = location_name;
    }

    public String getChild_id() {
        return child_id;
    }

    public void setChild_id(String child_id) {
        this.child_id = child_id;
    }

    public String getProperty_unit_id() {
        return property_unit_id;
    }

    public void setProperty_unit_id(String property_unit_id) {
        this.property_unit_id = property_unit_id;
    }

    public String getAccompanied_with() {
        return accompanied_with;
    }

    public void setAccompanied_with(String accompanied_with) {
        this.accompanied_with = accompanied_with;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getSite_id() {
        return site_id;
    }

    public void setSite_id(String site_id) {
        this.site_id = site_id;
    }

    public String getSecurity_person_id() {
        return security_person_id;
    }

    public void setSecurity_person_id(String security_person_id) {
        this.security_person_id = security_person_id;
    }
}
