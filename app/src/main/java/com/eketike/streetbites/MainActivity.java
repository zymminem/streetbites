package com.eketike.streetbites;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;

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

public class MainActivity extends AppCompatActivity implements OnMapReadyCallback {

    private GoogleMap mMap;
    private static final String CATEGORY_EXTRA = "CATEGORY";
    private static final String LOG_TAG = "MainActivity";
    private StreetBitesApi apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize Retrofit for fetching markers
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(getString(R.string.base_url))
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        apiService = retrofit.create(StreetBitesApi.class);

        BottomNavigationView nav = findViewById(R.id.bottom_navigation);
        nav.setSelectedItemId(R.id.nav_home);

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        setupCategoryClicks();
        
        nav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) return true;
            if (id == R.id.nav_map) {
                startActivity(new Intent(getApplicationContext(), MapActivity.class));
                return true;
            }
            if (id == R.id.nav_profile) {
                startActivity(new Intent(getApplicationContext(), ProfileActivity.class));
                return true;
            }
            if (id == R.id.nav_about) {
                startActivity(new Intent(getApplicationContext(), AboutActivity.class));
                return true;
            }
            return false;
        });
    }

    private void setupCategoryClicks() {
        CardView cardJunkFood = findViewById(R.id.cardJunkFood);
        CardView cardDessert = findViewById(R.id.cardDessert);
        if (cardJunkFood != null) cardJunkFood.setOnClickListener(v -> openCategory(getString(R.string.junk_food)));
        if (cardDessert != null) cardDessert.setOnClickListener(v -> openCategory(getString(R.string.dessert)));
    }

    private void openCategory(String category) {
        Intent intent = new Intent(MainActivity.this, FoodListActivity.class);
        intent.putExtra(CATEGORY_EXTRA, category);
        startActivity(intent);
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        mMap = googleMap;
        LatLng centerMalaysia = new LatLng(4.2105, 101.9758); // Adjusted to center of Peninsula Malaysia
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(centerMalaysia, 6f));
        mMap.getUiSettings().setZoomControlsEnabled(true);
        
        fetchVendorsFromMySQL();
    }

    private void fetchVendorsFromMySQL() {
        if (apiService == null) return;
        
        apiService.getRecentVendors().enqueue(new Callback<List<Vendor>>() {
            @Override
            public void onResponse(Call<List<Vendor>> call, Response<List<Vendor>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    for (Vendor v : response.body()) {
                        mMap.addMarker(new MarkerOptions()
                                .position(new LatLng(v.getLat(), v.getLng()))
                                .title(v.getName())
                                .snippet(v.getType())
                                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_ORANGE)));
                    }
                }
            }

            @Override
            public void onFailure(Call<List<Vendor>> call, Throwable t) {
                Log.e(LOG_TAG, getString(R.string.error_fetching_data), t);
            }
        });
    }
}
