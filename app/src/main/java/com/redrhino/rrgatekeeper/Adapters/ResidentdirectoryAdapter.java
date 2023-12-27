package com.redrhino.rrgatekeeper.Adapters;

import android.app.Dialog;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.RequestOptions;
import com.bumptech.glide.request.target.Target;
import com.redrhino.rrgatekeeper.Activities.ResidentDirectoryActivity;
import com.redrhino.rrgatekeeper.ModelClasses.ResidentDirectory;
import com.redrhino.rrgatekeeper.R;
import com.redrhino.rrgatekeeper.Utils.Apputils;

import java.util.ArrayList;
import java.util.List;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.RecyclerView;

public class ResidentdirectoryAdapter extends RecyclerView.Adapter<ResidentdirectoryAdapter.ResidentdirectoryViewholder> {

    private Context context;
    public List<ResidentDirectory> residentDirectoryList = new ArrayList<>();
    ResidentDirectoryActivity residentDirectoryActivity;
    EditText et_searchres;
    String call="";

    public ResidentdirectoryAdapter(EditText et_searchres,List<ResidentDirectory> residentDirectoryList, ResidentDirectoryActivity residentDirectoryActivity,String call) {

        this.et_searchres = et_searchres;
        this.residentDirectoryList = residentDirectoryList;
        this.residentDirectoryActivity=residentDirectoryActivity;
        this.call=call;
    }

