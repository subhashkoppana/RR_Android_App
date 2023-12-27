package com.redrhino.rrgatekeeper.Fragments;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Filter;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.redrhino.rrgatekeeper.Activities.HomepageActivity;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.DeliveryUpdateResponse;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.ModelPropertyUserList;
import com.redrhino.rrgatekeeper.R;
import com.redrhino.rrgatekeeper.Utils.Apputils;
import com.redrhino.rrgatekeeper.Utils.CustomEditText;
import com.redrhino.rrgatekeeper.WebUtils.ApiService;
import com.redrhino.rrgatekeeper.WebUtils.Apiclient;

import java.util.ArrayList;
import java.util.List;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import butterknife.BindView;
import butterknife.ButterKnife;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class DeliveredToFragment extends DialogFragment {


    private Listener mListener;

    public void setListener(Listener listener) {
        mListener = listener;
    }

    public static interface Listener {
        void returnData(String outtime,int position);
    }


    private HomepageActivity homePageActivity;
    private Context mContext;

    @BindView(R.id.spinner_delivery)
    CustomEditText spinnerDelivery;

    @BindView(R.id.constraint_submit)
    RelativeLayout constraintSubmit;

    @BindView(R.id.img_close)
    ImageView imgClose;

    @BindView(R.id.tvsubmit)
    TextView tvSubmit;

    private int position;
    private String propertyUnitId="",residentPackageId="";
    private List<ModelPropertyUserList.Datum> propertyUserList;
    private String userID="",roleId="";
    private ArrayList<String> deliveryList;
    private int selecteddeliveryListposition;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
       // setStyle(STYLE_NO_TITLE, R.style.DialogTheme_transparent);

    }


    @Override
    public void onStart() {
        super.onStart();
        if(Apputils.getPref(getString(R.string.pref_packagelist),mContext).equalsIgnoreCase("1")){
            homePageActivity.showProgress(getResources().getString(R.string.loading));
            Apputils.setPref(getResources().getString(R.string.pref_packagelist),"0",homePageActivity);
        }
    }



    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        getDialog().getWindow().setBackgroundDrawableResource(R.drawable.bg_corner_dialog);

        return inflater.inflate(R.layout.fragment_deliveredto, container, false);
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


        Bundle bundle=this.getArguments();
        if(bundle!=null){
            position=bundle.getInt("position");
            propertyUnitId=bundle.getString("property_unit_id");
            residentPackageId=bundle.getString("resident_package_id");
        }

        imgClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });

        constraintSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dismiss();
            }
        });

        tvSubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String name = spinnerDelivery.getText().toString().trim();

                Log.e("bvhfbvfvbfvfv","fhbhfvbhfb "+name);

                if (name.isEmpty())
                {
                    Toast.makeText(homePageActivity, "Please select list", Toast.LENGTH_SHORT).show();
                }
                else
                {
                    deliverPackage();
                }
//                if(spinnerDelivery.getSelectedItemPosition()==0){
//                    Toast.makeText(mContext,getString(R.string.select_deliveryoption),Toast.LENGTH_SHORT).show();
//                    return;
//                }
//                deliverPackage();
            }
        });


        getPropertyUserList();
    }

    private void deliverPackage() {
        homePageActivity.showProgress(getResources().getString(R.string.loading));
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(Apiclient.BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        userID=propertyUserList.get(selecteddeliveryListposition).getUserId();
        roleId=propertyUserList.get(selecteddeliveryListposition).getRoleId();

        ApiService service = retrofit.create(ApiService.class);
        final Call<DeliveryUpdateResponse> call;
        call = service.deliverPackage(residentPackageId,userID,roleId,homePageActivity.loginResponse.getData().getSecurity_person_id());
        call.enqueue(new Callback<DeliveryUpdateResponse>() {
            @Override
            public void onResponse(Call<DeliveryUpdateResponse> call, Response<DeliveryUpdateResponse> response) {
                homePageActivity.hideProgress();
                DeliveryUpdateResponse deliveryUpdateResponse = response.body();
                if(deliveryUpdateResponse!=null) {
                if(!response.body().getAuth_token().equals(homePageActivity.loginResponse.getAuth_token())){


                        homePageActivity.homePageInteractor.logout1(homePageActivity.loginResponse.getData().getSecurity_person_id());

                }
                Toast.makeText(mContext,response.body().getMessage(),Toast.LENGTH_SHORT).show();
                dismiss();
                if(response.body().getStatus()==200){
                    if (mListener != null) {
                        mListener.returnData(response.body().getOut_time(),position);
                    }
                }
                }else {
                    Toast.makeText(homePageActivity, "Something went wrong. Please try again.", Toast.LENGTH_SHORT).show();

                }
            }

            @Override
            public void onFailure(Call<DeliveryUpdateResponse> call, Throwable t) {
                homePageActivity.hideProgress();
            }


        });
    }

    private void getPropertyUserList() {

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(Apiclient.BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        ApiService service = retrofit.create(ApiService.class);
        final Call<ModelPropertyUserList> call;
        call = service.getPropertyUserList(propertyUnitId,homePageActivity.loginResponse.getData().getSecurity_person_id());
        call.enqueue(new Callback<ModelPropertyUserList>() {
            @Override
            public void onResponse(Call<ModelPropertyUserList> call, Response<ModelPropertyUserList> response) {
                homePageActivity.hideProgress();
                ModelPropertyUserList entryExitResponse = response.body();
                if(entryExitResponse!=null) {
                if(!response.body().getAuth_token().equals(homePageActivity.loginResponse.getAuth_token())){


                        homePageActivity.homePageInteractor.logout1(homePageActivity.loginResponse.getData().getSecurity_person_id());

                }
                if(response.body().getStatus()==200) {
                    propertyUserList = response.body().getData();

                    deliveryList = new ArrayList<>();

                    for (int i = 0; i < propertyUserList.size(); i++) {
                        deliveryList.add(propertyUserList.get(i).getUserName());
                    }


                    spinnerDelivery.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            Dialog dialog = new Dialog(mContext);
                            LayoutInflater inflater = LayoutInflater.from(mContext);
                            View view1 = inflater.inflate(R.layout.searchable_spinner, null);
                            ListView listView = view1.findViewById(R.id.listView);
                            CustomEditText searchView = view1.findViewById(R.id.spinner_search_bar);
                            TextView tv_nodata = view1.findViewById(R.id.tv_nodata);

                            if(deliveryList.size()>0) {

                                searchView.setVisibility(View.VISIBLE);
                                listView.setVisibility(View.VISIBLE);
                                tv_nodata.setVisibility(View.GONE);

                                final ArrayAdapter<String> stringArrayAdapter = new ArrayAdapter<String>(mContext,
                                        R.layout.spinner_item_dropdown, deliveryList);
                                listView.setAdapter(stringArrayAdapter);
                                listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                                    @Override
                                    public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {

                                        homePageActivity.hideKeypad(homePageActivity);
                                        selecteddeliveryListposition = deliveryList.indexOf(stringArrayAdapter.getItem(i));
                                        spinnerDelivery.setText(deliveryList.get(selecteddeliveryListposition));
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


                }else{
                    Toast.makeText(homePageActivity,response.body().getMessage(),Toast.LENGTH_SHORT).show();
                    dismiss();
                }

                }else {
                    Toast.makeText(homePageActivity, "Something went wrong. Please try again.", Toast.LENGTH_SHORT).show();

                }

            }

            @Override
            public void onFailure(Call<ModelPropertyUserList> call, Throwable t) {
                homePageActivity.hideProgress();
            }


        });
    }

}
