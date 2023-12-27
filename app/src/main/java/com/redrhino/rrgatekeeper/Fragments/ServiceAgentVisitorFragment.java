package com.redrhino.rrgatekeeper.Fragments;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Dialog;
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
import android.util.SparseBooleanArray;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.CheckedTextView;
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
import com.hbb20.CountryCodePicker;
import com.redrhino.rrgatekeeper.Activities.LoginActivity;
import com.redrhino.rrgatekeeper.Activities.VisitorRequestActivity;
import com.redrhino.rrgatekeeper.ModelClasses.Property;
import com.redrhino.rrgatekeeper.ModelClasses.Requests.ServiceAgentRequest;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.PropertiesResponse;
import com.redrhino.rrgatekeeper.R;
import com.redrhino.rrgatekeeper.ServerResponses.ServiceAgentReqInteractor;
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


public class ServiceAgentVisitorFragment extends Fragment implements ServiceAgentReqInteractor.ServiceAgentReqListener {


    @BindView(R.id.spnr_property_servicevstr)
    CustomEditText spnr_property_servicevstr;

    @BindView(R.id.et_name_servicagent)
    CustomEditText et_name_servicagent;

    @BindView(R.id.et_company_servicagent)
    CustomEditText et_company_servicagent;

    @BindView(R.id.et_mobile_guestvstr)
    CustomEditText et_mobile_servicagent;

    @BindView(R.id.et_purpose_servicagent)
    CustomEditText et_purpose_servicagent;

    @BindView(R.id.et_vehclno_servicagent)
    CustomEditText et_vehclno_servicagent;


    @BindView(R.id.img_close)
    ImageView imgClose;

    @BindView(R.id.frame_photo)
    FrameLayout framePhoto;

    @BindView(R.id.img_photo)
    ImageView imgPhoto;

    @BindView(R.id.const_uploadphoto)
    ConstraintLayout constUploadphoto;

    private View rootView;

    CountryCodePicker ccp_guestvstr;



    VisitorRequestActivity activity;
    ServiceAgentRequest serviceAgentRequest;
    ServiceAgentReqInteractor serviceAgentReqInteractor;


    ArrayList<String> properties_list = new ArrayList<>();
    List<Property> properties_modelList = new ArrayList<>();

    private static ServiceAgentVisitorFragment serviceAgentVisitorFragment;
    private String str_res_id;

    BottomSheetDialog bottomSheetDialog;
    String select_imgpath = "";
    File tempPhoto;
    private Uri photoURI;
    Bitmap bitmap;
    CheckedTextView checkBox;

    public static final int PERMISSIONS_REQ_WRITE__STORAGE = 445;
    public static final int REQ_GALLERY = 446;

