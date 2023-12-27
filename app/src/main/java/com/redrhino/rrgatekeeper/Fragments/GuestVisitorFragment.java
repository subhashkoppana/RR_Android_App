package com.redrhino.rrgatekeeper.Fragments;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Matrix;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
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
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Filter;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.gson.Gson;
import com.hbb20.CountryCodePicker;
import com.redrhino.rrgatekeeper.Activities.LoginActivity;
import com.redrhino.rrgatekeeper.Activities.VisitorRequestActivity;
import com.redrhino.rrgatekeeper.Components.MessageAlertdialog;
import com.redrhino.rrgatekeeper.ModelClasses.Requests.GuestVisitorRequest;
import com.redrhino.rrgatekeeper.ModelClasses.ResidentDetails;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.ResidentsResponse;
import com.redrhino.rrgatekeeper.R;
import com.redrhino.rrgatekeeper.ServerResponses.GuestVisitorReqInteractor;
import com.redrhino.rrgatekeeper.Utils.Apputils;
import com.redrhino.rrgatekeeper.Utils.CustomEditText;
import com.redrhino.rrgatekeeper.WebUtils.Apiclient;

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
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

import static android.app.Activity.RESULT_OK;


public class GuestVisitorFragment extends Fragment implements GuestVisitorReqInteractor.VisitorRequestListener {

    @BindView(R.id.spnr_resident_guestvstr)
    CustomEditText et_resident_guestvstr;

    @BindView(R.id.et_name_guestvstr)
    CustomEditText et_name_guestvstr;

    @BindView(R.id.et_mobile_guestvstr)
    CustomEditText et_mobile_guestvstr;

    @BindView(R.id.et_purpose_guestvstr)
    CustomEditText et_purpose_guestvstr;

    @BindView(R.id.et_vehicleno_guestvstr)
    CustomEditText et_vehicleno_guestvstr;

    @BindView(R.id.et_idno_guestvstr)
    CustomEditText et_idno_guestvstr;

    @BindView(R.id.et_temp_guestvstr)
    CustomEditText et_temp_guestvstr;

    @BindView(R.id.et_visual_guestvstr)
    CustomEditText et_visual_guestvstr;


    CountryCodePicker cardvw3_guestvstr;

    VisitorRequestActivity activity;
    GuestVisitorReqInteractor visitorRequestInteractor;
    GuestVisitorRequest guestVisitorRequest;


    ArrayList<String> residents_list = new ArrayList<>();
    List<ResidentDetails> residentDetailsList = new ArrayList<>();


    String str_res_id = "";
    private View rootView;

    private String blockCharacterSet = "~#^|$%&*!";
    private static GuestVisitorFragment guestVisitorFragment;

    @BindView(R.id.img_close)
    ImageView imgClose;

    @BindView(R.id.frame_photo)
    FrameLayout framePhoto;

    @BindView(R.id.img_photo)
    ImageView imgPhoto;

    @BindView(R.id.const_uploadphoto)
    ConstraintLayout constUploadphoto;
    private int selectedposition;
    Bundle bundleExtras;


    BottomSheetDialog bottomSheetDialog;
    String select_imgpath = "";
    File tempPhoto;
    private Uri photoURI;
    Bitmap bitmap;

    public static final int PERMISSIONS_REQ_WRITE__STORAGE = 445;
    public static final int REQ_GALLERY = 446;

    public static final int PERMISSIONS_REQ_CAMERA = 447;
    public static final int REQ_CAMERA = 448;
    private String flag="0";

    public GuestVisitorFragment() {
    }
    public static GuestVisitorFragment newInstance(Bundle bundleExtras) {
        GuestVisitorFragment f = new GuestVisitorFragment();
        f.setArguments(bundleExtras);
        return f;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        guestVisitorFragment=this;
        this.bundleExtras=getArguments();
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        rootView= inflater.inflate(R.layout.fragment_guest_visitor, container, false);
        return rootView;
    }

    public static synchronized GuestVisitorFragment getInstance()
    {
        return guestVisitorFragment;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        ButterKnife.bind(this, view);
        setReferences();
    }

