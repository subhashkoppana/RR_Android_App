package com.redrhino.rrgatekeeper.Components;

import android.content.Context;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationListener;
import android.os.Bundle;
import android.util.Log;

import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.api.GoogleApiClient;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class LocationService implements GoogleApiClient.ConnectionCallbacks, GoogleApiClient.OnConnectionFailedListener, LocationListener {


    private LocationService.CurrentLocationlistener currentLocationlistener;
    private Context context;
    public GoogleApiClient mGoogleApiClient;

    public LocationService(Context context, CurrentLocationlistener currentLocationlistener) {

        this.context = context;
        this.currentLocationlistener = currentLocationlistener;
        mGoogleApiClient = new GoogleApiClient.Builder(context)
                .addConnectionCallbacks(this)
                .addOnConnectionFailedListener(this)
                .addApi(LocationServices.API).build();
        mGoogleApiClient.connect();

        /*
        mLocationManager = (LocationManager) context.getSystemService(Context.LOCATION_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {

            if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                    || ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions((Activity) context, new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION}, PERMISSIONS_REQ_LOCATION);

            } else {

                mLocationManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 0, 0, this);
            }
        } else {

            assert mLocationManager != null;
            mLocationManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 0, 0, this);
        }*/

    }


    @Override
    public void onLocationChanged(Location location) {

        currentLocationlistener.getUpdatedLoc(getAddress(location.getLatitude(), location.getLongitude()));

    }

    @Override
    public void onStatusChanged(String s, int i, Bundle bundle) {

    }

    @Override
    public void onProviderEnabled(String s) {

    }

    @Override
    public void onProviderDisabled(String s) {

    }

    @Override
    public void onConnectionFailed(ConnectionResult result) {

        Log.e("LOCATION SERVICE", "Connection failed::" + result.getErrorCode());
    }

    @Override
    public void onConnected(Bundle arg0) {

        Task<Location> location_Task = LocationServices.getFusedLocationProviderClient(context).getLastLocation();
        if (location_Task != null) {
            location_Task.addOnSuccessListener(new OnSuccessListener<Location>() {
                @Override
                public void onSuccess(Location location) {
                    if (location != null) {
                        Log.e("LOCATION SERVICE", "ON API CONNECTED::" + getAddress(location.getLatitude(), location.getLongitude()));
                        currentLocationlistener.getUpdatedLoc(getAddress(location.getLatitude(), location.getLongitude()));
                        startLocationUpdates();
                    }
                }
            });
        }
    }

    @Override
    public void onConnectionSuspended(int arg0) {

        mGoogleApiClient.connect();
    }

    public interface CurrentLocationlistener {
        void getUpdatedLoc(String address);
    }

    private void startLocationUpdates() {

        LocationRequest mLocationRequest = new LocationRequest();
        mLocationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);
        mLocationRequest.setInterval(10000);
        mLocationRequest.setFastestInterval(5000);
        LocationServices.getFusedLocationProviderClient(context).requestLocationUpdates(mLocationRequest, null);
    }

    private String getAddress(double latitude, double longitude) {

        Geocoder geocoder = new Geocoder(context, Locale.getDefault());
        try {
            List<Address> addresses = geocoder.getFromLocation(latitude, longitude, 1);
            Address obj = addresses.get(0);
            return obj.getAddressLine(0);

        } catch (IOException e) {

            Log.e("LOCATION SERVICE", "error occured");
        }

        return null;
    }


}
