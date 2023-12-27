package com.redrhino.rrgatekeeper.ServerResponses;

import android.app.Dialog;
import android.content.Intent;
import android.util.Log;

import androidx.annotation.NonNull;

import com.google.gson.Gson;

import com.redrhino.rrgatekeeper.Activities.ChangePasswordActivity;
import com.redrhino.rrgatekeeper.Activities.LoginActivity;
import com.redrhino.rrgatekeeper.ModelClasses.Requests.LoginRequest;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.LoginResponse;
import com.redrhino.rrgatekeeper.R;
import com.redrhino.rrgatekeeper.Utils.Apputils;
import com.redrhino.rrgatekeeper.Utils.SharedPreference;
import com.redrhino.rrgatekeeper.WebUtils.ApiService;
import com.redrhino.rrgatekeeper.WebUtils.Apiclient;
import com.redrhino.rrgatekeeper.WebUtils.CallbackWithRetry;

import org.json.JSONObject;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Response;

public class LoginInteractor {

    private LoginActivity context;
    private LoginInteractor.LoginListener loginListener;
    private final String TAG = this.getClass().getSimpleName();


    public LoginInteractor(LoginActivity loginActivity) {

        context = loginActivity;
    }

    public void setListener(LoginInteractor.LoginListener listener) {

        loginListener = listener;

    }

    public void login(LoginRequest loginRequest) {

        if (context.isNetworkConnected()) {

            ApiService apiService = Apiclient.getRetrofit().create(ApiService.class);
            Log.e(TAG, "LOGIN INPUT::" + new Gson().toJson(loginRequest));
            Call<LoginResponse> call = apiService.loginUser(loginRequest);
            call.enqueue(new CallbackWithRetry<LoginResponse>() {

                @Override
                public void onResponse(@NonNull Call<LoginResponse> call, @NonNull Response<LoginResponse> response) {
                    context.hideProgress();
                    Log.e(TAG, "LOGIN RESPONSE::" + response.body());
                    try {
                        LoginResponse loginResponse = response.body();
                        if (loginResponse != null) {
                            if (loginResponse.getStatus() == apiService.REQUEST_SUCCESS) {

                                Log.e(TAG, "LOGIN RESPONSE::" + new Gson().toJson(response.body()));
                                if(loginResponse.getData().getIs_password_updated().equals("Yes")) {
                                    loginListener.bindUserInfo(loginResponse);


                                    Apputils.setPref(context.getString(R.string.pref_security_person_id), loginResponse.getData().getSecurity_person_id(), context);
                                    Apputils.setPref(context.getString(R.string.pref_site_id), loginResponse.getData().getSite_id(), context);

                                    SharedPreference.setStringPreference(context,"SECURITYID",loginResponse.getData().getSecurity_person_id());
                                    SharedPreference.setStringPreference(context,"SITEID",loginResponse.getData().getSite_id());

                                }else{
                                    Intent i=new Intent(context,ChangePasswordActivity.class);
                                    i.putExtra("from","firsttimelogin");
                                    i.putExtra("security_personid",loginResponse.getData().getSecurity_person_id());
                                    i.putExtra("authtoken",loginResponse.getData().getAuth_token());
                                    context.startActivity(i);
                                }

                            }  else {
                                loginListener.onFailure(loginResponse.getMessage());
                            }
                        } else {

                            loginListener.onFailure();
                        }
                    } catch (Exception e) {

                        Log.e(TAG, "LOGIN RESPONSE::" +e.getMessage());
                        loginListener.onFailure();
                    }
                }

                @Override
                public void onFailedAfterRetry(Throwable t) {
                    context.hideProgress();
                    Log.e(TAG, "LOGIN RESPONSE::" +t.getMessage());
                    loginListener.onFailure();
                }
            });
        } else {

            context.hideProgress();
            loginListener.onFailure("Please check your Network connection");
        }

    }

    public void forgotPassword(String email, Dialog forgetPasswordDialogue) {

        if (context.isNetworkConnected()) {

            ApiService apiService = Apiclient.getRetrofit().create(ApiService.class);
            Log.e(TAG, "FORGOT PASSWORD INPUT::" + email);
            Call<ResponseBody> call = apiService.forgotpassword(email);
            call.enqueue(new CallbackWithRetry<ResponseBody>() {

                @Override
                public void onResponse(@NonNull Call<ResponseBody> call, @NonNull Response<ResponseBody> response) {

                    try {
                        String jsonstr = response.body().string();
                        Log.e(TAG, "FORGOT PASSWORD RESPONSE::" + jsonstr);
                        if (jsonstr != null) {

                            JSONObject jsonObject = new JSONObject(jsonstr);
                            String req_message = jsonObject.getString("message");
                            int req_status = jsonObject.getInt("status");
                            if (req_status == ApiService.REQUEST_SUCCESS) {
                                forgetPasswordDialogue.dismiss();
                                loginListener.onValidateEmail(req_message);

                            }   else {

                                loginListener.onFailure(jsonObject.getString("message"));
                            }
                        } else {
                            loginListener.onFailure();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        loginListener.onFailure();
                    }

                }

                @Override
                public void onFailedAfterRetry(Throwable t) {

                    loginListener.onFailure();
                }
            });
        } else {

            context.hideProgress();
            loginListener.onFailure("Please check your Network connection");
        }
    }


    public interface LoginListener {

        void onFailure();

        void onFailure(String message);

        void bindUserInfo(LoginResponse responseBody);

        void onValidateEmail(String message);

    }
}