    private void setReferences() {
        et_vehicleno_guestvstr.setFilters(new InputFilter[]{new InputFilter.AllCaps()});
        et_idno_guestvstr.setFilters(new InputFilter[]{new InputFilter.AllCaps()});


        if (getActivity() != null) {
            activity = (VisitorRequestActivity) getActivity();
        }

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
        et_mobile_guestvstr.setOnFocusChangeListener(new View.OnFocusChangeListener() {

            @Override
            public void onFocusChange(View v, boolean hasFocus) {

                if(et_mobile_guestvstr.hasFocus()){

                    et_mobile_guestvstr.setActivated(true);
                    et_mobile_guestvstr.setPressed(true);

                }
            }
        });


        guestVisitorRequest = new GuestVisitorRequest();
        cardvw3_guestvstr=rootView.findViewById(R.id.ccp_guestvstr);
        cardvw3_guestvstr.registerCarrierNumberEditText(et_mobile_guestvstr);
        cardvw3_guestvstr.setCountryForPhoneCode(Integer.parseInt(activity.loginResponse.getData().getDefault_country_code()));
        cardvw3_guestvstr.setOnCountryChangeListener(new CountryCodePicker.OnCountryChangeListener() {
            @Override
            public void onCountrySelected() {

                et_mobile_guestvstr.requestFocus();
            }
        });
        et_mobile_guestvstr.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

                String text = et_mobile_guestvstr.getText().toString();
                if (text.startsWith(" ")) {
                    et_mobile_guestvstr.setText(text.trim());
                }
                if (text.length() > 0 && text.endsWith(" ")) {
                    et_mobile_guestvstr.setText(text.trim());
                    et_mobile_guestvstr.setSelection(text.length() - 1);
                }


            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });
        visitorRequestInteractor = new GuestVisitorReqInteractor(activity);
        visitorRequestInteractor.setListener(this);

        initData();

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
        if(bundleExtras!=null && bundleExtras.getString("from" ," ").equals("seekauth")){
            et_name_guestvstr.setText(bundleExtras.getString("v_name"));
            et_mobile_guestvstr.setText(bundleExtras.getString("v_mobile"));
            et_idno_guestvstr.setText(bundleExtras.getString("v_govt_id"));
            et_vehicleno_guestvstr.setText(bundleExtras.getString("vehicle_number"));
            et_temp_guestvstr.setText(bundleExtras.getString("temperature"));
            et_visual_guestvstr.setText(bundleExtras.getString("visual_appearance"));
            if(bundleExtras.getString("v_country_code")!=null)
            cardvw3_guestvstr.setCountryForPhoneCode(Integer.parseInt(bundleExtras.getString("v_country_code")));
        }
    }


    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
       /* if (requestCode == Config.RC_PICK_IMAGES && resultCode == RESULT_OK && data != null) {
            List<Image> mySelectedPhotos = data.getParcelableArrayListExtra(Config.EXTRA_IMAGES);
            Glide.with(this)
                    .asBitmap()
                    .load(mySelectedPhotos.get(0).getPath())
                    .into(new CustomTarget<Bitmap>() {
                        @Override
                        public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                            //imagename = Utills.getPref(mContext.getResources().getString(R.string.pref_seqNo), mContext)  +"_" + System.currentTimeMillis()  + ".jpg";
                            framePhoto.setVisibility(View.VISIBLE);
                            imgPhoto.setImageBitmap(resource);
                        }
                        @Override
                        public void onLoadCleared(@Nullable Drawable placeholder) {
                        }
                    });
        }*/

        if (requestCode == REQ_GALLERY) {

            if (resultCode == RESULT_OK) {

                try {
                    Uri imageuri = data.getData();
                    bitmap = MediaStore.Images.Media.getBitmap(activity.getContentResolver(), imageuri);

                    FileOutputStream out = null;
                    File file_file = createImageFile();
                    Bitmap cmprsbitmap = Bitmap.createScaledBitmap(bitmap, 200, 200, true);
//                    cmprsbitmap = rotateImageIfRequired(cmprsbitmap, Uri.fromFile(file_file));
                    Log.e("ADD package", "SELECTED IMAGE PATH" + select_imgpath);


                    Log.e("cdhbcgdvcgd", "cdvvcdcfc " + select_imgpath);

                    try {
                        out = new FileOutputStream(file_file);
                        cmprsbitmap.compress(Bitmap.CompressFormat.JPEG, 100, out);
                        out.close();


                        RoundedBitmapDrawable dr = RoundedBitmapDrawableFactory.create(getResources(), cmprsbitmap);
                        dr.setCircular(false);
                        dr.setCornerRadius(5.0f);

                        Log.e("cdhbcgdvcgd", "dr " + dr);

                        framePhoto.setVisibility(View.VISIBLE);
//                        imgPhoto.setImageDrawable(dr);
                        Glide.with(GuestVisitorFragment.this).load(cmprsbitmap).placeholder(android.R.color.transparent)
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
                        Log.e("cdhbcgdvcgd", "file not found  " + e.toString());
                        e.printStackTrace();
                    }


                } catch (IOException e) {
                    Log.e("cdhbcgdvcgd", "try " + e.toString());
                    e.printStackTrace();
                }
            }
        } else if (requestCode == REQ_CAMERA) {

            if (resultCode == RESULT_OK) {

                File file = new File(select_imgpath);
                try {
                    bitmap = MediaStore.Images.Media.getBitmap(activity.getContentResolver(), Uri.fromFile(file));
                    if (bitmap != null) {

                        FileOutputStream out = null;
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
                            Glide.with(GuestVisitorFragment.this).load(cmprsbitmap).placeholder(android.R.color.transparent)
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
        }
        super.onActivityResult(requestCode, resultCode, data);  // You MUST have this line to be here
        // so ImagePicker can work with fragment mode
    }

    public class SubmitGuestVisitorRequest extends AsyncTask<String, String, String> {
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
            HttpPost postRequest = new HttpPost(Apiclient.BASE_URL + "guest_visitor_request");


            MultipartEntityBuilder reqEntity = MultipartEntityBuilder.create();
            reqEntity.setMode(HttpMultipartMode.BROWSER_COMPATIBLE);

            try {

                File file = new File(select_imgpath);

                FileBody fileBody = new FileBody(file); //image should be a String

                reqEntity.addPart("picture", fileBody);

                reqEntity.addPart("security_person_id", new StringBody(guestVisitorRequest.getSecurity_person_id(), ContentType.TEXT_PLAIN));
                reqEntity.addPart("site_id", new StringBody(guestVisitorRequest.getSite_id(), ContentType.TEXT_PLAIN));
                reqEntity.addPart("resident_id", new StringBody(guestVisitorRequest.getResident_id(), ContentType.TEXT_PLAIN));
                reqEntity.addPart("visitor_name", new StringBody(guestVisitorRequest.getVisitor_name(), ContentType.TEXT_PLAIN));
                reqEntity.addPart("visitor_mobile", new StringBody(guestVisitorRequest.getVisitor_mobile(), ContentType.TEXT_PLAIN));
                reqEntity.addPart("purpose_of_visit", new StringBody(guestVisitorRequest.getPurpose_of_visit(), ContentType.TEXT_PLAIN));
                if (!Apputils.isEmpty(guestVisitorRequest.getTemperature()))
                    reqEntity.addPart("temperature", new StringBody(guestVisitorRequest.getTemperature(), ContentType.TEXT_PLAIN));
                if (!Apputils.isEmpty(guestVisitorRequest.getVisual_appearance()))
                    reqEntity.addPart("visual_appearance", new StringBody(guestVisitorRequest.getVisual_appearance(), ContentType.TEXT_PLAIN));
                if (guestVisitorRequest.getVehicle_number()!=null && !guestVisitorRequest.getVehicle_number().equals("null")&& !guestVisitorRequest.getVehicle_number().equals(""))
                reqEntity.addPart("vehicle_number", new StringBody(guestVisitorRequest.getVehicle_number(), ContentType.TEXT_PLAIN));
                reqEntity.addPart("govt_approved_identity_number", new StringBody
                        (guestVisitorRequest.getGovt_approved_identity_number(), ContentType.TEXT_PLAIN));
                reqEntity.addPart("country_code", new StringBody(cardvw3_guestvstr.getSelectedCountryCode(), ContentType.TEXT_PLAIN));
                reqEntity.addPart("flag",  new StringBody(guestVisitorRequest.getFlag(), ContentType.TEXT_PLAIN));


                Log.e("vbfvgfgvfvffvfvf","visitor details "+new Gson().toJson(guestVisitorRequest));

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
                // handle exception here
                Log.e(e.getClass().getName(), e.getMessage());
            }

            return uploadresponse;
        }
        @Override
        protected void onPostExecute(String result) {
            // TODO Auto-generated method stub
            activity.hideProgress();
            System.out.println("fvjdfvjndf...."+result);
            try{
                if(!result.equals("")) {
                    JSONObject jsonObject = new JSONObject(result);

                    Log.e("fvnfhbvhfbvbf","rgusat visitor  "+new Gson().toJson(jsonObject));

                    if (!jsonObject.getString("auth_token").equals(activity.loginResponse.getAuth_token())) {

                        logout(activity.loginResponse.getData().getSecurity_person_id());

                    }


                    if (jsonObject.optInt("status") == 200) {

                        activity.finish();
                        activity.finish();
                        activity.finish();
                        Toast.makeText(activity, "success", Toast.LENGTH_SHORT).show();
                        return;
                        //  homePageActivity.RedirectToFragment(new PackageListFragment(),null);
                    }
                    else
                    {


                        Log.e("fvnfhbvhfbvbf","message  "+jsonObject.optString("message"));
                    //    Toast.makeText(activity, jsonObject.optString("message"), Toast.LENGTH_SHORT).show();

                        String title = "<font color='red'>RED RHINO</font>";
                        MessageAlertdialog messageAlertdialog = MessageAlertdialog.getInstance();
                        messageAlertdialog.displayAlertdialog(getActivity(), title, jsonObject.optString("message"),getActivity().getString(R.string.yes), getActivity().getString(R.string.alert_no));
                        messageAlertdialog.setPostitiveListener(new MessageAlertdialog.PostitiveListener() {
                            @Override
                            public void onPositivebuttonClick() {

                                guestVisitorRequest.setFlag("1");
                                new SubmitGuestVisitorRequest().execute();

                                Log.e("fvnfhbvhfbvbf","res  "+new Gson().toJson(guestVisitorRequest));

                             //   Toast.makeText(getActivity(), "Okay", Toast.LENGTH_SHORT).show();
                            }
                        });
                        messageAlertdialog.setNegativeListener(new MessageAlertdialog.NegativeListener() {
                            @Override
                            public void onNegativebuttonClick() {

                            }
                        });

                        //add dilog here

//                        if (jsonObject.optInt("status") == 200) {
//                            activity.finish();
//                            //  homePageActivity.RedirectToFragment(new PackageListFragment(),null);
//                        }
                    }
                }else{
                    Toast.makeText(activity, "Something Went Wrong", Toast.LENGTH_SHORT).show();

                }
            }catch (Exception e){
                Toast.makeText(activity, "Something Went Wrong", Toast.LENGTH_SHORT).show();
                e.printStackTrace();
            }

            super.onPostExecute(result);
        }
    }

    public void logout(String security_person_id) {

        activity.hideProgress();

        if (activity.isNetworkConnected()) {
            Toast.makeText(activity, "Invalid session or Session Expired", Toast.LENGTH_SHORT).show();
            activity.userPrefs.clearPreferences();
            Intent login = new Intent(activity, LoginActivity.class);
            login.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            activity.startActivity(login);
            activity.finish();
        } else {

            activity.hideProgress();
            onFailure1("Please check your Network connection");
        }

    }


    public void onFailure1() {

        activity.hideProgress();
        activity.showToastMessage(activity, "Something went wrong. Please try again.");
    }

    public void onFailure1( String message) {

        activity.hideProgress();
        activity.showToastMessage(activity, message);
    }

    private void initData() {

        et_resident_guestvstr.setHint("Choose "+activity.loginResponse.getData().getUser_field()+" *");

        if (residents_list.size() > 0) {
            residents_list.clear();
        }
        if (residentDetailsList.size() > 0) {
            residentDetailsList.clear();
        }
        activity.showProgress("Please wait...");
        visitorRequestInteractor.getResidents(activity.loginResponse.getData().getSite_id()
                ,activity.loginResponse.getData().getSecurity_person_id(),activity);

    }




    public void clearAll(){
        et_resident_guestvstr.setText("");
        et_name_guestvstr.setText("");
        et_mobile_guestvstr.setText("");
        et_purpose_guestvstr.setText("");
        et_vehicleno_guestvstr.setText("");
        et_temp_guestvstr.setText("");
        et_visual_guestvstr.setText("");
        et_idno_guestvstr.setText("");
        cardvw3_guestvstr.setCountryForPhoneCode(Integer.parseInt(activity.loginResponse.getData().getDefault_country_code()));
        et_mobile_guestvstr.clearFocus();
    }


    @OnClick(R.id.btn_submit_guestvstr)
    public void submitReq() {

        activity.hideKeypad(activity);
        String str_name = et_name_guestvstr.getText().toString().trim();
        String str_mobile = et_mobile_guestvstr.getText().toString().trim();
        String str_purpose = et_purpose_guestvstr.getText().toString().trim();
        String str_vehclno = et_vehicleno_guestvstr.getText().toString().trim();
        String str_temp = et_temp_guestvstr.getText().toString().trim();
        String str_visual = et_visual_guestvstr.getText().toString().trim();
        String str_govtidno = et_idno_guestvstr.getText().toString().trim();

        if (TextUtils.isEmpty(str_res_id)) {

            activity.showToastMessage(activity, "Please select "+activity.loginResponse.getData().getUser_field()+" name");
        }else if (TextUtils.isEmpty(str_name)) {

            activity.showToastMessage(activity,"please enter guest name ");

        } else if (str_name.length() > 0 && !Apputils.getInstance().checklengthName(str_name)) {
            et_name_guestvstr.setSelection(et_name_guestvstr.getText().length());
            activity.showToastMessage(activity,"Guest name should be at least 3 characters in length");

        } else if (TextUtils.isEmpty(str_mobile)) {

            activity.showToastMessage(activity,"Please enter mobile number");


        } else if (str_mobile.length() > 0 && !cardvw3_guestvstr.isValidFullNumber()) {
            et_mobile_guestvstr.setSelection(et_mobile_guestvstr.getText().length());
            activity.showToastMessage(activity,"Please enter valid mobile number");


        } else if (str_mobile.length() > 0 && str_mobile.matches("[0-9]+") && (str_mobile.matches("[0]+") || str_mobile.matches("[1]+"))) {
            et_mobile_guestvstr.setSelection(et_mobile_guestvstr.getText().length());
            activity.showToastMessage(activity, "Please enter valid mobile number");

        }
//        else if (TextUtils.isEmpty(str_purpose)) {
//
//            activity.showToastMessage(activity,"Please enter purpose of visit");
//
//        }
//        else if (TextUtils.isEmpty(str_govtidno)) {
//
//
//            activity.showToastMessage(activity,"Please enter government identity numberr");
//
//
//        }
//        else  if(framePhoto.getVisibility()!=View.VISIBLE) {
//            activity.showToastMessage(activity,"Please Upload Picture");
//        }
        else {
             if (!TextUtils.isEmpty(str_vehclno) && str_vehclno.length() > 0 && !Apputils.getInstance().checkVehicleRegno(str_vehclno)) {
                et_vehicleno_guestvstr.setSelection(et_vehicleno_guestvstr.getText().length());
                activity.showToastMessage(activity,"Please enter valid vehicle number");
            }else {

                 if (str_mobile.contains(" ")) {
                     str_mobile = str_mobile.replace(" ", "");
                 } else if (str_mobile.contains("-")) {
                     str_mobile = str_mobile.replace("-", "");
                 }

                 activity.showProgress("Please wait....");
                 guestVisitorRequest.setSecurity_person_id(activity.loginResponse.getData().getSecurity_person_id());
                 guestVisitorRequest.setSite_id(activity.loginResponse.getData().getSite_id());
                 guestVisitorRequest.setResident_id(str_res_id);
                 guestVisitorRequest.setVisitor_name(str_name);
                 guestVisitorRequest.setVisitor_mobile(str_mobile);
                 guestVisitorRequest.setPurpose_of_visit(str_purpose);
                 guestVisitorRequest.setVehicle_number(str_vehclno);
                 guestVisitorRequest.setTemperature(str_temp);
                 guestVisitorRequest.setVisual_appearance(str_visual);
                 guestVisitorRequest.setGovt_approved_identity_number(str_govtidno);
                 guestVisitorRequest.setFlag("0");

                 Log.e("fvnfhbvhfbvbf","res with out   "+new Gson().toJson(guestVisitorRequest));


                 System.out.println("bhjfdhhfbbhfdh...."+str_mobile);

                 new SubmitGuestVisitorRequest().execute();
             }



        }
    }


    @Override
    public void onFailure() {
        activity.hideProgress();
        activity.showToastMessage(activity, "Something went wrong. Please try again.");
    }



    @Override
    public void onFailure(String message) {

        activity.hideProgress();
        if (message.equalsIgnoreCase("No data found")) {
            et_resident_guestvstr.setClickable(false);
        }
        activity.showToastMessage(activity, message);
    }

    @Override
    public void onRequestSent(String message) {

        activity.hideProgress();
        activity.showToastMessage(activity, message);
        activity.finish();

    }

    @Override
    public void bindResidents(ResidentsResponse residentsResponse) {

        activity.hideProgress();
        if (residentsResponse.getData().size() > 0) {

            for (ResidentDetails response1 : residentsResponse.getData()) {
                if (!response1.getIs_minor().equalsIgnoreCase("Yes")) {
                    residentDetailsList.add(response1);
                }
            }
            et_resident_guestvstr.setClickable(true);
            for (ResidentDetails residentDetails : residentsResponse.getData()) {

                if (!residentDetails.getIs_minor().equalsIgnoreCase("Yes")) {


                        if (residentDetails.getBlock_department_name() != null
                                && !residentDetails.getBlock_department_name().equals("null") &&
                                !residentDetails.getBlock_department_name().equals(""))

                            residents_list.add(String.format("%s( %s, %s )",
                                    residentDetails.getResident_name(),
                                    residentDetails.getProperty_number(),
                                    residentDetails.getBlock_department_name()));
                        else
                            residents_list.add(String.format("%s( %s )",
                                    residentDetails.getResident_name(),
                                    residentDetails.getProperty_number()));
                    }

            }

            et_resident_guestvstr.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Dialog dialog = new Dialog(activity);
                    LayoutInflater inflater = LayoutInflater.from(activity);
                    View view1 = inflater.inflate(R.layout.searchable_spinner, null);
                    ListView listView = view1.findViewById(R.id.listView);
                    CustomEditText searchView = view1.findViewById(R.id.spinner_search_bar);
                    TextView tv_nodata = view1.findViewById(R.id.tv_nodata);


                    if(residents_list.size()>0) {

                        searchView.setVisibility(View.VISIBLE);
                        listView.setVisibility(View.VISIBLE);
                        tv_nodata.setVisibility(View.GONE);


                        final ArrayAdapter<String> stringArrayAdapter = new ArrayAdapter<String>(activity,
                                R.layout.spinner_item_dropdown, residents_list);
                        listView.setAdapter(stringArrayAdapter);
                        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                            @Override
                            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {

                                activity.hideKeypad(activity);
                                selectedposition = residents_list.indexOf(stringArrayAdapter.getItem(i));
                                str_res_id = residentDetailsList.get(selectedposition).getResident_id();
                                et_resident_guestvstr.setText(residents_list.get(selectedposition));
                                dialog.dismiss();
                            }
                        });

                        searchView.addTextChangedListener(new TextWatcher() {
                            @Override
                            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

                            }

                            @Override
                            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

                            }

                            @Override
                            public void afterTextChanged(Editable editable) {
                                stringArrayAdapter.getFilter().filter(editable.toString(), new Filter.FilterListener() {
                                    @Override
                                    public void onFilterComplete(int i) {
                                        if (i == 0)
                                            tv_nodata.setVisibility(View.VISIBLE);
                                        else
                                            tv_nodata.setVisibility(View.GONE);

                                    }
                                });
                            }
                        });
                    }
                    else {
                        tv_nodata.setVisibility(View.VISIBLE);
                        searchView.setVisibility(View.GONE);
                        listView.setVisibility(View.GONE);
                    }
                    dialog.setContentView(view1);
                    dialog.show();
                }
            });

        }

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
        /*Intent intent = new Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE);
        startActivityForResult(intent, REQ_CAMERA);*/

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



}
