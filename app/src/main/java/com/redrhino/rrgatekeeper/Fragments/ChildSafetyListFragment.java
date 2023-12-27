package com.redrhino.rrgatekeeper.Fragments;

import android.Manifest;
import android.app.Dialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Matrix;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.ShapeDrawable;
import android.graphics.drawable.shapes.RectShape;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.firebase.messaging.RemoteMessage;
import com.redrhino.rrgatekeeper.Activities.HomepageActivity;
import com.redrhino.rrgatekeeper.Adapters.AdapterChildSateyList;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.ModelChildSateyList;
import com.redrhino.rrgatekeeper.R;
import com.redrhino.rrgatekeeper.Utils.Apputils;
import com.redrhino.rrgatekeeper.Utils.CustomEditText;
import com.redrhino.rrgatekeeper.WebUtils.ApiService;
import com.redrhino.rrgatekeeper.WebUtils.Apiclient;
import com.redrhino.rrgatekeeper.WebUtils.UserDetails;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.core.graphics.drawable.RoundedBitmapDrawable;
import androidx.core.graphics.drawable.RoundedBitmapDrawableFactory;
import androidx.fragment.app.Fragment;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import butterknife.BindView;
import butterknife.ButterKnife;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import static android.app.Activity.RESULT_OK;

public class ChildSafetyListFragment extends Fragment {
    private HomepageActivity homePageActivity;
    private Context mContext;

    @BindView(R.id.rvPackageList)
    RecyclerView rvPackageList;

    @BindView(R.id.img_filter)
    ImageView imgFilter;

    private AdapterChildSateyList adapter;
    private List<ModelChildSateyList.Datum> childSateyList;

    @BindView(R.id.rel_main)
    RelativeLayout relMain;

    @BindView(R.id.et_search)
    CustomEditText etSearch;

    @BindView(R.id.tv_nodata)
    TextView tv_nodata;

    @BindView(R.id.swipe_layout)
    SwipeRefreshLayout swipeRefreshLayout;

    private BottomSheetDialog bottomSheetDialog1;
    private TextView tvDeclined , tvPending, tvAuthorized;
    LinearLayout view111;
    ImageView imgClose;
    @BindView(R.id.img_back)
    ImageView img_back;

    @BindView(R.id.img_add)
    ImageView img_add;

    @BindView(R.id.tv_title)
    TextView tv_title;
    private Button btn_cancel;
    UserDetails userDetails;

    @Override
    public void onDestroyView()
    {
        super.onDestroyView();
        if(broadcastReceiver!=null)
        LocalBroadcastManager.getInstance(getActivity()).unregisterReceiver(broadcastReceiver);
    }
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        mContext=getActivity();
        if (getActivity() != null) {
            homePageActivity = (HomepageActivity) getActivity();
        }


        homePageActivity.registerReceiver(broadcastReceiver, new IntentFilter("refresh_child_list"));

        return inflater.inflate(R.layout.fragment_childsafetylist, container, false);


    }
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        ButterKnife.bind(this, view);
        Init();
