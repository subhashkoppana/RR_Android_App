package com.redrhino.rrgatekeeper.Activities;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.core.graphics.drawable.RoundedBitmapDrawable;
import androidx.core.graphics.drawable.RoundedBitmapDrawableFactory;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.DialogFragment;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.viewpager.widget.ViewPager;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.ActivityManager;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Matrix;
import android.graphics.drawable.Drawable;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.provider.Settings;
import android.text.InputFilter;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.style.ForegroundColorSpan;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.RequestOptions;
import com.bumptech.glide.request.target.Target;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.tabs.TabLayout;

import com.google.firebase.messaging.RemoteMessage;
import com.redrhino.rrgatekeeper.Adapters.TabsAdapter;
import com.redrhino.rrgatekeeper.BaseActivity;
import com.redrhino.rrgatekeeper.Components.MessageAlertdialog;
import com.redrhino.rrgatekeeper.Fragments.AddPackageFragment;
import com.redrhino.rrgatekeeper.Fragments.AlertsFragment;
import com.redrhino.rrgatekeeper.Fragments.ChildSafetyListFragment;
import com.redrhino.rrgatekeeper.Fragments.ChildSafteyRequestFragment;
import com.redrhino.rrgatekeeper.Fragments.DeliveredToFragment;
import com.redrhino.rrgatekeeper.Fragments.EntryFragment;
import com.redrhino.rrgatekeeper.Fragments.ExitFragment;
import com.redrhino.rrgatekeeper.Fragments.MaterialInListFragment;
import com.redrhino.rrgatekeeper.Fragments.MaterialOutListFragment;
import com.redrhino.rrgatekeeper.Fragments.PackageListFragment;
import com.redrhino.rrgatekeeper.Fragments.ProfileFragment;
import com.redrhino.rrgatekeeper.Fragments.SearchFragment;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.EntryExitResponse;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.LoginResponse;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.ResidentStatus;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.ScanQRResponse;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.UserProfileResponse;
import com.redrhino.rrgatekeeper.R;
import com.redrhino.rrgatekeeper.ServerResponses.HomePageInteractor;
import com.redrhino.rrgatekeeper.Services.CheckIsUpdateReady;
import com.redrhino.rrgatekeeper.Services.FloatingService;
import com.redrhino.rrgatekeeper.Services.UrlResponce;
import com.redrhino.rrgatekeeper.Utils.Apputils;
import com.redrhino.rrgatekeeper.Utils.Constants;
import com.redrhino.rrgatekeeper.Utils.CustomEditText;
import com.redrhino.rrgatekeeper.Utils.CustomUnderlineSpan;
import com.redrhino.rrgatekeeper.Utils.SharedPreference;
import com.redrhino.rrgatekeeper.Utils.SharedPrefrenceData;
import com.redrhino.rrgatekeeper.WebUtils.ApiService;
import com.redrhino.rrgatekeeper.WebUtils.Apiclient;
import com.redrhino.rrgatekeeper.WebUtils.CallbackWithRetry;
import com.redrhino.rrgatekeeper.WebUtils.CheckDutyResponse;
import com.redrhino.rrgatekeeper.notifications.NotificationFragment;
import com.redrhino.rrgatekeeper.notifications.model.NotiData;


import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;

import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.mime.HttpMultipartMode;
import org.apache.http.entity.mime.MultipartEntityBuilder;
import org.apache.http.entity.mime.content.FileBody;
import org.apache.http.entity.mime.content.StringBody;

import org.apache.http.impl.client.DefaultHttpClient;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import butterknife.BindView;
import butterknife.ButterKnife;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;

public class HomepageActivity extends BaseActivity implements NavigationView.OnNavigationItemSelectedListener, HomePageInteractor.HomePageListener {

    @BindView(R.id.tablayt_homepage)
    TabLayout tablayt_homepage;

    @BindView(R.id.viewpager_homepage)
    ViewPager viewpager_homepage;

    @BindView(R.id.tv_currentloctn)
    public TextView tv_currentloctn;

    @BindView(R.id.relMain)
    RelativeLayout relMain;
    /*
        @BindView(R.id.constraintheader)
        ConstraintLayout constraintheader;*/

    public HomePageInteractor homePageInteractor;

    public ImageView imgEntryProfile;
    public CardView cardImgEntry;

    public LoginResponse loginResponse;

    TabsAdapter tabsAdapter;

    RequestQueue requestQueue;
    Menu menu;

    // String[] tabstitles = new String[]{"Entry", "Exit", "Alerts", "Profile", "Search"};
    String[] tabstitles = new String[]{"Entry", "Exit", "Alerts", "Noti..", "Search"};

    int current_tabpos = 0;
    public ImageView imgSlider;
    public CardView card_filter;
    private DrawerLayout drawer;
    private NavigationView navigationView;
    private ActionBarDrawerToggle toggle;
    public Fragment fragment = null;
    private FragmentManager fragmentManager;

    //    =============================
    TextView authorized_person;
    Button btn_accept, btn_reject, btn_cancel;
    String reason;
    TextView name, tv3_checkmaildlg, mobile, address;
    ImageView rejected_img;
    //    =========================


    String visitor_id, visitor_type, body, resident_name, child_name, guest_name, guest_mobile, property_number, block_name, notification_id;

    BottomSheetDialog bottomSheetDialog;
    String select_imgpath = "";
    File tempPhoto;
    private Uri photoURI;
    Bitmap bitmap;

    public static final int PERMISSIONS_REQ_WRITE__STORAGE = 445;
    public static final int REQ_GALLERY = 446;

    public static final int PERMISSIONS_REQ_CAMERA = 447;
    public static final int REQ_CAMERA = 448;
    private String imageUrl11;
    private FrameLayout framePhoto;
    private ImageView imgPhoto;
    private File imageFile;
    BroadcastReceiver broadcastReceiver1 = new BroadcastReceiver() {

        @Override
        public void onReceive(Context arg0, Intent intent) {
            String action = intent.getAction();
            if (action.equals("finish_activity1")) {
                Intent intent11 = new Intent("finish_activity");
                sendBroadcast(intent11);
            }
        }
    };
    private boolean receiversRegistered;


    private Toolbar toolbar;
    private Dialog dialogSeekAuthentication;
    String currentVersion = "";
    String resstatus;
    String valuetoshow = "";


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        setReferences();

        System.out.println("dncflkdsnls" + userPrefs.getLoginResponse().getData().getSite_id());
//        if (isNetworkConnected()) {
//            showProgress("Please wait...");
//            ApiService apiService = Apiclient.getRetrofit().create(ApiService.class);
//            Call<CheckDutyResponse> call = apiService.checkduty("");
//            call.enqueue(new CallbackWithRetry<CheckDutyResponse>() {
//
//                @Override
//                public void onResponse(@NonNull Call<CheckDutyResponse> call, @NonNull retrofit2.Response<CheckDutyResponse> response) {
//                    CheckDutyResponse checkDutyResponse = response.body();
//                    if (checkDutyResponse.getMessage().equals("Your shift Date is not yet started.")) {
//                        Toast.makeText(HomepageActivity.this, "off duty", Toast.LENGTH_SHORT).show();
//                    } else {
//
//                    }
//
//                }
//
//                @Override
//                public void onFailedAfterRetry(Throwable t) {
//                    hideProgress();
//                    Toast.makeText(HomepageActivity.this, "Something went wrong in server", Toast.LENGTH_SHORT).show();
//
//                }
//            });
//        } else {
//
//            Apputils.Singlebuttondialog(this, "Please check your Network connection", new View.OnClickListener() {
//                @Override
//                public void onClick(View view) {
//                }
//            });
//        }

        try {
            currentVersion = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
        new CheckIsUpdateReady("https://play.google.com/store/apps/details?id=" + getPackageName() + "&hl=en", new UrlResponce() {
            @Override
            public void onReceived(String resposeStr) {

                if (!currentVersion.equalsIgnoreCase(resposeStr)) {
                    AlertDialog.Builder builder = new AlertDialog.Builder(HomepageActivity.this);
                    builder.setMessage("App update is avaliable in play store click ok to update!")
                            .setCancelable(false)
                            .setPositiveButton("OK", new DialogInterface.OnClickListener() {
                                public void onClick(DialogInterface dialog, int id) {
                                    Intent i = new Intent(android.content.Intent.ACTION_VIEW);
                                    i.setData(Uri.parse("https://play.google.com/store/apps/details?id=" + getPackageName()));
                                    startActivity(i);
                                }
                            });
                    AlertDialog alert = builder.create();
                    alert.show();

                }
            }
        }).execute();

        bottomSheetDialog = new BottomSheetDialog(HomepageActivity.this);
        bottomSheetDialog.setContentView(R.layout.bottomsheetlyt);
        TextView tv_cam = bottomSheetDialog.findViewById(R.id.textView1);
        TextView tv_gallry = bottomSheetDialog.findViewById(R.id.textView2);

        requestQueue = Volley.newRequestQueue(this);

        tv_gallry.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                if (bottomSheetDialog != null) {

                    bottomSheetDialog.dismiss();
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {

                    checkpermission();

                } else {

                    opengallery();
                }
            }
        });

        tv_cam.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                if (bottomSheetDialog != null) {

                    bottomSheetDialog.dismiss();
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {

                    checkCamerapermission();

                } else {

                    openCam();
                }
            }
        });

        notifications();

        if (SharedPrefrenceData.getStringPreference(this, "GOTNOTIFICATION") != null &&
                SharedPrefrenceData.getStringPreference(this, "GOTNOTIFICATION").equalsIgnoreCase("YES")) {

            Bundle extras = getIntent().getExtras();
            if (extras != null) {

                RemoteMessage remoteMessage = (RemoteMessage) extras.getParcelable("remoteMessage");
                int notificationId = extras.getInt("notificationId", -1);
                //    int notificationId = extras.getInt("visitor_id",-1);

                Log.e("bvfhbvhfbvbfv", "hbvgfhbvhfbv " + notificationId);

                if (remoteMessage != null) {
                    String notitype = remoteMessage.getData().get("type");
                    if (notitype != null) {

                        if (notitype.equalsIgnoreCase("unplanned_guest_authentication")
                                || notitype.equalsIgnoreCase("planned_guest_authentication")) {

                            SharedPrefrenceData.setStringPreference(HomepageActivity.this, "GOTNOTIFICATION", "NO", "HomepageActivity");
                            if (remoteMessage.getData().get("action").equalsIgnoreCase("Accepted")) {
                                // seekAcceptedDialoge(true, remoteMessage, notificationId);
                                checkVisitorStatus1(remoteMessage, notificationId);
                            } else if (remoteMessage.getData().get("action").equalsIgnoreCase("Rejected")) {
                                seekRejectedDialoge(true, remoteMessage, notificationId);
                            }
                        } else if (notitype.equalsIgnoreCase("child_authentication")
                                || notitype.equalsIgnoreCase("child_safety")) {
                            SharedPrefrenceData.setStringPreference(HomepageActivity.this, "GOTNOTIFICATION", "NO", "HomepageActivity");
                            Bundle bundle = new Bundle();
                            bundle.putString("from", "noti_click");
                            bundle.putParcelable("remoteMessage", remoteMessage);
                            SetupNevigationColor(7);
                            RedirectToFragment(new ChildSafetyListFragment(), bundle);
                        } else if (notitype.equalsIgnoreCase("sos_response")) {
                            SharedPrefrenceData.setStringPreference(HomepageActivity.this, "GOTNOTIFICATION", "NO", "HomepageActivity");
                        } else if (notitype.equalsIgnoreCase("material_out")) {
                            SharedPrefrenceData.setStringPreference(this, "GOTNOTIFICATION", "NO", "HomepageActivity");
                            SetupNevigationColor(6);
                            RedirectToFragment(new MaterialOutListFragment(), null);
                        }
                        else if (notitype.equalsIgnoreCase("material_in")) {
                            SharedPrefrenceData.setStringPreference(this, "GOTNOTIFICATION", "NO", "HomepageActivity");
                            SetupNevigationColor(7);
                            RedirectToFragment(new MaterialInListFragment(), null);
                        }

                    }
                }


            }

        }


    }

