package com.redrhino.rrgatekeeper.WebUtils;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.converter.scalars.ScalarsConverterFactory;

public class Apiclient {

//    public static final String BASE_URL = "http://18.188.210.58/api/";
 //  public static final String BASE_URL = "http://versatilemobitech.mobi/redrhino/api/";
//    public static final String BASE_URL = "http://15.207.71.115/api/";
//    public static final String BASE_URL = "http://3.142.67.204/api/";
//
//
//
//
   //Live
   public static final String BASE_URL = "https://www.redrhinoghana.com/api/";

//TEST
/*    public static final String BASE_URL = "http://18.224.139.242/api/";*/

    private static Retrofit retrofit = null;
    private static final int REQUEST_TIMEOUT = 60;

    public static Retrofit getRetrofit() {

        OkHttpClient okHttpClient = new OkHttpClient.Builder()
                .readTimeout(REQUEST_TIMEOUT, TimeUnit.SECONDS)
                .writeTimeout(REQUEST_TIMEOUT, TimeUnit.SECONDS)
                .connectTimeout(REQUEST_TIMEOUT, TimeUnit.SECONDS)
                .retryOnConnectionFailure(true)
                .build();

        Gson gson = new GsonBuilder()
                .setLenient()
                .create();

        retrofit = new Retrofit.Builder().baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create(gson))
                .addConverterFactory(ScalarsConverterFactory.create())
                .client(okHttpClient).build();
        return retrofit;
    }


}
