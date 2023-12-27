package com.redrhino.rrgatekeeper.ModelClasses;

import com.google.gson.annotations.SerializedName;

public class Guest {

    public Guest() {
    }
    @SerializedName("guest_name")
    private String guest_name;

    @SerializedName("guest_mobile")
    private String guest_mobile;

    @SerializedName("property")
    private String property;

    public String getGuest_name() {
        return guest_name;
    }

    public void setGuest_name(String guest_name) {
        this.guest_name = guest_name;
    }

    public String getGuest_mobile() {
        return guest_mobile;
    }

    public void setGuest_mobile(String guest_mobile) {
        this.guest_mobile = guest_mobile;
    }

    public String getProperty() {
        return property;
    }

    public void setProperty(String property) {
        this.property = property;
    }
}