//    private void showStatus() {
//        ApiService apiService = Apiclient.getRetrofit().create(ApiService.class);
//        Call<ResidentStatus> users = apiService.resident_Status(userPrefs.getLoginResponse().getData().getSite_id());
//        users.enqueue(new Callback<ResidentStatus>() {
//            @Override
//            public void onResponse(Call<ResidentStatus> call, retrofit2.Response<ResidentStatus> response) {
//                if (response.body() != null && response.isSuccessful()) {
//                    ResidentStatus residentStatus = response.body();
//                    if (residentStatus.getStatus().equalsIgnoreCase("200")) {
//                        System.out.println("checkonce"+residentStatus.getShow_resident_directory());
//
//                        if (residentStatus.getShow_resident_directory().equalsIgnoreCase("1")) {
//                            navigationView.getMenu().findItem(R.id.nav_residentdirectory).setVisible(true);
//                            System.out.println("check"+residentStatus.getShow_resident_directory());
//                        }
//                        else if(residentStatus.getShow_resident_directory().equalsIgnoreCase("0")){
//                            System.out.println("checkdum"+residentStatus.getShow_resident_directory());
//                            navigationView.getMenu().findItem(R.id.nav_residentdirectory).setVisible(false);
//                        }
//                        else{
//
//                        }
//                    }
//                }
//            }
//
//            @Override
//            public void onFailure(Call<ResidentStatus> call, Throwable t) {
//
//            }
//        });
//    }


    public void cancelNotification(int notifyId) {
        if (notifyId != -1) {

            NotificationManager nMgr = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            if (nMgr != null) {

                NotificationManagerCompat.from(getBaseContext()).cancel(notifyId);
                nMgr.cancel(notifyId);


            }
        }

    }

    private boolean isMyServiceRunning(Class<?> serviceClass) {
        ActivityManager manager = (ActivityManager) getSystemService(Context.ACTIVITY_SERVICE);
        for (ActivityManager.RunningServiceInfo service : manager.getRunningServices(Integer.MAX_VALUE)) {
            if (serviceClass.getName().equals(service.service.getClassName())) {
                return true;
            }
        }
        return false;
    }

    private void notifications() {


        Bundle extras = getIntent().getExtras();
        if (extras != null) {
            RemoteMessage remoteMessage = (RemoteMessage) extras.getParcelable("remoteMessage");
            if (remoteMessage != null) {
                if (remoteMessage.getData().size() > 0) {
                    if (remoteMessage.getData().get("type") != null) {
                        SharedPrefrenceData.setStringPreference(getApplicationContext(), "GOTNOTIFICATION", "YES", "Firemessage");
                    } else {
                        SharedPrefrenceData.setStringPreference(getApplicationContext(), "GOTNOTIFICATION", "NO", "Firemessage");
                    }
                }


            }
        }
    }

    //Dialog accept
    public void seekAcceptedDialoge(Boolean isDirect, RemoteMessage remoteMessage, int notificationId) {

        dialogSeekAuthentication = Apputils.getInstance().displayDialog(HomepageActivity.this, R.layout.seek_authorization_confirm_dialog);

        visitor_id = remoteMessage.getData().get("visitor_id");
        visitor_type = remoteMessage.getData().get("visitor_type");
        body = remoteMessage.getData().get("body");
        child_name = remoteMessage.getData().get("child_name");
        guest_name = remoteMessage.getData().get("guest_name");
        resident_name = remoteMessage.getData().get("resident_name");
        guest_mobile = remoteMessage.getData().get("guest_mobile");
        property_number = remoteMessage.getData().get("property_number");
        block_name = remoteMessage.getData().get("block_name");
        notification_id = remoteMessage.getData().get("notification_id");
        dialogSeekAuthentication.setCancelable(false);

        authorized_person = dialogSeekAuthentication.findViewById(R.id.tv1_action);

        tv3_checkmaildlg = dialogSeekAuthentication.findViewById(R.id.tv3_checkmaildlg);
        name = dialogSeekAuthentication.findViewById(R.id.tv2_name);
        mobile = dialogSeekAuthentication.findViewById(R.id.tv4_mobile);
        address = dialogSeekAuthentication.findViewById(R.id.tv_message);
        btn_accept = dialogSeekAuthentication.findViewById(R.id.btn_checkmaildlg);
        btn_cancel = dialogSeekAuthentication.findViewById(R.id.btn_cancel);
        name.setVisibility(View.VISIBLE);
        mobile.setVisibility(View.VISIBLE);


        authorized_person.setText(" Visit request accepted by ");
        name.setText(resident_name);
        mobile.setText(guest_name);
        address.setText(guest_mobile);
        if (block_name != null && !block_name.equals("null") && !block_name.equals(""))
            tv3_checkmaildlg.setText(String.format("%s, %s", property_number, block_name));
        else
            tv3_checkmaildlg.setText(String.format("%s", property_number));


        //    btn_accept.setText("Ok");
        btn_accept.setText("Allow");

        btn_accept.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //  if(notificationId!=-1)


                //    cancelNotification(notificationId);
//                dialog.dismiss();
//                refreshFragments();

                int notificationId = Integer.parseInt(SharedPreference.getStringPreference(HomepageActivity.this, "VISITOR_ID"));

                chageVisitioStatusApi(remoteMessage, "1", "direct");

            }
        });


        btn_cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialogSeekAuthentication.cancel();

                //  Integer notificationId = Integer.valueOf(SharedPreference.getStringPreference(HomepageActivity.this,"VISITOR_ID"));
                //  chageVisitioStatusApi(notificationId,"2","direct");
            }
        });

        Log.e("hvbfvbfbvhbfvf", "main " + visitor_type);
        Log.e("hvbfvbfbvhbfvf", "main " + Apputils.issecondarysecuritylocation(HomepageActivity.this));


        if (visitor_type != null)
            if (!Apputils.issecondarysecuritylocation(HomepageActivity.this))
                if (visitor_type.equalsIgnoreCase("planned")) {

                    Log.e("hvbfvbfbvhbfvf", "main in side " + visitor_type);

                    CustomEditText et_vehicleno_guestvstr = dialogSeekAuthentication.findViewById(R.id.et_vehicleno_guestvstr);
                    CustomEditText et_temp_guestvstr = dialogSeekAuthentication.findViewById(R.id.et_temp_guestvstr);
                    CustomEditText et_visual_guestvstr = dialogSeekAuthentication.findViewById(R.id.et_visual_guestvstr);
                    et_vehicleno_guestvstr.setFilters(new InputFilter[]{new InputFilter.AllCaps()});
                    ConstraintLayout secondlayout = dialogSeekAuthentication.findViewById(R.id.secondlayout);
                    ConstraintLayout firstlayout = dialogSeekAuthentication.findViewById(R.id.firstlayout);
                    framePhoto = dialogSeekAuthentication.findViewById(R.id.frame_photo);
                    imgPhoto = dialogSeekAuthentication.findViewById(R.id.img_photo);
                    ImageView imgClose = dialogSeekAuthentication.findViewById(R.id.img_close);
                    Button btn_FPdlg1 = dialogSeekAuthentication.findViewById(R.id.btn_checkmaildlg1);
                    ConstraintLayout constUploadphoto = dialogSeekAuthentication.findViewById(R.id.const_uploadphoto);
                    imgClose.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            framePhoto.setVisibility(View.GONE);
                            imgPhoto.setImageBitmap(null);
                        }
                    });

                    constUploadphoto.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {

                            bottomSheetDialog.show();

                        }
                    });

                    //     btn_accept.setText("PROCEED");

                    btn_accept.setText("Allow");

                    btn_accept.setOnClickListener(view -> {
                        firstlayout.setVisibility(View.GONE);
                        secondlayout.setVisibility(View.VISIBLE);
                    });
                    btn_FPdlg1.setOnClickListener(view -> {

                        String vehicle_no = et_vehicleno_guestvstr.getText().toString();
                        String visual = et_visual_guestvstr.getText().toString();
                        String temp = et_temp_guestvstr.getText().toString();
                        if (framePhoto.getVisibility() == View.VISIBLE) {


                            if (!TextUtils.isEmpty(vehicle_no) && vehicle_no.length() > 0 && !Apputils.getInstance().checkVehicleRegno(vehicle_no)) {
                                et_vehicleno_guestvstr.setSelection(et_vehicleno_guestvstr.getText().length());
                                showToastMessage(HomepageActivity.this, "Please enter valid vehicle number");
                            } else {

                                dialogSeekAuthentication.dismiss();
                                showProgress("Please wait....");

                                new SubmitVisitorDetailsRequest(notificationId, visitor_id,
                                        vehicle_no, loginResponse.getData().getSecurity_person_id()
                                        , temp
                                        , visual).execute();

                            }
                        } else {
                            Toast.makeText(HomepageActivity.this, "Please Upload Picture", Toast.LENGTH_SHORT).show();
                        }
                    });


                } else if (visitor_type.equalsIgnoreCase("unplanned")) {
                    Toast.makeText(this, "unplanned", Toast.LENGTH_SHORT).show();
                }


    }

    private void seekRejectedDialoge(Boolean isDirect1, RemoteMessage remoteMessage, int noti) {

        Dialog dialog = Apputils.getInstance().displayDialog(HomepageActivity.this, R.layout.seek_authorization_confirm_dialog);

        body = remoteMessage.getData().get("body");
        reason = remoteMessage.getData().get("reason");
        guest_name = remoteMessage.getData().get("guest_name");
        block_name = remoteMessage.getData().get("block_name");
        property_number = remoteMessage.getData().get("property_number");
        resident_name = remoteMessage.getData().get("resident_name");
        child_name = remoteMessage.getData().get("child_name");

        String type = remoteMessage.getData().get("type");

        //  Log.e("vjnfvbfbvfv","fvhfvb "+type);

        authorized_person = dialog.findViewById(R.id.tv1_action);
//        authorized_person.setText(body);
        name = dialog.findViewById(R.id.tv2_name);
        tv3_checkmaildlg = dialog.findViewById(R.id.tv3_checkmaildlg);
        mobile = dialog.findViewById(R.id.tv4_mobile);
        address = dialog.findViewById(R.id.tv_message);
        rejected_img = dialog.findViewById(R.id.iv_checkmaildlg);
        btn_reject = dialog.findViewById(R.id.btn_checkmaildlg);
        btn_reject.setText("Close");
        rejected_img.setImageResource(R.drawable.ic_passcode_rejected);

        Button btn_cancelReject = dialog.findViewById(R.id.btn_cancel);

        btn_cancelReject.setVisibility(View.GONE);

        authorized_person.setText("Visit request declined by ");
        name.setVisibility(View.VISIBLE);
        tv3_checkmaildlg.setVisibility(View.VISIBLE);

        name.setText(resident_name);
        tv3_checkmaildlg.setText(reason);


        mobile.setVisibility(View.GONE);
        address.setVisibility(View.GONE);
        btn_reject.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (noti != -1)
                    //   cancelNotification(noti);
                    dialog.dismiss();
                refreshFragments();
            }
        });


    }

    private void seekChildAcceptedDialoge(Boolean isDirect, RemoteMessage remoteMessage, int notificationId) {

        Toast.makeText(this, "Helllo", Toast.LENGTH_SHORT).show();
        Log.e("dhdgvdgvdgvd", "herllo ");

        Dialog dialog = Apputils.getInstance().displayDialog(HomepageActivity.this, R.layout.seek_authorization_confirm_dialog);

        visitor_id = remoteMessage.getData().get("visitor_id");
        visitor_type = remoteMessage.getData().get("visitor_type");
        body = remoteMessage.getData().get("body");
        child_name = remoteMessage.getData().get("child_name");
        guest_name = remoteMessage.getData().get("guest_name");
        resident_name = remoteMessage.getData().get("resident_name");
        guest_mobile = remoteMessage.getData().get("guest_mobile");
        property_number = remoteMessage.getData().get("property_number");
        block_name = remoteMessage.getData().get("block_name");
        String type = remoteMessage.getData().get("type");
        dialog.setCancelable(false);


        authorized_person = dialog.findViewById(R.id.tv1_action);

        tv3_checkmaildlg = dialog.findViewById(R.id.tv3_checkmaildlg);
        name = dialog.findViewById(R.id.tv2_name);
        mobile = dialog.findViewById(R.id.tv4_mobile);
        address = dialog.findViewById(R.id.tv_message);
        btn_accept = dialog.findViewById(R.id.btn_checkmaildlg);
        btn_cancel = dialog.findViewById(R.id.btn_cancel);

        btn_cancel.setVisibility(View.GONE);

        if (type.equalsIgnoreCase("child")) {
            btn_cancel.setVisibility(View.GONE);
        }


        name.setVisibility(View.VISIBLE);
        mobile.setVisibility(View.VISIBLE);

        authorized_person.setText(" Child exit approved by ");
        name.setText(resident_name);

        if (block_name != null && !block_name.equals("null") && !block_name.equals(""))
            tv3_checkmaildlg.setText(String.format("%s, %s", property_number, block_name));
        else
            tv3_checkmaildlg.setText(String.format("%s", property_number));

        mobile.setText(String.format("Child name : %s", child_name));

        address.setVisibility(View.GONE);


        btn_accept.setText("Ok");

        btn_accept.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (notificationId != -1)
                    cancelNotification(notificationId);
                if (isDirect) {
                    Intent intent11 = new Intent("refresh_child_list");
                    sendBroadcast(intent11);
                }
                dialog.dismiss();
            }
        });


    }

    private void seekChildRejectedDialoge(Boolean isDirect1, RemoteMessage remoteMessage, int noti) {
        Dialog dialog = Apputils.getInstance().displayDialog(HomepageActivity.this, R.layout.seek_authorization_confirm_dialog);

        body = remoteMessage.getData().get("body");
        reason = remoteMessage.getData().get("reason");
        guest_name = remoteMessage.getData().get("guest_name");
        block_name = remoteMessage.getData().get("block_name");
        property_number = remoteMessage.getData().get("property_number");
        resident_name = remoteMessage.getData().get("resident_name");
        child_name = remoteMessage.getData().get("child_name");

        btn_cancel = dialog.findViewById(R.id.btn_cancel);

        btn_cancel.setVisibility(View.GONE);

        authorized_person = dialog.findViewById(R.id.tv1_action);
//        authorized_person.setText(body);
        name = dialog.findViewById(R.id.tv2_name);
        tv3_checkmaildlg = dialog.findViewById(R.id.tv3_checkmaildlg);
        mobile = dialog.findViewById(R.id.tv4_mobile);
        address = dialog.findViewById(R.id.tv_message);
        rejected_img = dialog.findViewById(R.id.iv_checkmaildlg);
        btn_reject = dialog.findViewById(R.id.btn_checkmaildlg);
        btn_reject.setText("Close");
        rejected_img.setImageResource(R.drawable.ic_passcode_rejected);


        authorized_person.setText("Child exit declined by");
        name.setVisibility(View.VISIBLE);
        mobile.setVisibility(View.VISIBLE);
        name.setText(resident_name);


        if (block_name != null && !block_name.equals("null") && !block_name.equals(""))
            tv3_checkmaildlg.setText(String.format("%s, %s", property_number, block_name));
        else
            tv3_checkmaildlg.setText(String.format("%s", property_number));

        mobile.setText(String.format("Child name : %s", child_name));
        btn_reject.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (noti != -1)
                    cancelNotification(noti);
                if (isDirect1) {
                    Intent intent11 = new Intent("refresh_child_list");
                    sendBroadcast(intent11);
                }
                dialog.dismiss();
            }
        });
        address.setVisibility(View.GONE);


    }

    // Visitor accpted
    public void seekAcceptedDialogeNew(Boolean isDirect, NotiData notiData, int notificationId) {

        dialogSeekAuthentication = Apputils.getInstance().displayDialog(HomepageActivity.this, R.layout.seek_authorization_confirm_dialog);
        visitor_id = notiData.getNotification_id();
        visitor_type = notiData.getVisitor_type();
        body = notiData.getNotification_description();
        child_name = notiData.getChild_name();
        guest_name = notiData.getVisitor_name();
        resident_name = notiData.getResident_name();
        guest_mobile = notiData.getVisitor_mobile();
        property_number = notiData.getProperty_number();
        block_name = notiData.getBlock_department_name();
        dialogSeekAuthentication.setCancelable(false);


        Log.e("hvbfvbfbvhbfv", "fvhfvbfhbv " + notiData.getResident_name());

        Log.e("hvbfvbfbvhbfv", "visitor type  " + notiData.getVisitor_type());

        authorized_person = dialogSeekAuthentication.findViewById(R.id.tv1_action);

        tv3_checkmaildlg = dialogSeekAuthentication.findViewById(R.id.tv3_checkmaildlg);
        name = dialogSeekAuthentication.findViewById(R.id.tv2_name);
        mobile = dialogSeekAuthentication.findViewById(R.id.tv4_mobile);
        address = dialogSeekAuthentication.findViewById(R.id.tv_message);
        btn_accept = dialogSeekAuthentication.findViewById(R.id.btn_checkmaildlg);
        btn_cancel = dialogSeekAuthentication.findViewById(R.id.btn_cancel);
        name.setVisibility(View.VISIBLE);
        mobile.setVisibility(View.VISIBLE);


        authorized_person.setText(" Visit request accepted by ");
        name.setText(resident_name);
        mobile.setText(guest_name);
        address.setText(guest_mobile);
        if (block_name != null && !block_name.equals("null") && !block_name.equals(""))
            tv3_checkmaildlg.setText(String.format("%s, %s", property_number, block_name));
        else
            tv3_checkmaildlg.setText(String.format("%s", property_number));


        //    btn_accept.setText("Ok");
        btn_accept.setText("Allow");


        btn_accept.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //  if(notificationId!=-1)

                //    cancelNotification(notificationId);
//                dialog.dismiss();
                refreshFragments();
                chageVisitioStatusApi1(notificationId, "1", "notificationPage");

                NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
                //       notificationManager.cancel(notificationId);

            }
        });


        btn_cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialogSeekAuthentication.cancel();
                //chageVisitioStatusApi(notificationId,"2","notificationPage");
            }
        });

