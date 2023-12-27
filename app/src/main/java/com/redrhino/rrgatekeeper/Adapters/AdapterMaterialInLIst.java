package com.redrhino.rrgatekeeper.Adapters;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.redrhino.rrgatekeeper.Activities.HomepageActivity;
import com.redrhino.rrgatekeeper.Activities.MaterialMovementActivity;
import com.redrhino.rrgatekeeper.Activities.ZoomActivity;
import com.redrhino.rrgatekeeper.Components.MessageAlertdialog;
import com.redrhino.rrgatekeeper.Fragments.MaterialInListFragment;
import com.redrhino.rrgatekeeper.Fragments.MaterialOutListFragment;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.EntryExitResponse;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.LoginResponse;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.ModelMaterialInList;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.ModelMaterialOutList;
import com.redrhino.rrgatekeeper.R;
import com.redrhino.rrgatekeeper.Utils.Apputils;
import com.redrhino.rrgatekeeper.WebUtils.ApiService;
import com.redrhino.rrgatekeeper.WebUtils.Apiclient;
import com.redrhino.rrgatekeeper.WebUtils.UserDetails;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class AdapterMaterialInLIst extends RecyclerView.Adapter<AdapterMaterialInLIst.ViewHolder> implements Filterable {
    private LayoutInflater mInflater;
    private List<ModelMaterialInList.Datum> collectionListFiltered;
    private List<ModelMaterialInList.Datum> collectionList;
    private Context mContext;
    private MaterialMovementActivity homePageActivity;
    private TextView tv_nodata;
    private RecyclerView rvPackageList;
    private MaterialInListFragment materialInListFragment;
    UserDetails userDetails;

    public AdapterMaterialInLIst(MaterialInListFragment materialInListFragment, Context context, List<ModelMaterialInList.Datum> collectionList
            , MaterialMovementActivity mainActivity, RecyclerView rvPackageList, TextView tv_nodata) {
        this.mInflater = LayoutInflater.from(context);
        this.materialInListFragment = materialInListFragment;
        this.mContext = context;
        this.collectionList = collectionList;
        this.collectionListFiltered = collectionList;
        this.homePageActivity = mainActivity;
        this.tv_nodata = tv_nodata;
        this.rvPackageList = rvPackageList;
    }



    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = mInflater.inflate(R.layout.raw_materialinlisrt, parent, false);
        userDetails = new UserDetails(mContext);
        return new AdapterMaterialInLIst.ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, @SuppressLint("RecyclerView") int position) {
//        System.out.println("hfnsdfgdfgjknvg"+collectionListFiltered.size());
        holder.tvStaffName.setText(collectionListFiltered.get(position).getOut_person());
        holder.tvResidentName.setText(collectionListFiltered.get(position).getResidentName());

        holder.tvMaterialCarrying.setText(collectionListFiltered.get(position).getMaterialCarrying());

        if (collectionListFiltered.get(position).getVehicleNo().equals("")) {
            holder.tvVehicleNumber.setVisibility(View.GONE);
        } else {
            holder.tvVehicleNumber.setText(collectionListFiltered.get(position).getVehicleNo());
        }
        if (collectionListFiltered.get(position).getDocument_id().equals("")) {
            holder.tvDocumentId.setVisibility(View.GONE);
        } else {
            holder.tvDocumentId.setText(collectionListFiltered.get(position).getDocument_id());
        }


        if (collectionListFiltered.get(position).getPicture().equals("")) {
            Glide.with(mContext).load(R.drawable.nodata).placeholder(R.drawable.nodata).into(holder.material_img);

        }

        else {
            Glide.with(mContext).load(collectionListFiltered.get(position).getPicture()).placeholder(R.drawable.nodata).into(holder.material_img);
        }
        holder.material_img.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent=new Intent(mContext, ZoomActivity.class);
                intent.putExtra("image",collectionListFiltered.get(position).getPicture());
                mContext.startActivity(intent);
            }
        });

        holder.tvTicketStatus.setText(collectionListFiltered.get(position).getStatus());

        if (collectionListFiltered.get(position).getStatus().equalsIgnoreCase("OPEN")) {
            holder.tvTicketStatus.setTextColor(mContext.getResources().getColor(R.color.color_allow_green));
            if (Apputils.issecondarysecuritylocation(mContext) || Apputils.isentry(mContext)) {
                holder.imgEdit.setVisibility(View.GONE);
            } else {
                holder.imgEdit.setVisibility(View.VISIBLE);
            }
        } else {
            holder.tvTicketStatus.setTextColor(mContext.getResources().getColor(R.color.red));
            holder.imgEdit.setVisibility(View.GONE);
        }


        holder.imgEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String title = "<font color='red'>RED RHINO</font>";
                MessageAlertdialog messageAlertdialog = MessageAlertdialog.getInstance();
                messageAlertdialog.displayAlertdialog(homePageActivity, title, homePageActivity.getString(R.string.alert_close_ticket), homePageActivity.getString(R.string.yes), homePageActivity.getString(R.string.alert_no));
                messageAlertdialog.setPostitiveListener(new MessageAlertdialog.PostitiveListener() {
                    @Override
                    public void onPositivebuttonClick() {
                        closeTicket(collectionListFiltered.get(position).getRequest_id());
                    }
                });
                messageAlertdialog.setNegativeListener(new MessageAlertdialog.NegativeListener() {
                    @Override
                    public void onNegativebuttonClick() {

                    }
                });
            }
        });

        if (userDetails.getBrand().equalsIgnoreCase("entry_gate") || userDetails.getBrand().equalsIgnoreCase("dual")) {
            if (collectionListFiltered.get(position).getStatus().equalsIgnoreCase("closed")) {
                holder.imgEdit.setVisibility(View.GONE);
            } else {
                if (collectionListFiltered.get(position).getSite_admin_approved().equalsIgnoreCase("1")) {
                    holder.imgEdit.setVisibility(View.VISIBLE);
                    holder.tvpending.setVisibility(View.GONE);
                } else {
                    holder.imgEdit.setVisibility(View.GONE);
                    holder.tvpending.setVisibility(View.VISIBLE);
                }
            }


        } else {
            holder.imgEdit.setVisibility(View.INVISIBLE);

        }
    }
    private void closeTicket(String siteId) {
        homePageActivity.showProgress(homePageActivity.getResources().getString(R.string.loading));
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(Apiclient.BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        ApiService service = retrofit.create(ApiService.class);
        final Call<EntryExitResponse> call;
        call = service.closeTicket(siteId, homePageActivity.loginResponse.getData().getSecurity_person_id(),"In");
        call.enqueue(new Callback<EntryExitResponse>() {
            @Override
            public void onResponse(Call<EntryExitResponse> call, Response<EntryExitResponse> response) {
                homePageActivity.hideProgress();
                EntryExitResponse entryExitResponse = response.body();
                if (entryExitResponse != null) {

                    if (!entryExitResponse.getAuth_token().equals(homePageActivity.loginResponse.getAuth_token())) {

                        homePageActivity.homePageInteractor.logout1(homePageActivity.loginResponse.getData().getSecurity_person_id());

                    }
                    if (response.body().getStatus() == 200) {
                        Toast.makeText(homePageActivity, response.body().getMessage(), Toast.LENGTH_SHORT).show();
                        materialInListFragment.getMaterialInList(false);
                    } else if (response.body().getStatus() == 401) {

                        String title = "<font color='red'>RED RHINO</font>";
                        Dialog dialog = Apputils.getInstance().displayDialog(homePageActivity, R.layout.invalid_dialog);
                        dialog.setCancelable(false);
                        TextView tv2_checkmaildlg = dialog.findViewById(R.id.tv2_checkmaildlg);

                        tv2_checkmaildlg.setText(response.body().getMessage());
                        Button btn_FPdlg = dialog.findViewById(R.id.btn_checkmaildlg);
                        btn_FPdlg.setOnClickListener(view -> {
                            materialInListFragment.getMaterialInList(false);
                            dialog.dismiss();
                        });

                    } else {
                        Toast.makeText(homePageActivity, response.body().getMessage(), Toast.LENGTH_SHORT).show();
                        materialInListFragment.getMaterialInList(false);
                    }
                } else {
                    Toast.makeText(homePageActivity, "Something went wrong. Please try again.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<EntryExitResponse> call, Throwable t) {
                homePageActivity.hideProgress();
                Toast.makeText(homePageActivity, "Something went wrong. Please try again.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public int getItemCount() {
            return collectionListFiltered.size();

    }

    @Override
    public Filter getFilter() {
        return new Filter() {
            @Override
            protected FilterResults performFiltering(CharSequence charSequence) {
                String charString = charSequence.toString();
                if (charString.isEmpty()) {
                    collectionListFiltered = collectionList;
                } else {
                        List<ModelMaterialInList.Datum> filteredList = new ArrayList<>();
                        for (ModelMaterialInList.Datum row : collectionList) {

                            // name match condition. this might differ depending on your requirement
                            // here we are looking for name or phone number match
                            if (row.getMaterialCarrying().toLowerCase().contains(charString.toLowerCase())
                                    || row.getResidentName().toLowerCase().contains(charString.toLowerCase())
                                    || row.getStatus().toLowerCase().contains(charString.toLowerCase()) ||
                                    row.getVehicleNo().toLowerCase().contains(charString.toLowerCase()) ||
                                    row.getDocument_id().toLowerCase().contains(charString.toLowerCase()) ||
                                    row.getStaff_name().toLowerCase().contains(charString.toLowerCase())) {
                                filteredList.add(row);
                            }
                        }
                        collectionListFiltered = filteredList;


                }

                FilterResults filterResults = new FilterResults();
                filterResults.values = collectionListFiltered;
                return filterResults;
            }

            @Override
            protected void publishResults(CharSequence charSequence, FilterResults filterResults) {
                collectionListFiltered = (ArrayList<ModelMaterialInList.Datum>) filterResults.values;
               if(collectionListFiltered!=null) {
                   if (collectionListFiltered.size() > 0) {
                       rvPackageList.setVisibility(View.VISIBLE);
                       tv_nodata.setVisibility(View.GONE);
                   } else {
                       rvPackageList.setVisibility(View.GONE);
                       tv_nodata.setVisibility(View.VISIBLE);
                   }
               }else{
                   rvPackageList.setVisibility(View.GONE);
                   tv_nodata.setVisibility(View.VISIBLE);
               }
                notifyDataSetChanged();
            }
        };


    }
    public class ViewHolder extends RecyclerView.ViewHolder {
        ImageView imgEdit,material_img;
        TextView tvDocumentId, tvResidentName, tvStaffName, tvTicketStatus, tvVehicleNumber, tvMaterialCarrying, tvpending;

        ViewHolder(View itemView) {
            super(itemView);
            tvStaffName = itemView.findViewById(R.id.tv_staffname);
            imgEdit = itemView.findViewById(R.id.img_edit);
            tvResidentName = itemView.findViewById(R.id.tv_residentname);
            tvDocumentId = itemView.findViewById(R.id.tv_documentid);
            tvVehicleNumber = itemView.findViewById(R.id.tv_vehiclenumber);
            tvMaterialCarrying = itemView.findViewById(R.id.tv_materialcarrying);
            tvTicketStatus = itemView.findViewById(R.id.tv_ticket_status);
            tvpending = itemView.findViewById(R.id.tvpending);
            material_img = itemView.findViewById(R.id.material_img);
        }
    }
}
