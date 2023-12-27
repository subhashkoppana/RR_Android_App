package com.redrhino.rrgatekeeper.Fragments;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import android.os.Handler;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.redrhino.rrgatekeeper.Activities.HomepageActivity;
import com.redrhino.rrgatekeeper.Adapters.ExitAdapter;
import com.redrhino.rrgatekeeper.Components.SpaceItemDecoration;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.VisitorsResponse;
import com.redrhino.rrgatekeeper.ModelClasses.Visitor;
import com.redrhino.rrgatekeeper.R;
import com.redrhino.rrgatekeeper.ServerResponses.ExitInteractor;
import com.redrhino.rrgatekeeper.Utils.Apputils;
import com.redrhino.rrgatekeeper.Utils.CustomEditText;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

public class ExitFragment extends Fragment implements ExitInteractor.ExitListener, ExitAdapter.CallExitapiListener {

    @BindView(R.id.recyclervw_exit)
    RecyclerView recyclervw_exit;

    @BindView(R.id.swipe_exit)
    SwipeRefreshLayout swipeRefreshLayout;

    @BindView(R.id.tv_nodata_exit)
    TextView tv_nodata_exit;

    @BindView(R.id.tv_sorttitle_exit)
    TextView tv_sorttitle_exit;

    @BindView(R.id.et_search)
    CustomEditText et_search_exit;

    ArrayList<Long> sorteddates = new ArrayList<Long>();
    List<Visitor> sortedvisitorlist = new ArrayList<Visitor>();
    ExitInteractor exitInteractor;
    ExitAdapter exitAdapter;
    HomepageActivity activity;
    List<Visitor> visitorList = new ArrayList<>();
    private static final int TIME_INTERVAL = 5000; // # milliseconds, desired time passed between two refreshes
    private long mBackPressed;
    private View rootView;
    private boolean isSorted=false;
    @Override
    public void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        rootView= inflater.inflate(R.layout.fragment_exit, container, false);
        if (getActivity() != null) {
            activity = (HomepageActivity) getActivity();
        }

