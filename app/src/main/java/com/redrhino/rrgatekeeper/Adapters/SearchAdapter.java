package com.redrhino.rrgatekeeper.Adapters;

import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.RequestOptions;
import com.bumptech.glide.request.target.Target;
import com.redrhino.rrgatekeeper.Activities.HomepageActivity;
import com.redrhino.rrgatekeeper.Activities.VisitorRequestActivity;
import com.redrhino.rrgatekeeper.ModelClasses.Visitor;
import com.redrhino.rrgatekeeper.R;
import com.redrhino.rrgatekeeper.Utils.Apputils;

import java.util.List;


public class SearchAdapter extends RecyclerView.Adapter<SearchAdapter.SearchViewholder> {

    private Context context;
    List<Visitor> visitorList ;
    CheckcallpermsnListener checkcallpermsnListener;
    EditText et_searchfrg;
    private HomepageActivity mainActivity;
    public SearchAdapter(EditText et_searchfrg,List<Visitor> visitorList, CheckcallpermsnListener checkcallpermsnListener, HomepageActivity mainActivity) {
        this.et_searchfrg=et_searchfrg;
        this.mainActivity=mainActivity;
        this.visitorList = visitorList;
        this.checkcallpermsnListener = checkcallpermsnListener;
    }

    public interface CheckcallpermsnListener {

        void checkCallpermission(String str_mobile);

        void call();
    }

    @NonNull
    @Override
    public SearchViewholder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context = parent.getContext();
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_search, parent, false);
        return new SearchAdapter.SearchViewholder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SearchViewholder holder, int position) {

        Visitor visitor = visitorList.get(position);
        Glide.with(context).load(visitor.getPicture()).placeholder(R.drawable.user_img1).error(R.drawable.user_img1).addListener(new RequestListener<Drawable>() {

            @Override
            public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<Drawable> target, boolean isFirstResource) {

                Log.e("GLIDE Exception", e.getMessage());
                return false;
            }

            @Override
            public boolean onResourceReady(Drawable resource, Object model, Target<Drawable> target, DataSource dataSource, boolean isFirstResource) {

                return false;
            }
        })
                .apply(RequestOptions.circleCropTransform()).into(holder.iv_pic_search);
        holder.tv_name_search.setText(visitor.getVisitor_name());
        holder.tv_entrytime_search.setText(String.format("Entry Date & Time: %s", Apputils.changeDateFormate(visitor.getEntry_time())));

        if (visitor.getExit_time()!=null && !visitor.getExit_time().isEmpty())
        {
            holder.tv_exittime_search.setText(String.format("Exit Date & Time: %s", Apputils.changeDateFormate(visitor.getExit_time())));
        }

        holder.tv_mobile_search.setText(String.format("+%s %s", visitor.getCountry_code(), visitor.getVisitor_mobile()));
        holder.tv_regno_search.setText(visitor.getVehicle_number());
        holder.tv_inout_search.setText(visitor.getStatus().toUpperCase());
        if (Apputils.isentry(context) || Apputils.isdual(context)) {
            holder.list_item.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    et_searchfrg.getText().clear();
                    et_searchfrg.clearFocus();
                    if(visitor.getRole().equalsIgnoreCase("vistor"))
                    {
                        Intent i = new Intent(mainActivity, VisitorRequestActivity.class);
                        i.putExtra("from", "seekauth");
                        i.putExtra("vehicle_number", visitor.getVehicle_number());
                        i.putExtra("v_name", visitor.getVisitor_name());
                        i.putExtra("v_mobile", visitor.getVisitor_mobile());
                        i.putExtra("v_govt_id", visitor.getGovt_id_number());
                        i.putExtra("v_country_code", visitor.getCountry_code());
                        mainActivity.startActivity(i);
                    }

                }
            });
        }

        if (visitor.getRole().toLowerCase().contains("visitor")) {


                if (visitor.getBlock_department_name() != null && !visitor.getBlock_department_name().equals("null") && !visitor.getBlock_department_name().equals(""))
                    holder.tv_Addrs_search.setText(String.format("Visited %s, %s", visitor.getProperty_number(), visitor.getBlock_department_name()));
                else
                    holder.tv_Addrs_search.setText(String.format("Visited %s", visitor.getProperty_number()));


        } else {
            holder.tv_Addrs_search.setText("");
        }
    }

    @Override
    public int getItemCount() {
        return visitorList.size();
    }

    public class SearchViewholder extends RecyclerView.ViewHolder {

        ConstraintLayout list_item;
        ImageView iv_pic_search;
        TextView tv_name_search, tv_entrytime_search,tv_exittime_search, tv_mobile_search, tv_regno_search, tv_Addrs_search, tv_inout_search;
        ImageView iv_call_search;


        public SearchViewholder(@NonNull View itemView) {

            super(itemView);
            list_item = itemView.findViewById(R.id.list_item);
            iv_pic_search = itemView.findViewById(R.id.iv_pic_search);
            tv_name_search = itemView.findViewById(R.id.tv_name_search);
            tv_entrytime_search = itemView.findViewById(R.id.tv_entrytime_search);
            tv_exittime_search= itemView.findViewById(R.id.tv_exittime_search);
            tv_mobile_search = itemView.findViewById(R.id.tv_mobile_search);
            tv_regno_search = itemView.findViewById(R.id.tv_regno_search);
            tv_Addrs_search = itemView.findViewById(R.id.tv_Addrs_search);
            tv_inout_search = itemView.findViewById(R.id.tv_inout_search);
            iv_call_search = itemView.findViewById(R.id.iv_call_search);


            iv_call_search.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    String s = "+"+visitorList.get(getAdapterPosition()).getCountry_code()+visitorList.get(getAdapterPosition()).getVisitor_mobile();
                    /*if (s != null && !s.isEmpty()) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {

                            checkcallpermsnListener.checkCallpermission(visitorList.get(getAdapterPosition()).getVisitor_mobile());

                        } else {

                            checkcallpermsnListener.call();
                        }
                    }*/

                    et_searchfrg.getText().clear();
                    et_searchfrg.clearFocus();
                    Intent intent = new Intent(Intent.ACTION_DIAL);
                    intent.setData(Uri.parse("tel:" + s));
                    context.startActivity(intent);
                }
            });
        }
    }
}
