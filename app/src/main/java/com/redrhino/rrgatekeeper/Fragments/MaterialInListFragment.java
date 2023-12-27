package com.redrhino.rrgatekeeper.Fragments;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.drawable.ShapeDrawable;
import android.graphics.drawable.shapes.RectShape;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.redrhino.rrgatekeeper.Activities.HomepageActivity;
import com.redrhino.rrgatekeeper.Activities.MaterialMovementActivity;
import com.redrhino.rrgatekeeper.Adapters.AdapterMaterialInLIst;
import com.redrhino.rrgatekeeper.Adapters.AdapterMaterialOutList;
import com.redrhino.rrgatekeeper.Adapters.EmptyDataAdapter;
import com.redrhino.rrgatekeeper.LocalPreferences.UserPrefs;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.LoginResponse;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.ModelMaterialInList;
import com.redrhino.rrgatekeeper.R;
import com.redrhino.rrgatekeeper.Utils.CustomEditText;
import com.redrhino.rrgatekeeper.WebUtils.ApiService;
import com.redrhino.rrgatekeeper.WebUtils.Apiclient;

import java.util.Collections;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class MaterialInListFragment extends Fragment {
    private MaterialMovementActivity homePageActivity;
    private Context mContext;

    @BindView(R.id.rvPackageList)
    RecyclerView rvPackageList;


    @BindView(R.id.img_filter)
    ImageView imgFilter;

    @BindView(R.id.rel_main)
    RelativeLayout relMain;


    private AdapterMaterialInLIst adapter;
    private List<ModelMaterialInList.Datum> materialInList;

    @BindView(R.id.et_search)
    CustomEditText etSearch;

    @BindView(R.id.tv_nodata)
    TextView tv_nodata;

    @BindView(R.id.swipe_layout)
    SwipeRefreshLayout swipeRefreshLayout;

    private BottomSheetDialog bottomSheetDialog;
    private TextView tvClose, tvOpen;
    ImageView imgClose;

    @BindView(R.id.img_back)
    ImageView img_back;

    @BindView(R.id.img_add)
    ImageView img_add;

    @BindView(R.id.tv_title)
    TextView tv_title;

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (broadcastReceiver != null)
            LocalBroadcastManager.getInstance(getActivity()).unregisterReceiver(broadcastReceiver);
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        mContext = getActivity();
        if (getActivity() != null) {
            homePageActivity = (MaterialMovementActivity) getActivity();
//            loginResponse = userPrefs.getLoginResponse();
//            System.out.println("jnjeldnfe"+homePageActivity.loginResponse.getData().getSite_id());
        }


        homePageActivity.registerReceiver(broadcastReceiver, new IntentFilter("material_out_refresh"));

        return inflater.inflate(R.layout.fragment_materialinlist, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        ButterKnife.bind(this, view);

        Init();

    }

    BroadcastReceiver broadcastReceiver = new BroadcastReceiver() {

        @Override
        public void onReceive(Context arg0, Intent intent) {
            String action = intent.getAction();
            if (action.equals("material_out_refresh")) {
                getMaterialInList(false);
            }
        }
    };

    private void Init() {

        bottomSheetDialog = new BottomSheetDialog(homePageActivity);
        bottomSheetDialog.setContentView(R.layout.fragment_filter);
        imgClose = bottomSheetDialog.findViewById(R.id.img_close);
        tvOpen = bottomSheetDialog.findViewById(R.id.filter1);
        tvClose = bottomSheetDialog.findViewById(R.id.filter2);
        tvOpen.setText("Open");
        tvClose.setText("Closed");


        imgClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                tvClose.setTextColor(getResources().getColor(R.color.black));
                tvOpen.setTextColor(getResources().getColor(R.color.black));
                bottomSheetDialog.dismiss();

                if (materialInList != null)
                    adapter.getFilter().filter("");
            }
        });

        tvOpen.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                tvClose.setTextColor(getResources().getColor(R.color.black));
                tvOpen.setTextColor(getResources().getColor(R.color.red));

                if (materialInList != null)
                    adapter.getFilter().filter("Open");
                bottomSheetDialog.dismiss();

            }
        });

        tvClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                tvClose.setTextColor(getResources().getColor(R.color.red));

                tvOpen.setTextColor(getResources().getColor(R.color.black));

                if (materialInList != null)
                    adapter.getFilter().filter("Closed");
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
        tv_title.setText(getResources().getText(R.string.materialinrequest));
        img_add.setVisibility(View.GONE);
        img_back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