//        Log.e("hvbfvbfbvhbfvf","visitor type  "+notiData.getVisitor_type());
//        Log.e("hvbfvbfbvhbfvf","visitor type  "+Apputils.issecondarysecuritylocation(HomepageActivity.this));

        if (visitor_type != null)
            if (!Apputils.issecondarysecuritylocation(HomepageActivity.this))
                if (visitor_type.equalsIgnoreCase("Planned")) {

                    //  Log.e("hvbfvbfbvhbfvf","in side "+notiData.getVisitor_type());

                    CustomEditText et_vehicleno_guestvstr = dialogSeekAuthentication.findViewById(R.id.et_vehicleno_guestvstr);
                    CustomEditText et_temp_guestvstr = dialogSeekAuthentication.findViewById(R.id.et_temp_guestvstr);
                    CustomEditText et_visual_guestvstr = dialogSeekAuthentication.findViewById(R.id.et_visual_guestvstr);
                    et_vehicleno_guestvstr.setFilters(new InputFilter[]{new InputFilter.AllCaps()});
                    ConstraintLayout secondlayout = dialogSeekAuthentication.findViewById(R.id.secondlayout);
                    ConstraintLayout firstlayout = dialogSeekAuthentication.findViewById(R.id.firstlayout);
                    framePhoto = dialogSeekAuthentication.findViewById(R.id.frame_photo);
                    imgPhoto = dialogSeekAuthentication.findViewById(R.id.img_photo);
                    ImageView imgClose = dialogSeekAuthentication.findViewById(R.id.img_close);
                    Button btn_FPdlg1 = dialogSeekAuthentication.findViewById(R.id.btn_checkmaildlg1);
                    ConstraintLayout constUploadphoto = dialogSeekAuthentication.findViewById(R.id.const_uploadphoto);
                    imgClose.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            framePhoto.setVisibility(View.GONE);
                            imgPhoto.setImageBitmap(null);
                        }
                    });

                    constUploadphoto.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {

                            bottomSheetDialog.show();

                        }
                    });

                    //    btn_accept.setText("PROCEED");
                    btn_accept.setText("Allow");
                    btn_accept.setOnClickListener(view -> {
                        firstlayout.setVisibility(View.GONE);
                        secondlayout.setVisibility(View.VISIBLE);
                    });
                    btn_FPdlg1.setOnClickListener(view -> {

                        String vehicle_no = et_vehicleno_guestvstr.getText().toString();
                        String visual = et_visual_guestvstr.getText().toString();
                        String temp = et_temp_guestvstr.getText().toString();
                        if (framePhoto.getVisibility() == View.VISIBLE) {


                            if (!TextUtils.isEmpty(vehicle_no) && vehicle_no.length() > 0 && !Apputils.getInstance().checkVehicleRegno(vehicle_no)) {
                                et_vehicleno_guestvstr.setSelection(et_vehicleno_guestvstr.getText().length());
                                showToastMessage(HomepageActivity.this, "Please enter valid vehicle number");
                            } else {

                                dialogSeekAuthentication.dismiss();
                                showProgress("Please wait....");
                                new SubmitVisitorDetailsRequest(notificationId, visitor_id,
                                        vehicle_no, loginResponse.getData().getSecurity_person_id()
                                        , temp
                                        , visual).execute();

                            }
                        } else {
                            Toast.makeText(HomepageActivity.this, "Please Upload Picture", Toast.LENGTH_SHORT).show();
                        }
                    });


                }

    }

    //VISITOR Rejected
    public void seekRejectedDialogeNew(Boolean isDirect, NotiData notiData, int notificationId) {

        Dialog dialog = Apputils.getInstance().displayDialog(HomepageActivity.this, R.layout.seek_authorization_confirm_dialog);

        //  body = remoteMessage.getData().get("body");
        reason = notiData.getReject_reason();
        guest_name = notiData.getVisitor_name();
        //   block_name = remoteMessage.getData().get("block_name");
        //   property_number = remoteMessage.getData().get("property_number");

        property_number = notiData.getProperty_number();
        block_name = notiData.getBlock_department_name();

        resident_name = notiData.getResident_name();
        child_name = notiData.getChild_name();

        String type = notiData.getVisitor_type();

        //  Log.e("vjnfvbfbvfv","fvhfvb "+type);

        authorized_person = dialog.findViewById(R.id.tv1_action);
//        authorized_person.setText(body);
        name = dialog.findViewById(R.id.tv2_name);
        tv3_checkmaildlg = dialog.findViewById(R.id.tv3_checkmaildlg);
        mobile = dialog.findViewById(R.id.tv4_mobile);
        address = dialog.findViewById(R.id.tv_message);
        rejected_img = dialog.findViewById(R.id.iv_checkmaildlg);
        btn_reject = dialog.findViewById(R.id.btn_checkmaildlg);
        btn_reject.setText("Close");
        rejected_img.setImageResource(R.drawable.ic_passcode_rejected);

        Button btn_cancelReject = dialog.findViewById(R.id.btn_cancel);

        btn_cancelReject.setVisibility(View.GONE);

        authorized_person.setText("Visit request declined by ");
        name.setVisibility(View.VISIBLE);
        tv3_checkmaildlg.setVisibility(View.VISIBLE);

        name.setText(resident_name);
        tv3_checkmaildlg.setText(reason);


        mobile.setVisibility(View.GONE);
        address.setVisibility(View.GONE);
        btn_reject.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                if (notificationId != -1)
                    cancelNotification(notificationId);
                dialog.dismiss();

                refreshFragments();
            }
        });


    }

    //Child accpted
    public void seekChildAcceptedDialogeNew(Boolean isDirect, NotiData notiData, int notificationId) {


        //  Toast.makeText(this, "Helllo", Toast.LENGTH_SHORT).show();
        //  Log.e("dhdgvdgvdgvd","herllo ");

        Dialog dialog = Apputils.getInstance().displayDialog(HomepageActivity.this, R.layout.seek_authorization_confirm_dialog);

        visitor_id = notiData.getVisitor_id();
        visitor_type = notiData.getVisitor_type();
        //     body = remoteMessage.getData().get("body");
        child_name = notiData.getChild_name();
        guest_name = notiData.getVisitor_name();
        resident_name = notiData.getResident_name();
        guest_mobile = notiData.getVisitor_mobile();
        //   property_number = remoteMessage.getData().get("property_number");
        //    block_name = remoteMessage.getData().get("block_name");
        String type = notiData.getNoti_type();
        dialog.setCancelable(false);


        authorized_person = dialog.findViewById(R.id.tv1_action);

        tv3_checkmaildlg = dialog.findViewById(R.id.tv3_checkmaildlg);
        name = dialog.findViewById(R.id.tv2_name);
        mobile = dialog.findViewById(R.id.tv4_mobile);
        address = dialog.findViewById(R.id.tv_message);
        btn_accept = dialog.findViewById(R.id.btn_checkmaildlg);
        btn_cancel = dialog.findViewById(R.id.btn_cancel);

        if (type.equalsIgnoreCase("child")) {
            btn_cancel.setVisibility(View.GONE);
        }

        btn_cancel.setVisibility(View.GONE);

        name.setVisibility(View.VISIBLE);
        mobile.setVisibility(View.VISIBLE);

        authorized_person.setText(" Child exit approved by ");
        name.setText(resident_name);

        if (block_name != null && !block_name.equals("null") && !block_name.equals(""))
            tv3_checkmaildlg.setText(String.format("%s, %s", property_number, block_name));
        else
            tv3_checkmaildlg.setText(String.format("%s", property_number));

        mobile.setText(String.format("Child name : %s", child_name));

        address.setVisibility(View.GONE);


        btn_accept.setText("Ok");

        btn_accept.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (notificationId != -1)
                    cancelNotification(notificationId);
                if (isDirect) {
                    Intent intent11 = new Intent("refresh_child_list");
                    sendBroadcast(intent11);
                }
                dialog.dismiss();
            }
        });


    }


    // Child Rejected
    public void seekChildRejectedDialogeNew(Boolean isDirect1, NotiData notiData, int noti) {
        Dialog dialog = Apputils.getInstance().displayDialog(HomepageActivity.this, R.layout.seek_authorization_confirm_dialog);

        //  body = remoteMessage.getData().get("body");
        reason = notiData.getReject_reason();
        guest_name = notiData.getVisitor_name();
        // block_name = remoteMessage.getData().get("block_name");
        //   property_number = remoteMessage.getData().get("property_number");
        resident_name = notiData.getResident_name();
        child_name = notiData.getChild_name();

        authorized_person = dialog.findViewById(R.id.tv1_action);
//        authorized_person.setText(body);
        name = dialog.findViewById(R.id.tv2_name);
        tv3_checkmaildlg = dialog.findViewById(R.id.tv3_checkmaildlg);
        mobile = dialog.findViewById(R.id.tv4_mobile);
        address = dialog.findViewById(R.id.tv_message);
        rejected_img = dialog.findViewById(R.id.iv_checkmaildlg);
        btn_reject = dialog.findViewById(R.id.btn_checkmaildlg);

        btn_cancel = dialog.findViewById(R.id.btn_cancel);
        btn_reject.setText("Close");
        rejected_img.setImageResource(R.drawable.ic_passcode_rejected);


        btn_cancel.setVisibility(View.GONE);


        authorized_person.setText("Child exit declined by");
        name.setVisibility(View.VISIBLE);
        mobile.setVisibility(View.VISIBLE);
        name.setText(resident_name);


        if (block_name != null && !block_name.equals("null") && !block_name.equals(""))
            tv3_checkmaildlg.setText(String.format("%s, %s", property_number, block_name));
        else
            tv3_checkmaildlg.setText(String.format("%s", property_number));

        mobile.setText(String.format("Child name : %s", child_name));
        btn_reject.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (noti != -1)
                    cancelNotification(noti);
                if (isDirect1) {
                    Intent intent11 = new Intent("refresh_child_list");
                    sendBroadcast(intent11);
                }
                dialog.dismiss();
            }
        });
        address.setVisibility(View.GONE);


    }


    private void chageVisitioStatusApi(RemoteMessage notificationIdf, String action, String from) {
        Log.e("hgdgfdgfgdgfdg", "id: " + notificationIdf);
        Log.e("hgdgfdgfgdgfdg", "action: " + action);


        Log.e("hgdgfdgfgdgfdg", "VISITOR_ID: " + SharedPreference.getStringPreference(this, "VISITOR_ID"));

        //      String notificationId = SharedPreference.getStringPreference(this,"VISITOR_ID");

        //     String url ="http://versatilemobitech.mobi/redrhino/api/change_visitor_status";
        String url = Apiclient.BASE_URL + "change_visitor_status";

        showProgress("Please wait...");
        StringRequest stringRequest = new StringRequest(Request.Method.POST, url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        hideProgress();

                        Log.e("hgdgfdgfgdgfdg", "res : " + response.toString());

                        try {
                            JSONObject jsonObject = new JSONObject(response);

                            String message = jsonObject.getString("message");
                            dialogSeekAuthentication.dismiss();

                            if (from.equalsIgnoreCase("notificationPage")) {
                                Log.e("jvhbfhvbfvfb", "Site id ff Home  " + SharedPreference.getStringPreference(HomepageActivity.this, "SECURITYID"));
                                Log.e("jvhbfhvbfvfb", "Site id ff " + SharedPreference.getStringPreference(HomepageActivity.this, "SITEID"));

                                String sec_id = SharedPreference.getStringPreference(HomepageActivity.this, "SECURITYID");
                                String site_id = SharedPreference.getStringPreference(HomepageActivity.this, "SITEID");

                                ((NotificationFragment) tabsAdapter.getItem(3)).getNotifications(sec_id, site_id);

                            }


                            Toast.makeText(HomepageActivity.this, "" + message, Toast.LENGTH_SHORT).show();
                            Log.e("hgdgfdgfgdgfdg", "res: " + response.toString());

                        } catch (JSONException e) {
                            e.printStackTrace();
                            Log.e("hgdgfdgfgdgfdg", "try: " + e.toString());
                        }

                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                hideProgress();
                Toast.makeText(HomepageActivity.this, "Something went wrong in server", Toast.LENGTH_SHORT).show();
                Log.e("hgdgfdgfgdgfdg", "onErrorResponse: " + error.toString());
            }
        }) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                Map<String, String> params = new HashMap<>();
                params.put("visitor_id", notificationIdf.getData().get("visitor_id"));//
                params.put("action", action);
                return params;
            }
        };
        requestQueue.add(stringRequest);


    }

    private void chageVisitioStatusApi1(int notificationIdf, String action, String from) {
        Log.e("hgdgfdgfgdgfdg", "id: " + notificationIdf);
        Log.e("hgdgfdgfgdgfdg", "action: " + action);


        Log.e("hgdgfdgfgdgfdg", "VISITOR_ID: " + SharedPreference.getStringPreference(this, "VISITOR_ID"));

        //      String notificationId = SharedPreference.getStringPreference(this,"VISITOR_ID");

        //     String url ="http://versatilemobitech.mobi/redrhino/api/change_visitor_status";
        String url = Apiclient.BASE_URL + "change_visitor_status";

        showProgress("Please wait...");
        StringRequest stringRequest = new StringRequest(Request.Method.POST, url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        hideProgress();

                        Log.e("hgdgfdgfgdgfdg", "res : " + response.toString());

                        try {
                            JSONObject jsonObject = new JSONObject(response);

                            String message = jsonObject.getString("message");
                            dialogSeekAuthentication.dismiss();

                            if (from.equalsIgnoreCase("notificationPage")) {
                                Log.e("jvhbfhvbfvfb", "Site id ff Home  " + SharedPreference.getStringPreference(HomepageActivity.this, "SECURITYID"));
                                Log.e("jvhbfhvbfvfb", "Site id ff " + SharedPreference.getStringPreference(HomepageActivity.this, "SITEID"));

                                String sec_id = SharedPreference.getStringPreference(HomepageActivity.this, "SECURITYID");
                                String site_id = SharedPreference.getStringPreference(HomepageActivity.this, "SITEID");

                                ((NotificationFragment) tabsAdapter.getItem(3)).getNotifications(sec_id, site_id);

                            }


                            Toast.makeText(HomepageActivity.this, "" + message, Toast.LENGTH_SHORT).show();
                            Log.e("hgdgfdgfgdgfdg", "res: " + response.toString());

                        } catch (JSONException e) {
                            e.printStackTrace();
                            Log.e("hgdgfdgfgdgfdg", "try: " + e.toString());
                        }

                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                hideProgress();
                Toast.makeText(HomepageActivity.this, "Something went wrong in server", Toast.LENGTH_SHORT).show();
                Log.e("hgdgfdgfgdgfdg", "onErrorResponse: " + error.toString());
            }
        }) {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                Map<String, String> params = new HashMap<>();
                params.put("visitor_id", String.valueOf(notificationIdf));//
                params.put("action", action);
                return params;
            }
        };
        requestQueue.add(stringRequest);


    }

    public class SubmitVisitorDetailsRequest extends AsyncTask<String, String, String> {
        String visitor_id, vehicle_no, security_person_id, visual_appearance, temperature;
        int noti;

        public SubmitVisitorDetailsRequest(int noti, String visitor_id, String vehicle_no, String security_person_id
                , String temperature, String visual_appearance) {
            this.noti = noti;
            this.visitor_id = visitor_id;
            this.vehicle_no = vehicle_no;
            this.security_person_id = security_person_id;
            this.visual_appearance = visual_appearance;
            this.temperature = temperature;
        }

        @Override
        protected void onPreExecute() {
            // TODO Auto-generated method stub
            super.onPreExecute();
        }

        @SuppressLint("WrongThread")
        @Override
        protected String doInBackground(String... params) {

            String uploadresponse = "";

            HttpClient httpClient = new DefaultHttpClient();
            HttpPost postRequest = new HttpPost(Apiclient.BASE_URL + "submit_visitor_details");

            MultipartEntityBuilder reqEntity = MultipartEntityBuilder.create();
            reqEntity.setMode(HttpMultipartMode.BROWSER_COMPATIBLE);

            try {

                File file = new File(select_imgpath);

                FileBody fileBody = new FileBody(file); //image should be a String

                reqEntity.addPart("picture", fileBody);

                reqEntity.addPart("visitor_id", new StringBody(visitor_id, ContentType.TEXT_PLAIN));
                if (vehicle_no != null && !vehicle_no.equals("null") && !vehicle_no.equals(""))
                    reqEntity.addPart("vehicle_number", new StringBody(vehicle_no, ContentType.TEXT_PLAIN));
                reqEntity.addPart("security_person_id", new StringBody(security_person_id, ContentType.TEXT_PLAIN));
                if (temperature != null && !temperature.equals("null"))
                    reqEntity.addPart("temperature", new StringBody(temperature, ContentType.TEXT_PLAIN));
                if (visual_appearance != null && !visual_appearance.equals("null"))
                    reqEntity.addPart("visual_appearance", new StringBody(visual_appearance, ContentType.TEXT_PLAIN));

                HttpEntity entity = reqEntity.build();

                postRequest.setEntity(entity);
                HttpResponse response = (HttpResponse) httpClient.execute(postRequest);
                BufferedReader reader = new BufferedReader(new InputStreamReader(response.getEntity().getContent(), "UTF-8"));
                String sResponse;
                StringBuilder s = new StringBuilder();

                while ((sResponse = reader.readLine()) != null) {
                    s = s.append(sResponse);
                }
                uploadresponse = "" + s;
                String sec_id = SharedPreference.getStringPreference(HomepageActivity.this, "SECURITYID");
                String site_id = SharedPreference.getStringPreference(HomepageActivity.this, "SITEID");
                ((NotificationFragment) tabsAdapter.getItem(3)).getNotifications(sec_id, site_id);
            } catch (Exception e) {
                Log.e(e.getClass().getName(), e.getMessage());
            }

            return uploadresponse;
        }

        @Override
        protected void onPostExecute(String result) {
            // TODO Auto-generated method stub
            hideProgress();

            try {
                if (!result.equals("")) {
                    JSONObject jsonObject = new JSONObject(result);
                    if (!jsonObject.getString("auth_token").equals(loginResponse.getAuth_token())) {

                        homePageInteractor.logout1(loginResponse.getData().getSecurity_person_id());


                    } else {
                        if (jsonObject.getInt("status") == 200) {
                            if (noti != -1)
                                cancelNotification(noti);
                            show_gateselectn_succeed();
                        } else
                            show_gateselectn_succeed(jsonObject.getString("message"));
                    }
                } else {
                    invalidPasscode("Something went wrong. Please try again.");
                }
            } catch (Exception e) {
                invalidPasscode("Something went wrong. Please try again.");
                e.printStackTrace();
            }

            super.onPostExecute(result);
        }
    }

    private void invalidPasscode(String message) {

        Dialog dialog = Apputils.getInstance().displayDialog(HomepageActivity.this, R.layout.passcode_invaliddialog);
        Button btn_invalidpscoddlg = dialog.findViewById(R.id.btn1_invalidpscoddlg);
        TextView tv1_invalidpscoddlg = dialog.findViewById(R.id.tv1_invalidpscoddlg);
        tv1_invalidpscoddlg.setText(message);
        btn_invalidpscoddlg.setOnClickListener(view -> {
            dialog.dismiss();

        });
    }

    private void show_gateselectn_succeed() {
        Dialog dialog = Apputils.getInstance().displayDialog(HomepageActivity.this, R.layout.checkemail_dialog);
        TextView textView = dialog.findViewById(R.id.tv2_checkmaildlg);
//        textView.setText(message);
        textView.setVisibility(View.GONE);
        Button btn_FPdlg = dialog.findViewById(R.id.btn_checkmaildlg);
        btn_FPdlg.setOnClickListener(view -> {
            dialog.dismiss();
            refreshFragments();
        });
    }

    private void show_gateselectn_succeed(String message) {
        Dialog dialog = Apputils.getInstance().displayDialog(HomepageActivity.this, R.layout.checkemail_dialog);
        TextView textView = dialog.findViewById(R.id.tv2_checkmaildlg);
        textView.setText(message);
        Button btn_FPdlg = dialog.findViewById(R.id.btn_checkmaildlg);
        btn_FPdlg.setOnClickListener(view -> {
            dialog.dismiss();
        });
    }

    private BroadcastReceiver mFroregroundNotification = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            try {
                if (intent != null) {
                    String action = intent.getAction();
                    Bundle extras = intent.getExtras();
                    RemoteMessage remoteMessage = (RemoteMessage) extras.getParcelable("remoteMessage");
                    int notificationId = extras.getInt("notificationId", -1);
                    if (action.equalsIgnoreCase(Constants.FOREGROUND_NOTIFICATION)) {

                        if (SharedPrefrenceData.getStringPreference(HomepageActivity.this, "GOTNOTIFICATION") != null &&
                                SharedPrefrenceData.getStringPreference(HomepageActivity.this, "GOTNOTIFICATION").equalsIgnoreCase("YES")) {

                            String notitype = remoteMessage.getData().get("type");
                            if (notitype.equalsIgnoreCase("unplanned_guest_authentication")
                                    || notitype.equalsIgnoreCase("planned_guest_authentication")) {
                                SharedPrefrenceData.setStringPreference(HomepageActivity.this, "GOTNOTIFICATION", "NO", "HomepageActivity");
                                if (intent.getExtras().getString("action").equalsIgnoreCase("Accepted")) {
                                    //  seekAcceptedDialoge(true, remoteMessage, notificationId);
                                    checkVisitorStatus1(remoteMessage, notificationId);
                                } else if (intent.getExtras().getString("action").equalsIgnoreCase("Rejected")) {
                                    seekRejectedDialoge(true, remoteMessage, notificationId);
                                }
                            } else if (notitype.equalsIgnoreCase("child_authentication")
                                    || notitype.equalsIgnoreCase("child_safety")) {
                                SharedPrefrenceData.setStringPreference(HomepageActivity.this, "GOTNOTIFICATION", "NO", "HomepageActivity");
                                if (remoteMessage.getData().get("action").equalsIgnoreCase("Accepted")) {
                                    seekChildAcceptedDialoge(true, remoteMessage, notificationId);
                                } else if (remoteMessage.getData().get("action").equalsIgnoreCase("Rejected")) {
                                    seekChildRejectedDialoge(true, remoteMessage, notificationId);
                                }
                            } else if (notitype.equalsIgnoreCase("sos")) {
                                if (Build.VERSION.SDK_INT >= 23) {
                                    if (!Settings.canDrawOverlays(HomepageActivity.this)) {
                                        Handler handler = new Handler(Looper.getMainLooper());
                                        handler.post(new Runnable() {
                                            public void run() {
                                                Toast.makeText(getApplicationContext(), "Permission Denied to show alert", Toast.LENGTH_SHORT).show();
                                            }
                                        });
                                    } else {
                                        Intent i = new Intent(getApplicationContext(), FloatingService.class);
                                        i.putExtra("remoteMessage", remoteMessage);
                                        i.putExtra("notificationId", notificationId);
                                        SharedPrefrenceData.setStringPreference(getApplicationContext(), "GOTNOTIFICATION", "NO", "Firemessage");
                                        startService(i);
                                    }
                                } else {

                                    Intent i = new Intent(getApplicationContext(), FloatingService.class);
                                    i.putExtra("remoteMessage", remoteMessage);
                                    i.putExtra("notificationId", notificationId);
                                    SharedPrefrenceData.setStringPreference(getApplicationContext(), "GOTNOTIFICATION", "NO", "Firemessage");
                                    startService(i);

                                }

                            } else if (notitype.equalsIgnoreCase("sos_response")) {
                                SharedPrefrenceData.setStringPreference(HomepageActivity.this, "GOTNOTIFICATION", "NO", "HomepageActivity");
                            } else if (notitype.equalsIgnoreCase("material_out")) {
                                SharedPrefrenceData.setStringPreference(HomepageActivity.this, "GOTNOTIFICATION", "NO", "HomepageActivity");
                                Intent intent11 = new Intent("material_out_refresh");
                                sendBroadcast(intent11);
                            }

                        }


                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }

        }
    };


    public void checkVisitorStatus1(RemoteMessage remoteMessage, int notificationId) {

        if (isNetworkConnected()) {
            showProgress("Please wait...");
            ApiService apiService = Apiclient.getRetrofit().create(ApiService.class);
            Call<ResponseBody> call = apiService.checkVisitorStatus(remoteMessage.getData().get("visitor_id"));
            call.enqueue(new CallbackWithRetry<ResponseBody>() {

                @Override
                public void onResponse(@NonNull Call<ResponseBody> call, @NonNull retrofit2.Response<ResponseBody> response) {
                    hideProgress();
                    try {

                        String jsonstr = response.body().string();
                        Log.e("BaseActivity", "checkVisitorStatus RESPONSE::" + jsonstr);

                        JSONObject jsonObject = new JSONObject(jsonstr);
                        String req_message = jsonObject.getString("visitor_status");

                        if (req_message.equalsIgnoreCase("false")) {
                            seekAcceptedDialoge(true, remoteMessage, notificationId);
                        } else {
                            Toast.makeText(HomepageActivity.this, "Already authorized", Toast.LENGTH_LONG).show();
                        }


                    } catch (Exception e) {

                        Toast.makeText(HomepageActivity.this, "Something went wrong in server", Toast.LENGTH_SHORT).show();

                    }

                }

                @Override
                public void onFailedAfterRetry(Throwable t) {
                    hideProgress();
                    Toast.makeText(HomepageActivity.this, "Something went wrong in server", Toast.LENGTH_SHORT).show();

                }
            });
        } else {

            Apputils.Singlebuttondialog(this, "Please check your Network connection", new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                }
            });
        }

    }

    private void setReferences() {

        homePageInteractor = new HomePageInteractor(this);
        homePageInteractor.setListener(this);
        ButterKnife.bind(this);
        loginResponse = userPrefs.getLoginResponse();
//        imgAdd=findViewById(R.id.img_add);
        imgEntryProfile = findViewById(R.id.img_entry_profile);
        cardImgEntry = findViewById(R.id.card_img_entry);
        Glide.with(this)  // this
                .load(loginResponse.getData().getPicture())
                .placeholder(R.drawable.ic_menu_profile)
                .apply(RequestOptions.circleCropTransform())
                .into(imgEntryProfile);

//        tvTitle=findViewById(R.id.tv_title);

        tabsAdapter = new TabsAdapter(HomepageActivity.this, getSupportFragmentManager());
        tabsAdapter.addFragment(new EntryFragment());
        tabsAdapter.addFragment(new ExitFragment());
        tabsAdapter.addFragment(new AlertsFragment());
        tabsAdapter.addFragment(new NotificationFragment());
        tabsAdapter.addFragment(new SearchFragment());
        viewpager_homepage.setAdapter(tabsAdapter);
        fragmentManager = getSupportFragmentManager();
        tablayt_homepage.setupWithViewPager(viewpager_homepage);
        viewpager_homepage.setCurrentItem(0);
        viewpager_homepage.setOffscreenPageLimit(0);
        tv_currentloctn.setVisibility(View.GONE);


        tablayt_homepage.setTabGravity(TabLayout.GRAVITY_FILL);// donot set tabmode as scrollable with gravity as gravity_fill
        for (int i = 0; i < tablayt_homepage.getTabCount(); i++) {

            TabLayout.Tab tab = tablayt_homepage.getTabAt(i);
            tab.setCustomView(tabsAdapter.getTabView(i));
        }

        tv_currentloctn.setText(loginResponse.getData().getSite_name());

        viewpager_homepage.addOnPageChangeListener(new ViewPager.OnPageChangeListener() {
            @Override
            public void onPageScrolled(int position, float positionOffset, int positionOffsetPixels) {

            }

            @Override
            public void onPageSelected(int position) {

                String imageUrl = loginResponse.getData().getPicture();
                if (!imageUrl11.equals(imageUrl)) {
                    imageUrl11 = imageUrl;
                    View hView = navigationView.getHeaderView(0);
                    ImageView imgProfile = hView.findViewById(R.id.img_profile);
                    Glide.with(HomepageActivity.this)  // this
                            .load(imageUrl)
                            .placeholder(R.drawable.ic_menu_profile)
                            .apply(RequestOptions.circleCropTransform())
                            .into(imgProfile);
                    Glide.with(HomepageActivity.this)  // this
                            .load(loginResponse.getData().getPicture())
                            .placeholder(R.drawable.ic_menu_profile)
                            .apply(RequestOptions.circleCropTransform())
                            .into(imgEntryProfile);
                }
                current_tabpos = position;
                Log.e("VIEWPAGER", String.valueOf(position));
                if (position == 0) {


                    cardImgEntry.setVisibility(View.VISIBLE);
                    tv_currentloctn.setVisibility(View.GONE);
                }
                if (position == 1) {
                    cardImgEntry.setVisibility(View.VISIBLE);
                    tv_currentloctn.setVisibility(View.VISIBLE);
                    ((ExitFragment) tabsAdapter.getItem(position)).callapii(position);
                }
                if (position == 2) {
                    cardImgEntry.setVisibility(View.VISIBLE);
                    tv_currentloctn.setVisibility(View.VISIBLE);
                    ((AlertsFragment) tabsAdapter.getItem(position)).callapii(position);
                }
                if (position == 3) {
                    cardImgEntry.setVisibility(View.INVISIBLE);
                    tv_currentloctn.setVisibility(View.GONE);
                    ((NotificationFragment) tabsAdapter.getItem(position)).callapii(position);
                }
                if (position == 4) {
                    cardImgEntry.setVisibility(View.VISIBLE);
                    tv_currentloctn.setVisibility(View.VISIBLE);
                    ((SearchFragment) tabsAdapter.getItem(position)).callapii(position);
                }

            }

            @Override
            public void onPageScrollStateChanged(int state) {

            }
        });

        tablayt_homepage.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {

            @Override
            public void onTabSelected(TabLayout.Tab tab) {

                String imageUrl = loginResponse.getData().getPicture();
                if (!imageUrl11.equals(imageUrl)) {
                    imageUrl11 = imageUrl;
                    View hView = navigationView.getHeaderView(0);
                    ImageView imgProfile = hView.findViewById(R.id.img_profile);
                    Glide.with(HomepageActivity.this)  // this
                            .load(imageUrl)
                            .placeholder(R.drawable.ic_menu_profile)
                            .apply(RequestOptions.circleCropTransform())
                            .into(imgProfile);
                    Glide.with(HomepageActivity.this)  // this
                            .load(loginResponse.getData().getPicture())
                            .placeholder(R.drawable.ic_menu_profile)
                            .apply(RequestOptions.circleCropTransform())
                            .into(imgEntryProfile);
                }

                TextView tv_customtab = tab.getCustomView().findViewById(R.id.tv_customtab);
                ImageView iv_customtab = tab.getCustomView().findViewById(R.id.iv_customtab);
                tv_customtab.setText(tabstitles[tab.getPosition()]);
                tv_currentloctn.setVisibility(View.GONE);
                Drawable drawable = null;

                current_tabpos = tab.getPosition();
                switch (tab.getPosition()) {

                    case 0:
                        drawable = AppCompatResources.getDrawable(HomepageActivity.this, R.drawable.ic_barrier_colored);
                        break;
                    case 1:
                        drawable = AppCompatResources.getDrawable(HomepageActivity.this, R.drawable.ic_exit_colored);
                        break;
                    case 2:
                        drawable = AppCompatResources.getDrawable(HomepageActivity.this, R.drawable.ic_bell_colored);
                        break;
                    case 3:
                        drawable = AppCompatResources.getDrawable(HomepageActivity.this, R.drawable.ic_profile_colored);
                        break;
                    case 4:
                        drawable = AppCompatResources.getDrawable(HomepageActivity.this, R.drawable.ic_search_colored);
                        break;
                    default:
                        drawable = AppCompatResources.getDrawable(HomepageActivity.this, R.drawable.ic_barrier_colored);
                        break;

                }
                tv_customtab.setTextColor(getResources().getColor(R.color.colorAccent));
                iv_customtab.setImageDrawable(drawable);
                Log.e("TABS", String.valueOf(tab.getPosition()));
                /*int position = tab.getPosition();
                if (position == 1) {
                    ((ExitFragment) tabsAdapter.getItem(position)).callapii(position);
                }
                if (position == 2) {
                    ((AlertsFragment) tabsAdapter.getItem(position)).callapii(position);
                }
                if (position == 3) {
                    ((ProfileFragment) tabsAdapter.getItem(position)).callapii(position);
                }
                if (position == 4) {
                    ((SearchFragment) tabsAdapter.getItem(position)).callapii(position);
                }*/

            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {

                String imageUrl = loginResponse.getData().getPicture();
                if (!imageUrl11.equals(imageUrl)) {
                    imageUrl11 = imageUrl;
                    View hView = navigationView.getHeaderView(0);
                    ImageView imgProfile = hView.findViewById(R.id.img_profile);
                    Glide.with(HomepageActivity.this)  // this
                            .load(imageUrl)
                            .placeholder(R.drawable.ic_menu_profile)
                            .apply(RequestOptions.circleCropTransform())
                            .into(imgProfile);
                    Glide.with(HomepageActivity.this)  // this
                            .load(loginResponse.getData().getPicture())
                            .placeholder(R.drawable.ic_menu_profile)
                            .apply(RequestOptions.circleCropTransform())
                            .into(imgEntryProfile);
                }
                TextView tv_customtab = tab.getCustomView().findViewById(R.id.tv_customtab);
                ImageView iv_customtab = tab.getCustomView().findViewById(R.id.iv_customtab);
                tv_customtab.setText(tabstitles[tab.getPosition()]);
                Drawable drawable = null;
                switch (tab.getPosition()) {

                    case 0:
                        drawable = AppCompatResources.getDrawable(HomepageActivity.this, R.drawable.ic_barrier_default);
                        break;
                    case 1:
                        drawable = AppCompatResources.getDrawable(HomepageActivity.this, R.drawable.ic_exit_default);
                        break;
                    case 2:
                        drawable = AppCompatResources.getDrawable(HomepageActivity.this, R.drawable.ic_bell_default);
                        break;
                    case 3:
                        drawable = AppCompatResources.getDrawable(HomepageActivity.this, R.drawable.ic_profile_default);
                        break;
                    case 4:
                        drawable = AppCompatResources.getDrawable(HomepageActivity.this, R.drawable.ic_search_default);
                        break;
                    default:
                        drawable = AppCompatResources.getDrawable(HomepageActivity.this, R.drawable.ic_barrier_default);
                        break;
                }
                tv_customtab.setTextColor(getResources().getColor(R.color.tab_default));
                iv_customtab.setImageDrawable(drawable);
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {

                String imageUrl = loginResponse.getData().getPicture();
                if (!imageUrl11.equals(imageUrl)) {
                    imageUrl11 = imageUrl;
                    View hView = navigationView.getHeaderView(0);
                    ImageView imgProfile = hView.findViewById(R.id.img_profile);
                    Glide.with(HomepageActivity.this)  // this
                            .load(imageUrl)
                            .placeholder(R.drawable.ic_menu_profile)
                            .apply(RequestOptions.circleCropTransform())
                            .into(imgProfile);
                    Glide.with(HomepageActivity.this)  // this
                            .load(loginResponse.getData().getPicture())
                            .placeholder(R.drawable.ic_menu_profile)
                            .apply(RequestOptions.circleCropTransform())
                            .into(imgEntryProfile);
                }
                TextView tv_customtab = tab.getCustomView().findViewById(R.id.tv_customtab);
                ImageView iv_customtab = tab.getCustomView().findViewById(R.id.iv_customtab);
                tv_customtab.setText(tabstitles[tab.getPosition()]);
                Drawable drawable = null;
                switch (tab.getPosition()) {

                    case 0:
                        drawable = AppCompatResources.getDrawable(HomepageActivity.this, R.drawable.ic_barrier_colored);
                        break;
                    case 1:
                        drawable = AppCompatResources.getDrawable(HomepageActivity.this, R.drawable.ic_exit_colored);
                        break;
                    case 2:
                        drawable = AppCompatResources.getDrawable(HomepageActivity.this, R.drawable.ic_bell_colored);
                        break;
                    case 3:
                        drawable = AppCompatResources.getDrawable(HomepageActivity.this, R.drawable.ic_profile_colored);
                        break;
                    case 4:
                        drawable = AppCompatResources.getDrawable(HomepageActivity.this, R.drawable.ic_search_colored);
                        break;
                    default:
                        drawable = AppCompatResources.getDrawable(HomepageActivity.this, R.drawable.ic_barrier_colored);
                        break;

                }
                tv_customtab.setTextColor(getResources().getColor(R.color.colorAccent));
                iv_customtab.setImageDrawable(drawable);
            }
        });


        //Nevigation View
        drawer = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);


        menu = navigationView.getMenu();
        MenuItem target = menu.findItem(R.id.nav_childsaftey);


        if (!loginResponse.getData().getSite_type().equals("Business")) {
            target.setVisible(true);
        } else {
            target.setVisible(false);
        }

        toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        toggle = new ActionBarDrawerToggle(
                this, drawer, toolbar, R.string.navigation_drawer_open, R.string.navigation_drawer_close);

        imgSlider = findViewById(R.id.img_slider);
//        imgGroup=findViewById(R.id.img_group);
        imgSlider.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (drawer.isDrawerOpen(GravityCompat.START)) {
                    //drawer is open
//                    showStatus();
                    drawer.closeDrawer(GravityCompat.START);
                } else {
//                    showStatus();
                    drawer.openDrawer(GravityCompat.START);
                }
            }
        });

        drawer.addDrawerListener(toggle);
        drawer.setDrawerLockMode(DrawerLayout.LOCK_MODE_LOCKED_CLOSED);
        navigationView.setNavigationItemSelectedListener(this);
        toggle.setDrawerIndicatorEnabled(false);
        toggle.syncState();

        View hView = navigationView.getHeaderView(0);
        TextView tvUserName = hView.findViewById(R.id.tv_username);
        card_filter = hView.findViewById(R.id.card_filter);
        tvUserName.setText(loginResponse.getData().getName());

        ImageView imgProfile = hView.findViewById(R.id.img_profile);
        imageUrl11 = loginResponse.getData().getPicture();
        ImageView imgEdit = hView.findViewById(R.id.img_edt);
        imgEdit.setVisibility(View.GONE);
        Glide.with(this)  // this
                .load(imageUrl11)
                .placeholder(R.drawable.ic_menu_profile)
                .apply(RequestOptions.circleCropTransform())
                .into(imgProfile);
        Glide.with(HomepageActivity.this)  // this
                .load(loginResponse.getData().getPicture())
                .placeholder(R.drawable.ic_menu_profile)
                .apply(RequestOptions.circleCropTransform())
                .into(imgEntryProfile);

        tvUserName.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                drawer.closeDrawer(GravityCompat.START);
                viewpager_homepage.setCurrentItem(3);
                SetupNevigationColor(0);
                tv_currentloctn.setVisibility(View.GONE);
                cardImgEntry.setVisibility(View.INVISIBLE);
            }
        });
        navigationView.setItemIconTintList(null);
        SetupNevigationColor(3);

        imgEntryProfile.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {


                SetupNevigationColor(0);
                RedirectToFragment(new ProfileFragment(), null);

//                viewpager_homepage.setCurrentItem(3);
//                SetupNevigationColor(0);
//                tv_currentloctn.setVisibility(View.GONE);
//                cardImgEntry.setVisibility(View.INVISIBLE);
            }
        });
        card_filter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                drawer.closeDrawer(GravityCompat.START);
                viewpager_homepage.setCurrentItem(3);
                SetupNevigationColor(0);
                tv_currentloctn.setVisibility(View.GONE);
                cardImgEntry.setVisibility(View.INVISIBLE);
            }
        });
    }

    private void SetupNevigationColor(int selectedPosition) {
        //For Navigation View Item Text Color
        Menu menu = navigationView.getMenu();

        for (int i = 0; i < menu.size(); i++) {
            MenuItem menuItem = menu.getItem(i);
            SpannableString spanString = new SpannableString(menuItem.getTitle().toString());
            if (i == 8) {
                spanString = new SpannableString(loginResponse.getData().getUser_field() + " Directory");

            }
            //Selected Item Text Color
            if (i == selectedPosition) {
                spanString.setSpan(new ForegroundColorSpan(getResources().getColor(R.color.colorPrimary)), 0, spanString.length(), 0);
                int endLength = spanString.length() / 2;
                final CustomUnderlineSpan cu1s = new CustomUnderlineSpan
                        (getResources().getColor(R.color.colorPrimary), 0, endLength, 10, 20, 0);
                spanString.setSpan(cu1s, 0, endLength, 0);
            } else {
                spanString.setSpan(new ForegroundColorSpan(getResources().getColor(R.color.tab_default)), 0, spanString.length(), 0);
            }
            menuItem.setTitle(spanString);

            //Selected Item Icon Color
            switch (i) {
                case 0:
                    menuItem.setIcon(R.drawable.ic_menu_profile);
                    break;
                case 1:
                    menuItem.setIcon(R.drawable.ic_menu_alerts);
                    break;
                case 2:
                    menuItem.setIcon(R.drawable.ic_menu_search);
                    break;
                case 3:
                    menuItem.setIcon(R.drawable.ic_menu_entry);
                    break;
                case 4:
                    menuItem.setIcon(R.drawable.ic_menu_exit);
                    break;
                case 5:
                    menuItem.setIcon(R.drawable.ic_menu_packages);
                    break;
                case 6:
                    menuItem.setIcon(R.drawable.ic_menu_material_out);
                    break;
                case 7:
                    menuItem.setIcon(R.drawable.ic_menu_material_out);
                    break;
                case 8:
                    menuItem.setIcon(R.drawable.ic_menu_chilsatey);
                    break;
                case 9:
                    menuItem.setIcon(R.drawable.ic_menu_directory);
                    break;
                case 10:
                    menuItem.setIcon(R.drawable.ic_menu_logout);
                    break;
            }

            if (i == selectedPosition) {
                switch (i) {
                    case 0:
                        menuItem.setIcon(R.drawable.ic_menu_profile_selected);
                        break;
                    case 1:
                        menuItem.setIcon(R.drawable.ic_menu_alerts_selected);
                        break;
                    case 2:
                        menuItem.setIcon(R.drawable.ic_menu_search_selected);
                        break;
                    case 3:
                        menuItem.setIcon(R.drawable.ic_menu_entry_selected);
                        break;
                    case 4:
                        menuItem.setIcon(R.drawable.ic_menu_exit_selected);
                        break;
                    case 5:
                        menuItem.setIcon(R.drawable.ic_menu_packages_selected);
                        break;
                    case 6:
                        menuItem.setIcon(R.drawable.ic_menu_material_out_selected);
                        break;
                    case 7:
                        menuItem.setIcon(R.drawable.ic_menu_material_out_selected);
                        break;
                    case 8:
                        menuItem.setIcon(R.drawable.ic_menu_chilsatey_selected);
                        break;
                    case 9:
                        menuItem.setIcon(R.drawable.ic_menu_directory_selected);
                        break;
                    case 10:
                        menuItem.setIcon(R.drawable.ic_menu_logout_selected);
                        break;
                }
            }


        }

    }


    @Override
    public void onBackPressed() {

        if (current_tabpos > 0) {
            viewpager_homepage.setCurrentItem(0);
        } else {
            MessageAlertdialog messageAlertdialog = MessageAlertdialog.getInstance();
            messageAlertdialog.displayAlertdialog(HomepageActivity.this, "RED RHINO", "Are you sure\n you want to exit?", "Yes", "No");
            messageAlertdialog.setPostitiveListener(new MessageAlertdialog.PostitiveListener() {
                @Override
                public void onPositivebuttonClick() {

                    finish();
                }
            });
            messageAlertdialog.setNegativeListener(new MessageAlertdialog.NegativeListener() {
                @Override
                public void onNegativebuttonClick() {

                }
            });
        }
    }


    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (receiversRegistered) {
            LocalBroadcastManager.getInstance(this).unregisterReceiver(mMessageReceiver);
            unregisterReceiver(broadcastReceiver1);
            try {
                unregisterReceiver(mFroregroundNotification);
            } catch (Exception e) {
            }
            receiversRegistered = false;
        }
    }


    public void registerReceivers() {
        // Only register if not already registered
        if (!receiversRegistered) {
            registerReceiver(mFroregroundNotification, new IntentFilter(Constants.FOREGROUND_NOTIFICATION));
            registerReceiver(broadcastReceiver1, new IntentFilter("finish_activity1"));
            LocalBroadcastManager.getInstance(this).registerReceiver(mMessageReceiver, new IntentFilter("custom-event-name"));

            receiversRegistered = true;
        }
    }

    private BroadcastReceiver mMessageReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {

            if (intent != null && intent.getAction().equals("custom-event-name")) {
                String message = intent.getStringExtra("message");
                Log.e("BROADCAST RECEIVER", message);
                // {"material_carrying":"","resident_name":"Test Name","body":"Special Request recieved from 10A","title":"Special Request","request_type":"Child","child_resident_name":"Haritha"}
            }
        }
    };


    @Override
    protected void onRestart() {
        registerReceivers();
        super.onRestart();
    }

    @Override
    protected void onPause() {
        super.onPause();
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                if (receiversRegistered) {
                    LocalBroadcastManager.getInstance(HomepageActivity.this).unregisterReceiver(mMessageReceiver);
                    unregisterReceiver(broadcastReceiver1);
                    try {
                        unregisterReceiver(mFroregroundNotification);
                    } catch (Exception e) {
                    }
                    receiversRegistered = false;
                }
            }
        }, 1000);
    }

    @Override
    protected void onStop() {
        super.onStop();

        if (receiversRegistered) {
            LocalBroadcastManager.getInstance(this).unregisterReceiver(mMessageReceiver);
            unregisterReceiver(broadcastReceiver1);
            try {
                unregisterReceiver(mFroregroundNotification);
            } catch (Exception e) {
            }
            receiversRegistered = false;
        }
    }

    @Override
    protected void onResume() {
        super.onResume();


        registerReceivers();


        if (fragment != null) {
            if (fragment instanceof PackageListFragment) {
                RedirectToFragment(new PackageListFragment(), null);
            } else if (fragment instanceof AddPackageFragment) {
            } else if (fragment instanceof DeliveredToFragment) {
                RedirectToFragment(new PackageListFragment(), null);
            } else if (fragment instanceof MaterialOutListFragment) {
                RedirectToFragment(new MaterialOutListFragment(), null);
            }
            else if(fragment instanceof MaterialInListFragment){
                RedirectToFragment(new MaterialInListFragment(), null);

            }
            else if (fragment instanceof ChildSafetyListFragment) {
                RedirectToFragment(new ChildSafetyListFragment(), null);
            } else if (fragment instanceof ChildSafteyRequestFragment) {
                RedirectToFragment(new ChildSafetyListFragment(), null);
            }
        }


        String imageUrl = loginResponse.getData().getPicture();
        if (!imageUrl11.equals(imageUrl)) {
            imageUrl11 = imageUrl;
            View hView = navigationView.getHeaderView(0);
            ImageView imgProfile = hView.findViewById(R.id.img_profile);
            Glide.with(HomepageActivity.this)  // this
                    .load(imageUrl)
                    .placeholder(R.drawable.ic_menu_profile)
                    .apply(RequestOptions.circleCropTransform())
                    .into(imgProfile);
            Glide.with(HomepageActivity.this)  // this
                    .load(loginResponse.getData().getPicture())
                    .placeholder(R.drawable.ic_menu_profile)
                    .apply(RequestOptions.circleCropTransform())
                    .into(imgEntryProfile);
        }

        refreshFragments();

    }

    public void refreshFragments() {

        int position = viewpager_homepage.getCurrentItem();

        if (position == 1) {
            ((ExitFragment) tabsAdapter.getItem(position)).callapii(position);
        }
        if (position == 2) {
            ((AlertsFragment) tabsAdapter.getItem(position)).callapii(position);
        }
        if (position == 3) {
            ((NotificationFragment) tabsAdapter.getItem(position)).callapii(position);
        }
        if (position == 4) {
            ((SearchFragment) tabsAdapter.getItem(position)).callapii(position);
        }
    }


    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        drawer.closeDrawer(GravityCompat.START);
        int id = item.getItemId();
        if (id == R.id.nav_profile) {
//            viewpager_homepage.setCurrentItem(3);
//            SetupNevigationColor(0);
//            tv_currentloctn.setVisibility(View.GONE);
//            cardImgEntry.setVisibility(View.INVISIBLE);

            SetupNevigationColor(0);
            RedirectToFragment(new ProfileFragment(), null);


        } else if (id == R.id.nav_alert) {
            cardImgEntry.setVisibility(View.VISIBLE);
            viewpager_homepage.setCurrentItem(2);
            SetupNevigationColor(1);
            tv_currentloctn.setVisibility(View.VISIBLE);
        } else if (id == R.id.nav_search) {
            cardImgEntry.setVisibility(View.VISIBLE);
            viewpager_homepage.setCurrentItem(4);
            SetupNevigationColor(2);
            tv_currentloctn.setVisibility(View.VISIBLE);
        } else if (id == R.id.nav_entry) {
            cardImgEntry.setVisibility(View.VISIBLE);
            viewpager_homepage.setCurrentItem(0);
            SetupNevigationColor(3);
            tv_currentloctn.setVisibility(View.GONE);
        } else if (id == R.id.nav_exit) {
            cardImgEntry.setVisibility(View.VISIBLE);
            viewpager_homepage.setCurrentItem(1);
            SetupNevigationColor(4);
            tv_currentloctn.setVisibility(View.VISIBLE);
        } else if (id == R.id.nav_package) {
//            SetHeaderComponent(true);
            SetupNevigationColor(5);
            RedirectToFragment(new PackageListFragment(), null);
        } else if (id == R.id.nav_materialout) {
//            SetHeaderComponent(true);
            SetupNevigationColor(6);
            startActivity(new Intent(HomepageActivity.this, MaterialMovementActivity.class));

//            RedirectToFragment(new MaterialOutListFragment(), null);
        }
