package com.redrhino.rrgatekeeper.Fragments;

import android.content.Context;
import android.graphics.drawable.ShapeDrawable;
import android.graphics.drawable.shapes.RectShape;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.redrhino.rrgatekeeper.Activities.HomepageActivity;
import com.redrhino.rrgatekeeper.Adapters.AdapterPackageList;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.ModelPackageList;
import com.redrhino.rrgatekeeper.R;
import com.redrhino.rrgatekeeper.Utils.Apputils;
import com.redrhino.rrgatekeeper.Utils.CustomEditText;
import com.redrhino.rrgatekeeper.WebUtils.ApiService;
import com.redrhino.rrgatekeeper.WebUtils.Apiclient;

import java.util.List;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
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


public class PackageListFragment extends Fragment {
    private HomepageActivity homePageActivity;
    private Context mContext;

    @BindView(R.id.rvPackageList)
    RecyclerView rvPackageList;

    @BindView(R.id.img_filter)
    ImageView imgFilter;

    private AdapterPackageList adapter;
    private List<ModelPackageList.Datum> packageList;

    @BindView(R.id.rel_main)
    RelativeLayout relMain;

    @BindView(R.id.et_search)
    CustomEditText etSearch;

    @BindView(R.id.tv_nodata)
    TextView tv_nodata;

    @BindView(R.id.img_back)
    ImageView img_back;

    @BindView(R.id.img_add)
    ImageView img_add;

    @BindView(R.id.swipe_layout)
    SwipeRefreshLayout swipeRefreshLayout;

