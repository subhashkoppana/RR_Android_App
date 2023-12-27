package com.redrhino.rrgatekeeper.ServerResponses;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.cardview.widget.CardView;

import com.android.volley.RequestQueue;
import com.android.volley.toolbox.Volley;
import com.google.gson.Gson;
import com.redrhino.rrgatekeeper.Activities.HomepageActivity;
import com.redrhino.rrgatekeeper.Activities.LoginActivity;
import com.redrhino.rrgatekeeper.Activities.MaterialMovementActivity;
import com.redrhino.rrgatekeeper.Components.MessageAlertdialog;
import com.redrhino.rrgatekeeper.ModelClasses.Requests.RoasterCheckRequest;
import com.redrhino.rrgatekeeper.ModelClasses.Requests.ScanQrRequest;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.CheckInResponse;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.EntryExitResponse;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.ScanQRResponse;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.SeekAuthorizationResponse;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.UserProfileResponse;
import com.redrhino.rrgatekeeper.R;
import com.redrhino.rrgatekeeper.Utils.Apputils;
import com.redrhino.rrgatekeeper.Utils.PinEntryEditText;
import com.redrhino.rrgatekeeper.WebUtils.ApiService;
import com.redrhino.rrgatekeeper.WebUtils.Apiclient;
import com.redrhino.rrgatekeeper.WebUtils.CallbackWithRetry;

import org.json.JSONObject;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Response;

public class MaterialMovementInteractor {
    private MaterialMovementActivity context;

        private MaterialMovementInteractor.MaterialMovementListener homePageListener;
        private final String TAG = this.getClass().getSimpleName();
        private String URL = "http://versatilemobitech.mobi/redrhino/api/seek_authentication";
        RequestQueue requestQueue;
        String invite_id, security_id;

        public MaterialMovementInteractor(MaterialMovementActivity homepageActivity) {
            context = homepageActivity;
            requestQueue = Volley.newRequestQueue(context);
        }

        public void setListener(MaterialMovementInteractor.MaterialMovementListener listener) {
            homePageListener = listener;
        }

        public void getProfile(String security_person_id) {

            if (context.isNetworkConnected()) {

                ApiService apiService = Apiclient.getRetrofit().create(ApiService.class);
                Log.e(TAG, "PROFILE INPUT::" + security_person_id);
                Call<UserProfileResponse> call = apiService.person_profile(security_person_id);
                call.enqueue(new CallbackWithRetry<UserProfileResponse>() {

                    @Override
                    public void onResponse(@NonNull Call<UserProfileResponse> call, @NonNull Response<UserProfileResponse> response) {

                        try {
                            UserProfileResponse userProfileResponse = response.body();
                            if (userProfileResponse != null) {
                                if (!userProfileResponse.getAuth_token().equals(context.loginResponse.getAuth_token())) {

                                    logout1(context.loginResponse.getData().getSecurity_person_id());


                                }
                                if (userProfileResponse.getStatus() == apiService.REQUEST_SUCCESS) {
                                    String profileResponse = new Gson().toJson(response.body());
                                    Log.e(TAG, "PROFILE RESPONSE::" + new Gson().toJson(response.body()));
                                    homePageListener.bindProfile(userProfileResponse);

                                } else {

                                    homePageListener.onFailure("getprofile", userProfileResponse.getMessage());
                                }
                            } else {

                                homePageListener.onFailure();
                            }
                        } catch (Exception e) {


                            e.printStackTrace();
                            homePageListener.onFailure();
                        }

                    }

                    @Override
                    public void onFailedAfterRetry(Throwable t) {

                        homePageListener.onFailure();
                    }
                });
            } else {

                context.hideProgress();
                homePageListener.onFailure("getprofile", "Please check your Network connection");
            }

        }

