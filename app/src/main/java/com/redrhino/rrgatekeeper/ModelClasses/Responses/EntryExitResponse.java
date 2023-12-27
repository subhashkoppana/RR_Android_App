package com.redrhino.rrgatekeeper.ModelClasses.Responses;

import com.google.gson.annotations.SerializedName;
import com.redrhino.rrgatekeeper.ModelClasses.Requests.EntryExitData;

public class EntryExitResponse{

	public EntryExitResponse() {
	}
	@SerializedName("data")
	private EntryExitData data;

	@SerializedName("message")
	private String message;

	@SerializedName("status")
	private int status;

	@SerializedName("action")
	private String action;

	@SerializedName("auth_token")
	private String auth_token;
	public EntryExitData getData(){
		return data;
	}

	public String getMessage(){
		return message;
	}

	public int getStatus(){
		return status;
	}

	public String getAuth_token() {
		return auth_token;
	}

	public void setAuth_token(String auth_token) {
		this.auth_token = auth_token;
	}

	public String getAction() {
		return action;
	}

	public void setAction(String action) {
		this.action = action;
	}
}