    private BottomSheetDialog bottomSheetDialog;
    private TextView tvClose , tvOpen;
    ImageView imgClose;


    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_packagelist, container, false);
        return inflater.inflate(R.layout.fragment_packagelist, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        ButterKnife.bind(this, view);
        Init();
    }

    private void Init() {
        mContext=getActivity();
        if (getActivity() != null) {
            homePageActivity = (HomepageActivity) getActivity();
        }
        bottomSheetDialog = new BottomSheetDialog(homePageActivity);
        bottomSheetDialog = new BottomSheetDialog(homePageActivity);
        bottomSheetDialog = new BottomSheetDialog(homePageActivity);
        bottomSheetDialog.setContentView(R.layout.fragment_filter);
        imgClose = bottomSheetDialog.findViewById(R.id.img_close);
        tvOpen = bottomSheetDialog.findViewById(R.id.filter1);
        tvClose = bottomSheetDialog.findViewById(R.id.filter2);
        tvOpen.setText("IN");
        tvClose.setText("OUT");


        imgClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                tvClose.setTextColor(getResources().getColor(R.color.black));
                tvOpen.setTextColor(getResources().getColor(R.color.black));
                bottomSheetDialog.dismiss();

                if (packageList != null)
                    adapter.getFilter().filter("");
            }
        });

        tvOpen.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                tvClose.setTextColor(getResources().getColor(R.color.black));
                tvOpen.setTextColor(getResources().getColor(R.color.red));

                if (packageList != null)
                    adapter.getFilter().filter("IN");
                bottomSheetDialog.dismiss();

            }
        });

        tvClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                tvClose.setTextColor(getResources().getColor(R.color.red));

                tvOpen.setTextColor(getResources().getColor(R.color.black));

                if (packageList != null)
                    adapter.getFilter().filter("OUT");
                bottomSheetDialog.dismiss();

            }
        });

        imgFilter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                bottomSheetDialog.show();

            }
        });


        LinearLayoutManager linearLayoutManager = new LinearLayoutManager(mContext);
        rvPackageList.setLayoutManager(new LinearLayoutManager(mContext));

        DividerItemDecoration dividerItemDecoration = new DividerItemDecoration(rvPackageList.getContext(), DividerItemDecoration.VERTICAL);
        ShapeDrawable shapeDrawableForDivider = new ShapeDrawable(new RectShape());
        int dividerThickness = 30;
        shapeDrawableForDivider.setIntrinsicHeight(dividerThickness);
        shapeDrawableForDivider.setAlpha(0);
        dividerItemDecoration.setDrawable(shapeDrawableForDivider);
        rvPackageList.addItemDecoration(dividerItemDecoration);


        

        img_add.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                homePageActivity.RedirectToFragment(new AddPackageFragment(), null);
            }
        });

        if(Apputils.issecondarysecuritylocation(getActivity())||Apputils.isexit(getActivity())){
            img_add.setVisibility(View.GONE);
        }else{
            img_add.setVisibility(View.VISIBLE);
        }

        //Load animation
        final Animation slide_down = AnimationUtils.loadAnimation(mContext,
                R.anim.slide_down);

        final Animation slide_up = AnimationUtils.loadAnimation(mContext,
                R.anim.slide_up);
        img_back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                homePageActivity.removeFragment();
            }
        });



        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (packageList != null)
                    adapter.getFilter().filter(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });

        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {

                getPackageList(false);
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        getPackageList(true);
    }

    private void getPackageList(boolean showProgress) {

        if (showProgress) {
            homePageActivity.showProgress(getResources().getString(R.string.loading));
        } else {
            swipeRefreshLayout.setRefreshing(true);
        }

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(Apiclient.BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        ApiService service = retrofit.create(ApiService.class);
        final Call<ModelPackageList> call;
        call = service.getPackageList(homePageActivity.loginResponse.getData().getSecurity_person_id());
        call.enqueue(new Callback<ModelPackageList>() {
            @Override
            public void onResponse(Call<ModelPackageList> call, Response<ModelPackageList> response) {
                homePageActivity.hideProgress();
                ModelPackageList entryExitResponse = response.body();
                if(entryExitResponse!=null) {
                if(!response.body().getAuth_token().equals(homePageActivity.loginResponse.getAuth_token())){
                    homePageActivity.homePageInteractor.logout1(homePageActivity.loginResponse.getData().getSecurity_person_id());
                }
                swipeRefreshLayout.setRefreshing(false);
                if (response.body().getStatus() == 200) {
                    packageList = response.body().getData();
                    Log.e("Package","size of packages::"+packageList.size());

                        if(packageList.size()>0) {

                            for(int i=0;i<packageList.size();i++){
                                ModelPackageList.Datum datum=packageList.get(i);

                                String propertyDetail="";

                                    if (datum.getBlockDepartmentName() != null && !datum.getBlockDepartmentName().equals("null") && !datum.getBlockDepartmentName().equals(""))
                                        propertyDetail = (String.format("%s, %s", datum.getPropertyNumber(), datum.getBlockDepartmentName()));
                                    else
                                        propertyDetail = (String.format("%s", datum.getPropertyNumber()));


                                datum.setPropertyDetails(propertyDetail);
                                packageList.set(i,datum);
                            }
                            adapter = new AdapterPackageList(tv_nodata, rvPackageList, mContext, packageList, homePageActivity);
                            rvPackageList.setAdapter(adapter);
                            Log.e("packageadapter","test:::"+packageList.size());

                            tv_nodata.setVisibility(View.GONE);
                            rvPackageList.setVisibility(View.VISIBLE);
                        }
                        else {
                            tv_nodata.setVisibility(View.VISIBLE);
                            rvPackageList.setVisibility(View.GONE);
                        }
                } else {
                    tv_nodata.setVisibility(View.VISIBLE);
                    rvPackageList.setVisibility(View.GONE);
                    Toast.makeText(homePageActivity, response.body().getMessage(), Toast.LENGTH_SHORT).show();
                } }else {
                    Toast.makeText(homePageActivity, "Something went wrong. Please try again.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ModelPackageList> call, Throwable t) {
                homePageActivity.hideProgress();
                Toast.makeText(homePageActivity, "Something went wrong. Please try again.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
