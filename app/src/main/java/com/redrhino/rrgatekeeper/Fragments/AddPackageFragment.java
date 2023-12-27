package com.redrhino.rrgatekeeper.Fragments;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Dialog;
import android.app.ProgressDialog;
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
import android.os.Environment;
import android.provider.MediaStore;
import android.text.Editable;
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
import com.redrhino.rrgatekeeper.Activities.HomepageActivity;
import com.redrhino.rrgatekeeper.ModelClasses.Requests.PackageRequest;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.ModelResidentList;
import com.redrhino.rrgatekeeper.R;
import com.redrhino.rrgatekeeper.Utils.CustomEditText;
import com.redrhino.rrgatekeeper.WebUtils.ApiService;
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

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.core.graphics.drawable.RoundedBitmapDrawable;
import androidx.core.graphics.drawable.RoundedBitmapDrawableFactory;
import androidx.fragment.app.Fragment;
import butterknife.BindView;
import butterknife.ButterKnife;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import static android.app.Activity.RESULT_OK;

public class AddPackageFragment extends Fragment {
    private HomepageActivity homePageActivity;
    private Context mContext;
    BottomSheetDialog bottomSheetDialog;

    @BindView(R.id.spinner_resident)
    CustomEditText spinnerResident;

    @BindView(R.id.img_minus)
    TextView imgMinus;

    @BindView(R.id.img_plus)
    TextView imgPlus;

    @BindView(R.id.img_photo)
    ImageView imgPhoto;


    @BindView(R.id.img_close)
    ImageView imgClose;

    @BindView(R.id.frame_photo)
    FrameLayout framePhoto;

    @BindView(R.id.const_uploadphoto)
    ConstraintLayout constUploadphoto;

    @BindView(R.id.edt_currierName)
    CustomEditText edtCurrierName;

    @BindView(R.id.edtdescription)
    CustomEditText edtdescription;

    @BindView(R.id.constraint_submit)
    ConstraintLayout constraint_submit;

    @BindView(R.id.tv_numbers)
    TextView tvNumOfItems;

    @BindView(R.id.et_packagename)
    CustomEditText et_packagename;

    private ArrayAdapter arrayAdapter;
    private List<ModelResidentList.Datum> residentList;
    private List<ModelResidentList.Datum> residentcodeList = new ArrayList<>();
    List<String> resList;
    ProgressDialog progressDialog;
    int selectedposition = -1;


    String select_imgpath = "";
    File tempPhoto;
    private Uri photoURI;
    Bitmap bitmap;

    public static final int PERMISSIONS_REQ_WRITE__STORAGE = 445;
    public static final int REQ_GALLERY = 446;

    public static final int PERMISSIONS_REQ_CAMERA = 447;
    public static final int REQ_CAMERA = 448;

    @BindView(R.id.img_back)
    ImageView img_back;

    @BindView(R.id.img_add)
    ImageView img_add;

    @BindView(R.id.tv_title)
    TextView tv_title;
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_addpackage, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        ButterKnife.bind(this, view);
        Init();
    }

    private void Init() {





        mContext = getActivity();

        if (getActivity() != null) {
            homePageActivity = (HomepageActivity) getActivity();
        }

            spinnerResident.setHint("Choose "+homePageActivity.loginResponse.getData().getUser_field()+" *");

        bottomSheetDialog = new BottomSheetDialog(homePageActivity);
        bottomSheetDialog.setContentView(R.layout.bottomsheetlyt);
        TextView tv_cam = bottomSheetDialog.findViewById(R.id.textView1);
        TextView tv_gallry = bottomSheetDialog.findViewById(R.id.textView2);
        tv_title.setText(getResources().getText(R.string.addpackage));
        img_add.setVisibility(View.GONE);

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



        imgClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                framePhoto.setVisibility(View.GONE);
                imgPhoto.setImageBitmap(null);
            }
        });

        tvNumOfItems.setText("1");
//        homePageActivity.tvTitle.setText(getResources().getText(R.string.addpackage));

        imgMinus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int items = Integer.parseInt(tvNumOfItems.getText().toString().trim());

                if(items!=1) {
                    items--;
                    tvNumOfItems.setText("" + (items));
                }
            }
        });

        imgPlus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int items = Integer.parseInt(tvNumOfItems.getText().toString().trim());
                items++;
                tvNumOfItems.setText("" + (items));
            }
        });

//        homePageActivity.imgAdd.setVisibility(View.GONE);
//        homePageActivity.cardImgEntry.setVisibility(View.GONE);

        constUploadphoto.setOnClickListener(new View.OnClickListener() {
            @Override
                public void onClick(View v) {
                bottomSheetDialog.show();
            }
        });

        img_back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                homePageActivity.RedirectToFragment(new PackageListFragment(),null);
            }
        });

        constraint_submit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
