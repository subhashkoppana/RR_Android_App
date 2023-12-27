package com.redrhino.rrgatekeeper.Fragments;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Matrix;
import android.graphics.drawable.Drawable;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.cardview.widget.CardView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.core.graphics.drawable.RoundedBitmapDrawable;
import androidx.core.graphics.drawable.RoundedBitmapDrawableFactory;
import androidx.fragment.app.Fragment;

import android.os.Environment;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.RequestOptions;
import com.bumptech.glide.request.target.Target;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;
import com.redrhino.rrgatekeeper.Activities.HomepageActivity;
import com.redrhino.rrgatekeeper.Activities.VisitorRequestActivity;
import com.redrhino.rrgatekeeper.LocalPreferences.UserPrefs;
import com.redrhino.rrgatekeeper.ModelClasses.Gate;
import com.redrhino.rrgatekeeper.ModelClasses.Requests.RoasterCheckRequest;
import com.redrhino.rrgatekeeper.ModelClasses.Requests.ScanQrRequest;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.EntryExitResponse;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.ScanQRResponse;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.UserProfileResponse;
import com.redrhino.rrgatekeeper.R;
import com.redrhino.rrgatekeeper.ServerResponses.HomePageInteractor;
import com.redrhino.rrgatekeeper.Utils.Apputils;
import com.redrhino.rrgatekeeper.Utils.CustomEditText;
import com.redrhino.rrgatekeeper.Utils.PinEntryEditText;
import com.redrhino.rrgatekeeper.WebUtils.Apiclient;
import com.redrhino.rrgatekeeper.WebUtils.UserDetails;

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
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

import static android.app.Activity.RESULT_OK;


public class EntryFragment extends Fragment implements HomePageInteractor.HomePageListener {

    View entryview;
    HomepageActivity activity;
    HomePageInteractor homePageInteractor;
    String str_selected_gateid = "", str_selected_gatename = "";
    Dialog selectgate_dialog = null;
    boolean isspnr_selectgate = false;
    ArrayAdapter<String> arrayAdapter;
    RoasterCheckRequest roasterCheckRequest;
    private File imageFile;


    IntentIntegrator qrScan;
    public final String TAG = this.getClass().getSimpleName();
    ScanQrRequest scanQrRequest;

    @BindView(R.id.cardview_visitor)
    CardView cardview_visitor;

    @BindView(R.id.otp_view)
    PinEntryEditText otpTextView;

    @BindView(R.id.img_user)
    ImageView img_user;

    @BindView(R.id.guestotp_layout)
    LinearLayout guestotp_layout;

    @BindView(R.id.tv_sitename)
    TextView tv_sitename;

    @BindView(R.id.tvfirsttwo)
    TextView tvfirsttwo;

    @BindView(R.id.tv_site_location)
    TextView tv_site_location;


    BottomSheetDialog bottomSheetDialog;
    String select_imgpath = "";
    File tempPhoto;
    private Uri photoURI;
    Bitmap bitmap;

    UserDetails userDetails;

    public static final int PERMISSIONS_REQ_WRITE__STORAGE = 445;
    public static final int REQ_GALLERY = 446;

    public static final int PERMISSIONS_REQ_CAMERA = 447;
    public static final int REQ_CAMERA = 448;
    private String flag = "0";

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_entry_, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        ButterKnife.bind(this, view);
        activity = (HomepageActivity) getActivity();
        entryview = view;
        qrScan = IntentIntegrator.forSupportFragment(this);
        homePageInteractor = new HomePageInteractor(activity);
        homePageInteractor.setListener(this);
        scanQrRequest = new ScanQrRequest();
        roasterCheckRequest = new RoasterCheckRequest();
        userDetails = new UserDetails(getContext());

//        activity.tv_currentloctn.setVisibility(View.GONE);

/*
        if(activity.loginResponse.getGates()!=null && activity.loginResponse.getGates().size()==0){
            activity.showToastMessage(getContext(),"Logging out, because no duty is assigned");
            homePageInteractor.logout1(activity.loginResponse.getData().getSecurity_person_id());
        }*/
        bottomSheetDialog = new BottomSheetDialog(activity);
        bottomSheetDialog.setContentView(R.layout.bottomsheetlyt);
        TextView tv_cam = bottomSheetDialog.findViewById(R.id.textView1);
        TextView tv_gallry = bottomSheetDialog.findViewById(R.id.textView2);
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