//                homePageActivity.removeFragment();
            }
        });

//        homePageActivity.imgAdd.setVisibility(View.GONE);
//        homePageActivity.cardImgEntry.setVisibility(View.GONE);
/*


        homePageActivity.tvTitle.setText(getResources().getText(R.string.materialoutrequest));*/

        //Load animation
        final Animation slide_down = AnimationUtils.loadAnimation(mContext,
                R.anim.slide_down);

        final Animation slide_up = AnimationUtils.loadAnimation(mContext,
                R.anim.slide_up);


        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {

                getMaterialInList(false);
            }
        });

        getMaterialInList(true);

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (materialInList != null)
                    adapter.getFilter().filter(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {

            }
        });
    }

    @Override
    public void onViewStateRestored(@Nullable Bundle savedInstanceState) {
        super.onViewStateRestored(savedInstanceState);
        if (etSearch != null)     // for resetting this edittext
            etSearch.getText().clear();
    }

    public void getMaterialInList(boolean showProgress) {
        if (showProgress) {
            homePageActivity.showProgress(getResources().getString(R.string.loading));
        } else {
            swipeRefreshLayout.setRefreshing(true);
        }

        etSearch.setText("");
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(Apiclient.BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        ApiService service = retrofit.create(ApiService.class);
        final Call<ModelMaterialInList> call;
        call = service.getMaterialInList(homePageActivity.loginResponse.getData().getSite_id(), homePageActivity.loginResponse.getData().getSecurity_person_id());
        call.enqueue(new Callback<ModelMaterialInList>() {
            @Override
            public void onResponse(Call<ModelMaterialInList> call, Response<ModelMaterialInList> response) {

                homePageActivity.hideProgress();
                ModelMaterialInList modelMaterialInList = response.body();
                if (modelMaterialInList != null) {
                    if (!response.body().getAuth_token().equals(homePageActivity.loginResponse.getAuth_token())) {

                        homePageActivity.homePageInteractor.logout1(homePageActivity.loginResponse.getData().getSecurity_person_id());

                    }
                    swipeRefreshLayout.setRefreshing(false);
                    if (response.body().getStatus() == 200) {
                        materialInList = response.body().getData();
                        System.out.println("hfbkdfbdsf" + materialInList.size());
                        if (materialInList != null) {
                            if (materialInList.size() > 0) {
                                System.out.println("hfbkdfbdsf" + materialInList.size());
                                Collections.reverse(materialInList);
                                adapter = new AdapterMaterialInLIst(MaterialInListFragment.this, mContext, materialInList, homePageActivity, rvPackageList, tv_nodata);
                                rvPackageList.setAdapter(adapter);
                                tv_nodata.setVisibility(View.GONE);
                                rvPackageList.setVisibility(View.VISIBLE);
                            } else {

                                tv_nodata.setVisibility(View.VISIBLE);
                                rvPackageList.setVisibility(View.GONE);
                            }
                        } else {
                            LinearLayoutManager linearLayoutManagersss = new LinearLayoutManager(getActivity(), LinearLayoutManager.VERTICAL, false);
                            rvPackageList.setLayoutManager(linearLayoutManagersss);
                            rvPackageList.setAdapter(new EmptyDataAdapter(getActivity(), "No  items found", R.drawable.no_data_available, 1));
                        }


                    } else {
                        tv_nodata.setVisibility(View.VISIBLE);
                        rvPackageList.setVisibility(View.GONE);
                        Toast.makeText(homePageActivity, response.body().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    tv_nodata.setVisibility(View.VISIBLE);
                    rvPackageList.setVisibility(View.GONE);
                }
            }

            @Override
            public void onFailure(Call<ModelMaterialInList> call, Throwable t) {
                homePageActivity.hideProgress();
                tv_nodata.setVisibility(View.VISIBLE);
                rvPackageList.setVisibility(View.GONE);
                Toast.makeText(homePageActivity, "Something went wrong. Please try again.", Toast.LENGTH_SHORT).show();

            }
        });
    }
}