        public void logout(String security_person_id) {
            context.hideProgress();
            context.showProgress("Please wait...");
            if (context.isNetworkConnected()) {

                ApiService apiService = Apiclient.getRetrofit().create(ApiService.class);
                Log.e(TAG, "PROFILE INPUT::" + security_person_id);
                Call<ResponseBody> call = apiService.logout(security_person_id);
                call.enqueue(new CallbackWithRetry<ResponseBody>() {

                    @Override
                    public void onResponse(@NonNull Call<ResponseBody> call, @NonNull Response<ResponseBody> response) {
                        context.hideProgress();
                        try {
                            String jsonstr = response.body().string();
                            Log.e(TAG, "CHANGE PASSWORD RESPONSE::" + jsonstr);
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
                                } else {
                                    homePageListener.onFailure("logout", req_message);
                                }

                            } else {
                                homePageListener.onFailure();
                            }

                        } catch (Exception e) {


                            e.printStackTrace();
                            homePageListener.onFailure();
                        }

                    }

                    @Override
                    public void onFailedAfterRetry(Throwable t) {
                        context.hideProgress();
                        homePageListener.onFailure();
                    }
                });
            } else {

                context.hideProgress();
                homePageListener.onFailure("getprofile", "Please check your Network connection");
            }

        }


        public void logout1(String security_person_id) {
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
                homePageListener.onFailure("getprofile", "Please check your Network connection");
            }

        }

