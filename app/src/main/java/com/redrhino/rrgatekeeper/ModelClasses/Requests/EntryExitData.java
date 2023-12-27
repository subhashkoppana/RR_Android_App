package com.redrhino.rrgatekeeper.ModelClasses.Requests;

import com.google.gson.annotations.SerializedName;

public class EntryExitData {

	public EntryExitData() {
	}
	@SerializedName("visitor_id")
	private String visitor_id;

	@SerializedName("guest_mobile")
	private String guestMobile;

	@SerializedName("property_unit_id")
	private String propertyUnitId;

	@SerializedName("invite_id")
	private String inviteId;

	@SerializedName("guest_name")
	private String guestName;

	@SerializedName("property")
	private String property;

	@SerializedName("block_department_name")
	private String block_department_name;

	public String getGuestMobile(){
		return guestMobile;
	}

	public String getPropertyUnitId(){
		return propertyUnitId;
	}

	public String getInviteId(){
		return inviteId;
	}

	public String getGuestName(){
		return guestName;
	}

	public String getProperty(){
		return property;
	}

	public String getVisitor_id() {
		return visitor_id;
	}

	public void setVisitor_id(String visitor_id) {
		this.visitor_id = visitor_id;
	}

	public String getBlock_department_name() {
		return block_department_name;
	}

	public void setBlock_department_name(String block_department_name) {
		this.block_department_name = block_department_name;
	}
}