//        else if (id == R.id.nav_materialin) {
////            SetHeaderComponent(true);
//            SetupNevigationColor(7);
//            RedirectToFragment(new MaterialInListFragment(), null);
//        }
        else if (id == R.id.nav_residentdirectory) {
            startActivity(new Intent(HomepageActivity.this, ResidentDirectoryActivity.class));
        }
        else if (id == R.id.nav_childsaftey) {
//            SetHeaderComponent(true);
            SetupNevigationColor(8);
            RedirectToFragment(new ChildSafetyListFragment(), null);
        } else if (id == R.id.nav_logout) {
            logoutDialoge();
        }
        return false;
    }


    private void logoutDialoge() {
        String title = "<font color='red'>RED RHINO</font>";
        MessageAlertdialog messageAlertdialog = MessageAlertdialog.getInstance();
        messageAlertdialog.displayAlertdialog(this, title, getString(R.string.alert_logout), getString(R.string.yes), getString(R.string.alert_no));
        messageAlertdialog.setPostitiveListener(new MessageAlertdialog.PostitiveListener() {
            @Override
            public void onPositivebuttonClick() {
                homePageInteractor.logout(loginResponse.getData().getSecurity_person_id());
            }
        });
        messageAlertdialog.setNegativeListener(new MessageAlertdialog.NegativeListener() {
            @Override
            public void onNegativebuttonClick() {

            }
        });

    }


    public void SetHeaderComponent(boolean newHeader) {
//            constraintheader.setVisibility(View.GONE);
        imgSlider.setImageResource(R.drawable.ic_back);
//            imgAdd.setVisibility(View.VISIBLE);

    }

    public void RedirectToFragment(Fragment newfragment, Bundle bundle) {
        toolbar.setVisibility(View.GONE);

        fragment = newfragment;
        if (bundle != null) {
            fragment.setArguments(bundle);
        }
//        constraintheader.setVisibility(View.GONE);
//        imgSlider.setImageResource(R.drawable.ic_back);
//        imgAdd.setVisibility(View.VISIBLE);
        relMain.setVisibility(View.GONE);
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        fragmentTransaction.replace(R.id.nav_host_fragment, fragment);
        fragmentTransaction.commit();
    }

    public void showDialogueFragment(Fragment fragment1, DialogFragment newFragment, Bundle bundle) {
        toolbar.setVisibility(View.GONE);
        fragment = newFragment;
        fragment.setArguments(bundle);
        FragmentTransaction ft = fragmentManager.beginTransaction();
        DialogFragment dialogFragment = newFragment;
        dialogFragment.setTargetFragment(fragment1, 123);
        dialogFragment.setArguments(bundle);
        dialogFragment.show(ft, "dialog");
    }

    public void removeFragment() {
        if (fragment != null) {
            getSupportFragmentManager().beginTransaction().remove(fragment).commit();
            relMain.setVisibility(View.VISIBLE);
            toolbar.setVisibility(View.VISIBLE);


//            imgGroup.setVisibility(View.GONE);
//            imgAdd.setVisibility(View.GONE);
//
//            imgSlider.setImageResource(R.drawable.ic_slider);
//            tvTitle.setText("");
//            constraintheader.setVisibility(View.VISIBLE);
//            imgEntryProfile.setVisibility(View.VISIBLE);
//            cardImgEntry.setVisibility(View.VISIBLE);
         /*   imgSlider.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if(drawer.isDrawerOpen(GravityCompat.START)) {
                        //drawer is open
                        drawer.closeDrawer(GravityCompat.START);
                    }else{
                        drawer.openDrawer(GravityCompat.START);
                    }
                }
            });
*/


            cardImgEntry.setVisibility(View.VISIBLE);
            viewpager_homepage.setCurrentItem(0);
            SetupNevigationColor(3);
            tv_currentloctn.setVisibility(View.GONE);
            fragment = null;
        }
    }

    public void showDialogueFragment1(DialogFragment newFragment, Bundle bundle) {
        fragment = newFragment;
        fragment.setArguments(bundle);
        FragmentTransaction ft = fragmentManager.beginTransaction();
        DialogFragment dialogFragment = newFragment;
        dialogFragment.setArguments(bundle);
        dialogFragment.show(ft, "dialog");
    }

    @Override
    public void onFailure() {
        hideProgress();
        showToastMessage(getApplicationContext(), "Something went wrong. Please try again.");

    }

    @Override
    public void onFailure(String fromblock, String message) {
        hideProgress();
        showToastMessage(getApplicationContext(), message);

    }

    @Override
    public void bindProfile(UserProfileResponse userProfileResponse) {

    }

    @Override
    public void checkIn(String message, String id, String name, String type) {

    }

    @Override
    public void validatePasscode(EntryExitResponse entryExitResponse) {

    }


    @Override
    public void onScanQR(ScanQRResponse scanQRResponse) {

    }

    private void checkpermission() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (ContextCompat.checkSelfPermission(HomepageActivity.this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {

                requestPermissions(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, PERMISSIONS_REQ_WRITE__STORAGE);
            } else {

                opengallery();
            }
        }
    }

    private void checkCamerapermission() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (ContextCompat.checkSelfPermission(HomepageActivity.this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED
                    || ContextCompat.checkSelfPermission(HomepageActivity.this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED
                    || ContextCompat.checkSelfPermission(HomepageActivity.this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {

                requestPermissions(new String[]{Manifest.permission.CAMERA, Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.READ_EXTERNAL_STORAGE}, PERMISSIONS_REQ_CAMERA);

            } else {

                openCam();
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {

        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == PERMISSIONS_REQ_WRITE__STORAGE) {

            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                opengallery();
            }
        }
        if (requestCode == PERMISSIONS_REQ_CAMERA) {

            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openCam();
            }
        }
    }

    private void opengallery() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        startActivityForResult(intent, REQ_GALLERY);
    }

    private void openCam() {

        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (takePictureIntent.resolveActivity(getPackageManager()) != null) {
            File photoFile = null; // Create the File where the photo should go
            try {
                photoFile = createImageFile();
                tempPhoto = photoFile;
            } catch (IOException ex) {
                // Error occurred while creating the File
            }
            // Continue only if the File was successfully created
            if (photoFile != null) {
                photoURI = FileProvider.getUriForFile(HomepageActivity.this, "com.redrhino.rrgatekeeper.fileprovider", photoFile);
                tempPhoto = photoFile;
                takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI);
                startActivityForResult(takePictureIntent, REQ_CAMERA);
            }
        }
    }

    private File createImageFile() throws IOException {
        // Create an image file name
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String imageFileName = "RESIDENT_" + timeStamp + "_" + System.currentTimeMillis();
        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        File image = File.createTempFile(
                imageFileName,  /* prefix */
                ".jpg",         /* suffix */
                storageDir      /* directory */
        );

        select_imgpath = image.getAbsolutePath();
        return image;
    }


    private void bitmapToFile(Bitmap bitmap, String name) {
        File filesDir = getFilesDir();
        imageFile = new File(filesDir, name + ".jpg");

        OutputStream os;
        try {
            os = new FileOutputStream(imageFile);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, os);
            os.flush();
            os.close();
        } catch (Exception e) {
            Log.e(getClass().getSimpleName(), "Error writing bitmap", e);
        }

    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {

        if (requestCode == REQ_GALLERY) {

            if (resultCode == RESULT_OK) {

                try {
                    Uri imageuri = data.getData();
                    bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), imageuri);

                    String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
                    String imageFileName = "RESIDENT_" + timeStamp + "_" + System.currentTimeMillis();
                    bitmapToFile(bitmap, imageFileName);

                    FileOutputStream out;
                    File file_file = createImageFile();
                    Bitmap cmprsbitmap = Bitmap.createScaledBitmap(bitmap, 200, 200, true);
//                    cmprsbitmap = rotateImageIfRequired(cmprsbitmap, file_file);

                    try {
                        out = new FileOutputStream(file_file);
                        cmprsbitmap.compress(Bitmap.CompressFormat.JPEG, 100, out);
                        out.close();


                        RoundedBitmapDrawable dr = RoundedBitmapDrawableFactory.create(getResources(), cmprsbitmap);
                        dr.setCircular(false);
                        dr.setCornerRadius(5.0f);

                        Glide.with(HomepageActivity.this).load(cmprsbitmap).placeholder(android.R.color.transparent)
                                .error(android.R.color.transparent).addListener(new RequestListener<Drawable>() {
                                    @Override
                                    public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<Drawable> target, boolean isFirstResource) {

                                        Log.e("GLIDE Exception", e.getMessage());
                                        return false;
                                    }

                                    @Override
                                    public boolean onResourceReady(Drawable resource, Object model, Target<Drawable> target, DataSource dataSource, boolean isFirstResource) {

                                        return false;
                                    }

                                }).into(imgPhoto);
                        framePhoto.setVisibility(View.VISIBLE);
//                        imgPhoto.setImageDrawable(dr);

                    } catch (FileNotFoundException e) {
                        e.printStackTrace();
                    }


                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        } else if (requestCode == REQ_CAMERA) {

            if (resultCode == RESULT_OK) {

                File file = new File(select_imgpath);
                try {
                    bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), Uri.fromFile(file));
                    if (bitmap != null) {

                        FileOutputStream out;
                        Bitmap cmprsbitmap = Bitmap.createScaledBitmap(bitmap, 200, 200, true);
//                        cmprsbitmap = rotateImageIfRequired(cmprsbitmap, file);
                        try {
                            out = new FileOutputStream(file);
                            cmprsbitmap.compress(Bitmap.CompressFormat.JPEG, 100, out);
                            out.close();


                            RoundedBitmapDrawable dr = RoundedBitmapDrawableFactory.create(getResources(), cmprsbitmap);
                            dr.setCircular(false);
                            dr.setCornerRadius(5.0f);
                            framePhoto.setVisibility(View.VISIBLE);
//                            imgPhoto.setImageDrawable(dr);
                            Glide.with(HomepageActivity.this).load(cmprsbitmap).placeholder(android.R.color.transparent)
                                    .error(android.R.color.transparent).addListener(new RequestListener<Drawable>() {
                                        @Override
                                        public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<Drawable> target, boolean isFirstResource) {

                                            Log.e("GLIDE Exception", e.getMessage());
                                            return false;
                                        }

                                        @Override
                                        public boolean onResourceReady(Drawable resource, Object model, Target<Drawable> target, DataSource dataSource, boolean isFirstResource) {

                                            return false;
                                        }

                                    }).into(imgPhoto);
                        } catch (FileNotFoundException e) {
                            e.printStackTrace();
                        }

                        Log.e("add package", "SELECTED IMAGE PATH" + select_imgpath);
                        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                    }

                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }

        super.onActivityResult(requestCode, resultCode, data);
    }


    private static Bitmap rotateImageIfRequired(Bitmap img, File selectedImage) throws IOException {

        ExifInterface ei = new ExifInterface(selectedImage.getAbsolutePath());
        int orientation = ei.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);

        switch (orientation) {
            case ExifInterface.ORIENTATION_ROTATE_90:
                return rotateImage(img, 90);
            case ExifInterface.ORIENTATION_ROTATE_180:
                return rotateImage(img, 180);
            case ExifInterface.ORIENTATION_ROTATE_270:
                return rotateImage(img, 270);
            default:
                return img;
        }
    }

    private static Bitmap rotateImage(Bitmap img, int degree) {
        Matrix matrix = new Matrix();
        matrix.postRotate(degree);
        Bitmap rotatedImg = Bitmap.createBitmap(img, 0, 0, img.getWidth(), img.getHeight(), matrix, true);
        img.recycle();
        return rotatedImg;
    }


}
