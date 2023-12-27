package com.redrhino.rrgatekeeper.ServerResponses;

import android.util.Log;

import androidx.annotation.NonNull;

import com.google.gson.Gson;
import com.redrhino.rrgatekeeper.Activities.HomepageActivity;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.VisitorsResponse;
import com.redrhino.rrgatekeeper.WebUtils.ApiService;
import com.redrhino.rrgatekeeper.WebUtils.Apiclient;
import com.redrhino.rrgatekeeper.WebUtils.CallbackWithRetry;

import retrofit2.Call;
import retrofit2.Response;

public class SearchInteractor {

    private HomepageActivity context;
    private SearchInteractor.SearchListener searchListener;
    private final String TAG = this.getClass().getSimpleName();

    public SearchInteractor(HomepageActivity homepageActivity) {

        context = homepageActivity;
    }

    public void setListener(SearchInteractor.SearchListener listener) {

        searchListener = listener;
    }

    public void getvisitor_list(String security_person_id, String site_id, HomepageActivity homepageActivity) {

        if (context.isNetworkConnected()) {

            ApiService apiService = Apiclient.getRetrofit().create(ApiService.class);
            Log.e(TAG, "visitor_list INPUT::" + site_id + "______" + security_person_id);
            Call<VisitorsResponse> call = apiService.visitor_list(security_person_id, site_id);
            call.enqueue(new CallbackWithRetry<VisitorsResponse>() {

                @Override
                public void onResponse(@NonNull Call<VisitorsResponse> call, @NonNull Response<VisitorsResponse> response) {

                    try {
                        VisitorsResponse visitorsResponse = response.body();
                        if (visitorsResponse != null) {
                            if(!visitorsResponse.getAuth_token().equals(homepageActivity.loginResponse.getAuth_token())){


                                    context.homePageInteractor.logout1(context.loginResponse.getData().getSecurity_person_id());


                            }
                            else if (visitorsResponse.getStatus() == apiService.REQUEST_SUCCESS) {
                                String visitorAPIResponse=new Gson().toJson(response.body());
                                Log.e(TAG, " visitor_list RESPONSE::" + new Gson().toJson(response.body()));
                                searchListener.bindVisitors(visitorsResponse);

                            } else {

                                searchListener.onFailure(visitorsResponse.getMessage());
                            }
                        } else {

                            searchListener.onFailure();
                        }
                    } catch (Exception e) {

                        e.printStackTrace();
                        searchListener.onFailure();
                    }

                }

                @Override
                public void onFailedAfterRetry(Throwable t) {

                    Log.e(TAG, " visitor_list ERROR::" + t.getMessage());
                    searchListener.onFailure();
                }
            });
        } else {

            context.hideProgress();
            searchListener.onFailure("Please check your Network connection");
        }

    }


    public interface SearchListener {

        void onFailure();

        void onFailure(String message);

        void bindVisitors(VisitorsResponse visitorsResponse);

    }
}
