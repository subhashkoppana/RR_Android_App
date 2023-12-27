package com.redrhino.rrgatekeeper;

import android.app.Activity;
import android.app.ProgressDialog;
import android.content.Context;
import android.graphics.Color;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;

import com.google.android.material.snackbar.Snackbar;
import com.redrhino.rrgatekeeper.LocalPreferences.UserPrefs;

public abstract class BaseActivity extends AppCompatActivity {

    ProgressDialog progressDialog;
    public static UserPrefs userPrefs;
    Snackbar snackbar = null;

   // public static PreferenceManager preferenceManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_base);
        progressDialog = new ProgressDialog(BaseActivity.this, R.style.DatePickerDialogTheme);
        userPrefs = UserPrefs.getInstance(BaseActivity.this);

      //  preferenceManager = PreferenceManager.getInstance(BaseActivity.this);

    }
    public void callHomeMethod(){}

    public void showSnackbar(View view, String message, String action_msg) {

        snackbar = Snackbar.make(view, message, Snackbar.LENGTH_LONG).setAction(action_msg, new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                snackbar.dismiss();
            }
        });
        View view1 = snackbar.getView();
        view1.setBackgroundColor(ContextCompat.getColor(BaseActivity.this, R.color.colorAccent));
        TextView snackbarActionTextView = view1.findViewById(R.id.snackbar_action);
        snackbarActionTextView.setTypeface(ResourcesCompat.getFont(BaseActivity.this, R.font.montserrat_bold));
        snackbar.setActionTextColor(Color.WHITE);

        TextView tv = view1.findViewById(R.id.snackbar_text);
        tv.setTextColor(Color.WHITE);
        tv.setTypeface(ResourcesCompat.getFont(BaseActivity.this, R.font.montserrat_semibold));
        snackbar.show();
    }

    public void showProgress(String message) {

        progressDialog.setMessage(message);
        progressDialog.setProgressStyle(ProgressDialog.STYLE_SPINNER);
        progressDialog.setCancelable(false);
        progressDialog.setCanceledOnTouchOutside(false);
        progressDialog.show();
    }

    public void hideProgress() {

        progressDialog.dismiss();
    }

    public void showToastMessage(Context context, String message) {

        if (context != null) {

            if (message != null || !message.equals("")) {

                Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
            }
        }
    }

    public boolean isNetworkConnected() {

        ConnectivityManager connectivityManager = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        if (connectivityManager != null) {

            NetworkInfo networkInfo = connectivityManager.getActiveNetworkInfo();
            return networkInfo != null && networkInfo.isConnected();
        } else {

            return false;
        }
    }

    public void hideKeypad(Activity activity) {

        if (activity != null && activity.getWindow() != null && activity.getWindow().getDecorView() != null) {

            InputMethodManager imm = (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.hideSoftInputFromWindow(activity.getWindow().getDecorView().getWindowToken(), 0);
            }
        }
    }

    public void showKeypad(Activity activity) {

        if (activity != null && activity.getWindow() != null && activity.getWindow().getDecorView() != null) {
            InputMethodManager imm = (InputMethodManager) activity.getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) {
                imm.toggleSoftInput(InputMethodManager.SHOW_FORCED, 0);
            }
        }
    }
}
