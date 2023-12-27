package com.redrhino.rrgatekeeper.Fragments;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.redrhino.rrgatekeeper.Activities.HomepageActivity;
import com.redrhino.rrgatekeeper.Adapters.SearchAdapter;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.VisitorsResponse;
import com.redrhino.rrgatekeeper.ModelClasses.Visitor;
import com.redrhino.rrgatekeeper.R;
import com.redrhino.rrgatekeeper.ServerResponses.SearchInteractor;
import com.redrhino.rrgatekeeper.Utils.Apputils;
import com.redrhino.rrgatekeeper.Utils.CustomEditText;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

public class SearchFragment extends Fragment implements SearchInteractor.SearchListener, SearchAdapter.CheckcallpermsnListener {

    @BindView(R.id.et_searchfrg)
    CustomEditText et_searchfrg;

    @BindView(R.id.recyclervw_search)
    RecyclerView recyclervw_search;

    @BindView(R.id.swipe_Search)
    SwipeRefreshLayout swipe_Search;

    @BindView(R.id.tv_nodata_search)
    TextView tv_nodata_search;


    SearchAdapter searchAdapter;
    HomepageActivity activity;
    SearchInteractor searchInteractor;
    List<Visitor> visitorList = new ArrayList<>();
    private static final int PERMISSIONS_REQ_CALL_PHONE = 4545;
    private String visitor_mob = "";
    private static final int TIME_INTERVAL = 10000; // # milliseconds, desired time passed between two refreshes
    private long mBackPressed;


    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_search, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        ButterKnife.bind(this, view);
        setReferences();

    }

    private void setReferences() {

        if (getActivity() != null) {
            activity = (HomepageActivity) getActivity();
        }
        searchInteractor = new SearchInteractor(activity);
        searchInteractor.setListener(this);

        et_searchfrg.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {

                String searchchars = et_searchfrg.getText().toString();
                List<Visitor> visitorList1 = new ArrayList<>();
                if (!searchchars.isEmpty()) {
                    if (visitorList.size() > 0) {

                        for (Visitor visitor : visitorList) {

                            if (visitor.getVehicle_number() != null && visitor.getVisitor_mobile() != null) {

//                                String entertime= Apputils.changeDateFormate(visitor.getEntry_time());
//                                String exittime= Apputils.changeDateFormate(visitor.getExit_time());
                                String detail="";


                                if (visitor.getRole().toLowerCase().contains("visitor")) {


                                        if (visitor.getBlock_department_name() != null && !visitor.getBlock_department_name().equals("null") && !visitor.getBlock_department_name().equals(""))
                                            detail = (String.format("Visited %s, %s", visitor.getProperty_number(), visitor.getBlock_department_name()));
                                        else
                                            detail = (String.format("Visited %s", visitor.getProperty_number()));


                                }
                                if (visitor.getVehicle_number().toLowerCase().contains(searchchars.toLowerCase())
                                        || visitor.getEntry_time().toLowerCase().contains(searchchars.toLowerCase())
                                        || visitor.getExit_time().toLowerCase().contains(searchchars.toLowerCase())
                                        || detail.toLowerCase().contains(searchchars.toLowerCase())
                                        || visitor.getVehicle_number().toLowerCase().contains(searchchars.toLowerCase())
                                        || visitor.getStatus().toLowerCase().contains(searchchars.toLowerCase())
                                        || visitor.getCountry_code().toLowerCase().contains(searchchars.toLowerCase())
                                        || visitor.getVisitor_mobile().toLowerCase().contains(searchchars.toLowerCase())
                                        || visitor.getVisitor_name().toLowerCase().contains(searchchars.toLowerCase())

                                )

                                {
                                    visitorList1.add(visitor);
                                }
                            }
                            if(visitorList1.size()>0) {
                                recyclervw_search.setVisibility(View.VISIBLE);
                                tv_nodata_search.setVisibility(View.GONE);
                                updateui(visitorList1);
                            }
                            else{
                                recyclervw_search.setVisibility(View.GONE);
                                tv_nodata_search.setVisibility(View.VISIBLE);
                            }
                        }
                    }
                } else {
                    recyclervw_search.setVisibility(View.VISIBLE);
                    tv_nodata_search.setVisibility(View.GONE);
                    showoriginallist();
                }
            }
        });
        initRecyclerview();
    }

    private void showoriginallist() {
        searchAdapter = new SearchAdapter(et_searchfrg,visitorList, this,activity);
        recyclervw_search.setAdapter(searchAdapter);
    }

    @OnClick(R.id.ib_searchvistrs)
    public void search_ib() {

    }

    private void updateui(List<Visitor> visitorList1) {

        searchAdapter = new SearchAdapter(et_searchfrg,visitorList1, this,activity);
        recyclervw_search.setAdapter(searchAdapter);

    }

    @Override
    public void onViewStateRestored(@Nullable Bundle savedInstanceState) {
        super.onViewStateRestored(savedInstanceState);
        if (et_searchfrg != null)     // for resetting this edittext
            et_searchfrg.getText().clear();
    }
    private void initRecyclerview() {

        recyclervw_search.setLayoutManager(new LinearLayoutManager(getActivity()));

        mBackPressed = System.currentTimeMillis();
        swipe_Search.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {

                if (mBackPressed + TIME_INTERVAL > System.currentTimeMillis()) {

                    swipe_Search.setRefreshing(false);

                } else {

                    initData();
                }
                mBackPressed = System.currentTimeMillis();
            }
        });
    }


    public void callapii(int pos) {

        if (pos == 4) {
            Log.e("", "TAB INPUT::" + pos);
            initData();
        }
    }

    private void initData() {

        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                if (activity != null) {

                    et_searchfrg.setText("");
                    if (visitorList.size() > 0) {
                        visitorList.clear();
                    }
                    swipe_Search.setRefreshing(true);
                    searchInteractor.getvisitor_list(activity.loginResponse.getData().getSecurity_person_id(),
                            activity.loginResponse.getData().getSite_id(),activity);
                }
            }
        }, 500);

    }

    @Override
    public void onFailure() {

        swipe_Search.setRefreshing(false);
      //  activity.showToastMessage(activity, "Something went wrong. please try again.");
        recyclervw_search.setVisibility(View.GONE);
        tv_nodata_search.setVisibility(View.VISIBLE);

    }

    @Override
    public void onFailure(String message) {

        swipe_Search.setRefreshing(false);
        activity.showToastMessage(activity, message);
        recyclervw_search.setVisibility(View.GONE);
        tv_nodata_search.setVisibility(View.VISIBLE);
    }

    @Override
    public void bindVisitors(VisitorsResponse visitorsResponse) {

        Log.e("@@@@@SEARCH VISTOR DATA", visitorsResponse.getData().size() + "");
        swipe_Search.setRefreshing(false);
        if (visitorsResponse.getData().size() > 0) {

            for (Visitor visitor : visitorsResponse.getData()) {

                if (visitor.getStatus().equalsIgnoreCase("out")) {

                    visitorList.add(visitor);
                }
            }

            if(visitorList.size()>0) {
                searchAdapter = new SearchAdapter(et_searchfrg,visitorList, this,activity);
                recyclervw_search.setAdapter(searchAdapter);
                recyclervw_search.setVisibility(View.VISIBLE);
                tv_nodata_search.setVisibility(View.GONE);
            }
            else {
                recyclervw_search.setVisibility(View.GONE);
                tv_nodata_search.setVisibility(View.VISIBLE);
            }

        } else {

            recyclervw_search.setVisibility(View.GONE);
            tv_nodata_search.setVisibility(View.VISIBLE);
        }
    }

    public void checkCallpermission(String str_mobile) {

        visitor_mob = str_mobile;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {

            if (ContextCompat.checkSelfPermission(activity, Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {

                requestPermissions(new String[]{Manifest.permission.CALL_PHONE}, PERMISSIONS_REQ_CALL_PHONE);

            } else {

                call();
            }
        }
    }


    @Override
    public void call() {

        Intent call_intent = new Intent(Intent.ACTION_CALL, Uri.parse("tel:" + visitorList));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (ContextCompat.checkSelfPermission(activity, Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
                return;
            }
        }
        startActivity(call_intent);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSIONS_REQ_CALL_PHONE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                call();

            } else {

                Toast.makeText(activity, "Denied permission. Cannot make a call", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
