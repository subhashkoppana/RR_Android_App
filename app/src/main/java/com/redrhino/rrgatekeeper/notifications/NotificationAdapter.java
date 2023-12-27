package com.redrhino.rrgatekeeper.notifications;

import android.content.Context;
import android.os.Build;
import android.text.Html;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.recyclerview.widget.RecyclerView;

import com.redrhino.rrgatekeeper.R;
import com.redrhino.rrgatekeeper.Utils.Apputils;
import com.redrhino.rrgatekeeper.notifications.model.NotiData;

import java.util.ArrayList;
import java.util.List;

public class NotificationAdapter extends RecyclerView.Adapter<NotificationAdapter.NotificationViewHolder> {

    Context context;
  //  List<PendingGuestRequestsItem> pendingGuestRequestsItemList = new ArrayList<>();
    List<NotiData> list = new ArrayList<>();
    NotificationClick notificationClick;


    public NotificationAdapter(Context context, List<NotiData> list, NotificationClick notificationClick) {
        this.context = context;
        this.list = list;
        this.notificationClick = notificationClick;
    }



    @NonNull
    @Override
    public NotificationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
       int layout = R.layout.notification_design;
       return new NotificationAdapter.NotificationViewHolder(LayoutInflater.from(parent.getContext()).inflate(layout,parent,false));
    }

    @Override
    public void onBindViewHolder(@NonNull NotificationViewHolder holder, int position) {

        NotiData notiData = list.get(position);

        switch (notiData.getNoti_type()) {
            case "notification": {
                holder.noti_layout.setVisibility(View.VISIBLE);
                holder.childrequest_layout.setVisibility(View.GONE);
                holder.guestrequest_layout.setVisibility(View.GONE);

                holder.tv_status1_notif.setText(notiData.getNotification_title());
                String[] date = notiData.getNoti_created_time().split(" ");
                String text = "<font color=#000000>" + notiData.getNotification_title()
                        + "</font> <font color=#FB4248>" + Apputils.date_newformat(date[0])+" "+Apputils.twelvehrformat_time(date[1]) + "</font>";

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    holder.tv_status1_notif.setText(Html.fromHtml(text, Html.FROM_HTML_MODE_COMPACT));
                } else {
                    holder.tv_status1_notif.setText(Html.fromHtml(text));
                }
                String ss = notiData.getNotification_description();
                ss = ss.replace("\\n ", "\n");
                System.out.println("fkjnjjnfdnj......." + ss.contains("\\n"));
                holder.tv_descrptn_notif.setText(ss);
                break;
            }
            case "child": {
                String[] date = notiData.getCreated_time().split(" ");
//                String text = "<font color=#000000>Pending Child Request </font> <font color=#FB4248>"
//                        + Apputils.date_newformat(date[0]) + "  " + Apputils.getInstance().twelvehrformat_time(date[1]) + "</font>";

                String text;
                if (notiData.getStatus().equalsIgnoreCase("Authorized"))
                {
                    text = "<font color=#000000>"+ "Approved"+" Child Request </font> <font color=#FB4248>"
                            + Apputils.date_newformat(date[0]) + "  " + Apputils.getInstance().twelvehrformat_time(date[1]) + "</font>";
                }
                else
                {
                    text = "<font color=#000000>"+ notiData.getStatus()+" Child Request </font> <font color=#FB4248>"
                            + Apputils.date_newformat(date[0]) + "  " + Apputils.getInstance().twelvehrformat_time(date[1]) + "</font>";
                }




                holder.noti_layout.setVisibility(View.GONE);
                holder.childrequest_layout.setVisibility(View.VISIBLE);
                holder.guestrequest_layout.setVisibility(View.GONE);

                if (!Apputils.isEmpty(notiData.getAccompanied_with())) {
                //    String text1 = "<b>" + notiData.getChild_name() + "</b> with " + notiData.getAccompanied_with() + "<font> at gate, need authentication</font>";
                    String text1;
                    if (notiData.getStatus().equalsIgnoreCase("Authorized"))
                    {
                        text1  = "Child exit "+"Approved"+" by "+"<b>" + notiData.getAccompanied_with() + "</b> </font>";
                    }
                    else
                    {
                        text1 = "Child exit "+notiData.getStatus()+" by "+"<b>" + notiData.getAccompanied_with() + "</b> </font>";
                    }

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                        holder.ctv2.setText(notiData.getChild_name()+" "+Html.fromHtml(text1.replace("Child",""), Html.FROM_HTML_MODE_COMPACT));
                    } else {
                        holder.ctv2.setText(Html.fromHtml(text1));
                    }

                } else {
                //    String text1 = "<b>" + notiData.getChild_name() + "</b> at gate, need authentication</font>";
                    String text1;
                    if (notiData.getStatus().equalsIgnoreCase("Authorized"))
                    {
                       text1 = "Child exit "+"Approved"+" by "+"<b>" + notiData.getResident_name() + "</b> </font>";
                    }
                    else
                    {
                        text1 = "Child exit "+notiData.getStatus()+" by "+"<b>" + notiData.getResident_name() + "</b> </font>";
                    }


                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                        holder.ctv2.setText(Html.fromHtml(text1, Html.FROM_HTML_MODE_COMPACT));
                    } else {
                        holder.ctv2.setText(Html.fromHtml(text1));
                    }

                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    holder.ctv1.setText(Html.fromHtml(text, Html.FROM_HTML_MODE_COMPACT));
                } else {
                    holder.ctv1.setText(Html.fromHtml(text));
                }

                break;
            }
            
            case "guest": {
                String[] date = notiData.getEntry_time().split(" ");
//                String text = "<font color=#000000>Pending Guest Request </font> <font color=#FB4248>"
//                        + Apputils.date_newformat(date[0]) + "  " + Apputils.getInstance().twelvehrformat_time(date[1]) + "</font>";

                String text;
                if (notiData.getStatus().equalsIgnoreCase("Rejected"))
                {
                     text = "<font color=#000000>"+"Declined"+" Visitor Request"+"</font> <font color=#FB4248>"
                            + Apputils.date_newformat(date[0]) + "  " + Apputils.getInstance().twelvehrformat_time(date[1]) + "</font>";
                }
                else
                {
                    text = "<font color=#000000>"+notiData.getStatus()+" Visitor Request"+"</font> <font color=#FB4248>"
                            + Apputils.date_newformat(date[0]) + "  " + Apputils.getInstance().twelvehrformat_time(date[1]) + "</font>";
                }


                holder.noti_layout.setVisibility(View.GONE);
                holder.childrequest_layout.setVisibility(View.GONE);
                holder.guestrequest_layout.setVisibility(View.VISIBLE);

            //    String text1 = "<b>" + notiData.getVisitor_name() + "</b> at gate, need authentication  to allow inside</font>";

                String text1;
                if (notiData.getStatus().equalsIgnoreCase("Rejected"))
                {
                    text1 = "Visitor request "+"Declined"+" by "+"<b>" + notiData.getResident_name() + "</b> </font>";
                }
                else
                {
                    text1 = "Visitor request "+notiData.getStatus()+" by "+"<b>" + notiData.getResident_name() + "</b> </font>";
                }



                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    holder.tv2.setText(notiData.getVisitor_name()+" "+Html.fromHtml(text1.replace("Visitor",""), Html.FROM_HTML_MODE_COMPACT));
                } else {
                    holder.tv2.setText(Html.fromHtml(text1));
                }


                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    holder.tv1.setText(Html.fromHtml(text, Html.FROM_HTML_MODE_COMPACT));
                } else {
                    holder.tv1.setText(Html.fromHtml(text));
                }

              //  holder.tv1.setText(notiData.getStatus()+" Visitor Request ");
                break;
            }
        }



        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                notificationClick.NotificationClick(list.get(position).getNotification_title(),notiData);
            }
        });

    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public class NotificationViewHolder extends RecyclerView.ViewHolder {

        TextView ctv1 , ctv2;
        TextView tv1 , tv2;
        TextView tv_status1_notif , tv_descrptn_notif;
        ConstraintLayout noti_layout,childrequest_layout,guestrequest_layout;

        public NotificationViewHolder(@NonNull View itemView) {
            super(itemView);

            ctv1 = itemView.findViewById(R.id.ctv1);
            ctv2 = itemView.findViewById(R.id.ctv2);
            tv1 = itemView.findViewById(R.id.tv1);
            tv2 = itemView.findViewById(R.id.tv2);
            noti_layout = itemView.findViewById(R.id.noti_layout);
            childrequest_layout = itemView.findViewById(R.id.childrequest_layout);
            guestrequest_layout = itemView.findViewById(R.id.guestrequest_layout);
            tv_status1_notif = itemView.findViewById(R.id.tv_status1_notif);
            tv_descrptn_notif = itemView.findViewById(R.id.tv_descrptn_notif);

        }
    }
}