        if (!UserPrefs.getInstance(activity).getGateSelected()) {
            select_gate();
        } else {
            aftergateselection();
        }


    }

    public void aftergateselection() {


        tv_sitename.setText(activity.loginResponse.getData().getSite_name());
        tv_site_location.setText(String.format("Location: %s", Apputils.getPref(getString(R.string.pref_locationname), getActivity())));


        String sitename = activity.loginResponse.getData().getSite_name();

        if (activity.loginResponse.getData().getSite_logo().trim().length() > 0) {
            img_user.setVisibility(View.VISIBLE);
            tvfirsttwo.setVisibility(View.GONE);
            Glide.with(this).load(activity.loginResponse.getData().getSite_logo())
                    .apply(RequestOptions.circleCropTransform()).into(img_user);
        } else {

            img_user.setVisibility(View.GONE);
            tvfirsttwo.setVisibility(View.VISIBLE);
            if (sitename.contains(" ")) {
                String[] siteArray = sitename.split(" ");
                if (siteArray.length >= 1) {

                    if (siteArray.length == 1) {
                        if (siteArray[0].length() >= 1) {
                            if (siteArray[0].length() == 1)
                                tvfirsttwo.setText(siteArray[0].substring(0, 1));
                            else {
                                tvfirsttwo.setText(siteArray[0].substring(0, 2));
                            }
                        }
                    } else if (siteArray.length == 2) {
                        tvfirsttwo.setText(siteArray[0].charAt(0) + "" + siteArray[1].charAt(0));
                    } else {
                        tvfirsttwo.setText(siteArray[0].charAt(0) + "" + siteArray[1].charAt(0) + "" + siteArray[2].charAt(0));
                    }
                }
            } else {
                tvfirsttwo.setText(sitename.substring(0, 1));
            }
        }


        if (Apputils.issecondarysecuritylocation(getActivity()) || Apputils.isexit(getActivity())) {
            cardview_visitor.setCardBackgroundColor(getResources().getColor(R.color.color_lightergrey));
            cardview_visitor.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    activity.showToastMessage(activity, "Cannot perform this action");
                }
            });
        } else {
            cardview_visitor.setCardBackgroundColor(getResources().getColor(R.color.white));
            cardview_visitor.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    startActivity(new Intent(getActivity(), VisitorRequestActivity.class));
                }
            });
        }
        if (Apputils.isexit(getActivity())) {
            guestotp_layout.setBackgroundColor(getResources().getColor(R.color.color_lightergrey));
            otpTextView.setFocusable(false);
            otpTextView.setEnabled(false);
            otpTextView.setLongClickable(false);
            guestotp_layout.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    activity.showToastMessage(activity, "Cannot perform this action");
                }
            });
        } else {


            guestotp_layout.setBackgroundColor(getResources().getColor(R.color.white));
            otpTextView.setFocusable(true);
            otpTextView.setEnabled(true);
            otpTextView.setLongClickable(true);
            otpTextView.addTextChangedListener(new TextWatcher() {

                @Override
                public void afterTextChanged(Editable s) {
                }

                @Override
                public void beforeTextChanged(CharSequence s, int start,
                                              int count, int after) {
                }

                @Override
                public void onTextChanged(CharSequence s, int start,
                                          int before, int count) {
                    if (s.length() == 6) {
                        validatePasscode(s.toString());
                    }
                }
            });
            otpTextView.setOnEditorActionListener(new EditText.OnEditorActionListener() {

                @Override
                public boolean onEditorAction(TextView v, int actionId,
                                              KeyEvent event) {
                    if (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                            || actionId == EditorInfo.IME_ACTION_DONE) {
                        if (otpTextView.length() < 6)
                            activity.showToastMessage(activity, "Please enter valid OTP");
                        return true;
                    }
                    return false;
                }
            });
        }
    }

    @Override
    public void onResume() {
        super.onResume();
//        activity.cardImgEntry.setVisibility(View.VISIBLE);
//        activity.imgAdd.setVisibility(View.GONE);
    }

    public void validatePasscode(String passcode) {

        String str_passcode = passcode;
        if (TextUtils.isEmpty(str_passcode))
            activity.showToastMessage(getActivity(), "Please Enter Passcode");
        else {
            activity.showProgress("Please wait....");
            hideKeypad(getActivity());

            homePageInteractor.validatePasscode(activity.loginResponse.getData().getSecurity_person_id(), str_passcode, otpTextView, flag);
        }
    }

    public void hideKeypad(Activity activity) {

        if (activity != null && activity.getWindow() != null && activity.getWindow().getDecorView() != null) {

            InputMethodManager imm = (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.hideSoftInputFromWindow(activity.getWindow().getDecorView().getWindowToken(), 0);
            }
        }
    }


    @OnClick(R.id.cardview_staff)
    public void scan_QR() {
        qrScan.setPrompt("Scan QRcode");
        qrScan.initiateScan();

    }


    @Override
    public void onFailure() {
        activity.hideProgress();
        invalidPasscode("Something went wrong. Please try again.");
        otpTextView.setText("");
    }

    @Override
    public void onFailure(String fromblock, String message) {
        activity.hideProgress();
        switch (fromblock) {
            case "passcode":
                otpTextView.setText("");
                invalidPasscode(message);
                break;
            case "scanqr":
                showInvalidQRDialog(message);
                break;
            case "checkroaster":
                invalidPasscode(message);
                break;
        }
    }


    @Override
    public void bindProfile(UserProfileResponse userProfileResponse) {

        activity.hideProgress();

    }

    @Override
    public void checkIn(String message, String id, String name, String type) {
        activity.hideProgress();
        if (selectgate_dialog != null) {

            UserPrefs.getInstance(activity).setGateSelected(true);
            selectgate_dialog.dismiss();
            show_gateselectn_succeed(message, id, name, type);
        }
    }

    @Override
    public void validatePasscode(EntryExitResponse entryExitResponse) {
        activity.hideProgress();

        passcodeVerified(entryExitResponse.getAction(), entryExitResponse.getData().getBlock_department_name(), entryExitResponse.getData().getVisitor_id(), entryExitResponse.getData().getGuestName(), entryExitResponse.getData().getGuestMobile(), entryExitResponse.getData().getProperty());
    }