//    public void showResident(String residentStatusShow){
//        if(context.isNetworkConnected()){
//            ApiService apiService = Apiclient.getRetrofit().create(ApiService.class);
//            Call<ResidentStatus> call = apiService.resident_Status(residentStatusShow);
//            call.enqueue(new Callback<ResidentStatus>() {
//                @Override
//                public void onResponse(Call<ResidentStatus> call, Response<ResidentStatus> response) {
//                    ResidentStatus residentStatus= response.body();
//                    if (residentStatus != null){
//
//                    }
//                }
//
//                @Override
//                public void onFailure(Call<ResidentStatus> call, Throwable t) {
//
//                }
//            });
//        }
//    }


        public void checkRoaster(RoasterCheckRequest roasterCheckRequest) {

            if (context.isNetworkConnected()) {
                ApiService apiService = Apiclient.getRetrofit().create(ApiService.class);
                Log.e(TAG, "CHECK GATE INPUT::" + new Gson().toJson(roasterCheckRequest));
                Call<CheckInResponse> call = apiService.check_roaster(roasterCheckRequest);
                call.enqueue(new CallbackWithRetry<CheckInResponse>() {

                    @Override
                    public void onResponse(@NonNull Call<CheckInResponse> call, @NonNull Response<CheckInResponse> response) {

                        try {
                            CheckInResponse checkInResponse = response.body();

                            System.out.println("kjdnvkdfj..........." + checkInResponse.getAuth_token());

                            if (checkInResponse != null) {


                                if (!checkInResponse.getAuth_token().equals(context.loginResponse.getAuth_token())) {

                                    logout1(context.loginResponse.getData().getSecurity_person_id());

                                }

                                String req_message = checkInResponse.getMessage();
                                int req_status = checkInResponse.getStatus();
                                if (req_status == ApiService.REQUEST_SUCCESS) {

                                    homePageListener.checkIn(req_message, checkInResponse.getLocation_id()
                                            , checkInResponse.getLocation_name(), checkInResponse.getLocation_type());

                                } else {

                                    homePageListener.onFailure("checkroaster", checkInResponse.getMessage());
                                }
                            } else {
                                homePageListener.onFailure();
                            }
                        } catch (Exception e) {


                            e.printStackTrace();
                            homePageListener.onFailure();
                        }

                    }

                    @Override
                    public void onFailedAfterRetry(Throwable t) {
                        System.out.println("jkgnjgbf..." + t.getMessage());
                        homePageListener.onFailure();
                    }
                });
            } else {

                context.hideProgress();
                homePageListener.onFailure("checkroaster", "Please check your Network connection");
            }

        }

        public void validatePasscode(String security_person_id, String passcode, PinEntryEditText otpTextView, String flag) {


            if (context.isNetworkConnected()) {

                ApiService apiService = Apiclient.getRetrofit().create(ApiService.class);

                Call<EntryExitResponse> call = apiService.validatePasscode(security_person_id, passcode, flag);
                call.enqueue(new CallbackWithRetry<EntryExitResponse>() {

                    @Override
                    public void onResponse(@NonNull Call<EntryExitResponse> call, @NonNull Response<EntryExitResponse> response) {

//                                 Log.e(TAG, "CHECK PASSCODE OUTPUT::" + new Gson().toJson(response));

                        Log.e("fvnfhbvhfbvbf", "res " + new Gson().toJson(response));

                        try {
                            EntryExitResponse entryExitResponse = response.body();


                            Log.e("fvnfhbvhfbvbf", "res entry  " + new Gson().toJson(entryExitResponse));

                            if (entryExitResponse != null) {
                                otpTextView.setText("");
                                if (!response.body().getAuth_token().equals(context.loginResponse.getAuth_token())) {

                                    logout1(context.loginResponse.getData().getSecurity_person_id());

                                } else if (entryExitResponse.getStatus() == apiService.REQUEST_SUCCESS) {

                                    homePageListener.validatePasscode(entryExitResponse);

                                } else if (entryExitResponse.getStatus() == 401) {

//                                Toast.makeText(context, "Expired", Toast.LENGTH_SHORT).show();
                                    context.hideProgress();

                                    Log.e("fvnfhbvhfbvbf", "401 helll" + entryExitResponse.getMessage());


                                    if (entryExitResponse.getMessage().equalsIgnoreCase("A Guest with the given mobile number is already inside, Do you want to continue?")) {

                                        Log.e("fvnfhbvhfbvbf", "401 in side " + entryExitResponse.getMessage());
                                        String title = "<font color='red'>RED RHINO</font>";
                                        MessageAlertdialog messageAlertdialog = MessageAlertdialog.getInstance();
                                        messageAlertdialog.displayAlertdialog(context, title, entryExitResponse.getMessage(), context.getString(R.string.yes), context.getString(R.string.alert_no));
                                        messageAlertdialog.setPostitiveListener(new MessageAlertdialog.PostitiveListener() {
                                            @Override
                                            public void onPositivebuttonClick() {

                                                validatePasscode(security_person_id, passcode, otpTextView, "1");
                                                //  Toast.makeText(context, "Okay", Toast.LENGTH_SHORT).show();
                                            }
                                        });
                                        messageAlertdialog.setNegativeListener(new MessageAlertdialog.NegativeListener() {
                                            @Override
                                            public void onNegativebuttonClick() {

                                            }
                                        });

                                    } else {
                                        invite_id = entryExitResponse.getData().getInviteId();

                                        Log.e("fvnfhbvhfbvbf", "401 out side" + entryExitResponse.getMessage());
                                        Dialog dialog = Apputils.getInstance().displayDialog(context, R.layout.passcode_invaliddialog);
                                        CardView cardvw1_invalidpscoddlg = dialog.findViewById(R.id.cardvw1_invalidpscoddlg);
                                        CardView cardvw2_invalidpscoddlg = dialog.findViewById(R.id.cardvw2_invalidpscoddlg);
                                        ImageView iv_close = dialog.findViewById(R.id.iv_close);
                                        ImageView iv_invalidpscoddlg = dialog.findViewById(R.id.iv_invalidpscoddlg);
                                        Button btn2_invalidpscoddlg = dialog.findViewById(R.id.btn2_invalidpscoddlg);
                                        TextView tv1_invalidpscoddlg = dialog.findViewById(R.id.tv1_invalidpscoddlg);
                                        Drawable rightdrawable = AppCompatResources.getDrawable(context, R.drawable.ic_passcode_expired);
                                        iv_invalidpscoddlg.setImageDrawable(rightdrawable);
                                        cardvw1_invalidpscoddlg.setVisibility(View.GONE);
                                        cardvw2_invalidpscoddlg.setVisibility(View.VISIBLE);
                                        iv_close.setVisibility(View.VISIBLE);

                                        tv1_invalidpscoddlg.setText(entryExitResponse.getMessage());
                                        btn2_invalidpscoddlg.setText("SEEK AUTHORIZATION");
                                        if(Apputils.getPref(context.getString(R.string.pref_locationtype), context).equalsIgnoreCase("secondary_security_location"))
                                        {
                                            btn2_invalidpscoddlg.setBackgroundColor(context.getResources().getColor(R.color.colorgrey));
                                        }
                                        btn2_invalidpscoddlg.setOnClickListener(view -> {

                                            if(Apputils.getPref(context.getString(R.string.pref_locationtype), context).equalsIgnoreCase("secondary_security_location"))
                                            {
                                                btn2_invalidpscoddlg.setClickable(false);
                                            }
                                            else {
                                                security_id = security_person_id;
                                                sendExpireResponse();
                                                dialog.dismiss();
                                            }



                                        });

                                        iv_close.setOnClickListener(view -> {
                                            dialog.dismiss();

                                        });

                                    }


                                } else {

                                    homePageListener.onFailure("passcode", entryExitResponse.getMessage());


                                }

                            }
                        } catch (Exception e) {

                            e.printStackTrace();
                            homePageListener.onFailure();


                        }

                    }

                    @Override
                    public void onFailedAfterRetry(Throwable t) {
                        Log.e("fvnfhbvhfbvbf", "retry  " + t.toString());
                        homePageListener.onFailure();
                    }
                });
            } else {

                context.hideProgress();
                homePageListener.onFailure("passcode", "Please check your Network connection");
            }

        }


        private static RequestBody toRequestBody(String value) {

            return RequestBody.create(MultipartBody.FORM, value);
        }


        //=============================== 14th may 2020==========================================
        private void sendExpireResponse() {


            Log.e(TAG, "bhjbhjrehj" + invite_id + "..." + security_id);

            ApiService apiService = Apiclient.getRetrofit().create(ApiService.class);

            Call<SeekAuthorizationResponse> call = apiService.seekAuthentication(invite_id, security_id);
            call.enqueue(new CallbackWithRetry<SeekAuthorizationResponse>() {

                @Override
                public void onResponse(@NonNull Call<SeekAuthorizationResponse> call, @NonNull Response<SeekAuthorizationResponse> response) {

//                Log.e(TAG, "CHECK PASSCODE OUTPUT::" + new Gson().toJson(response));
                    try {
                        SeekAuthorizationResponse seekAuthorizationResponse = response.body();
                        if (seekAuthorizationResponse != null) {
                            Toast.makeText(context, seekAuthorizationResponse.getMessage(), Toast.LENGTH_SHORT).show();
                        } else
                            homePageListener.onFailure();
                    } catch (Exception e) {
                        homePageListener.onFailure();
                        e.printStackTrace();
                    }

                }

                @Override
                public void onFailedAfterRetry(Throwable t) {
                    System.out.println("bhjbhjrehj...." + t.getMessage());
                    homePageListener.onFailure();

                }
            });


        }
