package com.redrhino.rrgatekeeper.Adapters;

import android.app.Dialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.redrhino.rrgatekeeper.Activities.HomepageActivity;
import com.redrhino.rrgatekeeper.Components.MessageAlertdialog;
import com.redrhino.rrgatekeeper.Fragments.ChildSafetyListFragment;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.EntryExitResponse;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.ModelChildSateyList;
import com.redrhino.rrgatekeeper.R;
import com.redrhino.rrgatekeeper.Utils.Apputils;
import com.redrhino.rrgatekeeper.WebUtils.ApiService;
import com.redrhino.rrgatekeeper.WebUtils.Apiclient;
import com.redrhino.rrgatekeeper.WebUtils.UserDetails;

import java.util.ArrayList;
import java.util.List;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class AdapterChildSateyList extends RecyclerView.Adapter<AdapterChildSateyList.ViewHolder> implements Filterable {
    private LayoutInflater mInflater;
    private List<ModelChildSateyList.Datum> collectionListFiltered;
    private List<ModelChildSateyList.Datum> collectionList;
    private Context mContext;
    private HomepageActivity mainActivity;
    TextView tv_nodata;
    RecyclerView rvPackageList;
    ChildSafetyListFragment childSafetyListFragment;
    UserDetails userDetails;
    // data is passed into the constructor
    public AdapterChildSateyList(ChildSafetyListFragment childSafetyListFragment,TextView tv_nodata,RecyclerView rvPackageList,Context context, List<ModelChildSateyList.Datum> collectionList, HomepageActivity mainActivity) {
        this.mInflater = LayoutInflater.from(context);
        this.childSafetyListFragment=childSafetyListFragment;
        this.mContext=context;
        this.collectionList=collectionList;
        this.collectionListFiltered=collectionList;
        this.mainActivity=mainActivity;
        this.tv_nodata=tv_nodata;
        this.rvPackageList=rvPackageList;
    }

    // inflates the cell layout from xml when needed
    @Override
    @NonNull
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = mInflater.inflate(R.layout.raw_childsafetylist, parent, false);
        userDetails = new UserDetails(mContext);
        return new ViewHolder(view);
    }

    // binds the data to the TextView in each cell
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, final int position) {
        String childDetail="";
        if(collectionListFiltered.get(position).getChildName().trim().length()>0){
            childDetail=childDetail+collectionListFiltered.get(position).getChildName();
        }

        if(collectionListFiltered.get(position).getProperty_number().trim().length()>0){
            childDetail=childDetail+", "+collectionListFiltered.get(position).getProperty_number();
        }

        if(collectionListFiltered.get(position).getBlock_department_name().trim().length()>0){
            childDetail=childDetail+", "+collectionListFiltered.get(position).getBlock_department_name();
        }


        holder.tvChildDetail.setText(childDetail);
        holder.tvStatus.setText(collectionListFiltered.get(position).getAuth_status());

        if(collectionListFiltered.get(position).getGate_status().equalsIgnoreCase("closed")){
            String[] dt_tm = collectionListFiltered.get(position).getClosed_time().split(" ");
            holder.tvDateTime.setText(String.format("%s %s",
                    Apputils.getInstance().date_newformat(dt_tm[0]), Apputils.getInstance().twelvehrformat_time(dt_tm[1])));
            holder.tvStatus.setText("Closed");
        }else{

            holder.tvDateTime.setText(Apputils.changeDateFormate1(collectionListFiltered.get(position).getDate()));
        }

        if(collectionListFiltered.get(position).getAuth_status().equalsIgnoreCase("pending")){
            holder.tvStatus.setTextColor(mainActivity.getResources().getColor(R.color.yellow));
        }else if(collectionListFiltered.get(position).getAuth_status().equalsIgnoreCase("Authorized")){
            holder.tvStatus.setTextColor(mainActivity.getResources().getColor(R.color.color_allow_green));
        }else if(collectionListFiltered.get(position).getAuth_status().equalsIgnoreCase("Declined")){
            holder.tvStatus.setTextColor(mainActivity.getResources().getColor(R.color.red));
        }else{
            holder.tvStatus.setTextColor(mainActivity.getResources().getColor(R.color.darkgreen));
        }

        if(collectionListFiltered.get(position).getAuth_status().equalsIgnoreCase("pending"))
            holder.tvCancel.setVisibility(View.VISIBLE);
        else
            holder.tvCancel.setVisibility(View.GONE);
        if (userDetails.getBrand().equalsIgnoreCase("exit_gate")||userDetails.getBrand().equalsIgnoreCase("dual")) {
//            holder.img_edit.setVisibility(View.VISIBLE);

            if(collectionListFiltered.get(position).getAuth_status().equalsIgnoreCase("Authorized")) {
                if(Apputils.issecondarysecuritylocation(mContext) || Apputils.isentry(mContext))
                    holder.img_edit.setVisibility(View.GONE);
                else
                    holder.img_edit.setVisibility(View.VISIBLE);
            }else
                holder.img_edit.setVisibility(View.GONE);

        } else {
            holder.img_edit.setVisibility(View.INVISIBLE);

        }

        if(!Apputils.isEmpty(collectionListFiltered.get(position).getAccompaniedWith()))
        holder.tvAccoWith.setText(String.format("Accompanied with : %s", collectionListFiltered.get(position).getAccompaniedWith()));
        else
            holder.tvAccoWith.setVisibility(View.GONE);
        holder.tvInstruction.setText(collectionListFiltered.get(position).getMessage());



 if (userDetails.getBrand().equalsIgnoreCase("exit_gate")||userDetails.getBrand().equalsIgnoreCase("dual")) {
//            holder.img_edit.setVisibility(View.VISIBLE);
     {

         holder.cardvw1_exit.setOnClickListener(new View.OnClickListener() {
             @Override
             public void onClick(View view) {

                 if (Apputils.isexit(mContext) || Apputils.isdual(mContext)) {
                     if (collectionListFiltered.get(position).getAuth_status().equalsIgnoreCase("Authorized")) {
                         String title = "<font color='red'>RED RHINO</font>";
                         MessageAlertdialog messageAlertdialog = MessageAlertdialog.getInstance();
                         //   messageAlertdialog.displayAlertdialog(mainActivity, title, mainActivity.getString(R.string.alert_close_request), mainActivity.getString(R.string.yes), mainActivity.getString(R.string.alert_no));
                         messageAlertdialog.displayAlertdialog(mainActivity, title, mainActivity.getString(R.string.alert_close_request), mainActivity.getString(R.string.yes), mainActivity.getString(R.string.alert_no));
                         messageAlertdialog.setPostitiveListener(new MessageAlertdialog.PostitiveListener() {
                             @Override
                             public void onPositivebuttonClick() {
                                 cancelRequest(collectionListFiltered.get(position).getChildSafetyId(), 1);
                             }
                         });
                         messageAlertdialog.setNegativeListener(new MessageAlertdialog.NegativeListener() {
                             @Override
                             public void onNegativebuttonClick() {

                             }
                         });
                     }
                 }


             }
         });
     }
 }
     else
     {

     }
        holder.tvCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                String title = "<font color='red'>RED RHINO</font>";
                MessageAlertdialog messageAlertdialog = MessageAlertdialog.getInstance();
                messageAlertdialog.displayAlertdialog(mainActivity, title, mainActivity.getString(R.string.alert_cancel_request),mainActivity.getString(R.string.yes), mainActivity.getString(R.string.alert_no));
                messageAlertdialog.setPostitiveListener(new MessageAlertdialog.PostitiveListener() {
                    @Override
                    public void onPositivebuttonClick() {
                        cancelRequest(collectionListFiltered.get(position).getChildSafetyId(),0);
                    }
                });
                messageAlertdialog.setNegativeListener(new MessageAlertdialog.NegativeListener() {
                    @Override
                    public void onNegativebuttonClick() {

                    }
                });
            }
        });

    }

    private void cancelRequest(String childSafetyId,int type) {
        mainActivity.showProgress(mainActivity.getResources().getString(R.string.loading));
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(Apiclient.BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        ApiService service = retrofit.create(ApiService.class);
        final Call<EntryExitResponse> call;
        if (type==0)
            call = service.cancelChildSafetyRequest(childSafetyId,mainActivity.loginResponse.getData().getSecurity_person_id());
        else
            call = service.updateChildSafetyRequest(childSafetyId,mainActivity.loginResponse.getData().getSecurity_person_id());
        call.enqueue(new Callback<EntryExitResponse>() {
            @Override
            public void onResponse(Call<EntryExitResponse> call, Response<EntryExitResponse> response) {
                mainActivity.hideProgress();
                EntryExitResponse entryExitResponse = response.body();
                if(entryExitResponse!=null) {
                    if (!entryExitResponse.getAuth_token().equals(mainActivity.loginResponse.getAuth_token())) {

                            mainActivity.homePageInteractor.logout1(mainActivity.loginResponse.getData().getSecurity_person_id());

                    }
                    if (entryExitResponse.getStatus() == 200) {
                        Toast.makeText(mainActivity, entryExitResponse.getMessage(), Toast.LENGTH_SHORT).show();
                        childSafetyListFragment.getChildSateyList(false);
                    } else if(entryExitResponse.getStatus()==401){

                        Dialog dialog = Apputils.getInstance().displayDialog(mainActivity, R.layout.invalid_dialog);
                        dialog.setCancelable(false);
                        TextView tv2_checkmaildlg = dialog.findViewById(R.id.tv2_checkmaildlg);

                        tv2_checkmaildlg.setText(entryExitResponse.getMessage());
                        Button btn_FPdlg = dialog.findViewById(R.id.btn_checkmaildlg);
                        btn_FPdlg.setOnClickListener(view -> {
                            childSafetyListFragment.getChildSateyList(false);
                            dialog.dismiss();
                        });
                        dialog.show();

                    }else {
                        childSafetyListFragment.getChildSateyList(false);
                        Toast.makeText(mainActivity, entryExitResponse.getMessage(), Toast.LENGTH_SHORT).show();

                    }
                }else {
                    Toast.makeText(mainActivity, "Something went wrong. Please try again.", Toast.LENGTH_SHORT).show();

                }
            }

            @Override
            public void onFailure(Call<EntryExitResponse> call, Throwable t) {
                mainActivity.hideProgress();
                Toast.makeText(mainActivity, "Something went wrong. Please try again.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // total number of cells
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
                    List<ModelChildSateyList.Datum> filteredList = new ArrayList<>();
                    for (ModelChildSateyList.Datum row : collectionList) {
                        String sttatus = row.getAuth_status();

                        // name match condition. this might differ depending on your requirement
                        // here we are looking for name or phone number match
                        String timee=Apputils.changeDateFormate1(row.getDate());
                        if (row.getChildName().toLowerCase().contains(charString.toLowerCase())
                                || row.getChildDetail().toLowerCase().contains(charString.toLowerCase())
                                || row.getAccompaniedWith().toLowerCase().contains(charString.toLowerCase())
                                || row.getProperty_number().toLowerCase().contains(charString.toLowerCase())
                                || row.getBlock_department_name().toLowerCase().contains(charString.toLowerCase())
                        || timee.toLowerCase().contains(charString.toLowerCase())
                        || row.getMessage().toLowerCase().contains(charString.toLowerCase())
                                || sttatus.toLowerCase().contains(charString.toLowerCase())) {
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
                collectionListFiltered = (ArrayList<ModelChildSateyList.Datum>) filterResults.values;
                if(collectionListFiltered.size()>0) {
                    rvPackageList.setVisibility(View.VISIBLE);
                    tv_nodata.setVisibility(View.GONE);
                }
                else{
                    rvPackageList.setVisibility(View.GONE);
                    tv_nodata.setVisibility(View.VISIBLE);
                }
                notifyDataSetChanged();
            }
        };
    }

    // stores and recycles views as they are scrolled off screen
    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvChildDetail,tvAccoWith,tvInstruction,tvCancel,tvStatus,tvDateTime;
        ConstraintLayout constraintmain;
        CardView cardvw1_exit;
        ImageView img_edit;
        ViewHolder(View itemView) {
            super(itemView);
            img_edit = itemView.findViewById(R.id.img_edit);
            cardvw1_exit = itemView.findViewById(R.id.cardvw1_exit);
            tvChildDetail = itemView.findViewById(R.id.tv_childdetail);
            tvAccoWith = itemView.findViewById(R.id.tv_acco_with);
            tvInstruction = itemView.findViewById(R.id.tv_instruction);
            tvCancel = itemView.findViewById(R.id.tv_cancel);
            tvStatus = itemView.findViewById(R.id.tv_status);
            tvDateTime = itemView.findViewById(R.id.tv_datetime);
            constraintmain=itemView.findViewById(R.id.constraintmain);
        }
    }
}

