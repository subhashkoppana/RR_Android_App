package com.redrhino.rrgatekeeper.ModelClasses.Requests;

import com.google.gson.annotations.SerializedName;

public class SubmitVisitorDetails {

	public SubmitVisitorDetails() {
	}
	@SerializedName("visitor_id")
	private String visitor_id;

	@SerializedName("vehicle_number")
	private String vehicle_number;

	@SerializedName("security_person_id")
	private String security_person_id;



	public String getVisitor_id() {
		return visitor_id;
	}

	public void setVisitor_id(String visitor_id) {
		this.visitor_id = visitor_id;
	}

	public String getSecurity_person_id() {
		return security_person_id;
	}

	public void setSecurity_person_id(String security_person_id) {
		this.security_person_id = security_person_id;
	}

	public String getVehicle_number() {
		return vehicle_number;
	}

	public void setVehicle_number(String vehicle_number) {
		this.vehicle_number = vehicle_number;
	}
}