package com.redrhino.rrgatekeeper.ModelClasses;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.firebase.messaging.RemoteMessage;

public class NotiData implements Parcelable {

    private String gotnotificication;

    private RemoteMessage noti_data;
    public NotiData(String gotnotificication, RemoteMessage noti_data){
        this.gotnotificication = gotnotificication;
        this.noti_data = noti_data;
    }
    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(this.gotnotificication);
        dest.writeParcelable(this.noti_data, flags);
    }

    public NotiData() {
    }

    protected NotiData(Parcel in) {
        this.gotnotificication = in.readString();
        this.noti_data = in.readParcelable(RemoteMessage.class.getClassLoader());
    }

    public static final Creator<NotiData> CREATOR = new Creator<NotiData>() {
        @Override
        public NotiData createFromParcel(Parcel source) {
            return new NotiData(source);
        }

        @Override
        public NotiData[] newArray(int size) {
            return new NotiData[size];
        }
    };
    public String getGotnotificication() {
        return gotnotificication;
    }

    public void setGotnotificication(String gotnotificication) {
        this.gotnotificication = gotnotificication;
    }

    public RemoteMessage getNoti_data() {
        return noti_data;
    }

    public void setNoti_data(RemoteMessage noti_data) {
        this.noti_data = noti_data;
    }

}