userDetails = new UserDetails(getContext());
        if (userDetails.getBrand().equalsIgnoreCase("exit_gate")||userDetails.getBrand().equalsIgnoreCase("dual")) {
            img_add.setVisibility(View.VISIBLE);

        } else {
            img_add.setVisibility(View.INVISIBLE);

        }

        bottomSheetDialog = new BottomSheetDialog(homePageActivity);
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
        Bundle bundle = this.getArguments();
        if (bundle != null) {
            String from = bundle.getString("from", "no");
            if (from.equals("noti_click")) {
                System.out.println("fvvkjdfvjj....im in");


                RemoteMessage remoteMessage = (RemoteMessage) bundle.getParcelable("remoteMessage");
                if (remoteMessage != null) {
                    if (remoteMessage.getData().get("action") != null) {

                        if (remoteMessage.getData().get("action").equalsIgnoreCase("Accepted")) {
                            seekAcceptedDialoge(true,remoteMessage);
                        } else if (remoteMessage.getData().get("action").equalsIgnoreCase("Rejected")) {
                            seekRejectedDialoge(true,remoteMessage);

                        }
                    }
                }
            }
        }
    }


    //    =============================
    TextView authorized_person;
    Button btn_accept, btn_reject;
    String reason;
    TextView name, tv3_checkmaildlg,mobile, address;
    ImageView rejected_img;
    //    =========================
    String visitor_id,visitor_type,body, resident_name,child_name,guest_name, guest_mobile, property_number, block_name;

    BottomSheetDialog bottomSheetDialog;
    String select_imgpath = "";
    File tempPhoto;
    private Uri photoURI;
    Bitmap bitmap;
    private String imageUrl11;
    private FrameLayout framePhoto;
    private ImageView imgPhoto;
    private File imageFile;

    public static final int PERMISSIONS_REQ_WRITE__STORAGE = 445;
    public static final int REQ_GALLERY = 446;

    public static final int PERMISSIONS_REQ_CAMERA = 447;
    public static final int REQ_CAMERA = 448;


    private void seekAcceptedDialoge(Boolean isDirect,RemoteMessage remoteMessage) {

        Dialog dialog = Apputils.getInstance().displayDialog(homePageActivity, R.layout.seek_authorization_confirm_dialog);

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

        btn_cancel = dialog.findViewById(R.id.btn_cancel);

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
                getChildSateyList(false);
                dialog.dismiss();
            }
        });

    }
    private void seekRejectedDialoge(Boolean isDirect1,RemoteMessage remoteMessage) {
        Dialog dialog = Apputils.getInstance().displayDialog(homePageActivity, R.layout.seek_authorization_confirm_dialog);

        body = remoteMessage.getData().get("body");
        reason = remoteMessage.getData().get("reason");
        guest_name = remoteMessage.getData().get("guest_name");
        block_name = remoteMessage.getData().get("block_name");
        property_number = remoteMessage.getData().get("property_number");
        resident_name = remoteMessage.getData().get("resident_name");
        child_name = remoteMessage.getData().get("child_name");

        authorized_person = dialog.findViewById(R.id.tv1_action);
//        authorized_person.setText(body);
        tv3_checkmaildlg = dialog.findViewById(R.id.tv3_checkmaildlg);
        name = dialog.findViewById(R.id.tv2_name);
        mobile = dialog.findViewById(R.id.tv4_mobile);
        address = dialog.findViewById(R.id.tv_message);
        rejected_img = dialog.findViewById(R.id.iv_checkmaildlg);

        btn_reject = dialog.findViewById(R.id.btn_checkmaildlg);
        btn_cancel = dialog.findViewById(R.id.btn_cancel);

        btn_cancel.setVisibility(View.GONE);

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

                    getChildSateyList(false);
                    dialog.dismiss();
                }
            });
            address.setVisibility(View.GONE);





    }
    BroadcastReceiver broadcastReceiver = new BroadcastReceiver() {

        @Override
        public void onReceive(Context arg0, Intent intent) {
            String action = intent.getAction();
            if (action.equals("refresh_child_list")) {
                getChildSateyList(false);
            }
        }
    };
    private void Init() {

        bottomSheetDialog1 = new BottomSheetDialog(homePageActivity);
        bottomSheetDialog1.setContentView(R.layout.fragment_filter);
        imgClose = bottomSheetDialog1.findViewById(R.id.img_close);
        tvPending = bottomSheetDialog1.findViewById(R.id.filter1);
        tvDeclined = bottomSheetDialog1.findViewById(R.id.filter2);
        tvAuthorized = bottomSheetDialog1.findViewById(R.id.filter3);
        view111 = bottomSheetDialog1.findViewById(R.id.view111);
        view111.setVisibility(View.VISIBLE);
        tvAuthorized.setVisibility(View.VISIBLE);
        tvPending.setText("Pending");
        tvDeclined.setText("Declined");
        tvAuthorized.setText("Authorized");


        imgClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                tvPending.setTextColor(getResources().getColor(R.color.black));
                tvDeclined.setTextColor(getResources().getColor(R.color.black));
                tvAuthorized.setTextColor(getResources().getColor(R.color.black));
                bottomSheetDialog1.dismiss();

                if (childSateyList != null)
                    adapter.getFilter().filter("");
            }
        });

        tvPending.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                tvPending.setTextColor(getResources().getColor(R.color.red));
                tvDeclined.setTextColor(getResources().getColor(R.color.black));
                tvAuthorized.setTextColor(getResources().getColor(R.color.black));

                if (childSateyList != null)
                    adapter.getFilter().filter("Pending");
                bottomSheetDialog1.dismiss();

            }
        });

        tvDeclined.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                tvPending.setTextColor(getResources().getColor(R.color.black));
                tvDeclined.setTextColor(getResources().getColor(R.color.red));
                tvAuthorized.setTextColor(getResources().getColor(R.color.black));

                if (childSateyList != null)
                    adapter.getFilter().filter("Declined");
                bottomSheetDialog1.dismiss();

            }
        });

        tvAuthorized.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                tvPending.setTextColor(getResources().getColor(R.color.black));
                tvDeclined.setTextColor(getResources().getColor(R.color.black));
                tvAuthorized.setTextColor(getResources().getColor(R.color.red));


                if (childSateyList != null)
                    adapter.getFilter().filter("Authorized");
                bottomSheetDialog1.dismiss();

            }
        });

        imgFilter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                bottomSheetDialog1.show();

            }
        });





        LinearLayoutManager linearLayoutManager=new LinearLayoutManager(mContext);
        rvPackageList.setLayoutManager(new LinearLayoutManager(mContext));

        DividerItemDecoration dividerItemDecoration = new DividerItemDecoration(rvPackageList.getContext(), DividerItemDecoration.VERTICAL);
        ShapeDrawable shapeDrawableForDivider = new ShapeDrawable(new RectShape());
        int dividerThickness = 30;
        shapeDrawableForDivider.setIntrinsicHeight(dividerThickness);
        shapeDrawableForDivider.setAlpha(0);
        dividerItemDecoration.setDrawable(shapeDrawableForDivider);
        rvPackageList.addItemDecoration(dividerItemDecoration);

        tv_title.setText(getResources().getText(R.string.childsafety));
        img_add.setImageResource(R.drawable.ic_group);

        img_add.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Apputils.setPref(getResources().getString(R.string.pref_childlist),"1",homePageActivity);
                homePageActivity.showDialogueFragment(ChildSafetyListFragment.this,new ChildSafteyRequestFragment(),null);
            }
        });


        if (Apputils.isexit(getActivity()) || Apputils.isdual(getActivity()))
        {
            img_add.setVisibility(View.VISIBLE);
        }
        else
        {
            img_add.setVisibility(View.GONE);
        }

