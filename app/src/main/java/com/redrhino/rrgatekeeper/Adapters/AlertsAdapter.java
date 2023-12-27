package com.redrhino.rrgatekeeper.Adapters;

import android.annotation.SuppressLint;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.redrhino.rrgatekeeper.Activities.HomepageActivity;
import com.redrhino.rrgatekeeper.ModelClasses.Alert;
import com.redrhino.rrgatekeeper.R;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AlertsAdapter extends RecyclerView.Adapter<AlertsAdapter.AlertsViewHolder> {

    private HomepageActivity activity;
    private ArrayAdapter<String> arrayAdapter;
    private String[] status_ary ;
    private String[] status_ary1 = new String[]{"Open", "Attended","Closed" };
    private String[] status_ary2 = new String[]{"Attended","Closed" };
    private String[] status_ary3 = new String[]{"Closed" };
    public List<Alert> alertList = new ArrayList<>();
    StatusupdateListener statusupdateListener;

    public AlertsAdapter(HomepageActivity activity,List<Alert> alertList, StatusupdateListener statusupdateListener) {

        this.activity = activity;
        this.alertList = alertList;
        this.statusupdateListener = statusupdateListener;

    }

    @NonNull
    @Override
    public AlertsViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_alerts, parent, false);
        return new AlertsAdapter.AlertsViewHolder(view,viewType);
    }

    @Override
    public int getItemViewType(int position) {

        if(alertList.get(position).getStatus().equals("Open")) {

            return 1;
        } else if(alertList.get(position).getStatus().equals("Attended")) {
             return 2;
        }else{
            return 3;
        }
    }

    @Override
    public void onBindViewHolder(@NonNull AlertsViewHolder holder, int position) {

        /*holder.tv_name_alert.setText(names[position]);
        holder.tv_address_alert.setText(address[position]);
        holder.tv_time_alert.setText(timings[position]);*/

        Alert alert = alertList.get(position);
        holder.tv_name_alert.setText(alert.getResident_name());


            if (alert.getBlock_department_name() != null && !alert.getBlock_department_name().equals("null") && !alert.getBlock_department_name().equals(""))
                holder.tv_address_alert.setText(String.format("%s, %s", alert.getProperty_number(), alert.getBlock_department_name()));
            else
                holder.tv_address_alert.setText(String.format("%s", alert.getProperty_number()));


        if(alert.getStatus().equals("Open")) {

            for (int i = 0; i < status_ary1.length; i++) {

                if (status_ary1[i].equals(alert.getStatus())) {

                    holder.spnr_status_alert.setSelection(i);
                }
            }
        } else if(alert.getStatus().equals("Attended")) {
            for (int i = 0; i < status_ary2.length; i++) {

                if (status_ary2[i].equals(alert.getStatus())) {

                    holder.spnr_status_alert.setSelection(i);
                }
            }
        }else{
            for (int i = 0; i < status_ary3.length; i++) {

                if (status_ary3[i].equals(alert.getStatus())) {

                    holder.spnr_status_alert.setSelection(i);
                }
            }
        }
        if (!alert.getStatus().equals("Closed")) {

            holder.card_status.setCardBackgroundColor(activity.getResources().getColor(R.color.colorAccent));
            TextView tv = (TextView) holder.spnr_status_alert.getSelectedView();
            if (tv != null) {

                Drawable rightdrawable = AppCompatResources.getDrawable(activity, R.drawable.dropdown_white);
                tv.setCompoundDrawablesWithIntrinsicBounds(null, null, rightdrawable, null);
                tv.setTextColor(activity.getResources().getColor(R.color.colorwhite));
            }
        } else {

            holder.card_status.setCardBackgroundColor(Color.parseColor("#54808080"));
            TextView tv = (TextView) holder.spnr_status_alert.getSelectedView();
            if (tv != null) {

                Drawable rightdrawable = AppCompatResources.getDrawable(activity, R.drawable.dropdown_grey);
                tv.setCompoundDrawablesWithIntrinsicBounds(null, null, rightdrawable, null);
                tv.setTextColor(Color.parseColor("#7C7C7C"));
            }
        }

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());

        try {

            Date date1 = sdf.parse(sdf.format(new Date()));
            Date date2 = sdf.parse(alert.getCreated_time());

            printDifference(date2,date1,holder.tv_time_alert);

            /*long currenttimeinmillis = date1.getTime();
            long pastinmillis = date2.getTime();
            if (pastinmillis > currenttimeinmillis) {

                holder.tv_time_alert.setText("");

            } else {

                long timeleftinmillis = pastinmillis - currenttimeinmillis;
                long elapsedMins = TimeUnit.MILLISECONDS.toMinutes(timeleftinmillis);
                holder.tv_time_alert.setText(Math.abs((int) elapsedMins) + " min ago");
            }*/
        } catch (ParseException e) {
            e.printStackTrace();
        }





    }

    @SuppressLint("SetTextI18n")
    private void printDifference(Date startDate, Date endDate,TextView tvTime) {
        //milliseconds
        long different = endDate.getTime() - startDate.getTime();

        long secondsInMilli = 1000;
        long minutesInMilli = secondsInMilli * 60;
        long hoursInMilli = minutesInMilli * 60;
        long daysInMilli = hoursInMilli * 24;

        long elapsedDays = different / daysInMilli;
        different = different % daysInMilli;

        long elapsedHours = different / hoursInMilli;
        different = different % hoursInMilli;

        long elapsedMinutes = different / minutesInMilli;
        different = different % minutesInMilli;

        long elapsedSeconds = different / secondsInMilli;

        if(elapsedDays>0){
            tvTime.setText(elapsedDays+" days ago");
        }else if(elapsedHours>0){
            tvTime.setText(elapsedHours+" hours ago");
        }else{
            tvTime.setText(elapsedMinutes+" min ago");
        }

     }

    @Override
    public int getItemCount() {
        return alertList.size();
    }

    public class AlertsViewHolder extends RecyclerView.ViewHolder {
        TextView tv_name_alert, tv_address_alert, tv_time_alert;
        Spinner spnr_status_alert;
        CardView card_status;
        boolean spnrtouched = false;

        private AlertsViewHolder(@NonNull View itemView, int type) {
            super(itemView);
            tv_name_alert = itemView.findViewById(R.id.tv_name_alert);
            tv_address_alert = itemView.findViewById(R.id.tv_address_alert);
            spnr_status_alert = itemView.findViewById(R.id.spnr_status_alert);
            tv_time_alert = itemView.findViewById(R.id.tv_time_alert);
            card_status = itemView.findViewById(R.id.card_status);

            if(type==1) {
                status_ary = status_ary1;
            } else if(type==2) {
                status_ary = status_ary2;
            }else{
                status_ary = status_ary3;
            }
                arrayAdapter = new ArrayAdapter<String>(activity, R.layout.spinnertv_status, status_ary) {
                    @Override
                    public View getDropDownView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {

                        TextView v = (TextView) super.getDropDownView(position, convertView, parent);
                        android.view.ViewGroup.LayoutParams layoutParams = v.getLayoutParams();
                        layoutParams.width = LinearLayout.LayoutParams.MATCH_PARENT;
                        layoutParams.height = LinearLayout.LayoutParams.WRAP_CONTENT;
                        v.setPadding(16, 8, 8, 8);
                        v.setLayoutParams(layoutParams);
                        Typeface typeface = Typeface.createFromAsset(activity.getResources().getAssets(), "montserrat_medium.ttf");
                        v.setTextColor(activity.getResources().getColor(R.color.colorblack_50percent));
                        v.setTypeface(typeface);


                        return v;
                    }
                };


            arrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spnr_status_alert.setAdapter(arrayAdapter);

            spnr_status_alert.setOnTouchListener(new View.OnTouchListener() {
                @Override
                public boolean onTouch(View view, MotionEvent motionEvent) {

                    spnrtouched = true;
                    return false;
                }
            });
            spnr_status_alert.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> adapterView, View view, int i, long l) {

                    if (spnrtouched) {

                        String item_status = spnr_status_alert.getSelectedItem().toString();
                        if (!item_status.equals("Closed")) {

                            card_status.setCardBackgroundColor(activity.getResources().getColor(R.color.colorAccent));
                            TextView tv = (TextView) spnr_status_alert.getSelectedView();
                            if (tv != null) {

                                Drawable rightdrawable = AppCompatResources.getDrawable(activity, R.drawable.dropdown_white);
                                tv.setCompoundDrawablesWithIntrinsicBounds(null, null, rightdrawable, null);
                                tv.setTextColor(activity.getResources().getColor(R.color.colorwhite));
                            }
                        } else {

                            card_status.setCardBackgroundColor(Color.parseColor("#54808080"));
                            TextView tv = (TextView) spnr_status_alert.getSelectedView();
                            if (tv != null) {

                                Drawable rightdrawable = AppCompatResources.getDrawable(activity, R.drawable.dropdown_grey);
                                tv.setCompoundDrawablesWithIntrinsicBounds(null, null, rightdrawable, null);
                                tv.setTextColor(Color.parseColor("#7C7C7C"));
                            }
                        }
                        if (!item_status.equals(alertList.get(getAdapterPosition()).getStatus())) {
                            statusupdateListener.updateAlertstatus(alertList.get(getAdapterPosition()).getSos_id(), item_status,getAdapterPosition());
                        }
                    }
                }

                @Override
                public void onNothingSelected(AdapterView<?> adapterView) {

                }
            });
        }
    }

    public interface StatusupdateListener {

        void updateAlertstatus(String sosid, String status, int adapterPosition);

    }

}
