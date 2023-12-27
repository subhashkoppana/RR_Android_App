package com.redrhino.rrgatekeeper.ServerResponses;

import android.content.Intent;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.google.gson.Gson;
import com.redrhino.rrgatekeeper.Activities.LoginActivity;
import com.redrhino.rrgatekeeper.Activities.VisitorRequestActivity;
import com.redrhino.rrgatekeeper.ModelClasses.Requests.ServiceAgentRequest;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.PropertiesResponse;
import com.redrhino.rrgatekeeper.WebUtils.ApiService;
import com.redrhino.rrgatekeeper.WebUtils.Apiclient;
import com.redrhino.rrgatekeeper.WebUtils.CallbackWithRetry;

import org.json.JSONObject;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Response;

public class ServiceAgentReqInteractor {

    private VisitorRequestActivity context;
    private ServiceAgentReqInteractor.ServiceAgentReqListener serviceAgentReqListener;
    private final String TAG = this.getClass().getSimpleName();

    public ServiceAgentReqInteractor(VisitorRequestActivity visitorRequestActivity) {

        context = visitorRequestActivity;
    }

    public void setListener(ServiceAgentReqInteractor.ServiceAgentReqListener listener) {

        serviceAgentReqListener = listener;
    }

    public void getProperties(String site_id, String sec_id, VisitorRequestActivity visitorRequestActivity) {

        if (context.isNetworkConnected()) {

            ApiService apiService = Apiclient.getRetrofit().create(ApiService.class);
            Log.e(TAG, "PROPERTIES LIST INPUT::" + site_id);
            Call<PropertiesResponse> call = apiService.getProperties(site_id,sec_id);
            call.enqueue(new CallbackWithRetry<PropertiesResponse>() {

                @Override
                public void onResponse(@NonNull Call<PropertiesResponse> call, @NonNull Response<PropertiesResponse> response) {

                    try {
                        PropertiesResponse  propertiesResponse = response.body();
                        if (propertiesResponse != null) {
                            if(!propertiesResponse.getAuth_token().equals(visitorRequestActivity.loginResponse.getAuth_token())){


                                         logout(context.loginResponse.getData().getSecurity_person_id());


                            }else
                            if (propertiesResponse.getStatus() == apiService.REQUEST_SUCCESS) {

                                Log.e(TAG, "PROPERTIES LIST RESPONSE::" + new Gson().toJson(response.body()));
                                serviceAgentReqListener.bindProperties(propertiesResponse);

                            } else {

                                serviceAgentReqListener.onFailure(propertiesResponse.getMessage());
                            }
                        } else {

                            serviceAgentReqListener.onFailure();
                        }
                    } catch (Exception e) {

                        e.printStackTrace();
                        serviceAgentReqListener.onFailure();
                    }

                }

                @Override
                public void onFailedAfterRetry(Throwable t) {

                    serviceAgentReqListener.onFailure();
                }
            });
        } else {

            context.hideProgress();
            serviceAgentReqListener.onFailure("Please check your Network connection");
        }

    }

    public void logout(String security_person_id) {

        context.hideProgress();
        if (context.isNetworkConnected()) {
            Toast.makeText(context, "Invalid session or Session Expired", Toast.LENGTH_SHORT).show();
            context.userPrefs.clearPreferences();
            Intent login = new Intent(context, LoginActivity.class);
            login.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            context.startActivity(login);
            context.finish();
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

    public void sendServiceagentRequest(ServiceAgentRequest serviceAgentRequest, VisitorRequestActivity homepageActivity) {

        if (context.isNetworkConnected()) {

            ApiService apiService = Apiclient.getRetrofit().create(ApiService.class);
            Log.e(TAG, "SERVICE AGENT REQUEST INPUT::" + new Gson().toJson(serviceAgentRequest));
            Call<ResponseBody> call = apiService.serviceAgentRequest(serviceAgentRequest);
            call.enqueue(new CallbackWithRetry<ResponseBody>() {

                @Override
                public void onResponse(@NonNull Call<ResponseBody> call, @NonNull Response<ResponseBody> response) {

                    try {
                        String jsonstr = response.body().string();
                        Log.e(TAG, "SERVICE AGENT RESPONSE::" + jsonstr);
                        if (jsonstr != null) {

                            JSONObject jsonObject = new JSONObject(jsonstr);
                            String req_message = jsonObject.getString("message");
                            int req_status = jsonObject.getInt("status");
                            if(!jsonObject.getString("auth_token").equals(homepageActivity.loginResponse.getAuth_token())){

                                    logout(context.loginResponse.getData().getSecurity_person_id());


                            }else
                            if (req_status == ApiService.REQUEST_SUCCESS) {

                                serviceAgentReqListener.onRequestSent(req_message);

                            } else {

                                serviceAgentReqListener.onFailure(jsonObject.getString("message"));
                            }
                        } else {
                            serviceAgentReqListener.onFailure();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        serviceAgentReqListener.onFailure();
                    }

                }

                @Override
                public void onFailedAfterRetry(Throwable t) {

                    serviceAgentReqListener.onFailure();
                }
            });
        } else {

            context.hideProgress();
            serviceAgentReqListener.onFailure("Please check your Network connection");
        }
    }


    public interface ServiceAgentReqListener {

        void onFailure();

        void onFailure(String message);

        void onRequestSent(String message);

        void bindProperties(PropertiesResponse propertiesResponse);

    }
}
