package com.redrhino.rrgatekeeper.notifications.model;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;
import java.util.List;

public class NotificationsResponse implements Serializable {


    public NotificationsResponse() {
    }

    private List<Data> data;

    @SerializedName("pending_guest_requests")
    private List<PendingGuestRequests> pending_guest_requests;

    @SerializedName("pending_child_requests")
    private List<PendingChildRequests> pending_child_requests;
    private String message;
    private String auth_token;

    @SerializedName("pending_requests_count")
    private int pending_requests_count;
    private int status;

    public List<Data> getData() {
        return data;
    }

    public void setData(List<Data> data) {
        this.data = data;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getAuth_token() {
        return auth_token;
    }

    public void setAuth_token(String auth_token) {
        this.auth_token = auth_token;
    }

    public int getPending_requests_count() {
        return pending_requests_count;
    }

    public void setPending_requests_count(int pending_requests_count) {
        this.pending_requests_count = pending_requests_count;
    }

    public List<PendingGuestRequests> getPending_guest_requests() {
        return pending_guest_requests;
    }

    public void setPending_guest_requests(List<PendingGuestRequests> pending_guest_requests) {
        this.pending_guest_requests = pending_guest_requests;
    }

    public List<PendingChildRequests> getPending_child_requests() {
        return pending_child_requests;
    }

    public void setPending_child_requests(List<PendingChildRequests> pending_child_requests) {
        this.pending_child_requests = pending_child_requests;
    }

    public static class Data implements Serializable {
        private String status;
        private String created_time;
        private String notification_description;
        private String notification_title;
        private String receiver_role;
        private String receiver_id;
        private String sender_role;
        private String sender_id;
        private String site_id;
        private String notification_id;

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public String getCreated_time() {
            return created_time;
        }

        public void setCreated_time(String created_time) {
            this.created_time = created_time;
        }

        public String getNotification_description() {
            return notification_description;
        }

        public void setNotification_description(String notification_description) {
            this.notification_description = notification_description;
        }

        public String getNotification_title() {
            return notification_title;
        }

        public void setNotification_title(String notification_title) {
            this.notification_title = notification_title;
        }

        public String getReceiver_role() {
            return receiver_role;
        }

        public void setReceiver_role(String receiver_role) {
            this.receiver_role = receiver_role;
        }

        public String getReceiver_id() {
            return receiver_id;
        }

        public void setReceiver_id(String receiver_id) {
            this.receiver_id = receiver_id;
        }

        public String getSender_role() {
            return sender_role;
        }

        public void setSender_role(String sender_role) {
            this.sender_role = sender_role;
        }

        public String getSender_id() {
            return sender_id;
        }

        public void setSender_id(String sender_id) {
            this.sender_id = sender_id;
        }

        public String getSite_id() {
            return site_id;
        }

        public void setSite_id(String site_id) {
            this.site_id = site_id;
        }

        public String getNotification_id() {
            return notification_id;
        }

        public void setNotification_id(String notification_id) {
            this.notification_id = notification_id;
        }
    }
    public static class PendingGuestRequests implements Serializable {

        private String notification_id;
        private String visitor_id;
        private String role;
        private String visitor_type;
        private String purpose_of_visit;
        private String visitor_name;
        private String country_code;
        private String visitor_mobile;
        private String vehicle_number;
        private String picture;
        private String passcode;
        private String security_person_id;
        private String entry_time;
        private String exit_time;
        private String status;
        private String invite_id;
        private String reject_reason;
        private String resident_name;

        private String block_department_name;
        private String property_number;

        public String getVisitor_id() {
            return visitor_id;
        }

        public void setVisitor_id(String visitor_id) {
            this.visitor_id = visitor_id;
        }

        public String getRole() {
            return role;
        }

        public void setRole(String role) {
            this.role = role;
        }

        public String getVisitor_name() {
            return visitor_name;
        }

        public void setVisitor_name(String visitor_name) {
            this.visitor_name = visitor_name;
        }

        public String getCountry_code() {
            return country_code;
        }

        public void setCountry_code(String country_code) {
            this.country_code = country_code;
        }

        public String getVisitor_mobile() {
            return visitor_mobile;
        }

        public void setVisitor_mobile(String visitor_mobile) {
            this.visitor_mobile = visitor_mobile;
        }

        public String getVehicle_number() {
            return vehicle_number;
        }

        public void setVehicle_number(String vehicle_number) {
            this.vehicle_number = vehicle_number;
        }

        public String getPicture() {
            return picture;
        }

        public void setPicture(String picture) {
            this.picture = picture;
        }

        public String getEntry_time() {
            return entry_time;
        }

        public void setEntry_time(String entry_time) {
            this.entry_time = entry_time;
        }

        public String getExit_time() {
            return exit_time;
        }

        public void setExit_time(String exit_time) {
            this.exit_time = exit_time;
        }

        public String getStatus() {
            return status;
        }

        public void setStatus(String status) {
            this.status = status;
        }

        public String getVisitor_type() {
            return visitor_type;
        }

        public void setVisitor_type(String visitor_type) {
            this.visitor_type = visitor_type;
        }

        public String getPurpose_of_visit() {
            return purpose_of_visit;
        }

        public void setPurpose_of_visit(String purpose_of_visit) {
            this.purpose_of_visit = purpose_of_visit;
        }

        public String getPasscode() {
            return passcode;
        }

        public void setPasscode(String passcode) {
            this.passcode = passcode;
        }

        public String getSecurity_person_id() {
            return security_person_id;
        }

        public void setSecurity_person_id(String security_person_id) {
            this.security_person_id = security_person_id;
        }

        public String getInvite_id() {
            return invite_id;
        }

        public void setInvite_id(String invite_id) {
            this.invite_id = invite_id;
        }

        public String getReject_reason() {
            return reject_reason;
        }

        public void setReject_reason(String reject_reason) {
            this.reject_reason = reject_reason;
        }

        public String getResident_name() {
            return resident_name;
        }

        public void setResident_name(String resident_name) {
            this.resident_name = resident_name;
        }

        public String getBlock_department_name() {
            return block_department_name;
        }

        public void setBlock_department_name(String block_department_name) {
            this.block_department_name = block_department_name;
        }

        public String getProperty_number() {
            return property_number;
        }

        public void setProperty_number(String property_number) {
            this.property_number = property_number;
        }

        public String getNotification_id() {
            return notification_id;
        }

        public void setNotification_id(String notification_id) {
            this.notification_id = notification_id;
        }
    }

    public static class PendingChildRequests implements Serializable {

        private String child_safety_id;
        private String accompanied_with;
        private String child_name;
        private String message;
        private String date;
        private String created_time;
        private String status;
        private String security_person_id;
        private String resident_name;
        private String child_photo;
        private String location_name;


        public String getChild_safety_id() {
            return child_safety_id;
        }

        public void setChild_safety_id(String child_safety_id) {
            this.child_safety_id = child_safety_id;
        }

        public String getAccompanied_with() {
            return accompanied_with;
        }

        public void setAccompanied_with(String accompanied_with) {
            this.accompanied_with = accompanied_with;
        }

        public String getChild_name() {
            return child_name;
        }

        public void setChild_name(String child_name) {
            this.child_name = child_name;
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


        public String getSecurity_person_id() {
            return security_person_id;
        }

        public void setSecurity_person_id(String security_person_id) {
            this.security_person_id = security_person_id;
        }

        public String getResident_name() {
            return resident_name;
        }

        public void setResident_name(String resident_name) {
            this.resident_name = resident_name;
        }

        public String getChild_photo() {
            return child_photo;
        }

        public void setChild_photo(String child_photo) {
            this.child_photo = child_photo;
        }

        public String getLocation_name() {
            return location_name;
        }

        public void setLocation_name(String location_name) {
            this.location_name = location_name;
        }
    }
}
