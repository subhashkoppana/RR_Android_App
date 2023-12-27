package com.redrhino.rrgatekeeper.Activities;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Dialog;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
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
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import com.google.firebase.messaging.RemoteMessage;
import com.redrhino.rrgatekeeper.BaseActivity;
import com.redrhino.rrgatekeeper.Adapters.ResidentdirectoryAdapter;
import com.redrhino.rrgatekeeper.ModelClasses.Block;
import com.redrhino.rrgatekeeper.ModelClasses.Property;
import com.redrhino.rrgatekeeper.ModelClasses.ResidentDirectory;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.BlockslistResponse;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.LoginResponse;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.PropertiesResponse;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.ResidentDirectoryResponse;
import com.redrhino.rrgatekeeper.R;
import com.redrhino.rrgatekeeper.ServerResponses.ResidentdirectoryInteractor;
import com.redrhino.rrgatekeeper.Services.FloatingService;
import com.redrhino.rrgatekeeper.Utils.Apputils;
import com.redrhino.rrgatekeeper.Utils.Constants;
import com.redrhino.rrgatekeeper.Utils.CustomEditText;
import com.redrhino.rrgatekeeper.Utils.SharedPrefrenceData;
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
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.core.graphics.drawable.RoundedBitmapDrawable;
import androidx.core.graphics.drawable.RoundedBitmapDrawableFactory;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

public class ResidentDirectoryActivity extends BaseActivity implements ResidentdirectoryInteractor.ResidentdirectoryListener {

    @BindView(R.id.tv_title_toolbar)
    TextView tv_title_toolbar;

    @BindView(R.id.sp_block)
    Spinner sp_block;

    @BindView(R.id.sp_flat)
    Spinner sp_property;

    @BindView(R.id.recyclerview_residentdirectory)
    RecyclerView recyclerview_residentdirectory;

    @BindView(R.id.tv_nodata_residentdirectory)
    TextView tv_nodata_residentdirectory;

    @BindView(R.id.swipe_residentdirectory)
    SwipeRefreshLayout swipe_residentdirectory;

    @BindView(R.id.et_searchres)
    EditText et_searchres;

    @BindView(R.id.ib_search_toolbar)
    ImageButton ib_search_toolbar;


    ArrayAdapter<String> block_Adapter;
    ArrayAdapter<String> property_Adapter;

    String call="";


    String site_id = "";
    ResidentdirectoryAdapter residentdirectoryAdapter;
    private static final int PERMISSIONS_REQ_CALL_PHONE = 4545;
    private String resident_mob = "";

    List<Block> blocks_list = new ArrayList<>();
    List<Property> property_model_list = new ArrayList<>();
    ArrayList<String> blocks_names_list = new ArrayList<>();
    ArrayList<String> property_numbers_list = new ArrayList<>();

    Dialog msgdialog = null;
    ResidentdirectoryInteractor residentdirectoryInteractor;
    List<ResidentDirectory> residentDirectoryList = new ArrayList<>();
    boolean isblockselected = false, ispropertyselected = false;
    public LoginResponse loginResponse;
    BottomSheetDialog bottomSheetDialog;
    public static final int PERMISSIONS_REQ_WRITE__STORAGE = 445;
    public static final int REQ_GALLERY = 446;