//    passcode Expired code


    @Override
    public void onScanQR(ScanQRResponse scanQRResponse) {

        activity.hideProgress();
        showQRCode_success(scanQRResponse);

    }

    public void select_gate() {


        selectgate_dialog = Apputils.getInstance().displayDialog(activity, R.layout.dialog_selectgate);
        Spinner spnr_selectgate = selectgate_dialog.findViewById(R.id.spnr_selectgate);
        Button btn_selectgate = selectgate_dialog.findViewById(R.id.btn_selectgate);
        List<String> gates_list = new ArrayList<String>();
        gates_list.clear();
        gates_list.add("Select Gate");
        for (Gate gate : activity.loginResponse.getGates()) {

            gates_list.add(gate.getLocation_name());
        }
        arrayAdapter = new ArrayAdapter<String>(activity, R.layout.spinrtextviewlyt, gates_list);
        arrayAdapter.setDropDownViewResource(R.layout.spinner_dropdownview);
        spnr_selectgate.setAdapter(arrayAdapter);

        spnr_selectgate.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {

                isspnr_selectgate = true;
                return false;
            }
        });

        spnr_selectgate.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {
                if (isspnr_selectgate) {
                    if (i > 0) {
                        str_selected_gatename = spnr_selectgate.getSelectedItem().toString();
                        if (str_selected_gatename != null && !str_selected_gatename.isEmpty()) {

                            for (Gate gate : activity.loginResponse.getGates()) {


                                if (gate.getLocation_name().equals(str_selected_gatename)) {

                                    str_selected_gateid = gate.getLocation_id();
                                    userDetails.setBrand(gate.getLocation_type());

                                }
                            }
                        }
                    }
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        btn_selectgate.setOnClickListener(view -> {

            if (str_selected_gateid != null && !str_selected_gateid.isEmpty()) {

                activity.showProgress("Please wait...");
                roasterCheckRequest.setSecurity_person_id(activity.loginResponse.getData().getSecurity_person_id());
                roasterCheckRequest.setLocation_id(str_selected_gateid);

                homePageInteractor.checkRoaster(roasterCheckRequest);
            } else {
                activity.showToastMessage(activity, "Please Select Your Gate");
            }
        });
    }

    private void show_gateselectn_succeed() {
        Dialog dialog = Apputils.getInstance().displayDialog(activity, R.layout.checkemail_dialog);
        TextView textView = dialog.findViewById(R.id.tv2_checkmaildlg);
//        textView.setText(message);
        textView.setVisibility(View.GONE);
        Button btn_FPdlg = dialog.findViewById(R.id.btn_checkmaildlg);
        btn_FPdlg.setOnClickListener(view -> {
            dialog.dismiss();
        });
    }

    private void show_gateselectn_succeed(String message) {
        Dialog dialog = Apputils.getInstance().displayDialog(activity, R.layout.checkemail_dialog);
        TextView textView = dialog.findViewById(R.id.tv2_checkmaildlg);
        textView.setText(message);
        Button btn_FPdlg = dialog.findViewById(R.id.btn_checkmaildlg);
        btn_FPdlg.setOnClickListener(view -> {
            dialog.dismiss();
        });
    }

    private void show_gateselectn_succeed(String message, String id, String name, String type) {
        Dialog dialog = Apputils.getInstance().displayDialog(activity, R.layout.checkemail_dialog);
        dialog.setCancelable(false);
        TextView textView = dialog.findViewById(R.id.tv2_checkmaildlg);
        textView.setText(message);
        Button btn_FPdlg = dialog.findViewById(R.id.btn_checkmaildlg);
        btn_FPdlg.setOnClickListener(view -> {
            Apputils.setPref(getString(R.string.pref_locationid), id, activity);
            Apputils.setPref(getString(R.string.pref_locationname), name, activity);
            Apputils.setPref(getString(R.string.pref_locationtype), type, activity);
            aftergateselection();
            dialog.dismiss();
        });
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {

        if (requestCode == REQ_GALLERY) {

            if (resultCode == RESULT_OK) {

                try {
                    Uri imageuri = data.getData();
                    bitmap = MediaStore.Images.Media.getBitmap(activity.getContentResolver(), imageuri);

                    String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
                    String imageFileName = "RESIDENT_" + timeStamp + "_" + System.currentTimeMillis();
                    bitmapToFile(bitmap, imageFileName);

                    FileOutputStream out;
                    File file_file = createImageFile();
                    Bitmap cmprsbitmap = Bitmap.createScaledBitmap(bitmap, 200, 200, true);
//                    cmprsbitmap = rotateImageIfRequired(cmprsbitmap, Uri.fromFile(file_file));

                    try {
                        out = new FileOutputStream(file_file);
                        cmprsbitmap.compress(Bitmap.CompressFormat.JPEG, 100, out);
                        out.close();


                        RoundedBitmapDrawable dr = RoundedBitmapDrawableFactory.create(getResources(), cmprsbitmap);
                        dr.setCircular(false);
                        dr.setCornerRadius(5.0f);

                        framePhoto.setVisibility(View.VISIBLE);
//                        imgPhoto.setImageDrawable(dr);
                        Glide.with(EntryFragment.this).load(cmprsbitmap).placeholder(android.R.color.transparent)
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


                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        } else if (requestCode == REQ_CAMERA) {

            if (resultCode == RESULT_OK) {

                File file = new File(select_imgpath);
                try {
                    bitmap = MediaStore.Images.Media.getBitmap(activity.getContentResolver(), Uri.fromFile(file));
                    if (bitmap != null) {

                        FileOutputStream out;
                        Bitmap cmprsbitmap = Bitmap.createScaledBitmap(bitmap, 200, 200, true);
//                        cmprsbitmap = rotateImageIfRequired(cmprsbitmap, Uri.fromFile(file));
                        try {
                            out = new FileOutputStream(file);
                            cmprsbitmap.compress(Bitmap.CompressFormat.JPEG, 100, out);
                            out.close();

                            RoundedBitmapDrawable dr = RoundedBitmapDrawableFactory.create(getResources(), cmprsbitmap);
                            dr.setCircular(false);
                            dr.setCornerRadius(5.0f);
                            framePhoto.setVisibility(View.VISIBLE);
//                            imgPhoto.setImageDrawable(dr);
                            Glide.with(EntryFragment.this).load(cmprsbitmap).placeholder(android.R.color.transparent)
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
                        activity.getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                    }

                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        } else {

            IntentResult result = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);
            Log.e(TAG, "QR_DATA:::" + result.getContents());
            if (result != null) {
                if (result.getContents() == null) {
                    activity.showToastMessage(activity, "Couldn't scan QR Code. Try again.");
                } else {
                    try {

                        JSONObject obj = new JSONObject(result.getContents());
                        if (obj.getString("type").equals("users")) {
                            JSONObject array = obj.getJSONObject("data");
                            String roleid = array.getString("role_id");
                            String userid = array.getString("user_id");
                            activity.showProgress("Please wait....");
                            scanQrRequest.setSecurity_person_id(activity.loginResponse.getData().getSecurity_person_id());
                            scanQrRequest.setRole_id(roleid);
                            scanQrRequest.setUser_id(userid);
                            scanQrRequest.setType(obj.getString("type"));
                            scanQrRequest.setLocation_id(activity.loginResponse.getData().getSite_id());
                            scanQrRequest.setSite_id(activity.loginResponse.getData().getSite_id());
                            homePageInteractor.scanQR(scanQrRequest, activity.loginResponse.getData().getSecurity_person_id());
                        } else if (obj.getString("type").equals("vehicle")) {
                            JSONObject array = obj.getJSONObject("data");
                            String sticker_number = array.getString("sticker_number");
                            activity.showProgress("Please wait....");
                            scanQrRequest.setSecurity_person_id(activity.loginResponse.getData().getSecurity_person_id());
                            scanQrRequest.setType(obj.getString("type"));
                            scanQrRequest.setLocation_id(activity.loginResponse.getData().getSite_id());
                            scanQrRequest.setSticker_number(sticker_number);
                            scanQrRequest.setSite_id(activity.loginResponse.getData().getSite_id());
                            homePageInteractor.scanQR(scanQrRequest, activity.loginResponse.getData().getSecurity_person_id());
                        } else {
                            onFailure("scanqr", "Invalid QR");
                        }
                        Log.d("My App", obj.toString());

                    } catch (Throwable t) {
                        onFailure("scanqr", "Invalid QR");
                    }

                }
            }
        }

    }


    FrameLayout framePhoto;
    ImageView imgPhoto;
    ImageView imgClose;

    public void passcodeVerified(String action, String blockname, String guest_id, String guest_name, String guest_mobile, String property) {

        Dialog dialog = Apputils.getInstance().displayDialog(getActivity(), R.layout.passcode_success_dialog);
        dialog.setCancelable(false);
        TextView tv1 = dialog.findViewById(R.id.tv1_checkmaildlg);
        TextView tv2 = dialog.findViewById(R.id.tv2_checkmaildlg);
        TextView tv3 = dialog.findViewById(R.id.tv3_checkmaildlg);
        ConstraintLayout firstlayout = dialog.findViewById(R.id.firstlayout);
        CustomEditText et_vehicleno_guestvstr = dialog.findViewById(R.id.et_vehicleno_guestvstr);
        CustomEditText et_temp_guestvstr = dialog.findViewById(R.id.et_temp_guestvstr);
        CustomEditText et_visual_guestvstr = dialog.findViewById(R.id.et_visual_guestvstr);
        et_vehicleno_guestvstr.setFilters(new InputFilter[]{new InputFilter.AllCaps()});
        ConstraintLayout secondlayout = dialog.findViewById(R.id.secondlayout);
        framePhoto = dialog.findViewById(R.id.frame_photo);
        imgPhoto = dialog.findViewById(R.id.img_photo);
        imgClose = dialog.findViewById(R.id.img_close);
        ConstraintLayout constUploadphoto = dialog.findViewById(R.id.const_uploadphoto);
        tv3.setVisibility(View.VISIBLE);
        tv1.setText("Valid");
        tv2.setText(guest_name);


        if (blockname != null && !blockname.equals("null") && !blockname.equals(""))
            tv3.setText(String.format("%s\n %s, %s", guest_mobile, property, blockname));
        else
            tv3.setText(String.format("%s\n %s ", guest_mobile, property));

        Button btn_FPdlg = dialog.findViewById(R.id.btn_checkmaildlg);
        Button btn_FPdlg1 = dialog.findViewById(R.id.btn_checkmaildlg1);
        if (action.equalsIgnoreCase("in")) {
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

            btn_FPdlg.setText("PROCEED");

            if (Apputils.issecondarysecuritylocation(getActivity())) {
                btn_FPdlg.setOnClickListener(view -> {
                    dialog.dismiss();
                });
            } else {
                btn_FPdlg.setOnClickListener(view -> {
                    firstlayout.setVisibility(View.GONE);
                    secondlayout.setVisibility(View.VISIBLE);
                });
            }

            btn_FPdlg1.setOnClickListener(view -> {

                String vehicle_no = et_vehicleno_guestvstr.getText().toString();
                String visual = et_visual_guestvstr.getText().toString();
                String temp = et_temp_guestvstr.getText().toString();
                if (framePhoto.getVisibility() == View.VISIBLE) {
                    if (!TextUtils.isEmpty(vehicle_no) && vehicle_no.length() > 0 && !Apputils.getInstance().checkVehicleRegno(vehicle_no)) {
                        et_vehicleno_guestvstr.setSelection(et_vehicleno_guestvstr.getText().length());
                        activity.showToastMessage(activity, "Please enter valid vehicle number");
                    } else {

                        dialog.dismiss();
                        activity.showProgress("Please wait....");
                        new SubmitVisitorDetailsRequest(guest_id, vehicle_no, activity.loginResponse.getData().getSecurity_person_id()
                                , temp
                                , visual).execute();

                    }
                } else {
                    Toast.makeText(getActivity(), "Please Upload Picture", Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            btn_FPdlg.setText("OK");
            btn_FPdlg.setOnClickListener(view -> {
                dialog.dismiss();
            });
        }
    }

    public class SubmitVisitorDetailsRequest extends AsyncTask<String, String, String> {
        String visitor_id, vehicle_no, security_person_id, visual_appearance, temperature;

        public SubmitVisitorDetailsRequest(String visitor_id, String vehicle_no, String security_person_id
                , String temperature, String visual_appearance) {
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
                HttpResponse response = httpClient.execute(postRequest);
                BufferedReader reader = new BufferedReader(new InputStreamReader(response.getEntity().getContent(), "UTF-8"));
                String sResponse;
                StringBuilder s = new StringBuilder();

                while ((sResponse = reader.readLine()) != null) {
                    s = s.append(sResponse);
                }
                uploadresponse = "" + s;
            } catch (Exception e) {
                Log.e(e.getClass().getName(), e.getMessage());
            }

            return uploadresponse;
        }

        @Override
        protected void onPostExecute(String result) {
            // TODO Auto-generated method stub
            activity.hideProgress();

            try {
                if (!result.equals("")) {
                    JSONObject jsonObject = new JSONObject(result);
                    if (!jsonObject.getString("auth_token").equals(activity.loginResponse.getAuth_token())) {

                        homePageInteractor.logout1(activity.loginResponse.getData().getSecurity_person_id());


                    } else {
                        if (jsonObject.getInt("status") == 200)
                            show_gateselectn_succeed();
                        else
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

        Dialog dialog = Apputils.getInstance().displayDialog(getActivity(), R.layout.passcode_invaliddialog);
        Button btn_invalidpscoddlg = dialog.findViewById(R.id.btn1_invalidpscoddlg);
        TextView tv1_invalidpscoddlg = dialog.findViewById(R.id.tv1_invalidpscoddlg);
        tv1_invalidpscoddlg.setText(message);
        btn_invalidpscoddlg.setOnClickListener(view -> {
            otpTextView.setText("");
            dialog.dismiss();

        });
    }

    public void showQRCode_success(ScanQRResponse scanQRResponse) {

        Dialog dialog = Apputils.getInstance().displayDialog(getActivity(), R.layout.qrcode_dialog);
        ImageView iv_driverdlg = dialog.findViewById(R.id.iv_driverdlg);
        TextView tv1 = dialog.findViewById(R.id.tv1_driverdlg);
        TextView tv2 = dialog.findViewById(R.id.tv2_driverdlg);
        TextView tv4 = dialog.findViewById(R.id.tv4_driverdlg);
        TextView tv3 = dialog.findViewById(R.id.tv3_driverdlg);
        TextView tv5 = dialog.findViewById(R.id.tv5_driverdlg);


        if (scanQRResponse.getData().getRole().equals("Vehicle")) {
            iv_driverdlg.setVisibility(View.GONE);
            tv1.setText(String.format("Vehicle Number :%s", scanQRResponse.getData().getVehicle_number()));


            if (scanQRResponse.getData().getBlock_name() != null
                    && !scanQRResponse.getData().getBlock_name().equals("null")
                    && !scanQRResponse.getData().getBlock_name().equals(""))
                tv2.setText(String.format("%s, %s", scanQRResponse.getData().getProperty_number(), scanQRResponse.getData().getBlock_name()));
            else
                tv2.setText(String.format("%s", scanQRResponse.getData().getProperty_number()));

            tv4.setVisibility(View.GONE);
        } else if (scanQRResponse.getData().getRole().equals("Resident")) {
            tv3.setVisibility(View.VISIBLE);
            Glide.with(activity)  // this
                    .load(scanQRResponse.getData().getPicture())
                    .placeholder(R.drawable.ic_menu_profile)
                    .apply(RequestOptions.circleCropTransform())
                    .into(iv_driverdlg);
            tv1.setText(scanQRResponse.getData().getName());
            if (scanQRResponse.getData().getBlock_name() != null
                    && !scanQRResponse.getData().getBlock_name().equals("null")
                    && !scanQRResponse.getData().getBlock_name().equals(""))
                tv3.setText(String.format("%s, %s", scanQRResponse.getData().getProperty_number(), scanQRResponse.getData().getBlock_name()));

            else
                tv3.setText(String.format("%s", scanQRResponse.getData().getProperty_number()));

//            tv2.setText(String.format("%s %s", scanQRResponse.getData().getCountry_code()
//                    , scanQRResponse.getData().getMobile()));
            tv2.setText(String.format("%s %s", scanQRResponse.getData().getCountry_code()
                    , scanQRResponse.getData().getMobile()));
//            tv2.setText(""+scanQRResponse.getData().getProperties());
            tv4.setText(scanQRResponse.getData().getDisplay());
            tv5.setText(scanQRResponse.getData().getProperty_name());

        } else {
            Glide.with(activity)  // this
                    .load(scanQRResponse.getData().getPicture())
                    .placeholder(R.drawable.ic_menu_profile)
//                    .apply(RequestOptions.circleCropTransform())
                    .into(iv_driverdlg);
            tv1.setText(scanQRResponse.getData().getName());
            tv2.setText(String.format("%s %s", scanQRResponse.getData().getCountry_code()
                    , scanQRResponse.getData().getMobile()));
//            tv2.setText(""+scanQRResponse.getData().getProperties());
            tv4.setText(scanQRResponse.getData().getRole());
            tv5.setText(scanQRResponse.getData().getProperty_name());

        }

        Button btn_FPdlg = dialog.findViewById(R.id.btn_driverdlg);
        btn_FPdlg.setText("OK");
        btn_FPdlg.setOnClickListener(view -> {
            dialog.dismiss();
        });
    }

    private void showInvalidQRDialog(String message) {

        Dialog dialog = Apputils.getInstance().displayDialog(getActivity(), R.layout.checkemail_dialog);
        TextView tv1 = dialog.findViewById(R.id.tv1_checkmaildlg);
        TextView tv2 = dialog.findViewById(R.id.tv2_checkmaildlg);
        TextView tv3 = dialog.findViewById(R.id.tv3_checkmaildlg);
        TextView tv4 = dialog.findViewById(R.id.tv4_checkmaildlg);
        ImageView iv_checkmaildlg = dialog.findViewById(R.id.iv_checkmaildlg);
        Drawable rightdrawable = AppCompatResources.getDrawable(getActivity(), R.drawable.ic_passcode_rejected);
        iv_checkmaildlg.setImageDrawable(rightdrawable);
        tv3.setVisibility(View.GONE);
        tv2.setVisibility(View.GONE);
        tv4.setVisibility(View.GONE);
        tv1.setText(message);
        Button btn_FPdlg = dialog.findViewById(R.id.btn_checkmaildlg);
        btn_FPdlg.setOnClickListener(view -> {

            dialog.dismiss();

        });
    }

    private void checkpermission() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (ContextCompat.checkSelfPermission(activity, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {

                requestPermissions(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, PERMISSIONS_REQ_WRITE__STORAGE);
            } else {

                opengallery();
            }
        }
    }

    private void checkCamerapermission() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (ContextCompat.checkSelfPermission(activity, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED
                    || ContextCompat.checkSelfPermission(activity, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED
                    || ContextCompat.checkSelfPermission(activity, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {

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
        if (takePictureIntent.resolveActivity(activity.getPackageManager()) != null) {
            File photoFile = null; // Create the File where the photo should go
            try {
                photoFile = createImageFile();
                tempPhoto = photoFile;
            } catch (IOException ex) {
                // Error occurred while creating the File
            }
            // Continue only if the File was successfully created
            if (photoFile != null) {
                photoURI = FileProvider.getUriForFile(activity, "com.redrhino.rrgatekeeper.fileprovider", photoFile);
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
        File storageDir = activity.getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        File image = File.createTempFile(
                imageFileName,  /* prefix */
                ".jpg",         /* suffix */
                storageDir      /* directory */
        );

        select_imgpath = image.getAbsolutePath();
        return image;
    }

    private static Bitmap rotateImage(Bitmap img, int degree) {
        Matrix matrix = new Matrix();
        matrix.postRotate(degree);
        return Bitmap.createBitmap(img, 0, 0, img.getWidth(), img.getHeight(), matrix, true);

    }

    private static Bitmap rotateImageIfRequired(Bitmap img, Uri selectedImage) throws IOException {

        ExifInterface ei = new ExifInterface(selectedImage.getPath());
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

    private void bitmapToFile(Bitmap bitmap, String name) {
        File filesDir = activity.getFilesDir();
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
}
