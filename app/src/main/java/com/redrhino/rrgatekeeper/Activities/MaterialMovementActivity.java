package com.redrhino.rrgatekeeper.Activities;

import android.app.Dialog;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.text.Html;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.viewpager.widget.ViewPager;

import com.airbnb.lottie.LottieAnimationView;
import com.google.android.material.tabs.TabLayout;
import com.redrhino.rrgatekeeper.Adapters.MaterialMovementTabAdapter;
import com.redrhino.rrgatekeeper.BaseActivity;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.AlertsResponse;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.EntryExitResponse;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.LoginResponse;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.ScanQRResponse;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.UserProfileResponse;
import com.redrhino.rrgatekeeper.R;
import com.redrhino.rrgatekeeper.ServerResponses.HomePageInteractor;
import com.redrhino.rrgatekeeper.ServerResponses.MaterialMovementInteractor;
import com.redrhino.rrgatekeeper.Utils.Constants;

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

public class MaterialMovementActivity extends BaseActivity implements MaterialMovementInteractor.MaterialMovementListener {

    public LoginResponse loginResponse;

    @BindView(R.id.tv_earning)
    TextView tv_earning;

    @BindView(R.id.img_back)
    ImageView img_back;

    @BindView(R.id.img_add)
    ImageView img_add;

    @BindView(R.id.tv_title)
    TextView tv_title;


    @BindView(R.id.tb_earning)
    TabLayout tb_earning;

    @BindView(R.id.vp_earning)
    ViewPager vp_earning;

    MaterialMovementTabAdapter tabAdapter;



    LottieAnimationView gif;
    public final int REQ_ADD_SPECIALREQ = 154;
    private static final int TIME_INTERVAL = 10000; // # milliseconds, desired time passed between two back presses.
    private long mBackPressed;


    private List<Long> sorteddates = new ArrayList<>();
    private Dialog dialog;
    private int tabposition;
    public MaterialMovementInteractor homePageInteractor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_materialmoment);

        setReferences();


    }
    @Override
    protected void onResume() {
        super.onResume();

        IntentFilter intentFilter = new IntentFilter(Constants.FOREGROUND_NOTIFICATION);
//        registerReceiver(mFroregroundNotification, intentFilter);
    }
    @Override
    protected void onPause() {
        super.onPause();
//        new Handler().postDelayed(new Runnable() {
//            @Override
//            public void run() {
//
//
//                try {
//                    unregisterReceiver(mFroregroundNotification);
//                }catch (Exception e){}
//
//            }}, 1000);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        try {
//            unregisterReceiver(mFroregroundNotification);
        }catch (Exception e){}
    }


    private void setReferences() {


        ButterKnife.bind(this);
        homePageInteractor = new MaterialMovementInteractor(this);
        homePageInteractor.setListener(this);
        loginResponse = userPrefs.getLoginResponse();
        img_add.setVisibility(View.GONE);
        tv_title.setText(getString(R.string.materialmovement));

        tb_earning.addTab(tb_earning.newTab().setText("Material In Request"));
        tb_earning.addTab(tb_earning.newTab().setText("Material Out Request"));
        vp_earning.addOnPageChangeListener(new TabLayout.TabLayoutOnPageChangeListener(tb_earning));
        tb_earning.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                vp_earning.setCurrentItem(tab.getPosition());
                tabposition=tab.getPosition();
            }
            @Override
            public void onTabUnselected(TabLayout.Tab tab) {
            }

            @Override
            public void onTabReselected(TabLayout.Tab tab) {
            }
        });
        tabAdapter = new MaterialMovementTabAdapter(getSupportFragmentManager(),tb_earning.getTabCount());
        vp_earning.setAdapter(tabAdapter);
        String s = "<u>Add</u>";



        img_back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
onBackPressed();            }
        });
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
//
//            tv_view_toolbar.setText(Html.fromHtml(s, Html.FROM_HTML_MODE_COMPACT));
//
//        } else {
//
//            tv_view_toolbar.setText(Html.fromHtml(s));
//        }

//        materialInRequestInteractor = new MaterialInRequestInteractor(MaterialInRequestActivity.this);
//        materialInRequestInteractor.setListener(this);


        mBackPressed = System.currentTimeMillis();
//        swipe_speclreq.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
//            @Override
//            public void onRefresh() {
//                if (mBackPressed + TIME_INTERVAL > System.currentTimeMillis()) {
//
//                    swipe_speclreq.setRefreshing(false);
//
//                } else {
//
//                    initData();
//                }
//                mBackPressed = System.currentTimeMillis();
//            }
//        });


//        initRecyclerview();
//        initData();
    }

//    private void initRecyclerview() {
//        try {
//            LinearLayoutManager linearLayoutManager = new LinearLayoutManager(MaterialInRequestActivity.this);
//            linearLayoutManager.setOrientation(RecyclerView.VERTICAL);
//            recyclerview_speclreq.setLayoutManager(linearLayoutManager);
//            recyclerview_speclreq.addItemDecoration(new SpaceItemDecoration(8));
//            materialInRequestAdapter = new MaterialInRequestAdapter(specialReqList,MaterialInRequestActivity.this);
//            recyclerview_speclreq.setAdapter(materialInRequestAdapter);
//
//
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }






//    @OnClick(R.id.ib_back_toolbar)
//    public void nav_back() {
//
//        hideKeypad(MaterialMovementActivity.this);
//        finish();
//    }
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_ADD_SPECIALREQ) {

            if (resultCode == RESULT_OK) {

//                initData();

            }
        }
    }

    @Override
    public void onFailure() {
        hideProgress();
        showToastMessage(getApplicationContext(), "Something went wrong. Please try again.");

    }

    @Override
    public void onFailure(String fromblock, String message) {
        hideProgress();
        showToastMessage(getApplicationContext(), message);
    }

    @Override
    public void bindProfile(UserProfileResponse userProfileResponse) {

    }

    @Override
    public void checkIn(String message, String id, String name, String type) {

    }

    @Override
    public void validatePasscode(EntryExitResponse entryExitResponse) {

    }

    @Override
    public void onScanQR(ScanQRResponse scanQRResponse) {

    }
}
