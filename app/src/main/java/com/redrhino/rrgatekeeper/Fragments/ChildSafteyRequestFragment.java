package com.redrhino.rrgatekeeper.Fragments;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Filter;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.redrhino.rrgatekeeper.Activities.HomepageActivity;
import com.redrhino.rrgatekeeper.ModelClasses.Requests.SeekChildAuthenticationRequest;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.ModelAccBy;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.ModelPropertyList;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.ModelResidentList;
import com.redrhino.rrgatekeeper.R;
import com.redrhino.rrgatekeeper.Utils.Apputils;
import com.redrhino.rrgatekeeper.Utils.CustomEditText;
import com.redrhino.rrgatekeeper.WebUtils.ApiService;
import com.redrhino.rrgatekeeper.WebUtils.Apiclient;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;
import butterknife.BindView;
import butterknife.ButterKnife;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ChildSafteyRequestFragment extends DialogFragment {
    private HomepageActivity homePageActivity;
    private Context mContext;

    @BindView(R.id.spinner_resident)
    CustomEditText spinnerResident;

    @BindView(R.id.spinner_property)
    CustomEditText spinnerProperty;

    @BindView(R.id.spinner_childlist)
    CustomEditText spinnerChildList;

    @BindView(R.id.spinner_acc_by)
    CustomEditText spinnerAccBy;

    @BindView(R.id.tvsubmit)
    TextView tvsubmit;

    @BindView(R.id.img_close)
    ImageView imgClose;

    @BindView(R.id.edtdescription)
    CustomEditText edtdescription;

    private List<ModelResidentList.Datum> mainResList;
    private List<ModelPropertyList.Datum> propertyList;
    private List<ModelAccBy.Datum> accbyList;
    private List<ModelResidentList.Datum> childList;
    private List<ModelResidentList.Datum> resList;
    private ArrayList<String> property;
    private int selectedPropertyposition = -1;
    private int selectedResidentposition = -1;
    private int selectedChildposition = -1;
    private int selectedAccByposition = -1;
    private ArrayList<String> spinnerResListArray;
    private ArrayList<String> spinnerChildListArray;
    private ArrayList<String> accList;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // setStyle(STYLE_NO_TITLE, R.style.DialogTheme_transparent);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        getDialog().getWindow().setBackgroundDrawableResource(R.drawable.bg_corner_dialog);

        return inflater.inflate(R.layout.fragment_childsafetyfilter, container, false);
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
        imgClose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent();
                intent.putExtra("item", "notadded");
                getTargetFragment().onActivityResult(
                        getTargetRequestCode(), 123, intent);
                dismiss();
            }
        });


        spinnerProperty.setHint("Choose "+homePageActivity.loginResponse.getData().getSecond_level_name()+" *");
        spinnerResident.setHint("Choose "+homePageActivity.loginResponse.getData().getUser_field()+" *");
        spinnerChildList.setHint(getResources().getString(R.string.choosechildnewm));
        spinnerAccBy.setHint(getResources().getString(R.string.accompaniedby));
        tvsubmit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(selectedPropertyposition==-1){
                    homePageActivity.showToastMessage(getContext(),"Please select "+ homePageActivity.loginResponse.getData().getSecond_level_name());
                    return;
                }

                if(selectedResidentposition==-1){
                    Toast.makeText(mContext, "Please select"+homePageActivity.loginResponse.getData().getUser_field()+" name",Toast.LENGTH_SHORT).show();
                    return;
                }

                if(selectedChildposition==-1){
                    homePageActivity.showToastMessage(getContext(),getString(R.string.select_childname));
                    return;
                }

                if(edtdescription.getText().toString().trim().length()==0){
                    edtdescription.setError(getString(R.string.error_description));
                    edtdescription.requestFocus();
                    return;
                }

                if (childList.size() == 0 ) {
                    homePageActivity.showToastMessage(getContext(),getString(R.string.childerror));
                    Intent intent = new Intent();
                    intent.putExtra("item", "notadded");
                    getTargetFragment().onActivityResult(
                            getTargetRequestCode(), 123, intent);
                    dismiss();
                }else
                seekChildAuthentication();
            }
        });
        spinnerResident.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                homePageActivity.showToastMessage(getContext(),"Please select "+ homePageActivity.loginResponse.getData().getSecond_level_name());
            }
        });
        spinnerChildList.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                homePageActivity.showToastMessage(getContext(),"Please select "+ homePageActivity.loginResponse.getData().getSecond_level_name());
            }
        });
        spinnerAccBy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                homePageActivity.showToastMessage(getContext(),"Please select "+ homePageActivity.loginResponse.getData().getSecond_level_name());
            }
        });
        

        getPropertyList();
    }

    @Override
    public void onStart() {
        super.onStart();
        if(Apputils.getPref(getString(R.string.pref_childlist),mContext).equalsIgnoreCase("1")){
            homePageActivity.showProgress(getResources().getString(R.string.loading));
            Apputils.setPref(getResources().getString(R.string.pref_childlist),"0",homePageActivity);
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        homePageActivity.hideProgress();
    }

    private void seekChildAuthentication() {
        homePageActivity.showProgress(getResources().getString(R.string.loading));
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(Apiclient.BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        ApiService service = retrofit.create(ApiService.class);
        final Call<ResponseBody> call;
        SeekChildAuthenticationRequest seekAuthenticationRequest = new SeekChildAuthenticationRequest();
        seekAuthenticationRequest.setResident_id(resList.get(selectedResidentposition).getResidentId());
        seekAuthenticationRequest.setLocation_name(Apputils.getPref(mContext.getResources().getString(R.string.pref_locationname), mContext));
        seekAuthenticationRequest.setChild_id(childList.get(selectedChildposition).getResidentId());
        seekAuthenticationRequest.setProperty_unit_id(propertyList.get(selectedPropertyposition).getPropertyUnitId());
        if(selectedAccByposition!=-1)
        seekAuthenticationRequest.setAccompanied_with(accbyList.get(selectedAccByposition).getUserId());
        else
            seekAuthenticationRequest.setAccompanied_with("");
        seekAuthenticationRequest.setDescription(edtdescription.getText().toString().trim());
        seekAuthenticationRequest.setSite_id(homePageActivity.loginResponse.getData().getSite_id());
        seekAuthenticationRequest.setSecurity_person_id(homePageActivity.loginResponse.getData().getSecurity_person_id());
//        call = service.seekChildAuthentication(seekAuthenticationRequest);
        call = service.seekChildAuthentication(seekAuthenticationRequest.getSecurity_person_id(),
                seekAuthenticationRequest.getResident_id(),
                seekAuthenticationRequest.getLocation_name(),
                seekAuthenticationRequest.getChild_id(),
                seekAuthenticationRequest.getProperty_unit_id(),
                seekAuthenticationRequest.getAccompanied_with(),
                seekAuthenticationRequest.getDescription(),
                seekAuthenticationRequest.getSite_id());

        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                homePageActivity.hideProgress();
                try {
                    String jsonstr = null;
                    if (response.body() != null) {
                        jsonstr = response.body().string();
                        System.out.println("dn jjdfjvnkd....11111"+jsonstr);

                    }
                    if (jsonstr != null) {

                    JSONObject jsonObject = new JSONObject(jsonstr);
                if(!jsonObject.getString("auth_token").equals(homePageActivity.loginResponse.getAuth_token())){


                        homePageActivity.homePageInteractor.logout1(homePageActivity.loginResponse.getData().getSecurity_person_id());

                }
                if (jsonObject.getInt("status") == 200) {
                    Toast.makeText(mContext, jsonObject.getString("message"), Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent();
                        intent.putExtra("item", "added");
                        getTargetFragment().onActivityResult(
                                getTargetRequestCode(), 123, intent);

                    dismiss();
                }else{
                    Toast.makeText(mContext, jsonObject.getString("message"), Toast.LENGTH_SHORT).show();
                } } else {
                    Toast.makeText(mContext, "Something went wrong. Please try again.", Toast.LENGTH_SHORT).show();
                } } catch (Exception e) {
                e.printStackTrace();
                    Toast.makeText(mContext, "Something went wrong. Please try again.", Toast.LENGTH_SHORT).show();
            }
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                Toast.makeText(mContext, t.getMessage(), Toast.LENGTH_SHORT).show();
                homePageActivity.hideProgress();
            }
        });
    }


    private void getPropertyList() {

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(Apiclient.BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        ApiService service = retrofit.create(ApiService.class);
        final Call<ModelPropertyList> call;
        call = service.getPropertyList(homePageActivity.loginResponse.getData().getSite_id(),homePageActivity.loginResponse.getData().getSecurity_person_id());
        call.enqueue(new Callback<ModelPropertyList>() {
            @Override
            public void onResponse(Call<ModelPropertyList> call, Response<ModelPropertyList> response) {

                if(!response.body().getAuth_token().equals(homePageActivity.loginResponse.getAuth_token())){


                        homePageActivity.homePageInteractor.logout1(homePageActivity.loginResponse.getData().getSecurity_person_id());

                }
                property = new ArrayList<>();
                propertyList = response.body().getData();
                for (int i = 0; i < propertyList.size(); i++) {

                        if (!propertyList.get(i).getBlock_department_name().equals("") && propertyList.get(i).getBlock_department_name() != null && !propertyList.get(i).getBlock_department_name().equals("null"))
                            property.add("" + propertyList.get(i).getPropertyNumber() + ", " +
                                    propertyList.get(i).getBlock_department_name());
                        else
                            property.add("" + propertyList.get(i).getPropertyNumber());


                }



                spinnerProperty.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Dialog dialog = new Dialog(mContext);
                        LayoutInflater inflater = LayoutInflater.from(mContext);
                        View view1 = inflater.inflate(R.layout.searchable_spinner, null);
                        ListView listView = view1.findViewById(R.id.listView);
                        CustomEditText searchView = view1.findViewById(R.id.spinner_search_bar);
                        TextView tv_nodata = view1.findViewById(R.id.tv_nodata);

                        if(property.size()>0) {

                            searchView.setVisibility(View.VISIBLE);
                            listView.setVisibility(View.VISIBLE);
                            tv_nodata.setVisibility(View.GONE);

                            final ArrayAdapter<String> stringArrayAdapter = new ArrayAdapter<String>(mContext,
                                    R.layout.spinner_item_dropdown, property);
                            listView.setAdapter(stringArrayAdapter);
                            listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                                @Override
                                public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {

                                    homePageActivity.hideKeypad(homePageActivity);
                                    selectedPropertyposition = property.indexOf(stringArrayAdapter.getItem(i));
                                    spinnerProperty.setText(property.get(selectedPropertyposition));
                                    dialog.dismiss();
                                    spinnerResident.setText("");
                                    spinnerChildList.setText("");
                                    homePageActivity.showProgress("Getting "+homePageActivity.loginResponse.getData().getUser_field()+" list, Please wait…");

                                    getResidentList();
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
                                            if(i==0)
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

                homePageActivity.hideProgress();


            }

            @Override
            public void onFailure(Call<ModelPropertyList> call, Throwable t) {
                homePageActivity.hideProgress();
            }
        });
    }

    private void getResidentList() {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(Apiclient.BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        ApiService service = retrofit.create(ApiService.class);
        final Call<ModelResidentList> call;
        call = service.getResidentList(homePageActivity.loginResponse.getData().getSite_id(), propertyList.get(selectedPropertyposition).getPropertyUnitId(),homePageActivity.loginResponse.getData().getSecurity_person_id());
        call.enqueue(new Callback<ModelResidentList>() {
            @Override
            public void onResponse(Call<ModelResidentList> call, Response<ModelResidentList> response) {

                if(!response.body().getAuth_token().equals(homePageActivity.loginResponse.getAuth_token())){


                        homePageActivity.homePageInteractor.logout1(homePageActivity.loginResponse.getData().getSecurity_person_id());


                }
                spinnerResListArray = new ArrayList<>();
                spinnerChildListArray = new ArrayList<>();
                if (response.body().getStatus() == 200) {
                    mainResList = response.body().getData();
                    childList = new ArrayList<>();
                    resList = new ArrayList<>();


                    for (int i = 0; i < mainResList.size(); i++) {
                        if (mainResList.get(i).getIs_minor().equalsIgnoreCase("Yes")) {
                            childList.add(mainResList.get(i));
                            spinnerChildListArray.add(mainResList.get(i).getResidentName());
                        } else {
                            resList.add(mainResList.get(i));
                            spinnerResListArray.add(mainResList.get(i).getResidentName());
                        }
                    }

                    //Resident List


                    spinnerResident.setText("");
                    spinnerChildList.setText("");


                    spinnerResident.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            Dialog dialog = new Dialog(mContext);
                            LayoutInflater inflater = LayoutInflater.from(mContext);
                            View view1 = inflater.inflate(R.layout.searchable_spinner, null);
                            ListView listView = view1.findViewById(R.id.listView);
                            CustomEditText searchView = view1.findViewById(R.id.spinner_search_bar);
                            TextView tv_nodata = view1.findViewById(R.id.tv_nodata);

                            if(spinnerResListArray.size()==0) {
                                tv_nodata.setVisibility(View.VISIBLE);
                                searchView.setVisibility(View.GONE);
                                listView.setVisibility(View.GONE);
                            }
                            else {
                                searchView.setVisibility(View.VISIBLE);
                                listView.setVisibility(View.VISIBLE);
                                tv_nodata.setVisibility(View.GONE);

                                final ArrayAdapter<String> stringArrayAdapter = new ArrayAdapter<String>(mContext,
                                        R.layout.spinner_item_dropdown, spinnerResListArray);
                                listView.setAdapter(stringArrayAdapter);
                                listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                                    @Override
                                    public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {

                                        spinnerChildList.setText("");
                                        homePageActivity.hideKeypad(homePageActivity);
                                        selectedResidentposition = spinnerResListArray.indexOf(stringArrayAdapter.getItem(i));
                                        spinnerResident.setText(spinnerResListArray.get(selectedResidentposition));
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
                            dialog.setContentView(view1);
                            dialog.show();
                        }
                    });







                    //Child List

                    spinnerChildList.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {

                                Dialog dialog = new Dialog(mContext);
                                LayoutInflater inflater = LayoutInflater.from(mContext);
                                View view1 = inflater.inflate(R.layout.searchable_spinner, null);
                                ListView listView = view1.findViewById(R.id.listView);
                                CustomEditText searchView = view1.findViewById(R.id.spinner_search_bar);
                                TextView tv_nodata = view1.findViewById(R.id.tv_nodata);

                            if(spinnerChildListArray.size()==0) {
                                tv_nodata.setVisibility(View.VISIBLE);
                                searchView.setVisibility(View.GONE);
                                listView.setVisibility(View.GONE);
                            }
                            else {
                                searchView.setVisibility(View.VISIBLE);
                                listView.setVisibility(View.VISIBLE);
                                tv_nodata.setVisibility(View.GONE);

                                final ArrayAdapter<String> stringArrayAdapter = new ArrayAdapter<String>(mContext,
                                        R.layout.spinner_item_dropdown, spinnerChildListArray);
                                listView.setAdapter(stringArrayAdapter);
                                listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                                    @Override
                                    public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {

                                        homePageActivity.hideKeypad(homePageActivity);
                                        selectedChildposition = spinnerChildListArray.indexOf(stringArrayAdapter.getItem(i));
                                        spinnerChildList.setText(spinnerChildListArray.get(selectedChildposition));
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
                                });}
                                dialog.setContentView(view1);
                                dialog.show();
                        }
                    });


                    spinnerAccBy.setText("");


                    getAccompaniedList();
                }else{
                    homePageActivity.hideProgress();
                    homePageActivity.showToastMessage(homePageActivity,getString(R.string.nodatafound));

                    spinnerResident.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            homePageActivity.showToastMessage(getContext(),getString(R.string.nodatafound));
                        }
                    });
                    spinnerChildList.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            homePageActivity.showToastMessage(getContext(),getString(R.string.nodatafound));
                        }
                    });
                    spinnerAccBy.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            homePageActivity.showToastMessage(getContext(),getString(R.string.nodatafound));
                        }
                    });
                }
            }

            @Override
            public void onFailure(Call<ModelResidentList> call, Throwable t) {
                homePageActivity.hideProgress();
            }
        });
    }

    private void getAccompaniedList() {

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(Apiclient.BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        ApiService service = retrofit.create(ApiService.class);
        final Call<ModelAccBy> call;
        call = service.getAccList(propertyList.get(selectedPropertyposition).getPropertyUnitId(),homePageActivity.loginResponse.getData().getSecurity_person_id());
        call.enqueue(new Callback<ModelAccBy>() {
            @Override
            public void onResponse(Call<ModelAccBy> call, Response<ModelAccBy> response) {
                homePageActivity.hideProgress();
                if(!response.body().getAuth_token().equals(homePageActivity.loginResponse.getAuth_token())){

                        homePageActivity.homePageInteractor.logout1(homePageActivity.loginResponse.getData().getSecurity_person_id());

                }
                accList = new ArrayList<>();
                accbyList = response.body().getData();
                if(accbyList!=null) {
                    for (int i = 0; i < accbyList.size(); i++) {
                        accList.add(accbyList.get(i).getUserName());
                    }
                    spinnerAccBy.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            Dialog dialog = new Dialog(mContext);
                            LayoutInflater inflater = LayoutInflater.from(mContext);
                            View view1 = inflater.inflate(R.layout.searchable_spinner, null);
                            ListView listView = view1.findViewById(R.id.listView);
                            CustomEditText searchView = view1.findViewById(R.id.spinner_search_bar);
                            TextView tv_nodata = view1.findViewById(R.id.tv_nodata);

                            if(accList.size()==0) {
                                tv_nodata.setVisibility(View.VISIBLE);
                                searchView.setVisibility(View.GONE);
                                listView.setVisibility(View.GONE);
                            }
                            else {
                                searchView.setVisibility(View.VISIBLE);
                                listView.setVisibility(View.VISIBLE);
                                tv_nodata.setVisibility(View.GONE);

                                final ArrayAdapter<String> stringArrayAdapter = new ArrayAdapter<String>(mContext,
                                        R.layout.spinner_item_dropdown, accList);
                                listView.setAdapter(stringArrayAdapter);
                                listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
                                    @Override
                                    public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {

                                        homePageActivity.hideKeypad(homePageActivity);
                                        selectedAccByposition = accList.indexOf(stringArrayAdapter.getItem(i));
                                        spinnerAccBy.setText(accList.get(selectedAccByposition));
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
                            dialog.setContentView(view1);
                            dialog.show();
                        }
                    });


                }else{
                    spinnerAccBy.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            homePageActivity.showToastMessage(getContext(),getString(R.string.nodatafound));
                        }
                    });
                }



            }

            @Override
            public void onFailure(Call<ModelAccBy> call, Throwable t) {
                homePageActivity.hideProgress();
            }
        });
    }

}
