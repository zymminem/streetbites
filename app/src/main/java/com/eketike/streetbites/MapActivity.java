package com.eketike.streetbites;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.FragmentActivity;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.converter.scalars.ScalarsConverterFactory;

public class MapActivity extends FragmentActivity implements OnMapReadyCallback {

    private static final String TAG = "MapActivity";
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1;
    private GoogleMap mMap;
    private StreetBitesApi apiService;
    private static final String BASE_URL = "http://10.0.2.2/serverside/";
    private FusedLocationProviderClient fusedLocationClient;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);

        // Initialize FusedLocationProviderClient
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        // Initialize Retrofit
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(ScalarsConverterFactory.create())
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        apiService = retrofit.create(StreetBitesApi.class);

        ImageButton btnBack = findViewById(R.id.btnBack);

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        BottomNavigationView nav = findViewById(R.id.bottom_navigation);
        if (nav != null) {
            nav.setSelectedItemId(R.id.nav_map);
            nav.setOnItemSelectedListener(item -> {
                int id = item.getItemId();
                if (id == R.id.nav_home) {
                    startActivity(new Intent(getApplicationContext(), MainActivity.class));
                    return true;
                } else if (id == R.id.nav_map) {
                    return true;
                } else if (id == R.id.nav_profile) {
                    startActivity(new Intent(getApplicationContext(), ProfileActivity.class));
                    return true;
                } else if (id == R.id.nav_about) {
                    startActivity(new Intent(getApplicationContext(), AboutActivity.class));
                    return true;
                }
                return false;
            });
        }

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.mapFragment);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;
        mMap.getUiSettings().setZoomControlsEnabled(true);

        enableMyLocation();

        // Check if we were directed to a specific location
        double targetLat = getIntent().getDoubleExtra("LATITUDE", -1);
        double targetLng = getIntent().getDoubleExtra("LONGITUDE", -1);
        String targetTitle = getIntent().getStringExtra("TITLE");

        if (targetLat != -1 && targetLng != -1) {
            LatLng target = new LatLng(targetLat, targetLng);
            mMap.addMarker(new MarkerOptions()
                    .position(target)
                    .title(targetTitle)
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_VIOLET)));
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(target, 15f));
        } else {
            // Try to get current accurate location
            getDeviceLocation();
        }

        addStreetFoodMarkers();
        addJunkFoodMarkers();
        addDessertMarkers();
        fetchVendorsFromServer();
    }

    private void enableMyLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED &&
            ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST_CODE);
        } else {
            if (mMap != null) {
                mMap.setMyLocationEnabled(true);
                mMap.getUiSettings().setMyLocationButtonEnabled(true);
            }
        }
    }

    private void getDeviceLocation() {
        try {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                        .addOnSuccessListener(this, location -> {
                            if (location != null) {
                                LatLng currentLatLng = new LatLng(location.getLatitude(), location.getLongitude());
                                mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 15f));
                            } else {
                                // Default fallback to Malaysia
                                LatLng centerMalaysia = new LatLng(4.2105, 101.9758);
                                mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(centerMalaysia, 6f));
                            }
                        });
            } else {
                // Fallback if permission not granted yet
                LatLng centerMalaysia = new LatLng(4.2105, 101.9758);
                mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(centerMalaysia, 6f));
            }
        } catch (SecurityException e) {
            Log.e(TAG, "getDeviceLocation: SecurityException: " + e.getMessage());
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                enableMyLocation();
                getDeviceLocation();
            } else {
                Toast.makeText(this, "Permission denied. Location features disabled.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void addStreetFoodMarkers() {
        // West Malaysia
        mMap.addMarker(new MarkerOptions()
                .position(new LatLng(3.1472, 101.7088))
                .title("Jalan Alor Street Food")
                .snippet("Must try: Grilled Chicken Wings, Satay & Coconut Ice Cream")
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)));

        mMap.addMarker(new MarkerOptions()
                .position(new LatLng(5.4322, 100.3103))
                .title("Gurney Drive Hawker Centre")
                .snippet("Famous for: Penang Laksa, Char Kway Teow & Rojak")
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)));

        // Sabah
        mMap.addMarker(new MarkerOptions()
                .position(new LatLng(5.9831, 116.0765))
                .title("Gaya Street Night Market, KK")
                .snippet("Best for: Bak Kut Teh, Laksa & Local Crafts")
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)));

        mMap.addMarker(new MarkerOptions()
                .position(new LatLng(5.9450, 116.0820))
                .title("Lido Square, Kota Kinabalu")
                .snippet("Famous for: Fried Fish Noodles & Local Snacks")
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)));

        mMap.addMarker(new MarkerOptions()
                .position(new LatLng(5.8394, 118.1172))
                .title("Sandakan Central Market")
                .snippet("Try: Fresh Seafood & UFO Tarts")
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)));

        // Sarawak
        mMap.addMarker(new MarkerOptions()
                .position(new LatLng(1.5588, 110.3444))
                .title("Carpenter Street, Kuching")
                .snippet("Must try: Sarawak Laksa & Kolo Mee")
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)));

        mMap.addMarker(new MarkerOptions()
                .position(new LatLng(1.4172, 110.2215))
                .title("Siniawan Night Market, Bau")
                .snippet("Try: Bamboo Chicken & Pitcher Plant Rice")
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)));

        mMap.addMarker(new MarkerOptions()
                .position(new LatLng(2.2878, 111.8275))
                .title("Sibu Central Market")
                .snippet("Must try: Sibu Kompia & Kampua Mee")
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)));
    }

    private void addJunkFoodMarkers() {
        mMap.addMarker(new MarkerOptions()
                .position(new LatLng(3.1475, 101.7100))
                .title("McDonald's Bukit Bintang")
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED)));
    }

    private void addDessertMarkers() {
        mMap.addMarker(new MarkerOptions()
                .position(new LatLng(5.4171, 100.3306))
                .title("Penang Road Teochew Chendul")
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN)));

        // East Malaysia Desserts
        mMap.addMarker(new MarkerOptions()
                .position(new LatLng(1.5592, 110.3542))
                .title("R.G. Gula Apong Ice Cream, Kuching")
                .snippet("Famous Sarawak Nipah Palm Sugar Ice Cream")
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN)));

        mMap.addMarker(new MarkerOptions()
                .position(new LatLng(5.9721, 116.0658))
                .title("Coconut Pudding @ Tanjung Aru")
                .snippet("Refreshing Sabah Coconut Pudding")
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN)));
    }

    private void fetchVendorsFromServer() {
        apiService.getRecentVendors().enqueue(new Callback<>() {
            @Override
            public void onResponse(@NonNull Call<List<Vendor>> call, @NonNull Response<List<Vendor>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    for (Vendor vendor : response.body()) {
                        // Create a coordinate for each vendor
                        LatLng position = new LatLng(vendor.getLat(), vendor.getLng());

                        // Add the marker to the Google Map
                        mMap.addMarker(new MarkerOptions()
                                .position(position)
                                .title(vendor.getName())
                                .snippet("Type: " + vendor.getType()));
                    }
                }
            }

            @Override
            public void onFailure(@NonNull Call<List<Vendor>> call, @NonNull Throwable t) {
                Log.e(TAG, "Could not load markers: " + t.getMessage());
            }
        });
    }
}
