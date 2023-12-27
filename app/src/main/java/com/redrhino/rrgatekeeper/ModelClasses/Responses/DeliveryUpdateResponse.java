package com.redrhino.rrgatekeeper.ModelClasses.Responses;

import com.google.gson.annotations.SerializedName;
import com.redrhino.rrgatekeeper.ModelClasses.Requests.EntryExitData;

public class DeliveryUpdateResponse {

	public DeliveryUpdateResponse() {
	}
	@SerializedName("data")
	private EntryExitData data;

	@SerializedName("message")
	private String message;

	@SerializedName("auth_token")
	private String auth_token;

	@SerializedName("status")
	private int status;

	@SerializedName("out_time")
	private String out_time;

	public EntryExitData getData(){
		return data;
	}

	public String getMessage(){
		return message;
	}

	public int getStatus(){
		return status;
	}

	public String getOut_time() {
		return out_time;
	}

	public void setOut_time(String out_time) {
		this.out_time = out_time;
	}

	public String getAuth_token() {
		return auth_token;
	}

	public void setAuth_token(String auth_token) {
		this.auth_token = auth_token;
	}
}