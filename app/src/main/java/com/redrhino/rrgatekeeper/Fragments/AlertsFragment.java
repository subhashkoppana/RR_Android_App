package com.redrhino.rrgatekeeper.Fragments;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.redrhino.rrgatekeeper.Activities.HomepageActivity;
import com.redrhino.rrgatekeeper.Adapters.AlertsAdapter;
import com.redrhino.rrgatekeeper.Components.SpaceItemDecoration;
import com.redrhino.rrgatekeeper.ModelClasses.Alert;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.AlertsResponse;
import com.redrhino.rrgatekeeper.R;
import com.redrhino.rrgatekeeper.ServerResponses.AlertsInteractor;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;

public class AlertsFragment extends Fragment implements AlertsInteractor.AlertsListener, AlertsAdapter.StatusupdateListener {

    @BindView(R.id.recyclervw_alerts)
    RecyclerView recyclervw_alerts;

    @BindView(R.id.swipe_alerts)
    SwipeRefreshLayout swipe_alerts;

    @BindView(R.id.tv_nodata_alerts)
    TextView tv_nodata_alerts;

    AlertsAdapter alertsAdapter;
    HomepageActivity activity;
    AlertsInteractor alertsInteractor;
    List<Alert> alertList = new ArrayList<>();
    private static final int TIME_INTERVAL = 10000; // # milliseconds, desired time passed between two refreshes
    private long mBackPressed;
    int adapterPosition=0;
    private String updatedstatus="";


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_alerts, container, false);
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
        alertsInteractor = new AlertsInteractor(activity);
        alertsInteractor.setListener(this);
        alertsAdapter = new AlertsAdapter(activity,alertList, this);
        initRecyclerview();
    }

    private void initRecyclerview() {

        recyclervw_alerts.setLayoutManager(new LinearLayoutManager(getActivity()));
        recyclervw_alerts.setAdapter(alertsAdapter);
        recyclervw_alerts.addItemDecoration(new SpaceItemDecoration(12));
        mBackPressed = System.currentTimeMillis();
        swipe_alerts.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {
                if (mBackPressed + TIME_INTERVAL > System.currentTimeMillis()) {

                    swipe_alerts.setRefreshing(false);

                } else {

                    initData();
                }
                mBackPressed = System.currentTimeMillis();
            }
        });
    }

    public void callapii(int pos) {
        if (pos == 2) {
            Log.e("", "TAB INPUT::" + pos);
            initData();
        }
    }


    private void initData() {
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                if (activity != null) {
                    if(alertList.size()>0){
                        alertList.clear();
                    }
                    swipe_alerts.setRefreshing(true);
                    alertsInteractor.getAlerts_list(activity.loginResponse.getData().getSite_id()
                            ,activity.loginResponse.getData().getSecurity_person_id(),activity);
                }
            }
        }, 500);
    }

    @Override
    public void onFailure() {

        swipe_alerts.setRefreshing(false);
      //  activity.showToastMessage(activity, "Something went wrong. Please try again.");
        recyclervw_alerts.setVisibility(View.GONE);
        tv_nodata_alerts.setVisibility(View.VISIBLE);

    }

    @Override
    public void onFailure(String message) {

        swipe_alerts.setRefreshing(false);
        activity.showToastMessage(activity, message);
        recyclervw_alerts.setVisibility(View.GONE);
        tv_nodata_alerts.setVisibility(View.VISIBLE);
    }

    @Override
    public void bindAlerts(AlertsResponse alertsResponse) {

        swipe_alerts.setRefreshing(false);

        if (alertsResponse.getData().size() > 0) {

            alertList.addAll(alertsResponse.getData());
            alertsAdapter.notifyDataSetChanged();
            recyclervw_alerts.setVisibility(View.VISIBLE);
            tv_nodata_alerts.setVisibility(View.GONE);

        } else {

            recyclervw_alerts.setVisibility(View.GONE);
            tv_nodata_alerts.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void onStatusUpdated(String message) {

        alertsAdapter.alertList.get(adapterPosition).setStatus(updatedstatus);
        activity.hideProgress();
        activity.showToastMessage(activity, message);
        alertsAdapter.notifyDataSetChanged();
       // initData();
    }


    @Override
    public void updateAlertstatus(String sosid, String status, int adapterPosition) {

        this.adapterPosition=adapterPosition;
        updatedstatus=status;
        activity.showProgress("Please wait...");
        alertsInteractor.updateAlertStatus(sosid, status,activity);


    }
}
