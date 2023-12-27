package com.redrhino.rrgatekeeper.ServerResponses;

import android.util.Log;

import androidx.annotation.NonNull;

import com.google.gson.Gson;
import com.redrhino.rrgatekeeper.Activities.HomepageActivity;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.VisitorsResponse;
import com.redrhino.rrgatekeeper.WebUtils.ApiService;
import com.redrhino.rrgatekeeper.WebUtils.Apiclient;
import com.redrhino.rrgatekeeper.WebUtils.CallbackWithRetry;

import org.json.JSONObject;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Response;

public class ExitInteractor {

    private HomepageActivity context;
    private ExitInteractor.ExitListener exitListener;
    private final String TAG = this.getClass().getSimpleName();

    public ExitInteractor(HomepageActivity homepageActivity) {

        context = homepageActivity;
    }

    public void setListener(ExitInteractor.ExitListener listener) {

        exitListener = listener;
    }

    public void getvisitor_list(String security_person_id, String site_id, HomepageActivity homepageActivity) {

        if (context.isNetworkConnected()) {

            ApiService apiService = Apiclient.getRetrofit().create(ApiService.class);
            Log.e(TAG, "all visitor_list INPUT::" + site_id + "______" + security_person_id);
            Call<VisitorsResponse> call = apiService.all_visitor_list(security_person_id, site_id);
            call.enqueue(new CallbackWithRetry<VisitorsResponse>() {

                @Override
                public void onResponse(@NonNull Call<VisitorsResponse> call, @NonNull Response<VisitorsResponse> response) {

                    try {
                        Log.e(TAG, " visitor_list RESPONSE::" + new Gson().toJson(response.body()));
                        VisitorsResponse visitorsResponse = response.body();
                        if (visitorsResponse != null) {
                            if(!visitorsResponse.getAuth_token().equals(homepageActivity.loginResponse.getAuth_token())){

                                    homepageActivity.homePageInteractor.logout1(homepageActivity.loginResponse.getData().getSecurity_person_id());

                            }
                            if (visitorsResponse.getStatus() == apiService.REQUEST_SUCCESS) {

                                exitListener.bindVisitors(visitorsResponse);

                            }  else {

                                exitListener.onFailure(visitorsResponse.getMessage());
                            }
                        } else {

                            exitListener.onFailure();
                        }
                    } catch (Exception e) {

                        e.printStackTrace();
                        exitListener.onFailure();
                    }

                }

                @Override
                public void onFailedAfterRetry(Throwable t) {

                    exitListener.onFailure();
                }
            });
        } else {

            context.hideProgress();
            exitListener.onFailure("Please check your Network connection");
        }

    }

    public void visitorExit(String security_person_id, String role, String entry_id, HomepageActivity homepageActivity,String invite_id) {

        if (context.isNetworkConnected()) {

            ApiService apiService = Apiclient.getRetrofit().create(ApiService.class);
            Log.e(TAG, "VISITOR EXIT INPUT::" + security_person_id + "_________" + role + "_________" + entry_id);

            Call<ResponseBody> call = apiService.exitVisitor(security_person_id, role, entry_id,invite_id);
            call.enqueue(new CallbackWithRetry<ResponseBody>() {

                @Override
                public void onResponse(@NonNull Call<ResponseBody> call, @NonNull Response<ResponseBody> response) {

                    context.hideProgress();
                    try {
                        String jsonstr = response.body().string();
                        Log.e(TAG, "VISITOR EXIT RESPONSE::" + jsonstr);
                        if (jsonstr != null) {

                            JSONObject jsonObject = new JSONObject(jsonstr);
                            if(!jsonObject.getString("auth_token").equals(homepageActivity.loginResponse.getAuth_token())){

                                Log.e("vbhfbvfvvfv","invite id api res "+new Gson().toJson(response));

                                    homepageActivity.homePageInteractor.logout1(homepageActivity.loginResponse.getData().getSecurity_person_id());

                            }
                            String req_message = jsonObject.getString("message");
                            int req_status = jsonObject.getInt("status");
                            if (req_status == ApiService.REQUEST_SUCCESS) {

                                exitListener.exitStatus(req_message);

                            }  else {

                                exitListener.onFailure(jsonObject.getString("message"));
                            }
                        } else {
                            exitListener.onFailure();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                        exitListener.onFailure();
                    }

                }

                @Override
                public void onFailedAfterRetry(Throwable t) {

                    context.hideProgress();
                    exitListener.onFailure();
                }
            });
        } else {

            context.hideProgress();
            exitListener.onFailure("Please check your Network connection");
        }
    }


    public interface ExitListener {

        void onFailure();

        void onFailure(String message);

        void bindVisitors(VisitorsResponse visitorsResponse);

        void exitStatus(String message);
    }
}