        return rootView;
    }


    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        ButterKnife.bind(this, view);
        setReferences();
    }

    private void setReferences() {
        exitInteractor = new ExitInteractor(activity);
        exitInteractor.setListener(this);

        et_search_exit.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void afterTextChanged(Editable editable) {

                String searchchars = et_search_exit.getText().toString();
                List<Visitor> visitorList1 = new ArrayList<>();
                if (exitAdapter != null) {
                    if (!searchchars.isEmpty()) {
                        if (exitAdapter.visitorList.size() > 0) {
                            for (Visitor visitor : exitAdapter.visitorList) {

                                String datee = Apputils.changeDateFormate(visitor.getEntry_time());
                                    if (visitor.getVisitor_name().toUpperCase().contains(searchchars.toUpperCase())
                                            ||visitor.getCountry_code().toUpperCase().contains(searchchars.toUpperCase())
                                            ||visitor.getVehicle_number().toUpperCase().contains(searchchars.toUpperCase())
                                            ||visitor.getRole().toUpperCase().contains(searchchars.toUpperCase())
                                            || visitor.getVisitor_mobile().toUpperCase().contains(searchchars.toUpperCase())
                                            || datee.toUpperCase().contains(searchchars.toUpperCase())) {
                                        visitorList1.add(visitor);
                                    }
                                if(visitorList1.size()>0) {
                                    recyclervw_exit.setVisibility(View.VISIBLE);
                                    tv_nodata_exit.setVisibility(View.GONE);
                                    updateui(visitorList1);
                                }
                                else{
                                    recyclervw_exit.setVisibility(View.GONE);
                                    tv_nodata_exit.setVisibility(View.VISIBLE);
                                }
                            }
                        }
                    } else {
                        recyclervw_exit.setVisibility(View.VISIBLE);
                        tv_nodata_exit.setVisibility(View.GONE);
                        showoriginallist();
                    }
                }

            }
        });
        initRecyclerview();
        exitAdapter = new ExitAdapter(visitorList, this);
        recyclervw_exit.setAdapter(exitAdapter);
    }

    private void showoriginallist() {

        exitAdapter = new ExitAdapter(visitorList, this);
        recyclervw_exit.setAdapter(exitAdapter);
    }

    private void updateui(List<Visitor> visitorList1) {

        exitAdapter = new ExitAdapter(visitorList1, this);
        recyclervw_exit.setAdapter(exitAdapter);

    }

    private void initRecyclerview() {

        recyclervw_exit.setLayoutManager(new LinearLayoutManager(getActivity()));
        recyclervw_exit.addItemDecoration(new SpaceItemDecoration(12));
        mBackPressed = System.currentTimeMillis();

        swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {

                if (mBackPressed + TIME_INTERVAL > System.currentTimeMillis()) {

                    swipeRefreshLayout.setRefreshing(false);

                } else {

                    initData();
                }
                mBackPressed = System.currentTimeMillis();
            }
        });
    }

    private void initData() {
        isSorted=false;
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                if (activity != null) {

                    et_search_exit.setText("");
                    if (visitorList.size() > 0) {
                        visitorList.clear();
                    }
                    exitAdapter.notifyDataSetChanged();
                    swipeRefreshLayout.setRefreshing(true);
                    exitInteractor.getvisitor_list(activity.loginResponse.getData().getSecurity_person_id(),
                            activity.loginResponse.getData().getSite_id(),activity);
                }
            }
        }, 500);

    }
    @Override
    public void onViewStateRestored(@Nullable Bundle savedInstanceState) {
        super.onViewStateRestored(savedInstanceState);
        if (et_search_exit != null)     // for resetting this edittext
            et_search_exit.getText().clear();
    }

    @Override
    public void onFailure() {
        swipeRefreshLayout.setRefreshing(false);
      //  activity.showToastMessage(activity, "Something went wrong. please try again.");
        recyclervw_exit.setVisibility(View.GONE);
        tv_nodata_exit.setVisibility(View.VISIBLE);
    }

    @Override
    public void onFailure(String message) {
        swipeRefreshLayout.setRefreshing(false);
        activity.showToastMessage(activity, message);
        recyclervw_exit.setVisibility(View.GONE);
        tv_nodata_exit.setVisibility(View.VISIBLE);
    }

    @Override
    public void bindVisitors(VisitorsResponse visitorsResponse) {

        Log.e("@@@@@VISTOR DATA", visitorsResponse.getData().size() + "");
        swipeRefreshLayout.setRefreshing(false);
        activity.hideProgress();
      /*  if (visitorsResponse.getData().size() > 0) {

            List<Visitor> visitorList11 = new ArrayList<>();
            for (Visitor visitor : visitorsResponse.getData()) {

                if (visitor.getStatus().equalsIgnoreCase("Pending")) {
                    visitorList11.add(visitor);
                }
            }

            if (visitorList11.size() > 0) {
                Collections.sort(visitorList11, new Comparator<Visitor>() {
                    DateFormat f = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
                    @Override
                    public int compare(Visitor lhs, Visitor rhs) {
                        try {
                            Date d1=f.parse(lhs.getEntry_time());
                            Date d2=f.parse(rhs.getEntry_time());
                            return d1.compareTo(d2);
                        } catch (ParseException e) {
                            throw new IllegalArgumentException(e);
                        }
                    }
                });

                Collections.reverse(visitorList11);
                visitorList.addAll(visitorList11);
            }
        }*/



        if (visitorsResponse.getData().size() > 0) {
            List<Visitor> visitorList11 = new ArrayList<>();

            for (Visitor visitor : visitorsResponse.getData()) {

                if (visitor.getStatus().equalsIgnoreCase("in") || visitor.getStatus().equalsIgnoreCase("Pending")) {

                    visitorList11.add(visitor);
                }
            }

            if (visitorList11.size() > 0) {
                Collections.sort(visitorList11, new Comparator<Visitor>() {
                    DateFormat f = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
                    @Override
                    public int compare(Visitor lhs, Visitor rhs) {
                        try {
                            Date d1=f.parse(lhs.getEntry_time());
                            Date d2=f.parse(rhs.getEntry_time());
                            return d1.compareTo(d2);
                        } catch (ParseException e) {
                            throw new IllegalArgumentException(e);
                        }
                    }
                });

                Collections.reverse(visitorList11);
                visitorList.addAll(visitorList11);
            }
        }



        if (visitorList.size() > 0) {
           /* Collections.sort(visitorList, new Comparator<Visitor>() {
                DateFormat f = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
                @Override
                public int compare(Visitor lhs, Visitor rhs) {
                    try {
                        Date d1=f.parse(lhs.getEntry_time());
                        Date d2=f.parse(rhs.getEntry_time());
                        return d1.compareTo(d2);
                    } catch (ParseException e) {
                        throw new IllegalArgumentException(e);
                    }
                }
            });

            Collections.reverse(visitorList);*/
            exitAdapter.notifyDataSetChanged();
            recyclervw_exit.setVisibility(View.VISIBLE);
            tv_nodata_exit.setVisibility(View.GONE);

        }else {

            recyclervw_exit.setVisibility(View.GONE);
            tv_nodata_exit.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void exitStatus(String message) {

        activity.showToastMessage(activity, message);
        initData();
    }

    public void callapii(int pos) {

        if (pos == 1) {
            Log.e("", "TAB INPUT::" + pos);
            initData();
        }
    }


    @OnClick(R.id.tv_sorttitle_exit)
    public void sortbytime() {
        exitAdapter.visitorList = reverse(exitAdapter.visitorList);
        exitAdapter.notifyDataSetChanged();

    }
    static <T> List<T> reverse(final List<T> list) {
        final List<T> result = new ArrayList<>(list);
        Collections.reverse(result);
        return result;
    }
    @Override
    public void callExitApi(String role, String entry_id,String invite_id) {

        activity.showProgress("Please wait....");
        exitInteractor.visitorExit(activity.loginResponse.getData().getSecurity_person_id(), role, entry_id,activity,invite_id);
    }
}
