package com.redrhino.rrgatekeeper.ModelClasses.Responses;

import com.google.gson.annotations.SerializedName;

public class SeekAuthResponse {

	public SeekAuthResponse() {
	}

	@SerializedName("message")
	private String message;

	@SerializedName("status")
	private int status;

	@SerializedName("auth_token")
	private String auth_token;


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
}