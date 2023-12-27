package com.redrhino.rrgatekeeper.notifications;

import android.app.ProgressDialog;
import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.gson.Gson;
import com.redrhino.rrgatekeeper.Activities.HomepageActivity;
import com.redrhino.rrgatekeeper.Adapters.EmptyDataAdapter;
import com.redrhino.rrgatekeeper.Components.SpaceItemDecoration;
import com.redrhino.rrgatekeeper.R;
import com.redrhino.rrgatekeeper.Utils.SharedPreference;
import com.redrhino.rrgatekeeper.WebUtils.Apiclient;
import com.redrhino.rrgatekeeper.notifications.model.NotiData;
import com.redrhino.rrgatekeeper.notifications.model.NotificationsResponse;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import butterknife.BindView;
import butterknife.ButterKnife;

public class NotificationFragment extends Fragment implements NotificationClick {

    @BindView(R.id.rcvNotifications)
    RecyclerView rcvNotifications;

    @BindView(R.id.swipe_notifctns)
    SwipeRefreshLayout swipe_notifctns;

    RequestQueue requestQueue;

    NotificationClick notificationClick;

    HomepageActivity activity;

    TextView tv_nodata_notifctns;



    private long mBackPressed;
    private static final int TIME_INTERVAL = 5000; // # milliseconds, desired time passed between two refreshes

   // List<PendingGuestRequestsItem> pendingGuestRequestsItemList;

