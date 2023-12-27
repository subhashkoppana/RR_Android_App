package com.redrhino.rrgatekeeper.Adapters;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.TextView;

import com.redrhino.rrgatekeeper.Activities.HomepageActivity;
import com.redrhino.rrgatekeeper.Fragments.DeliveredToFragment;
import com.redrhino.rrgatekeeper.ModelClasses.Responses.ModelPackageList;
import com.redrhino.rrgatekeeper.R;
import com.redrhino.rrgatekeeper.Utils.Apputils;

import java.util.ArrayList;
import java.util.List;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

public class AdapterPackageList extends RecyclerView.Adapter<AdapterPackageList.ViewHolder> implements Filterable, DeliveredToFragment.Listener {
    private LayoutInflater mInflater;
    private List<ModelPackageList.Datum> collectionListFiltered;
    private List<ModelPackageList.Datum> collectionList;
    private Context mContext;
    private HomepageActivity mainActivity;
    TextView tv_nodata;
    RecyclerView rvPackageList;

    // data is passed into the constructor
    public AdapterPackageList(TextView tv_nodata, RecyclerView rvPackageList, Context context, List<ModelPackageList.Datum> collectionList, HomepageActivity mainActivity) {
        this.mInflater = LayoutInflater.from(context);
        this.mContext = context;
        this.collectionList = collectionList;
        this.collectionListFiltered = collectionList;
        this.mainActivity = mainActivity;
        this.tv_nodata = tv_nodata;
        this.rvPackageList = rvPackageList;
    }

    // inflates the cell layout from xml when needed
    @Override
    @NonNull
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = mInflater.inflate(R.layout.raw_packagelist, parent, false);
        return new ViewHolder(view);
    }

    // binds the data to the TextView in each cell
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, final int position) {
        holder.tvResidentName.setText(collectionListFiltered.get(position).getResidentName());

        if (collectionListFiltered.get(position).getBlockDepartmentName() != null && !collectionListFiltered.get(position).getBlockDepartmentName().equals("null") && !collectionListFiltered.get(position).getBlockDepartmentName().equals(""))
            holder.tvAddress.setText(String.format("%s, %s", collectionListFiltered.get(position).getPropertyNumber(), collectionListFiltered.get(position).getBlockDepartmentName()));
        else
            holder.tvAddress.setText(String.format("%s", collectionListFiltered.get(position).getPropertyNumber()));


        holder.tvItemType.setText(String.format("%s, %s [ %s ]", collectionListFiltered.get(position).getCompanyName(), collectionListFiltered.get(position).getNoOfItems(), collectionListFiltered.get(position).getTypeOfItem()));
        if (collectionListFiltered.get(position).getStatus().equalsIgnoreCase("Out")) {
            holder.tvinoutlabel.setText("OUT");
            holder.tvinoutlabel.setBackground(mContext.getResources().getDrawable(R.drawable.circlered));
            holder.tvTimeLabel.setText("Out Time:");
            holder.tvTime.setText(Apputils.changeDateFormate(collectionListFiltered.get(position).getOut_time()));
        } else {
            holder.tvinoutlabel.setText("IN");
            holder.tvinoutlabel.setBackground(mContext.getResources().getDrawable(R.drawable.circlgreen));
            holder.tvTimeLabel.setText("In Time:");
            holder.tvTime.setText(Apputils.changeDateFormate(collectionListFiltered.get(position).getIn_time()));
        }

        if (Apputils.issecondarysecuritylocation(mContext) || Apputils.isexit(mContext)) {

        } else {
            holder.cardvw1_exit.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (collectionListFiltered.get(position).getStatus().equalsIgnoreCase("IN")) {
                        Bundle bundle = new Bundle();
                        bundle.putString("property_unit_id", "" + collectionListFiltered.get(position).getPropertyUnitId());
                        bundle.putString("resident_package_id", "" + collectionListFiltered.get(position).getResident_package_id());
                        bundle.putInt("position", position);
                        DeliveredToFragment pf = new DeliveredToFragment();
                        pf.setListener(AdapterPackageList.this);
                        mainActivity.showDialogueFragment1(pf, bundle);
                        Apputils.setPref(mainActivity.getResources().getString(R.string.pref_packagelist), "1", mainActivity);
                    }else {
                        Log.e("PackageAdaper","No access for out and secondary");
                    }
                }
            });
        }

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
                    List<ModelPackageList.Datum> filteredList = new ArrayList<>();
                    for (ModelPackageList.Datum row : collectionList) {

                        // name match condition. this might differ depending on your requirement
                        // here we are looking for name or phone number match
                        String outtime = "", intime = "";
                        if (row.getStatus().equalsIgnoreCase("Out"))
                            outtime = (Apputils.changeDateFormate(row.getOut_time()));
                        else intime = (Apputils.changeDateFormate(row.getIn_time()));
                        if (row.getResidentName().toLowerCase().contains(charString.toLowerCase()) ||
                                row.getPropertyDetails().toLowerCase().contains(charString.toLowerCase()) ||
                                row.getTypeOfItem().toLowerCase().contains(charString.toLowerCase()) ||
                                row.getCompanyName().toLowerCase().contains(charString.toLowerCase()) ||
                                outtime.contains(charString.toLowerCase()) ||
                                intime.contains(charString.toLowerCase()) ||
                                row.getStatus().toLowerCase().contains(charString.toLowerCase()) ||
                                row.getBlockDepartmentName().toLowerCase().contains(charString.toLowerCase()) ||
                                row.getPropertyNumber().toLowerCase().contains(charString.toLowerCase())
                        ) {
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
                collectionListFiltered = (ArrayList<ModelPackageList.Datum>) filterResults.values;

                if (collectionListFiltered.size() > 0) {
                    rvPackageList.setVisibility(View.VISIBLE);
                    tv_nodata.setVisibility(View.GONE);
                } else {
                    rvPackageList.setVisibility(View.GONE);
                    tv_nodata.setVisibility(View.VISIBLE);
                }
                notifyDataSetChanged();
            }
        };
    }

    @Override
    public void returnData(String outtime, int position) {
        collectionListFiltered.get(position).setStatus("Out");
        collectionListFiltered.get(position).setOut_time(outtime);
        notifyItemChanged(position);
    }

    // stores and recycles views as they are scrolled off screen
    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvResidentName, tvAddress, tvItemType, tvTime, tvTimeLabel, tvinoutlabel;
        CardView cardvw1_exit;

        ViewHolder(View itemView) {
            super(itemView);
            tvResidentName = itemView.findViewById(R.id.tv_residentname);
            tvAddress = itemView.findViewById(R.id.tv_address);
            tvItemType = itemView.findViewById(R.id.tv_itemtype);
            tvTime = itemView.findViewById(R.id.tv_time);
            tvTimeLabel = itemView.findViewById(R.id.tv_time_label);
            tvinoutlabel = itemView.findViewById(R.id.tvinoutlabel);
            cardvw1_exit = itemView.findViewById(R.id.cardvw1_exit);
        }
    }
}

