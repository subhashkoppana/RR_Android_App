package com.redrhino.rrgatekeeper.ServerResponses;

import android.content.Intent;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import com.google.gson.Gson;
import com.redrhino.rrgatekeeper.Activities.LoginActivity;
import com.redrhino.rrgatekeeper.Activities.ResidentDirectoryActivity;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.BlockslistResponse;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.PropertiesResponse;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.ResidentDirectoryResponse;
import com.redrhino.rrgatekeeper.Utils.Apputils;
import com.redrhino.rrgatekeeper.WebUtils.ApiService;
import com.redrhino.rrgatekeeper.WebUtils.Apiclient;
import com.redrhino.rrgatekeeper.WebUtils.CallbackWithRetry;

import androidx.annotation.NonNull;

import retrofit2.Call;
import retrofit2.Response;

public class ResidentdirectoryInteractor {

    private ResidentDirectoryActivity context;
    private ResidentdirectoryInteractor.ResidentdirectoryListener residentdirectoryListener;
    private final String TAG = this.getClass().getSimpleName();


    public ResidentdirectoryInteractor(ResidentDirectoryActivity residentDirectoryActivity) {

        context = residentDirectoryActivity;
    }


    public void setListener(ResidentdirectoryInteractor.ResidentdirectoryListener listener) {

        residentdirectoryListener = listener;
    }


    public void getResidents_list(String site_id,String resident_id) {

        if (context.isNetworkConnected()) {

            ApiService apiService = Apiclient.getRetrofit().create(ApiService.class);
            Log.e(TAG, "RESIDENT DIRECTORY  INPUT::" + site_id+"...."+resident_id);
            Call<ResidentDirectoryResponse> call = apiService.sec_resident_directory(site_id,resident_id);
            call.enqueue(new CallbackWithRetry<ResidentDirectoryResponse>() {

                @Override
                public void onResponse(@NonNull Call<ResidentDirectoryResponse> call, @NonNull Response<ResidentDirectoryResponse> response) {

                    try {

                        ResidentDirectoryResponse residentDirectoryResponse = response.body();
                        if (residentDirectoryResponse != null) {
                            if (!response.body().getAuth_token().equals(context.loginResponse.getAuth_token())) {

                                logout(context.loginResponse.getData().getSecurity_person_id());

                            }else
                            if (residentDirectoryResponse.getStatus() == apiService.REQUEST_SUCCESS) {

                                Log.e(TAG, "RESIDENT DIRECTORY RESPONSE::" + new Gson().toJson(response.body()));
                                residentdirectoryListener.bindResidents(residentDirectoryResponse);

                            } else {

                                residentdirectoryListener.onFailure(residentDirectoryResponse.getMessage());
                            }
                        } else {
                            residentdirectoryListener.onFailure();
                        }
                    } catch (Exception e) {

                        e.printStackTrace();
                        residentdirectoryListener.onFailure();
                    }

                }

                @Override
                public void onFailedAfterRetry(Throwable t) {

                    t.printStackTrace();
                    residentdirectoryListener.onFailure();
                }
            });
        } else {

            context.hideProgress();
            Apputils.Singlebuttondialog(context, "Please check your Network connection", new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    residentdirectoryListener.stopRefresh();
                }
            });
        }
    }

    public void logout(String security_person_id) {

        context.hideProgress();
        if (context.isNetworkConnected()) {

            Toast.makeText(context,"Invalid session or Session Expired",Toast.LENGTH_SHORT).show();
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

    public void getblocks_list(String site_id, String resident_id) {

        if (context.isNetworkConnected()) {

            ApiService apiService = Apiclient.getRetrofit().create(ApiService.class);
            Log.e(TAG, "BLOCKS LIST INPUT::" + site_id);
            Call<BlockslistResponse> call = apiService.sec_blocks_list(site_id,resident_id);
            call.enqueue(new CallbackWithRetry<BlockslistResponse>() {

                @Override
                public void onResponse(@NonNull Call<BlockslistResponse> call, @NonNull Response<BlockslistResponse> response) {

                    try {

                        BlockslistResponse blockslistResponse = response.body();
                        if (blockslistResponse != null) {
                            if (!response.body().getAuth_token().equals(context.loginResponse.getAuth_token())) {

                            logout(context.loginResponse.getData().getSecurity_person_id());

                        }else
                            if (blockslistResponse.getStatus() == apiService.REQUEST_SUCCESS) {

                                Log.e(TAG, "BLOCKS LIST RESPONSE::" + new Gson().toJson(response.body()));
                                residentdirectoryListener.bindBlocks(blockslistResponse);

                            } else {

                                residentdirectoryListener.onFailure(blockslistResponse.getMessage());
                            }
                        } else {
                            residentdirectoryListener.onFailure();
                        }
                    } catch (Exception e) {

                        e.printStackTrace();
                        residentdirectoryListener.onFailure();
                    }

                }

                @Override
                public void onFailedAfterRetry(Throwable t) {

                    t.printStackTrace();
                    residentdirectoryListener.onFailure();
                }
            });
        } else {

            context.hideProgress();
            Apputils.Singlebuttondialog(context, "Please check your Network connection", new View.OnClickListener() {
                @Override
                public void onClick(View view) {

                    residentdirectoryListener.stopRefresh();
                }
            });
        }
    }

    public void getpropertyunit_list(String site_id,String blockId,String resident_id) {

        if (context.isNetworkConnected()) {

            ApiService apiService = Apiclient.getRetrofit().create(ApiService.class);
            Log.e(TAG, "PROPERTY LIST INPUT::" + site_id);
            Call<PropertiesResponse> call = apiService.sec_property_units_list(site_id,blockId,resident_id);
            call.enqueue(new CallbackWithRetry<PropertiesResponse>() {

                @Override
                public void onResponse(@NonNull Call<PropertiesResponse> call, @NonNull Response<PropertiesResponse> response) {

                    try {

                        PropertiesResponse propertiesResponse = response.body();
                        if (propertiesResponse != null) {
                            if (!response.body().getAuth_token().equals(context.loginResponse.getAuth_token())) {

                                logout(context.loginResponse.getData().getSecurity_person_id());

                            }else if (propertiesResponse.getStatus() == apiService.REQUEST_SUCCESS) {

                                Log.e(TAG, "PROPERTY LIST RESPONSE::" + new Gson().toJson(response.body()));
                                residentdirectoryListener.bindProperties(propertiesResponse);

                            } else {

                                residentdirectoryListener.onFailure(propertiesResponse.getMessage());
                            }
                        } else {
                            residentdirectoryListener.onFailure();
                        }
                    } catch (Exception e) {

                        e.printStackTrace();
                        residentdirectoryListener.onFailure();
                    }

                }

                @Override
                public void onFailedAfterRetry(Throwable t) {

                    t.printStackTrace();
                    residentdirectoryListener.onFailure();
                }
            });
        } else {

            context.hideProgress();
            Apputils.Singlebuttondialog(context, "Please check your Network connection", new View.OnClickListener() {
                @Override
                public void onClick(View view) {

                    residentdirectoryListener.stopRefresh();
                }
            });
        }
    }


    public interface ResidentdirectoryListener {

        void onFailure();

        void onFailure(String message);

        void bindResidents(ResidentDirectoryResponse residentDirectoryResponse);

        void bindBlocks(BlockslistResponse blockslistResponse);

        void stopRefresh();

        void bindProperties(PropertiesResponse propertiesResponse);
    }
}
