package com.redrhino.rrgatekeeper.Fragments;

import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.os.Handler;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.RequestOptions;
import com.bumptech.glide.request.target.Target;
import com.redrhino.rrgatekeeper.Activities.ChangePasswordActivity;
import com.redrhino.rrgatekeeper.Activities.HomepageActivity;
import com.redrhino.rrgatekeeper.Components.MessageAlertdialog;
import com.redrhino.rrgatekeeper.LocalPreferences.UserPrefs;
import com.redrhino.rrgatekeeper.ModelClasses.Profile;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.EntryExitResponse;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.LoginResponse;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.ScanQRResponse;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.UserProfileResponse;
import com.redrhino.rrgatekeeper.R;
import com.redrhino.rrgatekeeper.ServerResponses.HomePageInteractor;
import com.redrhino.rrgatekeeper.Utils.Apputils;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

public class ProfileFragment extends Fragment implements HomePageInteractor.HomePageListener {


    @BindView(R.id.tv_changepswd_profile)
    TextView tv_changepswd_profile;

    @BindView(R.id.tv_addrs1_profile)
    TextView tv_addrs1_profile;

    @BindView(R.id.tv_detailadrs_profile)
    TextView tv_detailadrs_profile;

    @BindView(R.id.civ_profilebgnd)
    ImageView civ_profilebgnd;

    @BindView(R.id.iv_userpic_profile)
    ImageView iv_userpic_profile;

    @BindView(R.id.tv_name_profile)
    TextView tv_name_profile;

    @BindView(R.id.tv_mobile_profile)
    TextView tv_mobile_profile;

    @BindView(R.id.tv_userid_profile)
    TextView tv_userid_profile;

    @BindView(R.id.tv_email_profile)
    TextView tv_email_profile;

    @BindView(R.id.img_back)
    ImageView img_back;

    @BindView(R.id.tv_title)
    TextView tv_title;

    @BindView(R.id.img_add)
    ImageView img_add;

    HomepageActivity activity;
    HomePageInteractor homePageInteractor;
    Profile profile;

    private HomepageActivity homePageActivity;


    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_profile, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);
        ButterKnife.bind(this, view);
        activity = (HomepageActivity) getActivity();
        homePageInteractor = new HomePageInteractor(activity);
        homePageInteractor.setListener(this);



        img_add.setVisibility(View.GONE);
        tv_title.setText("Profile");


        img_back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                homePageActivity.removeFragment();
            }
        });

        initData();

//        profile = UserPrefs.getInstance(activity).getProfile();
//        if (profile != null && profile.getName() != null) {
//            setdata(profile);
//        }


    }

    @OnClick(R.id.tv_changepswd_profile)
    public void nav_changepswrd() {
        Intent i = new Intent(getActivity(), ChangePasswordActivity.class);
        i.putExtra("from", "profile");
        startActivity(i);
    }


    private void initData() {

        if (getActivity() != null) {
            homePageActivity = (HomepageActivity) getActivity();
        }


        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                if (activity != null) {
                    activity.showProgress("Please wait...");
                    homePageInteractor.getProfile(activity.loginResponse.getData().getSecurity_person_id());
                }
            }
        }, 500);

    }

    @OnClick(R.id.tv_logout)
    public void logout() {
        String title = "<font color='red'>RED RHINO</font>";
        MessageAlertdialog messageAlertdialog = MessageAlertdialog.getInstance();
        messageAlertdialog.displayAlertdialog(activity, title, getString(R.string.alert_logout), getString(R.string.yes), getString(R.string.alert_no));
        messageAlertdialog.setPostitiveListener(new MessageAlertdialog.PostitiveListener() {
            @Override
            public void onPositivebuttonClick() {

                homePageInteractor.logout(activity.loginResponse.getData().getSecurity_person_id());

            }
        });
        messageAlertdialog.setNegativeListener(new MessageAlertdialog.NegativeListener() {
            @Override
            public void onNegativebuttonClick() {

            }
        });


    }

    @Override
    public void onFailure() {

        activity.hideProgress();
        activity.showToastMessage(activity, "Something went wrong. Please try again.");
    }

    @Override
    public void onFailure(String fromblock, String message) {

        activity.hideProgress();
        activity.showToastMessage(activity, message);
    }


    @Override
    public void bindProfile(UserProfileResponse userProfileResponse) {
        activity.hideProgress();
        profile = userProfileResponse.getData();
        UserPrefs.getInstance(activity).setProfile(profile);
        setdata(profile);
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

    public void callapii(int pos) {

        if (pos == 3) {
            initData();
        }
    }

    private void setdata(Profile profile) {


        tv_addrs1_profile.setText(activity.loginResponse.getData().getSite_name());
        tv_detailadrs_profile.setText(activity.loginResponse.getData().getSite_address());
        tv_name_profile.setText(profile.getName());
        tv_mobile_profile.setText(String.format("+%s %s", profile.getCountry_code(), profile.getMobile()));
        if (!Apputils.isEmpty(profile.getEmail())) {
            tv_email_profile.setVisibility(View.VISIBLE);
            tv_email_profile.setText(profile.getEmail());
        } else
            tv_email_profile.setVisibility(View.GONE);
        tv_userid_profile.setText(String.format("ID NO: #%s", profile.getSecure_id()));
        LoginResponse lr = activity.loginResponse;
        lr.getData().setPicture(profile.getPicture());
        activity.userPrefs.setLoginResponse(lr);
        if (!profile.getPicture().isEmpty()) {
            activity.loginResponse.getData().setPicture(profile.getPicture());
            Glide.with(activity).load(profile.getPicture()).placeholder(R.color.color_lightgrey).addListener(new RequestListener<Drawable>() {

                @Override
                public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<Drawable> target, boolean isFirstResource) {

                    Log.e("GLIDE Exception", e.getMessage());
                    iv_userpic_profile.setVisibility(View.VISIBLE);
                    return false;
                }

                @Override
                public boolean onResourceReady(Drawable resource, Object model, Target<Drawable> target, DataSource dataSource, boolean isFirstResource) {

                    iv_userpic_profile.setVisibility(View.GONE);
                    return false;
                }
            })
                    .apply(RequestOptions.circleCropTransform()).into(civ_profilebgnd);
        } else {
            iv_userpic_profile.setVisibility(View.VISIBLE);
        }
    }
}
