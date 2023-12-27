package com.redrhino.rrgatekeeper.ServerResponses;

import android.content.Intent;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.redrhino.rrgatekeeper.Activities.ChangePasswordActivity;
import com.redrhino.rrgatekeeper.Activities.LoginActivity;
import com.redrhino.rrgatekeeper.WebUtils.ApiService;
import com.redrhino.rrgatekeeper.WebUtils.Apiclient;
import com.redrhino.rrgatekeeper.WebUtils.CallbackWithRetry;

import org.json.JSONObject;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Response;

public class UpdatePasswordInteractor {

    private ChangePasswordActivity context;
    private UpdatePasswordInteractor.UpdatePasswordListener updatePasswordListener;
    private final String TAG = this.getClass().getSimpleName();

    public UpdatePasswordInteractor(ChangePasswordActivity changePasswordActivity) {

        context = changePasswordActivity;
    }

    public void setListener(UpdatePasswordInteractor.UpdatePasswordListener listener) {

        updatePasswordListener = listener;
    }

    public void updatePassword(String from,String security_person_id,String oldpassword, String password
            ,ChangePasswordActivity changePasswordActivity,String authToken) {

        if (context.isNetworkConnected()) {

            ApiService apiService = Apiclient.getRetrofit().create(ApiService.class);
            Log.e(TAG, "CHANGE PASSWORD INPUT::" + security_person_id+"___"+password);
            Call<ResponseBody> call = apiService.change_password(security_person_id,password,oldpassword);
            call.enqueue(new CallbackWithRetry<ResponseBody>() {

                @Override
                public void onResponse(@NonNull Call<ResponseBody> call, @NonNull Response<ResponseBody> response) {

                    try {
                        String jsonstr = response.body().string();
                        Log.e(TAG, "CHANGE PASSWORD RESPONSE::" + jsonstr);
                        if (jsonstr != null) {

                            JSONObject jsonObject = new JSONObject(jsonstr);
                            String req_message = jsonObject.getString("message");
                            int req_status = jsonObject.getInt("status");
                            if (req_status == ApiService.REQUEST_SUCCESS) {

                                if(from.equals("firsttimelogin")){
                                    logout(security_person_id,req_message+" Login Again");
                                }else {
                                    if (!jsonObject.getString("auth_token").equals(authToken)) {
                                            logout(context.userPrefs.getLoginResponse().getData().getSecurity_person_id(),
                                                    "Invalid session or Session Expired");
                                        return;
                                    }
                                    updatePasswordListener.updatePassword(from,req_message);
                                }
                            } else {

                                updatePasswordListener.onFailure(jsonObject.getString("message"));
                            }
                        } else {
                            updatePasswordListener.onFailure();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        updatePasswordListener.onFailure();
                    }

                }

                @Override
                public void onFailedAfterRetry(Throwable t) {

                    updatePasswordListener.onFailure();
                }
            });
        } else {

            context.hideProgress();
            updatePasswordListener.onFailure("Please check your Network connection");
        }
    }

    public void logout(String security_person_id,String msg) {

        context.hideProgress();
        context.showProgress("Please wait...");
        if (context.isNetworkConnected()) {

            ApiService apiService = Apiclient.getRetrofit().create(ApiService.class);
            Call<ResponseBody> call = apiService.logout(security_person_id);
            call.enqueue(new CallbackWithRetry<ResponseBody>() {

                @Override
                public void onResponse(@NonNull Call<ResponseBody> call, @NonNull Response<ResponseBody> response) {
                    context.hideProgress();
                    try {
                        String jsonstr = response.body().string();
                        if (jsonstr != null) {
                            JSONObject jsonObject = new JSONObject(jsonstr);
                            String req_message = jsonObject.getString("message");
                            int req_status = jsonObject.getInt("status");
                            if (req_status == ApiService.REQUEST_SUCCESS) {
                                Toast.makeText(context, req_message, Toast.LENGTH_SHORT).show();
                                context.userPrefs.clearPreferences();
                                Intent login = new Intent(context, LoginActivity.class);
                                login.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                                context.startActivity(login);
                                context.finish();
                            } else{
                                onFailure1( req_message);
                            }

                        } else {
                            onFailure1();
                        }

                    } catch (Exception e) {


                        e.printStackTrace();
                        onFailure1();
                    }

                }

                @Override
                public void onFailedAfterRetry(Throwable t) {
                    context.hideProgress();
                    onFailure1();
                }
            });
        } else {

            context.hideProgress();
            onFailure1("Please check your Network connection");
        }

    }


    public void onFailure1() {

        context.hideProgress();
        context.showToastMessage(context, "Something went wrong. Please try again.");
    }

    public void onFailure1( String message) {

        context.hideProgress();
        context.showToastMessage(context, message);
    }

    public interface UpdatePasswordListener {

        void onFailure();

        void onFailure(String message);

        void updatePassword(String from, String message);
    }
}