    public static final int PERMISSIONS_REQ_CAMERA = 447;
    public static final int REQ_CAMERA = 448;
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        serviceAgentVisitorFragment=this;
    }

    public static synchronized ServiceAgentVisitorFragment getInstance()
    {
        return serviceAgentVisitorFragment;
    }


    public void clearAll(){
        et_name_servicagent.setText("");
        et_company_servicagent.setText("");
        et_mobile_servicagent.setText("");
        et_purpose_servicagent.setText("");
        et_vehclno_servicagent.setText("");
        spnr_property_servicevstr.setText("");
        spnr_property_servicevstr.setHint("Choose "+activity.loginResponse.getData().getSecond_level_name()+" *");
        ccp_guestvstr.setCountryForPhoneCode(Integer.parseInt(activity.loginResponse.getData().getDefault_country_code()));
        et_mobile_servicagent.clearFocus();

    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        rootView=inflater.inflate(R.layout.fragment_service_agent_visitor, container, false);
        return rootView;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        ButterKnife.bind(this, view);
        setReferences();

    }

    private void setReferences() {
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

        et_mobile_servicagent.setOnFocusChangeListener(new View.OnFocusChangeListener() {

            @Override
            public void onFocusChange(View v, boolean hasFocus) {

                if(et_mobile_servicagent.hasFocus()){

                    //et1.setCursorVisible(true);
                    et_mobile_servicagent.setActivated(true);
                    et_mobile_servicagent.setPressed(true);

                }
            }
        });

        ccp_guestvstr=rootView.findViewById(R.id.ccp_guestvstr);
        serviceAgentRequest = new ServiceAgentRequest();
        serviceAgentReqInteractor = new ServiceAgentReqInteractor(activity);
        serviceAgentReqInteractor.setListener(this);
        ccp_guestvstr.registerCarrierNumberEditText(et_mobile_servicagent);
        spnr_property_servicevstr.setHint("Choose "+activity.loginResponse.getData().getSecond_level_name()+" *");
        ccp_guestvstr.setCountryForPhoneCode(Integer.parseInt(activity.loginResponse.getData().getDefault_country_code()));

        ccp_guestvstr.setOnCountryChangeListener(new CountryCodePicker.OnCountryChangeListener() {
            @Override
            public void onCountrySelected() {
                et_mobile_servicagent.requestFocus();
            }
        });

        et_mobile_servicagent.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

                String text = et_mobile_servicagent.getText().toString();
                if (text.startsWith(" ")) {
                    et_mobile_servicagent.setText(text.trim());
                }
                if (text.length() > 0 && text.endsWith(" ")) {
                    et_mobile_servicagent.setText(text.trim());
                    et_mobile_servicagent.setSelection(text.length() - 1);
                }


            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });
        et_vehclno_servicagent.setFilters(new InputFilter[]{new InputFilter.AllCaps()});


    }

    private void initData() {

        if (properties_list.size() > 0) {
            properties_list.clear();
        }
        if (properties_modelList.size() > 0) {
            properties_modelList.clear();
        }
        activity.showProgress("Please wait...");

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
//                StartImagePicker();
                bottomSheetDialog.show();
            }
        });

        serviceAgentReqInteractor.getProperties(activity.loginResponse.getData().getSite_id()
                ,activity.loginResponse.getData().getSecurity_person_id(),activity);

    }



    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {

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
                        Glide.with(ServiceAgentVisitorFragment.this).load(cmprsbitmap).placeholder(android.R.color.transparent)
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
                            Glide.with(ServiceAgentVisitorFragment.this).load(cmprsbitmap).placeholder(android.R.color.transparent)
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

    public class SubmitServiceAgentRequest extends AsyncTask<String, String, String> {
        @Override
        protected void onPreExecute() {
            // TODO Auto-generated method stub
            super.onPreExecute();
        }

        @SuppressLint("WrongThread")
        @Override
        protected String doInBackground(String... params) {
            // TODO Auto-generated method stub
            String uploadresponse = "";

            HttpClient httpClient = new DefaultHttpClient();
            HttpPost postRequest = new HttpPost(Apiclient.BASE_URL + "service_agent_visitor_request");

            MultipartEntityBuilder reqEntity = MultipartEntityBuilder.create();
            reqEntity.setMode(HttpMultipartMode.BROWSER_COMPATIBLE);
            try {

                File file = new File(select_imgpath);

                FileBody fileBody = new FileBody(file); //image should be a String

                reqEntity.addPart("picture", fileBody);


                reqEntity.addPart("security_person_id", new StringBody(serviceAgentRequest.getSecurity_person_id(), ContentType.TEXT_PLAIN));
                reqEntity.addPart("site_id", new StringBody(serviceAgentRequest.getSite_id(), ContentType.TEXT_PLAIN));
                reqEntity.addPart("name", new StringBody(serviceAgentRequest.getName(), ContentType.TEXT_PLAIN));
                reqEntity.addPart("company", new StringBody(serviceAgentRequest.getCompany(), ContentType.TEXT_PLAIN));
                reqEntity.addPart("mobile", new StringBody(serviceAgentRequest.getMobile(), ContentType.TEXT_PLAIN));
                reqEntity.addPart("property_ids", new StringBody(serviceAgentRequest.getProperty_ids(), ContentType.TEXT_PLAIN));
                reqEntity.addPart("purpose_of_visit", new StringBody(serviceAgentRequest.getPurpose_of_visit(), ContentType.TEXT_PLAIN));

                    if (serviceAgentRequest.getVehicle_number()!=null && !serviceAgentRequest.getVehicle_number().equals("null")&& !serviceAgentRequest.getVehicle_number().equals(""))
                    reqEntity.addPart("vehicle_number", new StringBody(serviceAgentRequest.getVehicle_number(), ContentType.TEXT_PLAIN));
                reqEntity.addPart("country_code", new StringBody(ccp_guestvstr.getSelectedCountryCode(), ContentType.TEXT_PLAIN));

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

            try{

                if(!result.equals("")) {
                    JSONObject jsonObject = new JSONObject(result);
                    if (!jsonObject.getString("auth_token").equals(activity.loginResponse.getAuth_token())) {

                            logout(activity.loginResponse.getData().getSecurity_person_id());


                    } else {

                        Toast.makeText(activity, jsonObject.optString("message"), Toast.LENGTH_SHORT).show();

                        if (jsonObject.optInt("status") == 200) {
                            activity.finish();
                            //  homePageActivity.RedirectToFragment(new PackageListFragment(),null);
                        }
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


    @OnClick(R.id.btn_submit_servicagent)
    public void submitdata() {


        activity.hideKeypad(activity);
        String str_name = et_name_servicagent.getText().toString().trim();
        String str_mobile = et_mobile_servicagent.getText().toString().trim();
        String str_purpose = et_purpose_servicagent.getText().toString().trim();
        String str_vehclno = et_vehclno_servicagent.getText().toString().trim();
        String str_compny = et_company_servicagent.getText().toString().trim();
        String str_property = str_res_id;

        if (TextUtils.isEmpty(str_name)) {
            activity.showToastMessage(activity,"Please enter name");

        } else if (str_name.length() > 0 && !Apputils.getInstance().checklengthName(str_name)) {

            activity.showToastMessage(activity,"Service Agent name should be at least 3 characters in length");
            et_name_servicagent.setSelection(et_name_servicagent.getText().length());

        } else if (TextUtils.isEmpty(str_compny)) {

            activity.showToastMessage(activity,"Please enter company name");

        } else if (str_compny.length() > 0 && !Apputils.getInstance().checklengthName(str_compny)) {
            activity.showToastMessage(activity,"Company must be at least 3 characters in length");
            et_company_servicagent.setSelection(et_company_servicagent.getText().length());

        } else if (TextUtils.isEmpty(str_mobile)) {
            activity.showToastMessage(activity,"Please enter mobile number");

        } else if (str_mobile.length() > 0 && !ccp_guestvstr.isValidFullNumber()) {
            et_mobile_servicagent.setSelection(et_mobile_servicagent.getText().length());
            activity.showToastMessage(activity,"Please enter valid mobile number");


        } else if (str_mobile.length() > 0 && str_mobile.matches("[0-9]+") && (str_mobile.matches("[0]+") || str_mobile.matches("[1]+"))) {
            et_mobile_servicagent.setSelection(et_mobile_servicagent.getText().length());
            activity.showToastMessage(activity, "Please enter valid mobile number");

        }else if (TextUtils.isEmpty(str_property)) {
            activity.showToastMessage(activity,"Please select "+activity.loginResponse.getData().getSecond_level_name());
         } else if (TextUtils.isEmpty(str_purpose)) {

            activity.showToastMessage(activity,"Please enter purpose of visit");

        } else if (str_purpose.length() > 0 && !Apputils.getInstance().checklengthName(str_purpose)) {


            activity.showToastMessage(activity,"Purpose must be at least 3 characters in length");
            et_purpose_servicagent.setSelection(et_purpose_servicagent.getText().length());

        }
//        else  if(framePhoto.getVisibility()!=View.VISIBLE) {
//            activity.showToastMessage(activity,"Please Upload Picture");
//        }
        else {

            if (!TextUtils.isEmpty(str_vehclno) && str_vehclno.length() > 0 && !Apputils.getInstance().checkVehicleRegno(str_vehclno)) {
                et_vehclno_servicagent.setSelection(et_vehclno_servicagent.getText().length());
                activity.showToastMessage(activity,"Please enter valid vehicle number");
            }else {

                if (str_mobile.contains(" ")) {
                    str_mobile = str_mobile.replace(" ", "");
                } else if (str_mobile.contains("-")) {
                    str_mobile = str_mobile.replace("-", "");
                }
            activity.showProgress("Please wait....");
            serviceAgentRequest.setSecurity_person_id(activity.loginResponse.getData().getSecurity_person_id());
            serviceAgentRequest.setSite_id(activity.loginResponse.getData().getSite_id());
            serviceAgentRequest.setName(str_name);
            serviceAgentRequest.setCompany(str_compny);
            serviceAgentRequest.setMobile(str_mobile);
            serviceAgentRequest.setProperty_ids(str_property);
            serviceAgentRequest.setPurpose_of_visit(str_purpose);
            serviceAgentRequest.setVehicle_number(str_vehclno);

//                serviceAgentReqInteractor.sendServiceagentRequest(serviceAgentRequest,activity);
            new SubmitServiceAgentRequest().execute();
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
            spnr_property_servicevstr.setClickable(false);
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
    public void bindProperties(PropertiesResponse propertiesResponse) {

        activity.hideProgress();
        Log.e("Property_response","Property_response"+propertiesResponse.getData());

        if (propertiesResponse.getData().size() > 0) {


            properties_modelList.addAll(propertiesResponse.getData());
            spnr_property_servicevstr.setClickable(true);
            for (Property property : propertiesResponse.getData()) {


                    if (property.getBlock_department_name() != null && !property.getBlock_department_name().equals("null") && !property.getBlock_department_name().equals(""))
                    properties_list.add("" + property.getProperty_number() + ", " + property.getBlock_department_name());
                    else
                    properties_list.add("" + property.getProperty_number());

            }


            spnr_property_servicevstr.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Dialog dialog = new Dialog(activity);
                    LayoutInflater inflater = LayoutInflater.from(activity);
                    View view1 = inflater.inflate(R.layout.searchable_spinner, null);
                    ListView listView = view1.findViewById(R.id.listView);
                    CustomEditText searchView = view1.findViewById(R.id.spinner_search_bar);
                    TextView tv_nodata = view1.findViewById(R.id.tv_nodata);
                    TextView tvsubmit = view1.findViewById(R.id.tvsubmit);
                    tvsubmit.setVisibility(View.VISIBLE);

                    if(properties_list.size()>0) {

                        searchView.setVisibility(View.VISIBLE);
                        listView.setVisibility(View.VISIBLE);
                        tv_nodata.setVisibility(View.GONE);

                        final ArrayAdapter<String> stringArrayAdapter = new ArrayAdapter<String>(activity,
                                R.layout.spinner_item_dropdown_selection, properties_list);
                        listView.setChoiceMode(ListView.CHOICE_MODE_MULTIPLE);

                        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                            @Override
                            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                                checkBox = (CheckedTextView) view;
                                Log.i("CHECKererfrrf",checkBox.isChecked()+""+checkBox.getText().toString());

                            }
                        });
                        listView.setAdapter(stringArrayAdapter);
                        tvsubmit.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                activity.hideKeypad(activity);


                                String properties_selected = "";
                                SparseBooleanArray sp = listView.getCheckedItemPositions();

                                for(int i=0;i<sp.size();i++){
                                    if(sp.valueAt(i)) {
                                        int selectedposition = sp.keyAt(i);

                                        if (!properties_selected.equals("")) {
                                            properties_selected = String.format("%s,%s", properties_selected, properties_list.get(selectedposition));
                                            str_res_id = String.format("%s,%s", str_res_id, properties_modelList.get(selectedposition).getProperty_unit_id());
                                        } else {
                                            properties_selected = properties_list.get(selectedposition);
                                            str_res_id = properties_modelList.get(selectedposition).getProperty_unit_id();
                                        }

                                    }
                                }


                                if (!properties_selected.equals(""))
//                                    spnr_property_servicevstr.setText(properties_selected);
                                spnr_property_servicevstr.setText(""+checkBox.getText().toString());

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
                    WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
                    lp.copyFrom(dialog.getWindow().getAttributes());
                    lp.width = WindowManager.LayoutParams.MATCH_PARENT;
                    lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
                    lp.gravity = Gravity.CENTER;

                    dialog.getWindow().setAttributes(lp);
                    dialog.show();
                }
            });

        }
    }

    public void callapii(int position) {

        if (position == 1) {
            initData();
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

}