    public static final int PERMISSIONS_REQ_CAMERA = 447;
    public static final int REQ_CAMERA = 448;
    String select_imgpath = "";
    File tempPhoto;
    private Uri photoURI;
    Bitmap bitmap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_resident_directory);
        setReferences();
    }

    private void setReferences() {

        loginResponse = userPrefs.getLoginResponse();
        ButterKnife.bind(this);

            tv_title_toolbar.setText(loginResponse.getData().getUser_field()+" Directory");


        bottomSheetDialog = new BottomSheetDialog(ResidentDirectoryActivity.this);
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
        residentdirectoryInteractor = new ResidentdirectoryInteractor(ResidentDirectoryActivity.this);
        residentdirectoryInteractor.setListener(this);
        site_id = loginResponse.getData().getSite_id();

        swipe_residentdirectory.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                swipe_residentdirectory.setRefreshing(false);
            }
        });


        if (blocks_names_list.size() > 0) {
            blocks_names_list.clear();
        }
        blocks_names_list.add("All");
        block_Adapter = new ArrayAdapter<String>(ResidentDirectoryActivity.this, R.layout.spinrtextviewlyt_nounderline, blocks_names_list);
        block_Adapter.setDropDownViewResource(R.layout.spinner_dropdownview);
        sp_block.setAdapter(block_Adapter);

        if (property_numbers_list.size() > 0) {
            property_numbers_list.clear();
        }
        property_numbers_list.add("All");
        property_Adapter = new ArrayAdapter<String>(ResidentDirectoryActivity.this, R.layout.spinrtextviewlyt_nounderline, property_numbers_list);
        property_Adapter.setDropDownViewResource(R.layout.spinner_dropdownview);
        sp_property.setAdapter(property_Adapter);

        setlisteners();
        initRecyclerview();
        initData();

    }

    private void setlisteners() {

        TextWatcher textWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {

                String searchchars = et_searchres.getText().toString();
                List<ResidentDirectory> residentDirectoryList1 = new ArrayList<>();
                if (residentdirectoryAdapter != null) {
                    if (!searchchars.isEmpty()) {
                        if (residentdirectoryAdapter.residentDirectoryList.size() > 0) {
                            for (ResidentDirectory residentDirectory : residentdirectoryAdapter.residentDirectoryList) {
                                if (residentDirectory.getResident_name() != null) {
                                    String flatnumber;
                                        flatnumber = (String.format("%s", residentDirectory.getProperty_number()));
                                    if (residentDirectory.getResident_name().toLowerCase().contains(searchchars.toLowerCase())
                                    || flatnumber.toLowerCase().contains(searchchars.toLowerCase())
                                    || residentDirectory.getBlock_department_id().toLowerCase().contains(searchchars.toLowerCase())
                                    || residentDirectory.getBlock_department_name().toLowerCase().contains(searchchars.toLowerCase())) {
                                        residentDirectoryList1.add(residentDirectory);
                                    }
                                }
                            }
                            updateui(residentDirectoryList1);
                        }
                    } else {

                        showoriginallist();
                    }
                }
            }
        };
        et_searchres.removeTextChangedListener(textWatcher);
        et_searchres.addTextChangedListener(textWatcher);


        sp_block.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {

                isblockselected = true;
                return false;
            }
        });

        sp_property.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View view, MotionEvent motionEvent) {

                ispropertyselected = true;
                return false;
            }
        });
        sp_block.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {

                if (isblockselected) {

                    String selct_block = sp_block.getSelectedItem().toString();
                    String propertyno = sp_property.getSelectedItem().toString();

                    List<ResidentDirectory> residentDirectoryList1 = new ArrayList<>();
                    if (selct_block.equalsIgnoreCase("All")) {

                        if (propertyno.equalsIgnoreCase("All")) {
                            resetAdapter(residentDirectoryList);

                        } else {

                            for (int k = 0; k < residentDirectoryList.size(); k++) {

                                ResidentDirectory residentDirectory = residentDirectoryList.get(k);
                                if (residentDirectory.getProperty_number().contains(propertyno)) {

                                    residentDirectoryList1.add(residentDirectory);
                                }

                            }
                            resetAdapter(residentDirectoryList1);

                        }
                        residentdirectoryInteractor.getpropertyunit_list(site_id,"",loginResponse.getData().getSecurity_person_id());

                    } else {

                        for (int k = 0; k < residentDirectoryList.size(); k++) {

                            ResidentDirectory residentDirectory = residentDirectoryList.get(k);
                            if (!propertyno.equals("All")) {

                                if (residentDirectory.getBlock_department_name().contains(selct_block) && residentDirectory.getProperty_number().contains(propertyno)) {

                                    residentDirectoryList1.add(residentDirectory);
                                }
                            } else {

                                if (residentDirectory.getBlock_department_name().contains(selct_block)) {
                                    residentDirectoryList1.add(residentDirectory);
                                }
                            }
                        }
                        resetAdapter(residentDirectoryList1);

                       // String blockId = residentDirectoryList.get(i-1).getBlock_department_id();
                        String blockId = blocks_list.get(i).getBlock_department_id();
                        Log.e("hdcgvdgcvdgv","dcgvdvg "+blockId);
                        Log.e("hdcgvdgcvdgv","siteId "+site_id);

                        residentdirectoryInteractor.getpropertyunit_list(site_id,blockId,loginResponse.getData().getSecurity_person_id());
                    }


                }
                //  }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });

        sp_property.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {

                if (ispropertyselected) {

                    String selct_flat = sp_property.getSelectedItem().toString();
                    String blockname = sp_block.getSelectedItem().toString();
                    List<ResidentDirectory> residentDirectoryList1 = new ArrayList<>();
                    if (selct_flat.equalsIgnoreCase("All")) {

                        if (blockname.equalsIgnoreCase("All")) {
                            resetAdapter(residentDirectoryList);

                        } else {

                            for (int k = 0; k < residentDirectoryList.size(); k++) {

                                ResidentDirectory residentDirectory = residentDirectoryList.get(k);
                                if (residentDirectory.getBlock_department_name().contains(blockname)) {

                                    residentDirectoryList1.add(residentDirectory);
                                }

                            }
                            resetAdapter(residentDirectoryList1);

                        }

                    } else {

                        for (int k = 0; k < residentDirectoryList.size(); k++) {

                            ResidentDirectory residentDirectory = residentDirectoryList.get(k);
                            if (!blockname.equals("All")) {
                                if (residentDirectory.getProperty_number().contains(selct_flat) && residentDirectory.getBlock_department_name().contains(blockname)) {
                                    residentDirectoryList1.add(residentDirectory);
                                }
                            } else {
                                if (residentDirectory.getProperty_number().contains(selct_flat)) {
                                    residentDirectoryList1.add(residentDirectory);
                                }
                            }
                        }
                        resetAdapter(residentDirectoryList1);
                    }
                }
                //  }
            }

            @Override
            public void onNothingSelected(AdapterView<?> adapterView) {

            }
        });
    }

    private void updateui(List<ResidentDirectory> residentDirectoryList1) {

        if (residentDirectoryList1.size() > 0) {
            recyclerview_residentdirectory.setVisibility(View.VISIBLE);
            tv_nodata_residentdirectory.setVisibility(View.GONE);
            residentdirectoryAdapter = new ResidentdirectoryAdapter(et_searchres,residentDirectoryList1, this,call);
            recyclerview_residentdirectory.setAdapter(residentdirectoryAdapter);
        } else {
            recyclerview_residentdirectory.setVisibility(View.GONE);
            tv_nodata_residentdirectory.setVisibility(View.VISIBLE);
        }
    }

    private void showoriginallist() {

        String selct_block = sp_block.getSelectedItem().toString();
        String selct_property = sp_property.getSelectedItem().toString();
        List<ResidentDirectory> residentDirectoryList1 = new ArrayList<>();
        if (selct_block.equalsIgnoreCase("All") && selct_property.equalsIgnoreCase("All")) {

            resetAdapter(residentDirectoryList);

        } else if (!selct_block.equalsIgnoreCase("All") && selct_property.equalsIgnoreCase("All")) {

            for (int k = 0; k < residentDirectoryList.size(); k++) {

                ResidentDirectory residentDirectory = residentDirectoryList.get(k);
                if (residentDirectory.getBlock_department_name().contains(selct_block)) {

                    residentDirectoryList1.add(residentDirectory);
                }

            }
            resetAdapter(residentDirectoryList1);

        } else if (selct_block.equalsIgnoreCase("All") && !selct_property.equalsIgnoreCase("All")) {

            for (int k = 0; k < residentDirectoryList.size(); k++) {

                ResidentDirectory residentDirectory = residentDirectoryList.get(k);
                if (residentDirectory.getProperty_number().contains(selct_property)) {

                    residentDirectoryList1.add(residentDirectory);
                }

            }
            resetAdapter(residentDirectoryList1);

        } else {

            for (int k = 0; k < residentDirectoryList.size(); k++) {

                ResidentDirectory residentDirectory = residentDirectoryList.get(k);
                if (residentDirectory.getBlock_department_name().contains(selct_block) && residentDirectory.getProperty_number().contains(selct_property)) {

                    residentDirectoryList1.add(residentDirectory);
                }

            }
            resetAdapter(residentDirectoryList1);
        }
    }


    private void resetAdapter(List<ResidentDirectory> residentDirectoryList) {

        if (residentDirectoryList.size() == 0) {

            tv_nodata_residentdirectory.setVisibility(View.VISIBLE);
            recyclerview_residentdirectory.setVisibility(View.GONE);

        } else {

            residentdirectoryAdapter = new ResidentdirectoryAdapter(et_searchres,residentDirectoryList, this,call);
            recyclerview_residentdirectory.setAdapter(residentdirectoryAdapter);
            tv_nodata_residentdirectory.setVisibility(View.GONE);
            recyclerview_residentdirectory.setVisibility(View.VISIBLE);
        }
    }

    private void initData() {

        if (residentDirectoryList.size() > 0) {
            residentDirectoryList.clear();
        }

        swipe_residentdirectory.setRefreshing(true);

        residentdirectoryInteractor.getpropertyunit_list(site_id,"",loginResponse.getData().getSecurity_person_id());

        residentdirectoryInteractor.getblocks_list(site_id, loginResponse.getData().getSecurity_person_id());

        residentdirectoryInteractor.getResidents_list(site_id,loginResponse.getData().getSecurity_person_id());


        Log.e("hfvbfgvfb","site_id  "+site_id);
        Log.e("hfvbfgvfb","resident_id "+loginResponse.getData().getSecurity_person_id());

            tv_nodata_residentdirectory.setText(String.format("No %s found", loginResponse.getData().getUser_field()));


    }

    public void checkCallpermission(String str_mobile) {

        resident_mob = str_mobile;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {

            if (ContextCompat.checkSelfPermission(ResidentDirectoryActivity.this, Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {

                requestPermissions(new String[]{Manifest.permission.CALL_PHONE}, PERMISSIONS_REQ_CALL_PHONE);

            } else {

                call(str_mobile);
            }
        }
    }

    @OnClick(R.id.ib_search_toolbar)
    public void search() {

        if (et_searchres.getVisibility() == View.GONE) {
            et_searchres.setVisibility(View.VISIBLE);
            ib_search_toolbar.setImageDrawable(getResources().getDrawable(R.drawable.ic_close_black_24dp));
            tv_title_toolbar.setVisibility(View.GONE);
            et_searchres.requestFocus();
           // showKeypad(ResidentDirectoryActivity.this);

        } else {

            et_searchres.setVisibility(View.GONE);
            ib_search_toolbar.setImageDrawable(getResources().getDrawable(R.drawable.ic_search_white));
            tv_title_toolbar.setVisibility(View.VISIBLE);
            hideKeypad(ResidentDirectoryActivity.this);

        }
    }

    public void call(String str_mobile) {

        Intent call_intent = new Intent(Intent.ACTION_CALL, Uri.parse("tel:" + str_mobile));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (ContextCompat.checkSelfPermission(ResidentDirectoryActivity.this, Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
                return;
            }
        }
        startActivity(call_intent);
    }


    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSIONS_REQ_CALL_PHONE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                call(resident_mob);

            }else {

                showToastMessage(getApplicationContext(), "Denied permission. Cannot make a call");
            }   }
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

    private void initRecyclerview() {

        try {
            residentdirectoryAdapter = new ResidentdirectoryAdapter(et_searchres,residentDirectoryList, this,call);
            LinearLayoutManager linearLayoutManager = new LinearLayoutManager(ResidentDirectoryActivity.this);
            linearLayoutManager.setOrientation(LinearLayoutManager.VERTICAL);
            recyclerview_residentdirectory.setLayoutManager(linearLayoutManager);
            recyclerview_residentdirectory.setAdapter(residentdirectoryAdapter);

        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    @OnClick(R.id.ib_back_toolbar)
    public void nav_back() {

        hideKeypad(ResidentDirectoryActivity.this);
        finish();
    }



    @Override
    public void onFailure() {

        swipe_residentdirectory.setRefreshing(false);
        recyclerview_residentdirectory.setVisibility(View.GONE);
        tv_nodata_residentdirectory.setVisibility(View.VISIBLE);
        showToastMessage(getApplicationContext(), "Something went wrong. please try again.");
    }

    @Override
    public void onFailure(String message) {

        swipe_residentdirectory.setRefreshing(false);
        recyclerview_residentdirectory.setVisibility(View.GONE);
        tv_nodata_residentdirectory.setVisibility(View.VISIBLE);
        if (!message.equalsIgnoreCase("No Data")) {
            showToastMessage(getApplicationContext(), message);
        }
    }


    @Override
    public void bindResidents(ResidentDirectoryResponse residentDirectoryResponse) {
        try {

            swipe_residentdirectory.setRefreshing(false);


            Log.e("bgvgvfvff","token "+residentDirectoryResponse.getAuth_token());

            Log.e("bgvgvfvff","token "+residentDirectoryResponse.getStatus());
            Log.e("bgvgvfvff","token "+residentDirectoryResponse.getData().size());


            String authKeyFromApi = residentDirectoryResponse.getAuth_token();

            if (!authKeyFromApi.equalsIgnoreCase(loginResponse.getAuth_token()))
            {

                    logout(loginResponse.getData().getSecurity_person_id());

                return;
            }
            if(residentDirectoryResponse.getShow_call_button().equalsIgnoreCase("On"))
            {
                call="1";
            }
            else {
                call="0";
            }

            if (residentDirectoryResponse.getData().size() > 0) {

                residentDirectoryList.addAll(residentDirectoryResponse.getData());

                List<ResidentDirectory> residentDirectoryList1 = new ArrayList<>();
                for (ResidentDirectory residentDirectory : residentDirectoryList) {

                    if ( residentDirectory.getIs_approved().equalsIgnoreCase("Yes")) {
                        residentDirectoryList1.add(residentDirectory);
                    }
                }
                updateui1(residentDirectoryList1);

            } else {
                recyclerview_residentdirectory.setVisibility(View.GONE);
                tv_nodata_residentdirectory.setVisibility(View.VISIBLE);
            }

        } catch (Exception e) {
            e.printStackTrace();

            Log.e("bgvgvfvff","try catch "+e.toString());
        }

    }


    public void logout(String security_person_id) {

        hideProgress();
        if (isNetworkConnected()) {
            Toast.makeText(ResidentDirectoryActivity.this, "Invalid session or Session Expired", Toast.LENGTH_SHORT).show();
            userPrefs.clearPreferences();
            Intent login = new Intent(ResidentDirectoryActivity.this, LoginActivity.class);
            login.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(login);
            finish();
        } else {

            hideProgress();
            onFailure1("Please check your Network connection");
        }

    }

    public void onFailure1() {

        hideProgress();
        showToastMessage(getApplicationContext(), "Something went wrong. Please try again.");
    }

    public void onFailure1( String message) {

        hideProgress();
        showToastMessage(getApplicationContext(), message);
    }
    private void updateui1(List<ResidentDirectory> residentDirectoryList1) {

        if (residentDirectoryList1.size() > 0) {

            recyclerview_residentdirectory.setVisibility(View.VISIBLE);
            tv_nodata_residentdirectory.setVisibility(View.GONE);
            residentDirectoryList.clear();
            residentDirectoryList.addAll(residentDirectoryList1);
            residentdirectoryAdapter = new ResidentdirectoryAdapter(et_searchres,residentDirectoryList, this,call);
            recyclerview_residentdirectory.setAdapter(residentdirectoryAdapter);

        } else {
            recyclerview_residentdirectory.setVisibility(View.GONE);
            tv_nodata_residentdirectory.setVisibility(View.VISIBLE);
        }

    }

    @Override
    public void bindBlocks(BlockslistResponse blockslistResponse) {



        Log.e("bgvgvfvff","token "+blockslistResponse.getAuth_token());

        String authKeyFromApi = blockslistResponse.getAuth_token();

        if (!authKeyFromApi.equalsIgnoreCase(loginResponse.getAuth_token()))
        {

                logout(loginResponse.getData().getSecurity_person_id());

            return;
        }


        if (blockslistResponse.getData().size() > 0) {

            if (blocks_list.size() > 0) {
                blocks_list.clear();
            }
            if (blocks_names_list.size() > 0) {
                blocks_names_list.clear();
            }

            sp_block.setEnabled(true);
            blocks_list.addAll(blockslistResponse.getData());
            blocks_names_list.add("All");
            for (Block block : blocks_list) {

                if (!block.getBlock_department_name().equalsIgnoreCase("All"))
                {
                    blocks_names_list.add(block.getBlock_department_name());
                }

                Log.e("cbvdgcvdcdvd","size "+blocks_names_list.size());

            }
            block_Adapter = new ArrayAdapter<String>(ResidentDirectoryActivity.this, R.layout.spinrtextviewlyt_nounderline, blocks_names_list);
            block_Adapter.setDropDownViewResource(R.layout.spinner_dropdownview);
            sp_block.setAdapter(block_Adapter);

        } else {

            sp_block.setEnabled(false);
        }
        hideProgress();

    }

    @Override
    public void stopRefresh() {

        hideProgress();
        swipe_residentdirectory.setRefreshing(false);
    }

    @Override
    public void bindProperties(PropertiesResponse propertiesResponse) {

        Log.e("bgvgvfvff","token "+propertiesResponse.getAuth_token());

        String authKeyFromApi = propertiesResponse.getAuth_token();

        if (!authKeyFromApi.equalsIgnoreCase(loginResponse.getAuth_token()))
        {

                logout(loginResponse.getData().getSecurity_person_id());

            return;
        }


        if (propertiesResponse.getData().size() > 0) {

            if (property_model_list.size() > 0) {
                property_model_list.clear();
            }
            if (property_numbers_list.size() > 0) {
                property_numbers_list.clear();
            }

            sp_property.setEnabled(true);
            property_model_list.addAll(propertiesResponse.getData());
            property_numbers_list.add("All");
            for (Property property : property_model_list) {

                if (!property.getProperty_number().equalsIgnoreCase("All"))
                {
                    property_numbers_list.add(property.getProperty_number());
                }

            }
            property_Adapter = new ArrayAdapter<String>(ResidentDirectoryActivity.this, R.layout.spinrtextviewlyt_nounderline, property_numbers_list);
            property_Adapter.setDropDownViewResource(R.layout.spinner_dropdownview);
            sp_property.setAdapter(property_Adapter);

        } else {

            sp_property.setEnabled(false);
        }
        hideProgress();

    }



    private boolean receiversRegistered;
    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (receiversRegistered) {
            try {
                    unregisterReceiver(mFroregroundNotification);
                }catch (Exception e){}
        }
    }
    @Override
    protected void onRestart() {
        registerReceivers();
        super.onRestart();
    }
    @Override
    protected void onResume() {
        super.onResume();
        registerReceivers();
    }
    @Override
    protected void onStop() {
        super.onStop();
        if (receiversRegistered) {
            try {
                    unregisterReceiver(mFroregroundNotification);
                }catch (Exception e){}
            receiversRegistered = false;
        }
    }
    @Override
    protected void onPause() {
        super.onPause();
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                if (receiversRegistered) {
                    try {
                    unregisterReceiver(mFroregroundNotification);
                }catch (Exception e){}
                    receiversRegistered = false;
                }
            }}, 1000);
    }
    public void registerReceivers() {
        // Only register if not already registered
        if (!receiversRegistered) {
            registerReceiver(mFroregroundNotification, new IntentFilter(Constants.FOREGROUND_NOTIFICATION));
            receiversRegistered = true;
        }
    }


    public void cancelNotification(int notifyId) {
        if(notifyId!=-1) {
            NotificationManager nMgr = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
            if (nMgr != null) {
                nMgr.cancel(notifyId);
            }
        }
    }
    private BroadcastReceiver mFroregroundNotification = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            try {
                if (intent != null) {
                    String action = intent.getAction();
                    Bundle extras = intent.getExtras();
                    RemoteMessage remoteMessage = (RemoteMessage) extras.getParcelable("remoteMessage");
                    int notificationId =   extras.getInt("notificationId",-1);
                    if (action.equalsIgnoreCase(Constants.FOREGROUND_NOTIFICATION)) {

                        if (SharedPrefrenceData.getStringPreference(ResidentDirectoryActivity.this, "GOTNOTIFICATION") != null &&
                                SharedPrefrenceData.getStringPreference(ResidentDirectoryActivity.this, "GOTNOTIFICATION").equalsIgnoreCase("YES")) {

                            String notitype = remoteMessage.getData().get("type");
                            if (notitype.equalsIgnoreCase("unplanned_guest_authentication")
                                    || notitype.equalsIgnoreCase("planned_guest_authentication")) {
                                SharedPrefrenceData.setStringPreference(ResidentDirectoryActivity.this, "GOTNOTIFICATION", "NO","ResidentDirectoryActivity");
                                if (intent.getExtras().getString("action").equalsIgnoreCase("Accepted")) {
                                    seekAcceptedDialoge(true,remoteMessage, notificationId);
                                } else if (intent.getExtras().getString("action").equalsIgnoreCase("Rejected")) {
                                    seekRejectedDialoge(true,remoteMessage, notificationId);
                                }
                            } else if (notitype.equalsIgnoreCase("child_authentication")
                                    || notitype.equalsIgnoreCase("child_safety")) {
                                SharedPrefrenceData.setStringPreference(ResidentDirectoryActivity.this, "GOTNOTIFICATION", "NO","ResidentDirectoryActivity");
                                if (remoteMessage.getData().get("action").equalsIgnoreCase("Accepted")) {
                                    seekChildAcceptedDialoge(true,remoteMessage, notificationId);
                                } else if (remoteMessage.getData().get("action").equalsIgnoreCase("Rejected")) {
                                    seekChildRejectedDialoge(true,remoteMessage, notificationId);
                                }
                            } else if (notitype.equalsIgnoreCase("sos")) {
                                if (Build.VERSION.SDK_INT >= 23) {
                                    if (!Settings.canDrawOverlays(ResidentDirectoryActivity.this)) {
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
                                    } } else {
                                    Intent i = new Intent(getApplicationContext(), FloatingService.class);
                                    i.putExtra("remoteMessage", remoteMessage);
                                    i.putExtra("notificationId", notificationId);
                                    SharedPrefrenceData.setStringPreference(getApplicationContext(), "GOTNOTIFICATION", "NO", "Firemessage");
                                    startService(i);
                                }

                            } else if (notitype.equalsIgnoreCase("sos_response")) {
                                SharedPrefrenceData.setStringPreference(ResidentDirectoryActivity.this, "GOTNOTIFICATION", "NO","ResidentDirectoryActivity");
                            } else if (notitype.equalsIgnoreCase("material_out")) {
                                SharedPrefrenceData.setStringPreference(ResidentDirectoryActivity.this, "GOTNOTIFICATION", "NO","ResidentDirectoryActivity");
                                Intent intent11 = new Intent("material_out_refresh");
                                sendBroadcast(intent11);
                            }

                        }

                    }}
            } catch(Exception e){
                e.printStackTrace();
            }
        }
    };

    String reason,visitor_id,visitor_type,body, resident_name,child_name,guest_name, guest_mobile, property_number, block_name;
    TextView authorized_person;
    Button btn_accept, btn_reject;
    TextView name, tv3_checkmaildlg, mobile, address;
    ImageView rejected_img;
    private String imageUrl11;
    private FrameLayout framePhoto;
    private ImageView imgPhoto;
    private File imageFile;



    private void seekAcceptedDialoge(Boolean isDirect,RemoteMessage remoteMessage,int notificationId ) {

        Dialog dialog = Apputils.getInstance().displayDialog(ResidentDirectoryActivity.this, R.layout.seek_authorization_confirm_dialog);

        visitor_id = remoteMessage.getData().get("visitor_id");
        visitor_type = remoteMessage.getData().get("visitor_type");
        body = remoteMessage.getData().get("body");
        child_name = remoteMessage.getData().get("child_name");
        guest_name = remoteMessage.getData().get("guest_name");
        resident_name = remoteMessage.getData().get("resident_name");
        guest_mobile = remoteMessage.getData().get("guest_mobile");
        property_number = remoteMessage.getData().get("property_number");
        block_name = remoteMessage.getData().get("block_name");
        dialog.setCancelable(false);


        authorized_person = dialog.findViewById(R.id.tv1_action);

        tv3_checkmaildlg = dialog.findViewById(R.id.tv3_checkmaildlg);
        name = dialog.findViewById(R.id.tv2_name);
        mobile = dialog.findViewById(R.id.tv4_mobile);
        address = dialog.findViewById(R.id.tv_message);
        btn_accept = dialog.findViewById(R.id.btn_checkmaildlg);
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


        btn_accept.setText("Ok");

        btn_accept.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(notificationId!=-1)
                    cancelNotification(notificationId);
                dialog.dismiss();
            }
        });
        if (visitor_type != null)
            if(!Apputils.issecondarysecuritylocation(ResidentDirectoryActivity.this))
            if (visitor_type.equals("planned")) {
                CustomEditText et_vehicleno_guestvstr = dialog.findViewById(R.id.et_vehicleno_guestvstr);
                CustomEditText et_temp_guestvstr = dialog.findViewById(R.id.et_temp_guestvstr);
                CustomEditText et_visual_guestvstr = dialog.findViewById(R.id.et_visual_guestvstr);
                et_vehicleno_guestvstr.setFilters(new InputFilter[]{new InputFilter.AllCaps()});
                ConstraintLayout secondlayout = dialog.findViewById(R.id.secondlayout);
                ConstraintLayout firstlayout = dialog.findViewById(R.id.firstlayout);
                framePhoto = dialog.findViewById(R.id.frame_photo);
                imgPhoto = dialog.findViewById(R.id.img_photo);
                ImageView imgClose = dialog.findViewById(R.id.img_close);
                Button btn_FPdlg1 = dialog.findViewById(R.id.btn_checkmaildlg1);
                ConstraintLayout constUploadphoto = dialog.findViewById(R.id.const_uploadphoto);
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

                btn_accept.setText("PROCEED");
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
                            showToastMessage(ResidentDirectoryActivity.this, "Please enter valid vehicle number");
                        } else {

                            dialog.dismiss();
                            showProgress("Please wait....");
                            new ResidentDirectoryActivity.SubmitVisitorDetailsRequest(
                                    notificationId,visitor_id, vehicle_no,
                                    userPrefs.getLoginResponse().getData().getSecurity_person_id()
                                    ,temp
                                    ,visual).execute();

                        }
                    } else {
                        Toast.makeText(ResidentDirectoryActivity.this, "Please Upload Picture", Toast.LENGTH_SHORT).show();
                    }
                });


            }


    }
    private void seekChildAcceptedDialoge(Boolean isDirect,RemoteMessage remoteMessage,int notificationId ) {

        Dialog dialog = Apputils.getInstance().displayDialog(ResidentDirectoryActivity.this, R.layout.seek_authorization_confirm_dialog);

        visitor_id = remoteMessage.getData().get("visitor_id");
        visitor_type = remoteMessage.getData().get("visitor_type");
        body = remoteMessage.getData().get("body");
        child_name = remoteMessage.getData().get("child_name");
        guest_name = remoteMessage.getData().get("guest_name");
        resident_name = remoteMessage.getData().get("resident_name");
        guest_mobile = remoteMessage.getData().get("guest_mobile");
        property_number = remoteMessage.getData().get("property_number");
        block_name = remoteMessage.getData().get("block_name");
        dialog.setCancelable(false);


        authorized_person = dialog.findViewById(R.id.tv1_action);

        tv3_checkmaildlg = dialog.findViewById(R.id.tv3_checkmaildlg);
        name = dialog.findViewById(R.id.tv2_name);
        mobile = dialog.findViewById(R.id.tv4_mobile);
        address = dialog.findViewById(R.id.tv_message);
        btn_accept = dialog.findViewById(R.id.btn_checkmaildlg);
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
                if(notificationId!=-1)
                    cancelNotification(notificationId);
                dialog.dismiss();
            }
        });

    }
    private void seekRejectedDialoge(Boolean isDirect1,RemoteMessage remoteMessage,int noti) {
        Dialog dialog = Apputils.getInstance().displayDialog(ResidentDirectoryActivity.this, R.layout.seek_authorization_confirm_dialog);

        body = remoteMessage.getData().get("body");
        reason = remoteMessage.getData().get("reason");
        guest_name = remoteMessage.getData().get("guest_name");
        block_name = remoteMessage.getData().get("block_name");
        property_number = remoteMessage.getData().get("property_number");
        resident_name = remoteMessage.getData().get("resident_name");
        child_name = remoteMessage.getData().get("child_name");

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

                if(noti!=-1)
                    cancelNotification(noti);
                dialog.dismiss();
            }
        });


    }
    private void seekChildRejectedDialoge(Boolean isDirect1,RemoteMessage remoteMessage,int noti) {
        Dialog dialog = Apputils.getInstance().displayDialog(ResidentDirectoryActivity.this, R.layout.seek_authorization_confirm_dialog);

        body = remoteMessage.getData().get("body");
        reason = remoteMessage.getData().get("reason");
        guest_name = remoteMessage.getData().get("guest_name");
        block_name = remoteMessage.getData().get("block_name");
        property_number = remoteMessage.getData().get("property_number");
        resident_name = remoteMessage.getData().get("resident_name");
        child_name = remoteMessage.getData().get("child_name");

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
                if(noti!=-1)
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
    public class SubmitVisitorDetailsRequest extends AsyncTask<String, String, String> {
        String visitor_id, vehicle_no, security_person_id,visual_appearance,temperature;
        int noti;
        public SubmitVisitorDetailsRequest(int noti,String visitor_id, String vehicle_no, String security_person_id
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
                if (vehicle_no!=null && !vehicle_no.equals("null") && !vehicle_no.equals(""))
                    reqEntity.addPart("vehicle_number", new StringBody(vehicle_no, ContentType.TEXT_PLAIN));
                reqEntity.addPart("security_person_id", new StringBody(security_person_id, ContentType.TEXT_PLAIN));
                if (temperature!=null && !temperature.equals("null"))
                    reqEntity.addPart("temperature", new StringBody(temperature, ContentType.TEXT_PLAIN));
                if (visual_appearance!=null && !visual_appearance.equals("null"))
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
            hideProgress();

            try{
                if(!result.equals("")) {
                    JSONObject jsonObject = new JSONObject(result);
                    if (!jsonObject.getString("auth_token").equals( loginResponse.getAuth_token())) {
                          logout(loginResponse.getData().getSecurity_person_id());


                    } else {
                        if(jsonObject.getInt("status") == 200) {
                            show_gateselectn_succeed();
                            if(noti!=-1)
                                cancelNotification(noti);
                        }
                        else
                            show_gateselectn_succeed(jsonObject.getString("message"));
                    }
                }else{
                    invalidPasscode("Something went wrong. Please try again.");
                }
            }catch (Exception e){
                invalidPasscode("Something went wrong. Please try again.");
                e.printStackTrace();
            }

            super.onPostExecute(result);
        }
    }

    private void show_gateselectn_succeed() {
        Dialog dialog = Apputils.getInstance().displayDialog(ResidentDirectoryActivity.this, R.layout.checkemail_dialog);
        TextView textView = dialog.findViewById(R.id.tv2_checkmaildlg);
//        textView.setText(message);
        textView.setVisibility(View.GONE);
        Button btn_FPdlg = dialog.findViewById(R.id.btn_checkmaildlg);
        btn_FPdlg.setOnClickListener(view -> {
            dialog.dismiss();
        });
    }
    private void show_gateselectn_succeed(String message) {
        Dialog dialog = Apputils.getInstance().displayDialog(ResidentDirectoryActivity.this, R.layout.checkemail_dialog);
        TextView textView = dialog.findViewById(R.id.tv2_checkmaildlg);
        textView.setText(message);
        Button btn_FPdlg = dialog.findViewById(R.id.btn_checkmaildlg);
        btn_FPdlg.setOnClickListener(view -> {
            dialog.dismiss();
        });
    }

    private void invalidPasscode(String message) {

        Dialog dialog = Apputils.getInstance().displayDialog(ResidentDirectoryActivity.this, R.layout.passcode_invaliddialog);
        Button btn_invalidpscoddlg = dialog.findViewById(R.id.btn1_invalidpscoddlg);
        TextView tv1_invalidpscoddlg = dialog.findViewById(R.id.tv1_invalidpscoddlg);
        tv1_invalidpscoddlg.setText(message);
        btn_invalidpscoddlg.setOnClickListener(view -> {
            dialog.dismiss();

        });
    }
    private void checkpermission() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (ContextCompat.checkSelfPermission(ResidentDirectoryActivity.this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {

                requestPermissions(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, PERMISSIONS_REQ_WRITE__STORAGE);
            } else {

                opengallery();
            }
        }
    }

    private void checkCamerapermission() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (ContextCompat.checkSelfPermission(ResidentDirectoryActivity.this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED
                    || ContextCompat.checkSelfPermission(ResidentDirectoryActivity.this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED
                    || ContextCompat.checkSelfPermission(ResidentDirectoryActivity.this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {

                requestPermissions(new String[]{Manifest.permission.CAMERA, Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.READ_EXTERNAL_STORAGE}, PERMISSIONS_REQ_CAMERA);

            } else {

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
                photoURI = FileProvider.getUriForFile(ResidentDirectoryActivity.this, "com.redrhino.rrgatekeeper.fileprovider", photoFile);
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

    private static Bitmap rotateImage(Bitmap img, int degree) {
        Matrix matrix = new Matrix();
        matrix.postRotate(degree);
        Bitmap rotatedImg = Bitmap.createBitmap(img, 0, 0, img.getWidth(), img.getHeight(), matrix, true);
        img.recycle();
        return rotatedImg;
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
                    bitmapToFile(bitmap,imageFileName);

                    FileOutputStream out;
                    File file_file = createImageFile();
                    Bitmap cmprsbitmap = Bitmap.createScaledBitmap(bitmap, 200, 200, true);
//                    cmprsbitmap = rotateImageIfRequired(cmprsbitmap,  file_file );

                    try {
                        out = new FileOutputStream(file_file);
                        cmprsbitmap.compress(Bitmap.CompressFormat.JPEG, 100, out);
                        out.close();




                        RoundedBitmapDrawable dr = RoundedBitmapDrawableFactory.create(getResources(), cmprsbitmap);
                        dr.setCircular(false);
                        dr.setCornerRadius(5.0f);

                        framePhoto.setVisibility(View.VISIBLE);
//                        imgPhoto.setImageDrawable(dr);
                        Glide.with(ResidentDirectoryActivity.this).load(cmprsbitmap).placeholder(android.R.color.transparent)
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
                    bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), Uri.fromFile(file));
                    if (bitmap != null) {

                        FileOutputStream out;
                        Bitmap cmprsbitmap = Bitmap.createScaledBitmap(bitmap, 200, 200, true);
//                        cmprsbitmap = rotateImageIfRequired(cmprsbitmap,  file );
                        try {
                            out = new FileOutputStream(file);
                            cmprsbitmap.compress(Bitmap.CompressFormat.JPEG, 100, out);
                            out.close();



                            RoundedBitmapDrawable dr = RoundedBitmapDrawableFactory.create(getResources(), cmprsbitmap);
                            dr.setCircular(false);
                            dr.setCornerRadius(5.0f);
                            framePhoto.setVisibility(View.VISIBLE);
//                            imgPhoto.setImageDrawable(dr);
                            Glide.with(ResidentDirectoryActivity.this).load(cmprsbitmap).placeholder(android.R.color.transparent)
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

        super.onActivityResult(requestCode,resultCode,data);
    }

}
