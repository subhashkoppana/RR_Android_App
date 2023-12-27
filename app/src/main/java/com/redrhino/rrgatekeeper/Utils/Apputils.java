package com.redrhino.rrgatekeeper.Utils;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.redrhino.rrgatekeeper.R;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.regex.Pattern;

public class Apputils {

    static Apputils appinstance;

    public static String MyPREFERENCES = "prfs";
    public static Apputils getInstance() {

        if (appinstance == null) {

            appinstance = new Apputils();
        }
        return appinstance;

    }

    private Apputils() { }

    public static boolean isValidEmail(CharSequence paramCharSequence) {
        if (paramCharSequence == null) {
            return false;
        }
        return Patterns.EMAIL_ADDRESS.matcher(paramCharSequence).matches();
    }
    public static boolean isValidIdno(CharSequence paramCharSequence) {

        if(paramCharSequence.length()<6)
            return false;
        else
            return true;
    }
    public boolean checkPassword(String password) {

        String regx = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&])(?=\\S+$).{8,}$";
        Pattern pattern = Pattern.compile(regx);
        return pattern.matcher(password).matches();
    }



    public static boolean isEmpty(@Nullable CharSequence str) {
        return str == null || str.toString().trim().length() == 0 || str.equals("null") || str.equals("");
    }

    public static boolean isEmpty1(@Nullable CharSequence str) {
        return str == null || str.equals("null");
    }

    public static String twelvehrformat_time(String given_time) {

        // format hh:mm aa
        String[] splittime = given_time.split(":");
        int hr = Integer.parseInt(splittime[0]);
        int min = Integer.parseInt(splittime[1]);
        int sec = Integer.parseInt(splittime[2]);
        String ampm = "AM";

        String new_hr = "", new_min = "", new_sec = "";

        if (hr >= 13 && hr <= 23) {

            hr = hr - 12;
            ampm = "PM";
        }
        if (hr == 12) {

            ampm = "PM";
        }
        if (hr == 0) {

            hr = 12;
            ampm = "AM";
        }

        if (hr < 10) {

            new_hr = "0" + hr;
        } else {

            new_hr = hr + "";
        }


        if (min < 10) {

            new_min = "0" + min;
        } else {

            new_min = min + "";
        }
        return new_hr + ":" + new_min + " " + ampm;
    }


    public static String changeDateFormate(String serverDate){
        //2020-07-22 13:44:14
        DateFormat originalFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ENGLISH);
        @SuppressLint("SimpleDateFormat") DateFormat targetFormat = new SimpleDateFormat("d MMM yyyy hh:mm aa");
        Date date = null;
        try {
            date = originalFormat.parse(serverDate);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        String formattedDate = targetFormat.format(date);  // 20120821
        return formattedDate;
    }
    public static String changeDateFormate1(String serverDate){
        //2020-07-22 13:44:14
        DateFormat originalFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.ENGLISH);
        DateFormat targetFormat = new SimpleDateFormat("d MMM yyyy");
        Date date = null;
        try {
            date = originalFormat.parse(serverDate);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        String formattedDate = targetFormat.format(date);  // 20120821
        return formattedDate;
    }

    public static String changeDateFormateNoTime(String serverDate){
        //2020-07-22 13:44:14
        DateFormat originalFormat = new SimpleDateFormat("yyyy-MM-dd hh:mm:ss", Locale.ENGLISH);
        DateFormat targetFormat = new SimpleDateFormat("d MMM yyyy");
        Date date = null;
        try {
            date = originalFormat.parse(serverDate);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        String formattedDate = targetFormat.format(date);  // 20120821
        return formattedDate;
    }

    public static void showToast(Context context,String message){
        Toast.makeText(context,message,Toast.LENGTH_SHORT).show();
    }



    public Dialog displayDialog(Context context, int layoutID) {

        final Dialog dialog = new Dialog(context, R.style.customdialog_theme);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(layoutID);
        dialog.getWindow().getAttributes().windowAnimations = R.style.customdialog_theme;
        WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
        Window window = dialog.getWindow();
        lp.copyFrom(window.getAttributes());
        lp.width = WindowManager.LayoutParams.MATCH_PARENT;
        lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
        dialog.setCancelable(false);
        dialog.setCanceledOnTouchOutside(false);
        dialog.getWindow().setLayout(lp.width, lp.height);
        dialog.show();
        return dialog;
    }

    public boolean checkVehicleRegno(String vehicleNo) {

        String regx = "^[A-Z0-9 -]*$";
        Pattern pattern = Pattern.compile(regx);
        return pattern.matcher(vehicleNo).matches();
    }

    public boolean checklengthPassword(String password) {

        String regx = "^.{5,13}$";
        Pattern pattern = Pattern.compile(regx);
        return pattern.matcher(password).matches();
    }

    //Set Preference
    public static void setPref(String key, String value, Context mContext) {
        SharedPreferences sharedpreferences = mContext.getSharedPreferences(MyPREFERENCES, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = sharedpreferences.edit();
        editor.putString(key, value);
        editor.commit();
    }

    //Get Preference
    public static String getPref(String key, Context mContext) {
        SharedPreferences sharedpreferences = mContext.getSharedPreferences(MyPREFERENCES, Context.MODE_PRIVATE);
        return sharedpreferences.getString(key, null);
    }


    public boolean checklengthName(String name) {

        String regx = "^.{3,25}$";
        Pattern pattern = Pattern.compile(regx);
        return pattern.matcher(name).matches();
    }
    public static boolean isentry(Context mContext) {
        return Apputils.getPref(mContext.getString(R.string.pref_locationtype), mContext).equalsIgnoreCase("entry_gate");
    }
    public static boolean isexit(Context mContext) {
        return Apputils.getPref(mContext.getString(R.string.pref_locationtype), mContext).equalsIgnoreCase("exit_gate");
    }
    public static boolean isdual(Context mContext) {
        return Apputils.getPref(mContext.getString(R.string.pref_locationtype), mContext).equalsIgnoreCase("dual");
    }
    public static boolean issecondarysecuritylocation( Context mContext) {
        return Apputils.getPref(mContext.getString(R.string.pref_locationtype), mContext).equalsIgnoreCase("secondary_security_location");
    }


    public boolean checkMobile(String mobilenumber) {

        if (!TextUtils.isEmpty(mobilenumber)) {
            String regx = "^[0-9]{9}$";
            Pattern pattern = Pattern.compile(regx);
            return pattern.matcher(mobilenumber).matches();
        }
        return false;
    }

    public boolean check10digitMobile(String mobilenumber) {

        if (!TextUtils.isEmpty(mobilenumber)) {
            String regx = "^[0-9]{9,12}$";
            Pattern pattern = Pattern.compile(regx);
            return pattern.matcher(mobilenumber).matches();
        }
        return false;
    }

    public static  Dialog Singlebuttondialog(Context context, String message, View.OnClickListener onClickListener) {

        final Dialog dialog = new Dialog(context, R.style.customdialog_theme);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.singlebtnalertdlglyt);
        dialog.getWindow().getAttributes().windowAnimations = R.style.customdialog_theme;
        WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
        Window window = dialog.getWindow();
        lp.copyFrom(window.getAttributes());
        lp.width = WindowManager.LayoutParams.MATCH_PARENT;
        lp.height = WindowManager.LayoutParams.WRAP_CONTENT;
        dialog.setCancelable(false);
        dialog.setCanceledOnTouchOutside(false);
        dialog.getWindow().setLayout(lp.width, lp.height);
        dialog.show();
        Button btn_ok = dialog.findViewById(R.id.btn_ok_alert2);
        TextView tv_message = dialog.findViewById(R.id.tv_alertmessage2);
        tv_message.setText(message);
        btn_ok.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                dialog.dismiss();
                if(onClickListener!=null){

                    onClickListener.onClick(view);
                }
            }
        });

        return dialog;
    }



    public String twentyfourhrformat(String given_time) {

        // format HH:mm
        String[] splittime_data = given_time.split(" ");
        String[] splittime = splittime_data[0].split(":");
        int hr = Integer.parseInt(splittime[0]);
        int min = Integer.parseInt(splittime[1]);
        String ampm = splittime_data[1];
        String new_hr = "", new_min = "";
        if (hr == 12 && ampm.contains("AM")) {

            hr = 0;
        }

        if (hr >= 1 && hr < 12 && ampm.contains("PM")) {

            hr += 12;
        }


        if (hr < 10) {

            new_hr = "0" + hr;
        } else {

            new_hr = hr + "";
        }


        if (min < 10) {

            new_min = "0" + min;
        } else {

            new_min = min + "";
        }

        return new_hr + ":" + new_min;

    }

    public String reformat_date(String given_date) {

        //returns  format: dd-mm-yyyy
        String[] splitdate = given_date.split("-");
        String new_day = splitdate[2];
        String new_month = splitdate[1];
        String new_year = splitdate[0];
        return new_day + "-" + new_month + "-" + new_year;
    }


    public static String date_newformat(String given_date) {

        //returns  format: dd monthname yyyy

        String[] splitdate = given_date.split("-");
        int day = Integer.parseInt(splitdate[2]);
        int month = Integer.parseInt(splitdate[1]);
        int year = Integer.parseInt(splitdate[0]);
        String new_day = String.valueOf(day);
        String new_month = "";
        String new_year = String.valueOf(year);
        switch (month) {

            case 1:
                new_month = "Jan"; break;
            case 2:
                new_month = "Feb"; break;
            case 3:
                new_month = "Mar";break;
            case 4:
                new_month = "Apr"; break;
            case 5:
                new_month = "May";break;
            case 6:
                new_month = "Jun";break;
            case 7:
                new_month = "Jul";break;
            case 8:
                new_month = "Aug";break;
            case 9:
                new_month = "Sep";break;
            case 10:
                new_month = "Oct";break;
            case 11:
                new_month = "Nov";break;
            case 12:
                new_month = "Dec";break;
            default:
                new_month = "Jan";break;
        }
        return new_day + " " + new_month + " " + new_year;
    }
}