    ProgressDialog progressDialog;


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_notification, container, false);

        if (getActivity() != null) {
            activity = (HomepageActivity) getActivity();
        }

        setUp(view);
        tv_nodata_notifctns = view.findViewById(R.id.tv_nodata_notifctns);
        setOnClickListeners();
        return view;
    }


    private void setOnClickListeners() {

        rcvNotifications.setLayoutManager(new LinearLayoutManager(getActivity()));
        rcvNotifications.addItemDecoration(new SpaceItemDecoration(12));
        mBackPressed = System.currentTimeMillis();



        swipe_notifctns.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() {
            @Override
            public void onRefresh() {

                if (mBackPressed + TIME_INTERVAL > System.currentTimeMillis()) {

                    swipe_notifctns.setRefreshing(false);

                } else {

                    String sec_id =  SharedPreference.getStringPreference(getActivity(),"SECURITYID");
                    String site_id =  SharedPreference.getStringPreference(getActivity(),"SITEID");


                    getNotifications(sec_id,site_id);
                }
                mBackPressed = System.currentTimeMillis();
            }
        });

    }

    private void setUp(View view) {

        ButterKnife.bind(this,view);
        requestQueue = Volley.newRequestQueue(getActivity());

        notificationClick = this;

        RecyclerView.LayoutManager layoutManager = new LinearLayoutManager(getActivity(),LinearLayoutManager.VERTICAL,false);
        rcvNotifications.setLayoutManager(layoutManager);

        String sec_id =  SharedPreference.getStringPreference(getActivity(),"SECURITYID");
        String site_id =  SharedPreference.getStringPreference(getActivity(),"SITEID");


        getNotifications(sec_id,site_id);

    }

    @Override
    public void onResume() {
        super.onResume();

    //    Toast.makeText(activity, "Hello", Toast.LENGTH_SHORT).show();
    }

    public void getNotifications(String securityPersionId,String site_id) {

     //   Toast.makeText(activity, "Hello", Toast.LENGTH_SHORT).show();

       // String url = "http://versatilemobitech.mobi/redrhino/api/notifications";
        String url = Apiclient.BASE_URL + "notifications";

    //    Log.e("jvhbfhvbfvfb","sec id  "+activity.loginResponse.getData().getSecurity_person_id());
     //   Log.e("jvhbfhvbfvfb","site id  "+activity.loginResponse.getData().getSite_id());


 //       Log.e("jvhbfhvbfvfb","SEC ID id  "+ Apputils.getPref(getString(R.string.pref_security_person_id), getActivity()));
   ///     Log.e("jvhbfhvbfvfb","Site id ff "+ Apputils.getPref(getString(R.string.pref_site_id), getActivity()));


        Log.e("jvhbfhvbfvfb","Site id ff New  "+ securityPersionId);
        Log.e("jvhbfhvbfvfb","Site id ff "+ site_id);

//        String securityPersionId= SharedPreference.getStringPreference(getActivity(),"SECURITYID");
//        String site_id = SharedPreference.getStringPreference(getActivity(),"SITEID");

        showProgress("Please wait...");

        StringRequest stringRequest = new StringRequest(Request.Method.POST, url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {


                        hideProgress();
                        Log.e("vbfhvfvbfv","res "+response.toString());

                        NotificationsResponse notificationsResponse = new Gson().fromJson(response.toString(),NotificationsResponse.class);

                      //  List<NotificationsResponse.Data> notilist1 = notificationsResponse.getData();

//                        Collections.sort(notilist1, new Comparator<NotificationsResponse.Data>() {
//                            DateFormat f = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
//                            @Override
//                            public int compare(NotificationsResponse.Data lhs, NotificationsResponse.Data rhs) {
//                                try {
//                                    Date d1=f.parse(lhs.getCreated_time());
//                                    Date d2=f.parse(rhs.getCreated_time());
//                                    return d1.compareTo(d2);
//                                } catch (ParseException e) {
//                                    throw new IllegalArgumentException(e);
//                                }
//                            }
//                        });
//
//                        Collections.reverse(notilist1);


                        List<com.redrhino.rrgatekeeper.notifications.model.NotiData> notilist = new ArrayList<>();

                        List<NotificationsResponse.PendingGuestRequests> pending_guest_requests= notificationsResponse.getPending_guest_requests();


                        if(pending_guest_requests!=null && pending_guest_requests.size()>0){

                            Collections.sort(pending_guest_requests, new Comparator<NotificationsResponse.PendingGuestRequests>() {
                                DateFormat f = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
                                @Override
                                public int compare(NotificationsResponse.PendingGuestRequests lhs, NotificationsResponse.PendingGuestRequests rhs) {
                                    try {
                                        Date d1=f.parse(lhs.getEntry_time());
                                        Date d2=f.parse(rhs.getEntry_time());
                                        return d1.compareTo(d2);
                                    } catch (ParseException e) {
                                        throw new IllegalArgumentException(e);
                                    }
                                }
                            });
                            Collections.reverse(pending_guest_requests);
                            for(int i=0;i<pending_guest_requests.size();i++) {
                                NotificationsResponse.PendingGuestRequests pendingGuestRequests1 = pending_guest_requests.get(i);
                                com.redrhino.rrgatekeeper.notifications.model.NotiData notiData = new com.redrhino.rrgatekeeper.notifications.model.NotiData();
                                notiData.setNoti_type("guest");
                          //      notiData.setVisitor_id(pendingGuestRequests1.getVisitor_id());
                                notiData.setNotification_id(pendingGuestRequests1.getNotification_id());
                                notiData.setRole(pendingGuestRequests1.getRole());
                                notiData.setVisitor_name(pendingGuestRequests1.getVisitor_name());
                                notiData.setCountry_code(pendingGuestRequests1.getCountry_code());
                                notiData.setVisitor_mobile(pendingGuestRequests1.getVisitor_mobile());
                                notiData.setVehicle_number(pendingGuestRequests1.getVehicle_number());
                                notiData.setPicture(pendingGuestRequests1.getPicture());
                                notiData.setEntry_time(pendingGuestRequests1.getEntry_time());
                                notiData.setExit_time(pendingGuestRequests1.getExit_time());
                                notiData.setStatus(pendingGuestRequests1.getStatus());
                                notiData.setVisitor_type(pendingGuestRequests1.getVisitor_type());
                                notiData.setPurpose_of_visit(pendingGuestRequests1.getPurpose_of_visit());
                                notiData.setPasscode(pendingGuestRequests1.getPasscode());
                                notiData.setSecurity_person_id(pendingGuestRequests1.getSecurity_person_id());
                                notiData.setInvite_id(pendingGuestRequests1.getInvite_id());
                                notiData.setResident_name(pendingGuestRequests1.getResident_name());
                                notiData.setReject_reason(pendingGuestRequests1.getReject_reason());
                                notiData.setBlock_department_name(pendingGuestRequests1.getBlock_department_name());
                                notiData.setProperty_number(pendingGuestRequests1.getProperty_number());
                                notilist.add(notiData);
                            }

                        }

                        List<NotificationsResponse.PendingChildRequests> pending_child_requests = notificationsResponse.getPending_child_requests();


                        if(pending_child_requests!=null && pending_child_requests.size()>0){

                            Collections.sort(pending_child_requests, new Comparator<NotificationsResponse.PendingChildRequests>() {
                                DateFormat f = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss");
                                @Override
                                public int compare(NotificationsResponse.PendingChildRequests lhs, NotificationsResponse.PendingChildRequests rhs) {
                                    try {
                                        Date d1=f.parse(lhs.getCreated_time());
                                        Date d2=f.parse(rhs.getCreated_time());
                                        return d1.compareTo(d2);
                                    } catch (ParseException e) {
                                        throw new IllegalArgumentException(e);
                                    }
                                }
                            });
                            Collections.reverse(pending_child_requests);
                            for(int i=0;i<pending_child_requests.size();i++) {
                                NotificationsResponse.PendingChildRequests pendingChildRequests1 = pending_child_requests.get(i);
                                com.redrhino.rrgatekeeper.notifications.model.NotiData notiData = new com.redrhino.rrgatekeeper.notifications.model.NotiData();
                                notiData.setNoti_type("child");
                                notiData.setChild_safety_id(pendingChildRequests1.getChild_safety_id());
                                notiData.setAccompanied_with(pendingChildRequests1.getAccompanied_with());
                                notiData.setChild_name(pendingChildRequests1.getChild_name());
                                notiData.setMessage(pendingChildRequests1.getMessage());
                                notiData.setDate(pendingChildRequests1.getDate());
                                notiData.setCreated_time(pendingChildRequests1.getCreated_time());
                                notiData.setChild_status(pendingChildRequests1.getStatus());
                                notiData.setChild_security_person_id(pendingChildRequests1.getSecurity_person_id());
                                notiData.setLocation_name(pendingChildRequests1.getLocation_name());
                                notiData.setStatus(pendingChildRequests1.getStatus());
                                notiData.setResident_name(pendingChildRequests1.getResident_name());
                                notiData.setChild_photo(pendingChildRequests1.getChild_photo());

                                Log.e("hvbfvbfbvhbfv","fragment  "+pendingChildRequests1.getResident_name());

                                notilist.add(notiData);
                            }
                        }


//                        if (notilist1!=null && notilist1.size()>0)
//                        {
//                            for(int i=0;i<notilist1.size();i++) {
//                                NotificationsResponse.Data notiresponsedata = notilist1.get(i);
//                                com.versatilemobitech.redrhino_gatekeeper.notifications.model.NotiData notiData = new com.versatilemobitech.redrhino_gatekeeper.notifications.model.NotiData();
//                                notiData.setNoti_type("notification");
//                                notiData.setNoti_status(notiresponsedata.getStatus());
//                                notiData.setNoti_created_time(notiresponsedata.getCreated_time());
//                                notiData.setNotification_description(notiresponsedata.getNotification_description());
//                                notiData.setNotification_title(notiresponsedata.getNotification_title());
//                                notiData.setReceiver_role(notiresponsedata.getReceiver_role());
//                                notiData.setReceiver_id(notiresponsedata.getReceiver_id());
//                                notiData.setSender_role(notiresponsedata.getSender_role());
//                                notiData.setSender_id(notiresponsedata.getSender_id());
//                                notiData.setSite_id(notiresponsedata.getSite_id());
//                                notiData.setNotification_id(notiresponsedata.getNotification_id());
//                                notilist.add(notiData);
//                            }
//
//                        }

//                        NotificationAdapter notificationAdapter = new NotificationAdapter(getActivity(),notilist,notificationClick);
//                        rcvNotifications.setAdapter(notificationAdapter);


                        if (notilist!=null && notilist.size()>0)
                        {
                            NotificationAdapter notificationAdapter = new NotificationAdapter(getActivity(),notilist,notificationClick);
                            rcvNotifications.setAdapter(notificationAdapter);
                            swipe_notifctns.setRefreshing(false);
                        }
                        else
                        {
                            tv_nodata_notifctns.setVisibility(View.VISIBLE);
                          //  rcvNotifications.setAdapter(new EmptyDataAdapter(getActivity(),"No notifications found",R.drawable.no_data_available,1));
                        }


                    }
                }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                hideProgress();
                Toast.makeText(activity, "Something went wrong in server", Toast.LENGTH_SHORT).show();
                Log.e("vbfhvfvbfv","error "+error.toString());
            }
        })
        {
            @Override
            protected Map<String, String> getParams() throws AuthFailureError {
                Map<String,String> params = new HashMap<>();
                params.put("site_id",site_id);
                params.put("security_person_id",securityPersionId);
                return params;
            }
        };

        try {
            requestQueue.add(stringRequest);
        }catch (Exception e)
        {
            e.printStackTrace();
        }




    }

    public void callapii(int position) {



        if (position == 3) {
            Log.e("", "TAB INPUT::" + position);
           // initData();
        }

//        getNotifications();


    }

    @Override
    public void NotificationClick(String notificationType, NotiData notiData) {

        Log.e("hfbvbfbvfvbf","jfvhfvbf "+new Gson().toJson(notiData));
        Log.e("hfbvbfbvfvbf","jfvhfvbf id  "+notiData.getNotification_id());
        Log.e("hfbvbfbvfvbf","noti type "+notiData.getNoti_type());
        Log.e("hfbvbfbvfvbf","status  "+notiData.getStatus());

      //  Toast.makeText(getActivity(), ""+notificationType, Toast.LENGTH_SHORT).show();
      //  RemoteMessage remoteMessage = (RemoteMessage) extras.getParcelable("remoteMessage");


        if (notiData.getNoti_type().equalsIgnoreCase("guest"))
        {
            if (notiData.getStatus().equalsIgnoreCase("Approved"))
            {
                ((HomepageActivity)getActivity()).seekAcceptedDialogeNew(false,notiData, Integer.parseInt(notiData.getNotification_id()));
            }
            else if (notiData.getStatus().equalsIgnoreCase("Rejected"))
            {
                ((HomepageActivity)getActivity()).seekRejectedDialogeNew(false,notiData, Integer.parseInt(notiData.getNotification_id()));
            }
            else
            {
                Toast.makeText(activity, "No action ", Toast.LENGTH_SHORT).show();
            }

        }
        else if (notiData.getNoti_type().equalsIgnoreCase("child"))
        {

          //  Toast.makeText(activity, "Work in progress", Toast.LENGTH_SHORT).show();

            if (notiData.getStatus().equalsIgnoreCase("Authorized"))
            {
                ((HomepageActivity)getActivity()).seekChildAcceptedDialogeNew(false,notiData, Integer.parseInt(notiData.getChild_safety_id()));
            }
            else if (notiData.getStatus().equalsIgnoreCase("Declined"))
            {
               ((HomepageActivity)getActivity()).seekChildRejectedDialogeNew(false,notiData, Integer.parseInt(notiData.getChild_safety_id()));
            }
            else
            {
            //    Toast.makeText(activity, "No action ", Toast.LENGTH_SHORT).show();
            }


        }


    }




    public void showProgress(String message) {

        try {
            progressDialog = new ProgressDialog(getActivity(), R.style.DatePickerDialogTheme);
            progressDialog.setMessage(message);
            progressDialog.setProgressStyle(ProgressDialog.STYLE_SPINNER);
            progressDialog.setCancelable(false);
            progressDialog.setCanceledOnTouchOutside(false);
            progressDialog.show();
        }catch (Exception e)
        {
            e.printStackTrace();
        }

    }

    public void hideProgress() {

        progressDialog.dismiss();
    }

}