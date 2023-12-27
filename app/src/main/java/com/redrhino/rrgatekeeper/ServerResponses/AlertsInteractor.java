package com.redrhino.rrgatekeeper.ServerResponses;

import android.util.Log;

import androidx.annotation.NonNull;

import com.google.gson.Gson;
import com.redrhino.rrgatekeeper.Activities.HomepageActivity;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.AlertsResponse;
import com.redrhino.rrgatekeeper.WebUtils.ApiService;
import com.redrhino.rrgatekeeper.WebUtils.Apiclient;
import com.redrhino.rrgatekeeper.WebUtils.CallbackWithRetry;

import org.json.JSONObject;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Response;

public class AlertsInteractor {

    private HomepageActivity context;
    private AlertsInteractor.AlertsListener alertsListener;
    private final String TAG = this.getClass().getSimpleName();

    public AlertsInteractor(HomepageActivity homepageActivity) {

        context = homepageActivity;
    }

    public void setListener(AlertsInteractor.AlertsListener listener) {

        alertsListener = listener;
    }

    public void getAlerts_list(String site_id,String sec_id,HomepageActivity homepageActivity) {

        if (context.isNetworkConnected()) {

            ApiService apiService = Apiclient.getRetrofit().create(ApiService.class);
            Log.e(TAG, "ALERTS LIST INPUT::" + site_id);
            Call<AlertsResponse> call = apiService.alerts_list(site_id,sec_id);
            call.enqueue(new CallbackWithRetry<AlertsResponse>() {

                @Override
                public void onResponse(@NonNull Call<AlertsResponse> call, @NonNull Response<AlertsResponse> response) {

                    try {
                        AlertsResponse alertsResponse = response.body();
                        if (alertsResponse != null) {
                            if(!response.body().getAuth_token().equals(homepageActivity.loginResponse.getAuth_token())){


                                    homepageActivity.homePageInteractor.logout1(homepageActivity.loginResponse.getData().getSecurity_person_id());

                            }
                            if (alertsResponse.getStatus() == apiService.REQUEST_SUCCESS) {

                                Log.e(TAG, "ALERTS LIST RESPONSE::" + new Gson().toJson(response.body()));
                                alertsListener.bindAlerts(alertsResponse);

                            } else {

                                alertsListener.onFailure(alertsResponse.getMessage());
                            }
                        } else {

                            alertsListener.onFailure();
                        }
                    } catch (Exception e) {

                        e.printStackTrace();
                        alertsListener.onFailure();
                    }

                }

                @Override
                public void onFailedAfterRetry(Throwable t) {

                    alertsListener.onFailure();
                }
            });
        } else {

            context.hideProgress();
            alertsListener.onFailure("Please check your Network connection");
        }
    }

    public void updateAlertStatus(String sos_id, String status,HomepageActivity homepageActivity) {

        if (context.isNetworkConnected()) {

            ApiService apiService = Apiclient.getRetrofit().create(ApiService.class);
            Log.e(TAG, "UPDATE ALERT INPUT::" + sos_id + "_________" + status);
            Call<ResponseBody> call = apiService.alert_status(sos_id, status,context.loginResponse.getData().getSecurity_person_id());
            call.enqueue(new CallbackWithRetry<ResponseBody>() {

                @Override
                public void onResponse(@NonNull Call<ResponseBody> call, @NonNull Response<ResponseBody> response) {

                    try {
                        String jsonstr = response.body().string();
                        Log.e(TAG, "UPDATE ALERT RESPONSE::" + jsonstr);
                        if (jsonstr != null) {

                            JSONObject jsonObject = new JSONObject(jsonstr);
                            String req_message = jsonObject.getString("message");
                            int req_status = jsonObject.getInt("status");
                            if(!jsonObject.getString("auth_token").equals(homepageActivity.loginResponse.getAuth_token())){

                                homepageActivity.homePageInteractor.logout1(homepageActivity.loginResponse.getData().getSecurity_person_id());

                            }
                            if (req_status == ApiService.REQUEST_SUCCESS) {

                                alertsListener.onStatusUpdated(req_message);

                            }  else {

                                alertsListener.onFailure(jsonObject.getString("message"));
                            }
                        } else {
                            alertsListener.onFailure();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        alertsListener.onFailure();
                    }

                }

                @Override
                public void onFailedAfterRetry(Throwable t) {

                    alertsListener.onFailure();
                }
            });
        } else {

            context.hideProgress();
            alertsListener.onFailure("Please check your Network connection");
        }
    }

    public interface AlertsListener {

        void onFailure();

        void onFailure(String message);

        void bindAlerts(AlertsResponse alertsResponse);

        void onStatusUpdated(String req_message);
    }
}
