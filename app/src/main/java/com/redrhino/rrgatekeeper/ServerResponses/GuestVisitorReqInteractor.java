package com.redrhino.rrgatekeeper.ServerResponses;

import android.content.Intent;
import android.util.Log;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.google.gson.Gson;
import com.redrhino.rrgatekeeper.Activities.LoginActivity;
import com.redrhino.rrgatekeeper.Activities.VisitorRequestActivity;
import com.redrhino.rrgatekeeper.ModelClasses.Requests.GuestVisitorRequest;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.ResidentsResponse;
import com.redrhino.rrgatekeeper.WebUtils.ApiService;
import com.redrhino.rrgatekeeper.WebUtils.Apiclient;
import com.redrhino.rrgatekeeper.WebUtils.CallbackWithRetry;

import org.json.JSONObject;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Response;

public class GuestVisitorReqInteractor {

    private VisitorRequestActivity context;
    private GuestVisitorReqInteractor.VisitorRequestListener visitorRequestListener;
    private final String TAG = this.getClass().getSimpleName();

    public GuestVisitorReqInteractor(VisitorRequestActivity visitorRequestActivity) {

        context = visitorRequestActivity;
    }

    public void setListener(GuestVisitorReqInteractor.VisitorRequestListener listener) {

        visitorRequestListener = listener;
    }

    public void getResidents(String site_id, String sec_id, VisitorRequestActivity homepageActivity) {

        if (context.isNetworkConnected()) {

            ApiService apiService = Apiclient.getRetrofit().create(ApiService.class);
            Log.e(TAG, "RESIDENTS LIST INPUT::" + site_id);
            Call<ResidentsResponse> call = apiService.getResidents(site_id,sec_id);
            call.enqueue(new CallbackWithRetry<ResidentsResponse>() {

                @Override
                public void onResponse(@NonNull Call<ResidentsResponse> call, @NonNull Response<ResidentsResponse> response) {

                    try {
                        ResidentsResponse residentsResponse = response.body();
                        if (residentsResponse != null) {
                            if(!residentsResponse.getAuth_token().equals(homepageActivity.loginResponse.getAuth_token())){

                                    logout(homepageActivity.loginResponse.getData().getSecurity_person_id(),homepageActivity);

                            }
                            if (residentsResponse.getStatus() == apiService.REQUEST_SUCCESS) {

                                Log.e(TAG, "RESIDENTS LIST RESPONSE::" + new Gson().toJson(response.body()));
                                visitorRequestListener.bindResidents(residentsResponse);

                            } else {

                                visitorRequestListener.onFailure(residentsResponse.getMessage());
                            }
                        } else {

                            visitorRequestListener.onFailure();
                        }
                    } catch (Exception e) {

                        e.printStackTrace();
                        visitorRequestListener.onFailure();
                    }

                }

                @Override
                public void onFailedAfterRetry(Throwable t) {

                    visitorRequestListener.onFailure();
                }
            });
        } else {

            context.hideProgress();
            visitorRequestListener.onFailure("Please check your Network connection");
        }

    }
    public void logout(String security_person_id, VisitorRequestActivity activity) {

        activity.hideProgress();

        if (activity.isNetworkConnected()) {
            Toast.makeText(context, "Invalid session or Session Expired", Toast.LENGTH_SHORT).show();
            activity.userPrefs.clearPreferences();
            Intent login = new Intent(context, LoginActivity.class);
            login.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            context.startActivity(login);
            context.finish();
        } else {

            activity.hideProgress();
            onFailure1("Please check your Network connection",activity);
        }

    }


    public void onFailure1(VisitorRequestActivity activity) {

        activity.hideProgress();
        activity.showToastMessage(activity, "Something went wrong. Please try again.");
    }

    public void onFailure1( String message,VisitorRequestActivity activity) {

        activity.hideProgress();
        activity.showToastMessage(activity, message);
    }

    public void sendGuestRequest(GuestVisitorRequest guestVisitorRequest, VisitorRequestActivity homepageActivity) {

        if (context.isNetworkConnected()) {

            ApiService apiService = Apiclient.getRetrofit().create(ApiService.class);
            Log.e(TAG, "GUEST REQUEST INPUT::" + new Gson().toJson(guestVisitorRequest));
            Call<ResponseBody> call = apiService.guestRequest(guestVisitorRequest);
            call.enqueue(new CallbackWithRetry<ResponseBody>() {

                @Override
                public void onResponse(@NonNull Call<ResponseBody> call, @NonNull Response<ResponseBody> response) {

                    try {
                        String jsonstr = response.body().string();
                        Log.e(TAG, "GUEST REQUEST RESPONSE::" + jsonstr);
                        if (jsonstr != null) {

                            JSONObject jsonObject = new JSONObject(jsonstr);
                            if(!jsonObject.getString("auth_token").equals(homepageActivity.loginResponse.getAuth_token())){

                                    logout(homepageActivity.loginResponse.getData().getSecurity_person_id(),homepageActivity);


                            }
                            String req_message = jsonObject.getString("message");
                            int req_status = jsonObject.getInt("status");
                            if (req_status == ApiService.REQUEST_SUCCESS) {

                                visitorRequestListener.onRequestSent(req_message);

                            } else {

                                visitorRequestListener.onFailure(jsonObject.getString("message"));
                            }
                        } else {
                            visitorRequestListener.onFailure();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        visitorRequestListener.onFailure();
                    }

                }

                @Override
                public void onFailedAfterRetry(Throwable t) {

                    visitorRequestListener.onFailure();
                }
            });
        } else {

            context.hideProgress();
            visitorRequestListener.onFailure("Please check your Network connection");
        }
    }


    public interface VisitorRequestListener {

        void onFailure();

        void onFailure(String message);

        void onRequestSent(String message);

        void bindResidents(ResidentsResponse residentsResponse);


    }

}