//        if(Apputils.issecondarysecuritylocation(getActivity())||Apputils.isexit(getActivity())){
//            img_add.setVisibility(View.GONE);
//        }else{
//            img_add.setVisibility(View.VISIBLE);
//        }

        img_back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                homePageActivity.removeFragment();
            }
        });
//        homePageActivity.imgAdd.setVisibility(View.GONE);
//        homePageActivity.imgGroup.setVisibility(View.VISIBLE);
//        homePageActivity.imgEntryProfile.setVisibility(View.GONE);
//        homePageActivity.cardImgEntry.setVisibility(View.GONE);
/*
        homePageActivity.imgGroup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Apputils.setPref(getResources().getString(R.string.pref_childlist),"1",homePageActivity);
               homePageActivity.showDialogueFragment(ChildSafetyListFragment.this,new ChildSafteyRequestFragment(),null);
            }
        });*/

      /*  homePageActivity.imgSlider.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {*//*
                startActivity(new Intent(mContext,HomepageActivity.class));
                homePageActivity.finish();*//*
                homePageActivity.removeFragment();
            }
        });

        homePageActivity.tvTitle.setText(getResources().getText(R.string.childsafety));*/

        //Load animation
        final Animation slide_down = AnimationUtils.loadAnimation(mContext,
                R.anim.slide_down);

        final Animation slide_up = AnimationUtils.loadAnimation(mContext,
                R.anim.slide_up);






        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {

                getChildSateyList(false);
            }
        });

        getChildSateyList(true);

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if(childSateyList!=null)
                adapter.getFilter().filter(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });
    }
    public void getChildSateyList(boolean showProgress) {
        if(showProgress) {
            homePageActivity.showProgress(getResources().getString(R.string.loading));
        }else{
            swipeRefreshLayout.setRefreshing(true);
        }

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(Apiclient.BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        ApiService service = retrofit.create(ApiService.class);
        final Call<ModelChildSateyList> call;
        call = service.getChildSafeteyList(homePageActivity.loginResponse.getData().getSite_id(),homePageActivity.loginResponse.getData().getSecurity_person_id());
        call.enqueue(new Callback<ModelChildSateyList>() {
            @Override
            public void onResponse(Call<ModelChildSateyList> call, Response<ModelChildSateyList> response) {
                homePageActivity.hideProgress();
                System.out.println("dn jjdfjvnkd...."+response.body().toString());
                ModelChildSateyList modelChildSateyList = response.body();
                if(modelChildSateyList!=null) {
                if(!modelChildSateyList.getAuth_token().equals(homePageActivity.loginResponse.getAuth_token())){


                        homePageActivity.homePageInteractor.logout1(homePageActivity.loginResponse.getData().getSecurity_person_id());

                }
                swipeRefreshLayout.setRefreshing(false);
                if(modelChildSateyList.getStatus()==200) {
                    childSateyList = modelChildSateyList.getData();

                    if(childSateyList.size()>0) {

                        for(int i=0;i<childSateyList.size();i++){
                            ModelChildSateyList.Datum datum=childSateyList.get(i);

                            String childDetail="";
                            if(datum.getChildName().trim().length()>0){
                                childDetail=childDetail+datum.getChildName();
                            }

                            if(datum.getProperty_number().trim().length()>0){
                                childDetail=childDetail+", "+datum.getProperty_number();
                            }

                            if(datum.getBlock_department_name().trim().length()>0){
                                childDetail=childDetail+", "+datum.getBlock_department_name();
                            }

                            datum.setChildDetail(childDetail);
                            childSateyList.set(i,datum);
                        }
                        Collections.reverse(childSateyList);
                        adapter = new AdapterChildSateyList(ChildSafetyListFragment.this,tv_nodata, rvPackageList, mContext, childSateyList, homePageActivity);
                        rvPackageList.setAdapter(adapter);

                        tv_nodata.setVisibility(View.GONE);
                        rvPackageList.setVisibility(View.VISIBLE);
                    }
                    else {
                        tv_nodata.setVisibility(View.VISIBLE);
                        rvPackageList.setVisibility(View.GONE);
                    }
                }else{
                    Toast.makeText(homePageActivity, modelChildSateyList.getMessage(), Toast.LENGTH_SHORT).show();
                    tv_nodata.setVisibility(View.VISIBLE);
                    rvPackageList.setVisibility(View.GONE);

                }
                }
                else {
                    tv_nodata.setVisibility(View.VISIBLE);
                    rvPackageList.setVisibility(View.GONE);
                    Toast.makeText(homePageActivity, "Something went wrong. Please try again.", Toast.LENGTH_SHORT).show();

                }
            }

            @Override
            public void onFailure(Call<ModelChildSateyList> call, Throwable t) {
                homePageActivity.hideProgress();
                tv_nodata.setVisibility(View.VISIBLE);
                rvPackageList.setVisibility(View.GONE);
                Toast.makeText(homePageActivity, "Something went wrong. Please try again.", Toast.LENGTH_SHORT).show();

            }
        });
    }

    @Override
    public void onPause() {
        super.onPause();
    }



    private void checkpermission() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (ContextCompat.checkSelfPermission(homePageActivity, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {

                requestPermissions(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, PERMISSIONS_REQ_WRITE__STORAGE);
            } else {

                opengallery();
            }
        }
    }

    private void checkCamerapermission() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (ContextCompat.checkSelfPermission(homePageActivity, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED
                    || ContextCompat.checkSelfPermission(homePageActivity, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED
                    || ContextCompat.checkSelfPermission(homePageActivity, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {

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
        if (takePictureIntent.resolveActivity(homePageActivity.getPackageManager()) != null) {
            File photoFile = null; // Create the File where the photo should go
            try {
                photoFile = createImageFile();
                tempPhoto = photoFile;
            } catch (IOException ex) {
                // Error occurred while creating the File
            }
            // Continue only if the File was successfully created
            if (photoFile != null) {
                photoURI = FileProvider.getUriForFile(homePageActivity, "com.redrhino.rrgatekeeper.fileprovider", photoFile);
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
        File storageDir = homePageActivity.getExternalFilesDir(Environment.DIRECTORY_PICTURES);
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
        File filesDir = homePageActivity.getFilesDir();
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
                    bitmap = MediaStore.Images.Media.getBitmap(homePageActivity.getContentResolver(), imageuri);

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
                        Glide.with(ChildSafetyListFragment.this).load(cmprsbitmap).placeholder(android.R.color.transparent)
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
                    bitmap = MediaStore.Images.Media.getBitmap(homePageActivity.getContentResolver(), Uri.fromFile(file));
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
                            Glide.with(ChildSafetyListFragment.this).load(cmprsbitmap).placeholder(android.R.color.transparent)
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
                        homePageActivity.getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                    }

                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }else  if (requestCode == 123) {
            if(data.getExtras()!=null){
                String ss = data.getStringExtra("item");
                if (ss != null && ss.equalsIgnoreCase("added")) {
                    getChildSateyList(false);
                }
            }
        }

        super.onActivityResult(requestCode,resultCode,data);
    }

}
