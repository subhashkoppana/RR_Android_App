package com.redrhino.rrgatekeeper.Components;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.text.Html;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.redrhino.rrgatekeeper.R;


public class MessageAlertdialog {


    private static MessageAlertdialog messageAlertdialog;
    private PostitiveListener postitiveListener;
    private NegativeListener negativeListener;

    private MessageAlertdialog() {
    }

    public static synchronized MessageAlertdialog getInstance() {

        if (messageAlertdialog == null) {

            messageAlertdialog = new MessageAlertdialog();
        }
        return messageAlertdialog;
    }

    public void setNegativeListener(NegativeListener negativeListener) {
        this.negativeListener = negativeListener;
    }

    public void setPostitiveListener(PostitiveListener postitiveListener) {
        this.postitiveListener = postitiveListener;
    }

    public void displayAlertdialog(Context context, String title, String message, String postvText, String negtvText) {

        AlertDialog.Builder alertDialogBuilder = new AlertDialog.Builder(context);
        LayoutInflater layoutInflater = LayoutInflater.from(context);
        View inflatevw = layoutInflater.inflate(R.layout.alertdialoglyt, null);
        AlertDialog alertDialog = alertDialogBuilder.create();
        alertDialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        alertDialog.setCancelable(false);
        alertDialog.setCanceledOnTouchOutside(false);
        alertDialog.setView(inflatevw, 24, 0, 24, 0);// margins for alertdialog
        if (context != null) {
            alertDialog.show();
        }
        Button btn_positive = inflatevw.findViewById(R.id.btn_ok_alert);
        Button btn_negative = inflatevw.findViewById(R.id.btn_cancel_alert);
        TextView tv_message = inflatevw.findViewById(R.id.tv_alertmessage);
        TextView tv_alerttitle = inflatevw.findViewById(R.id.tv_alerttitle);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {

            tv_alerttitle.setText(Html.fromHtml(title, Html.FROM_HTML_MODE_COMPACT));

        } else {
            tv_alerttitle.setText(Html.fromHtml(title));
        }
        tv_message.setText(message);
        btn_positive.setText(postvText);
        btn_negative.setText(negtvText);
        btn_negative.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                negativeListener.onNegativebuttonClick();
                alertDialog.dismiss();

            }
        });
        btn_positive.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                postitiveListener.onPositivebuttonClick();
                alertDialog.dismiss();

            }
        });
    }

    public interface PostitiveListener {

        void onPositivebuttonClick();
    }

    public interface NegativeListener {

        void onNegativebuttonClick();
    }


}
