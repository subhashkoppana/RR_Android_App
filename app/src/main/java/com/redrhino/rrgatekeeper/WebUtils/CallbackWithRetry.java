package com.redrhino.rrgatekeeper.WebUtils;

import android.os.Handler;

import androidx.annotation.NonNull;

import retrofit2.Call;
import retrofit2.Callback;

public abstract class CallbackWithRetry<T> implements Callback<T> {

    private static final int RETRY_COUNT = 5;
    private static final double RETRY_DELAY = 500;
    private int retryCount = 0;

    @Override
    public void onFailure(@NonNull final Call<T> call,@NonNull Throwable t) {
        retryCount++;
        if (retryCount <= RETRY_COUNT) {
            int expDelay = (int) (RETRY_DELAY * Math.pow(2, Math.max(0, retryCount - 1)));
            new Handler().postDelayed(() -> retry(call), expDelay);
        } else {
            onFailedAfterRetry(t);
        }
    }

    private void retry(Call<T> call) {
        call.clone().enqueue(this);
    }

    public abstract void onFailedAfterRetry(Throwable t);


}