    @NonNull
    @Override
    public ResidentdirectoryViewholder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        context = parent.getContext();
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_residentdirectory, parent, false);
        return new ResidentdirectoryAdapter.ResidentdirectoryViewholder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ResidentdirectoryViewholder holder, int position) {

        ResidentDirectory residentDirectory = residentDirectoryList.get(position);
        holder.tv_name.setText(residentDirectory.getResident_name());
//        if(residentDirectory.getShow_name().equalsIgnoreCase("Yes")){
//
//        }
//        else if(residentDirectory.getShow_name().equalsIgnoreCase("No")){
//            holder.tv_name.setText("XXXXXXXX");
//
//        }


        holder.tv_block.setText(residentDirectory.getBlock_department_name());
        System.out.println("fvjbhfvbjfvjvf...."+residentDirectoryActivity.loginResponse.getData().getSite_type());
            holder.tv_flat.setText(String.format("%s", residentDirectory.getProperty_number()));

        if (residentDirectoryActivity.loginResponse.getData().getResident_dial())
        {
            if (residentDirectory.getResident_mobile().equalsIgnoreCase("0"))
            {
                holder.ib_call.setVisibility(View.GONE);
            }
            else
            {
                if(call.equals("1")) {
                    holder.ib_call.setVisibility(View.VISIBLE);
                    holder.itemView.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            try {

                                Dialog dialog = Apputils.getInstance().displayDialog(context, R.layout.dialog_res_detls);
                                TextView tv_name_res_detls = dialog.findViewById(R.id.tv_name_res_detls);
                                TextView tv_mobile_res_detls = dialog.findViewById(R.id.tv_mobile_res_detls);
                                TextView tv_email_res_detls = dialog.findViewById(R.id.tv_email_res_detls);
                                TextView tv_validto_res_detls = dialog.findViewById(R.id.tv_validto_res_detls);
                                TextView tv_isminor_res_detls = dialog.findViewById(R.id.tv_isminor_res_detls);
                                TextView tv_restype_res_detls = dialog.findViewById(R.id.tv_restype_res_detls);
                                ImageView civ_res_detls = dialog.findViewById(R.id.civ_res_detls);
                                ImageButton ib_close_res_detls = dialog.findViewById(R.id.ib_close_res_detls);

                                ResidentDirectory residentDirectory = residentDirectoryList.get(position);
                                tv_name_res_detls.setText(residentDirectory.getResident_name());
                                tv_email_res_detls.setText(residentDirectory.getResident_email());

                                tv_restype_res_detls.setText(residentDirectory.getResident_type());

                                if (!residentDirectory.getCountry_code().equals("0")) {
                                    tv_mobile_res_detls.setText("+" + residentDirectory.getCountry_code() + " " + residentDirectory.getResident_mobile());
                                } else {
                                    tv_mobile_res_detls.setText(residentDirectory.getResident_mobile());
                                }

                                if (residentDirectoryActivity.loginResponse.getData().getResident_dial()) {
                                    if (residentDirectory.getResident_mobile().equalsIgnoreCase("0")) {
                                        tv_mobile_res_detls.setVisibility(View.GONE);
                                    } else {
                                        tv_mobile_res_detls.setVisibility(View.VISIBLE);
                                    }
                                }
                                else
                                {
                                    tv_mobile_res_detls.setVisibility(View.GONE);
                                }
                                //   tv_validto_res_detls.setText("Valid till: " + Apputils.getInstance().reformat_date(residentDirectory.getValid_to()));


                                if (residentDirectory.getResident_type().equalsIgnoreCase("Tenant"))
                                {
                                    String date = residentDirectory.getValid_to();
                                    tv_validto_res_detls.setText("Valid till: " + Apputils.getInstance().date_newformat(date));

                                    tv_validto_res_detls.setVisibility(View.VISIBLE);

                                }
                                else
                                {
                                    tv_validto_res_detls.setVisibility(View.GONE);

                                }

//                        String date = residentDirectory.getValid_to();
//                        tv_validto_res_detls.setText("Valid till: " + Apputils.getInstance().date_newformat(date));


                                if (residentDirectory.getIs_minor().equals("No")) {
                                    tv_isminor_res_detls.setText("");
                                    tv_isminor_res_detls.setVisibility(View.GONE);
                                } else {
                                    tv_isminor_res_detls.setText("Child");
                                    tv_isminor_res_detls.setVisibility(View.VISIBLE);
                                }


                                Glide.with(residentDirectoryActivity).load(residentDirectory.getResident_profile_picture()).placeholder(R.drawable.user_img1)
                                        .error(R.drawable.user_img1).addListener(new RequestListener<Drawable>() {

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
                                        .apply(RequestOptions.circleCropTransform()).into(civ_res_detls);

                                ib_close_res_detls.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {

                                        dialog.dismiss();
                                    }
                                });

                            } catch (Exception e) {

                                e.printStackTrace();
                            }

                        }
                    });
                }
                else {
                    holder.ib_call.setVisibility(View.GONE);
                }
            }
        }
        else
        {
            holder.ib_call.setVisibility(View.GONE);
        }



    }

    @Override
    public int getItemCount() {
        return residentDirectoryList.size();
    }

    public class ResidentdirectoryViewholder extends RecyclerView.ViewHolder {

        TextView tv_name, tv_flat, tv_block,tvValidExpDate;
        ImageButton ib_call;


        public ResidentdirectoryViewholder(@NonNull View itemView) {

            super(itemView);
            tv_name = itemView.findViewById(R.id.tv_name);
            tv_flat = itemView.findViewById(R.id.tv_flat);
            tv_block = itemView.findViewById(R.id.tv_block);
            ib_call = itemView.findViewById(R.id.ib_call);
            tvValidExpDate = itemView.findViewById(R.id.tvValidExpDate);

            ib_call.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
//                    et_searchres.getText().clear();

                        InputMethodManager imm = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);


                    String res_mobile = residentDirectoryList.get(getAdapterPosition()).getResident_mobile();
                    String res_mobile_code = "+"+residentDirectoryList.get(getAdapterPosition()).getCountry_code();
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {

                        residentDirectoryActivity.checkCallpermission(res_mobile_code+res_mobile);

                    } else {

                        residentDirectoryActivity.call(res_mobile_code+res_mobile);
                    }
                }
            });
        }
    }
}