//                if(selectedposition==-1){
//                    Toast.makeText(mContext, "Please select"+homePageActivity.loginResponse.getData().getUser_field()+" name",Toast.LENGTH_SHORT).show();
//                    return;
//                }
             /*   if(et_packagename.getText().toString().trim().length()==0){
                    et_packagename.setError(getString(R.string.error_packagename));
                    et_packagename.requestFocus();
                    return;
                }*/

                if(edtCurrierName.getText().toString().trim().length()==0){
                    edtCurrierName.setError(getString(R.string.error_curriername));
                    edtCurrierName.requestFocus();
                    return;
                }

                if(edtdescription.getText().toString().trim().length()==0){
                    edtdescription.setError(getString(R.string.error_description_package));
                    edtdescription.requestFocus();
                    return;
                }

                addPackage();

            }
        });

        getResidentList();
    }

    private void getResidentList() {
        homePageActivity.showProgress(getResources().getString(R.string.loading));
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(Apiclient.BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        ApiService service = retrofit.create(ApiService.class);
        final Call<ModelResidentList> call;
        call = service.getResidentList(homePageActivity.loginResponse.getData().getSite_id(),"",homePageActivity.loginResponse.getData().getSecurity_person_id());
        call.enqueue(new Callback<ModelResidentList>() {
            @Override
            public void onResponse(Call<ModelResidentList> call, Response<ModelResidentList> response) {
                homePageActivity.hideProgress();
                if(!response.body().getAuth_token().equals(homePageActivity.loginResponse.getAuth_token())){

                        homePageActivity.homePageInteractor.logout1(homePageActivity.loginResponse.getData().getSecurity_person_id());

                }
                resList = new ArrayList<>();
                residentList=response.body().getData();

                for(int i=0;i<residentList.size();i++){

                        if (!residentList.get(i).getIs_minor().equalsIgnoreCase("Yes")) {

                            residentcodeList.add(residentList.get(i) );
                            String block_name=residentList.get(i).getBlockDepartmentName();


                                if (block_name != null && !block_name.equals("null") && !block_name.equals("")) {
                                    resList.add(String.format("%s (%s, %s)", residentList.get(i).getResidentName()
                                            , residentList.get(i).getPropertyNumber(), block_name));
                                } else {
                                    resList.add(String.format("%s (%s)", residentList.get(i).getResidentName()
                                            , residentList.get(i).getPropertyNumber()));
                                }


                        }
                }

                spinnerResident.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Dialog dialog = new Dialog(mContext);
                        LayoutInflater inflater = LayoutInflater.from(mContext);
                        View view1 = inflater.inflate(R.layout.searchable_spinner, null);
                        ListView listView = view1.findViewById(R.id.listView);
                        CustomEditText searchView = view1.findViewById(R.id.spinner_search_bar);
                        TextView tv_nodata = view1.findViewById(R.id.tv_nodata);

                        if(resList.size()>0) {

                            searchView.setVisibility(View.VISIBLE);
                            listView.setVisibility(View.VISIBLE);
                            tv_nodata.setVisibility(View.GONE);
                            final ArrayAdapter<String> stringArrayAdapter = new ArrayAdapter<String>(mContext,
                                    R.layout.spinner_item_dropdown, resList);
                            listView.setAdapter(stringArrayAdapter);
                            listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                                @Override
                                public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {

                                    homePageActivity.hideKeypad(homePageActivity);
                                    selectedposition = resList.indexOf(stringArrayAdapter.getItem(i));
                                    spinnerResident.setText(resList.get(selectedposition));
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

            @Override
            public void onFailure(Call<ModelResidentList> call, Throwable t) {
                homePageActivity.hideProgress();
            }
        });
    }


    public void showProgress(String message) {
        progressDialog = new ProgressDialog(mContext, R.style.DatePickerDialogTheme);
        progressDialog.setMessage(message);
        progressDialog.setProgressStyle(ProgressDialog.STYLE_SPINNER);
        progressDialog.setCancelable(false);
        progressDialog.setCanceledOnTouchOutside(false);
        progressDialog.show();
    }

    public void hideProgress() {

        progressDialog.dismiss();
    }

    public class SubmitaddPackageRequest extends AsyncTask<String, String, String> {
        PackageRequest packageRequest;
        public SubmitaddPackageRequest(PackageRequest packageRequest) {
            this.packageRequest = packageRequest;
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
            HttpPost postRequest = new HttpPost(Apiclient.BASE_URL + "add_package");


            MultipartEntityBuilder reqEntity = MultipartEntityBuilder.create();
            reqEntity.setMode(HttpMultipartMode.BROWSER_COMPATIBLE);

            try {


                if (select_imgpath!=null && !select_imgpath.equals("") ) {
                    File file = new File(select_imgpath);

                    FileBody fileBody = new FileBody(file); //image should be a String

                    reqEntity.addPart("picture", fileBody);
                }
                reqEntity.addPart("company_name", new StringBody(packageRequest.getCompany_name(), ContentType.TEXT_PLAIN));
                reqEntity.addPart("no_of_items", new StringBody(packageRequest.getNo_of_items(), ContentType.TEXT_PLAIN));
                reqEntity.addPart("resident_id", new StringBody(packageRequest.getResident_id(), ContentType.TEXT_PLAIN));
                reqEntity.addPart("security_person_id", new StringBody(packageRequest.getSecurity_person_id(), ContentType.TEXT_PLAIN));
                reqEntity.addPart("type_of_item", new StringBody(packageRequest.getType_of_item(), ContentType.TEXT_PLAIN));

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
                Log.e("Add Package", e.getMessage());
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
                    if (!jsonObject.getString("auth_token").equals( homePageActivity.loginResponse.getAuth_token())) {

                            homePageActivity.homePageInteractor.logout1(homePageActivity.loginResponse.getData().getSecurity_person_id());
                    } else {
                        Toast.makeText(mContext, jsonObject.optString("message"), Toast.LENGTH_SHORT).show();
                        if (jsonObject.optInt("status") == 200) {
                            homePageActivity.RedirectToFragment(new PackageListFragment(), null);
                        }
                    }
                }
            }catch (Exception e){
                Log.e("Add Package11", e.getMessage());
            }

            super.onPostExecute(result);
        }
    }

    private void addPackage() {


        PackageRequest packageRequest = new PackageRequest();
        packageRequest.setCompany_name(edtCurrierName.getText().toString().trim());
        packageRequest.setNo_of_items(tvNumOfItems.getText().toString().trim());
        packageRequest.setResident_id(residentcodeList.get(selectedposition).getResidentId());
        packageRequest.setSecurity_person_id(homePageActivity.loginResponse.getData().getSecurity_person_id());
        packageRequest.setType_of_item(edtdescription.getText().toString().trim());
        packageRequest.setDelivered_to("");

        showProgress(getResources().getString(R.string.loading));

        new SubmitaddPackageRequest(packageRequest).execute();

/*
 Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(Apiclient.BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        ApiService service = retrofit.create(ApiService.class);
        final Call<ResponseBody> call;
        call = service.addPackage(packageRequest);
        call.enqueue(new CallbackWithRetry<ResponseBody>() {

            @Override
            public void onResponse(@NonNull Call<ResponseBody> call, @NonNull Response<ResponseBody> response) {
                hideProgress();
                try {
                    String jsonstr = response.body().string();
                    if (jsonstr != null) {
                        JSONObject jsonObject = new JSONObject(jsonstr);
                        if(!jsonObject.optString("auth_token").equals(homePageActivity.loginResponse.getAuth_token())){

                            Dialog dialog = Apputils.getInstance().displayDialog(homePageActivity, R.layout.logout_dialog);
                            dialog.setCancelable(false);
                            Button btn_FPdlg = dialog.findViewById(R.id.btn_checkmaildlg);
                            btn_FPdlg.setOnClickListener(view -> {

                                homePageActivity.userPrefs.clearPreferences();
                                startActivity(new Intent(getActivity(), LoginActivity.class));
                                getActivity().finish();
                                dialog.dismiss();
                            });
                            dialog.show();
                        }
                        Toast.makeText(mContext, jsonObject.optString("message"), Toast.LENGTH_SHORT).show();
                        if (jsonObject.optInt("status") == 200) {
                            homePageActivity.RedirectToFragment(new PackageListFragment(), null);
                        }
                    }
                } catch (Exception e) {

                    e.printStackTrace();
                }

            }

            @Override
            public void onFailedAfterRetry(Throwable t) {

            }
        });
*/

    }
    @Override
    public void onPause() {
        super.onPause();
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
      /*  if (requestCode == Config.RC_PICK_IMAGES && resultCode == RESULT_OK && data != null) {
            List<Image> mySelectedPhotos = data.getParcelableArrayListExtra(Config.EXTRA_IMAGES);




            Glide.with(this)
                    .asBitmap()
                    .load(mySelectedPhotos.get(0).getPath())
                    .into(new CustomTarget<Bitmap>() {
                        @Override
                        public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                            framePhoto.setVisibility(View.VISIBLE);
                            imgPhoto.setImageBitmap(resource);
                        }
                        @Override
                        public void onLoadCleared(@Nullable Drawable placeholder) {
                        }
                    });
        }
*/
        if (requestCode == REQ_GALLERY) {

            if (resultCode == RESULT_OK) {

                try {
                    Uri imageuri = data.getData();
                    bitmap = MediaStore.Images.Media.getBitmap(homePageActivity.getContentResolver(), imageuri);

                    FileOutputStream out = null;
                    File file_file = createImageFile();
                    Bitmap cmprsbitmap = Bitmap.createScaledBitmap(bitmap, 200, 200, true);
//                    cmprsbitmap = rotateImageIfRequired(cmprsbitmap,  file_file );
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
                        Glide.with(AddPackageFragment.this).load(cmprsbitmap).placeholder(android.R.color.transparent)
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
                    bitmap = MediaStore.Images.Media.getBitmap(homePageActivity.getContentResolver(), Uri.fromFile(file));
                    if (bitmap != null) {

                        FileOutputStream out = null;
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
                            Glide.with(AddPackageFragment.this).load(cmprsbitmap).placeholder(android.R.color.transparent)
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
        }
        super.onActivityResult(requestCode, resultCode, data);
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
        /*Intent intent = new Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE);
        startActivityForResult(intent, REQ_CAMERA);*/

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

}
