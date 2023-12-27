package com.redrhino.rrgatekeeper.Adapters;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.RequestOptions;
import com.bumptech.glide.request.target.Target;
import com.redrhino.rrgatekeeper.ModelClasses.Requests.RoasterCheckRequest;
import com.redrhino.rrgatekeeper.ModelClasses.Visitor;
import com.redrhino.rrgatekeeper.R;
import com.redrhino.rrgatekeeper.Utils.Apputils;
import com.redrhino.rrgatekeeper.WebUtils.UserDetails;

import java.util.ArrayList;
import java.util.List;


public class ExitAdapter extends RecyclerView.Adapter<ExitAdapter.ExitViewHolder> {


    public List<Visitor> visitorList = new ArrayList<>();
    Context context;
    CallExitapiListener callExitapiListener;
    RoasterCheckRequest roasterCheckRequest;
    UserDetails userDetails;


    public ExitAdapter(List<Visitor> visitorList, CallExitapiListener callExitapiListener) {

        this.visitorList = visitorList;
        this.callExitapiListener = callExitapiListener;
    }

    public interface CallExitapiListener {

        void callExitApi(String role, String entry_id, String invite_id);
    }

    @NonNull
    @Override
    public ExitViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        context = parent.getContext();
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_exit, parent, false);
        roasterCheckRequest = new RoasterCheckRequest();
        userDetails = new UserDetails(context);
        return new ExitViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ExitViewHolder holder, int position) {

        Visitor visitor = visitorList.get(position);
        holder.tv_name_EXIT.setText(visitor.getVisitor_name());
        if (!visitor.getVisitor_mobile().equals("0"))
            if (visitor.getStatus().equalsIgnoreCase("Pending")) {
                if (visitor.getBlock_department_name() != null && !visitor.getBlock_department_name().equals("null") && !visitor.getBlock_department_name().equals(""))

                    holder.tv_mobile_EXIT.setText(String.format("Resident :%s (%s, %s)",
                            visitor.getResident_name(), visitor.getProperty_number(), visitor.getBlock_department_name()));
                else
                    holder.tv_mobile_EXIT.setText(String.format("Resident :%s (%s)",
                            visitor.getResident_name(), visitor.getProperty_number()));

                holder.tv_vehicleID_EXIT.setText(String.format("+%s %s", visitor.getCountry_code(), visitor.getVisitor_mobile()));
                holder.tv_visitorrole_EXIT.setText("Request Pending");
                holder.btn_EXIT.setVisibility(View.INVISIBLE);
                holder.tv_time_EXIT.setText(String.format("Request Date & Time: %s", Apputils.changeDateFormate(visitor.getEntry_time())));
            } else {
                holder.tv_vehicleID_EXIT.setText(visitor.getVehicle_number());
                holder.tv_visitorrole_EXIT.setText(visitor.getRole());
                holder.btn_EXIT.setVisibility(View.VISIBLE);
                holder.tv_mobile_EXIT.setText(String.format("+%s %s", visitor.getCountry_code(), visitor.getVisitor_mobile()));
                holder.tv_time_EXIT.setText(String.format("Entry Date & Time: %s", Apputils.changeDateFormate(visitor.getEntry_time())));
            }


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
                .apply(RequestOptions.circleCropTransform()).into(holder.civ_userpic_EXIT);

        if (Apputils.issecondarysecuritylocation(context) || Apputils.isentry(context)) {
            holder.btn_EXIT.setBackgroundResource(R.drawable.custombutton_grey);
        } else {
            holder.btn_EXIT.setBackgroundResource(R.drawable.custombutton);
        }

        if (userDetails.getBrand().equalsIgnoreCase("exit_gate")||userDetails.getBrand().equalsIgnoreCase("dual")) {
            holder.btn_EXIT.setClickable(true);

        } else {
            holder.btn_EXIT.setClickable(false);
            holder.btn_EXIT.setBackgroundResource(R.color.light_gray);
        }
    }

    @Override
    public int getItemCount() {
        return visitorList.size();
    }

    public class ExitViewHolder extends RecyclerView.ViewHolder {

        ImageView civ_userpic_EXIT;
        TextView tv_name_EXIT, tv_time_EXIT, tv_mobile_EXIT, tv_vehicleID_EXIT, tv_visitorrole_EXIT;
        Button btn_EXIT;

        private ExitViewHolder(@NonNull View itemView) {

            super(itemView);
            civ_userpic_EXIT = itemView.findViewById(R.id.civ_userpic_EXIT);
            tv_name_EXIT = itemView.findViewById(R.id.tv_name_EXIT);
            tv_time_EXIT = itemView.findViewById(R.id.tv_time_EXIT);
            tv_mobile_EXIT = itemView.findViewById(R.id.tv_mobile_EXIT);
            tv_vehicleID_EXIT = itemView.findViewById(R.id.tv_vehicleID_EXIT);
            tv_visitorrole_EXIT = itemView.findViewById(R.id.tv_visitorrole_EXIT);
            btn_EXIT = itemView.findViewById(R.id.btn_EXIT);

            btn_EXIT.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {

                    if (Apputils.issecondarysecuritylocation(context) || Apputils.isentry(context)) {
                        Toast.makeText(context, "Cannot perform this action", Toast.LENGTH_SHORT).show();
                    } else {
                        if (visitorList.get(getAdapterPosition()).getStatus().equalsIgnoreCase("in"))

                            Log.e("vbhfbvfvvfv", "vhfbvbfvb " + visitorList.get(getAdapterPosition()).getVisitor_id());
                        Log.e("vbhfbvfvvfv", "entry id  " + visitorList.get(getAdapterPosition()).getEntry_id());

                        callExitapiListener.callExitApi(visitorList.get(getAdapterPosition()).getRole(), visitorList.get(getAdapterPosition()).getEntry_id(), visitorList.get(getAdapterPosition()).getVisitor_id());

                    }
                }
            });


        }
    }
}