//====================================================================================

        public void scanQR(ScanQrRequest scanQrRequest, String sec_id) {

            if (context.isNetworkConnected()) {
                scanQrRequest.setSecurity_person_id(sec_id);
                ApiService apiService = Apiclient.getRetrofit().create(ApiService.class);
                Call<ScanQRResponse> call = apiService.scan_QR(scanQrRequest);
                call.enqueue(new CallbackWithRetry<ScanQRResponse>() {

                    @Override
                    public void onResponse(@NonNull Call<ScanQRResponse> call, @NonNull Response<ScanQRResponse> response) {

                        try {
                            ScanQRResponse scanQRResponse = response.body();
                            if (scanQRResponse != null) {
                                if (!scanQRResponse.getAuth_token().equals(context.loginResponse.getAuth_token())) {

                                    logout1(context.loginResponse.getData().getSecurity_person_id());

                                } else if (scanQRResponse.getStatus() == apiService.REQUEST_SUCCESS) {

                                    Log.e(TAG, "SCANQR RESPONSE::" + new Gson().toJson(response.body()));
                                    homePageListener.onScanQR(scanQRResponse);

                                } else {

                                    homePageListener.onFailure("scanqr", scanQRResponse.getMessage());
                                }
                            } else {
                                homePageListener.onFailure("scanqr", "response is null");
                            }
                        } catch (Exception e) {
                            e.printStackTrace();
                            homePageListener.onFailure("scanqr", e.getLocalizedMessage());
                        }
                    }

                    @Override
                    public void onFailedAfterRetry(Throwable t) {

                        homePageListener.onFailure("scanqr", t.getLocalizedMessage());
                    }
                });
            } else {

                context.hideProgress();
                homePageListener.onFailure("scanqr", "Please check your Network connection");
            }

        }


public interface MaterialMovementListener {

    void onFailure();

    void onFailure(String fromblock, String message);

    void bindProfile(UserProfileResponse userProfileResponse);

    void checkIn(String message, String id, String name, String type);

    void validatePasscode(EntryExitResponse entryExitResponse);


    void onScanQR(ScanQRResponse scanQRResponse);
}
}

