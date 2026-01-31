package com.eketike.streetbites;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.bumptech.glide.Glide;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.tasks.CancellationTokenSource;
import com.google.android.material.bottomnavigation.BottomNavigationView;


import java.util.Objects;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.converter.scalars.ScalarsConverterFactory;

public class ProfileActivity extends AppCompatActivity {

    private static final String TAG = "ProfileActivity";
    private TextView tvEmail;
    private EditText etVendorName, etLatitude, etLongitude;
    private Spinner spinnerType;

    private GoogleSignInClient mGoogleSignInClient;
    private FusedLocationProviderClient fusedLocationClient;
    private ApiService apiService;

    private static final int LOCATION_PERMISSION_REQUEST_CODE = 100;
    // Points to the directory containing api.php
    private static final String BASE_URL = "http://192.168.100.52/serverside/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // Initialize Retrofit
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(ScalarsConverterFactory.create())
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        apiService = retrofit.create(ApiService.class);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        // UI Initialization
        ImageView imageView = findViewById(R.id.imageView);
        TextView tvName = findViewById(R.id.tvName);
        tvEmail = findViewById(R.id.tvEmail);
        TextView tvUserId = findViewById(R.id.tvUserId);
        Button btnSignOut = findViewById(R.id.btnSignOut);
        ImageButton btnBack = findViewById(R.id.btnBack);
        Button btnGetCurrentLocation = findViewById(R.id.btnGetCurrentLocation);
        etVendorName = findViewById(R.id.etVendorName);
        etLatitude = findViewById(R.id.etLatitude);
        etLongitude = findViewById(R.id.etLongitude);
        spinnerType = findViewById(R.id.spinnerType);
        Button btnSubmit = findViewById(R.id.btnSubmit);

        if (btnBack != null) btnBack.setOnClickListener(v -> finish());

        // Setup Spinner
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.vendor_types, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerType.setAdapter(adapter);

        // Navigation
        BottomNavigationView nav = findViewById(R.id.bottom_navigation);
        if (nav != null) {
            nav.setSelectedItemId(R.id.nav_profile);
            nav.setOnItemSelectedListener(item -> {
                int id = item.getItemId();
                if (id == R.id.nav_home) {
                    startActivity(new Intent(getApplicationContext(), MainActivity.class));
                    return true;
                } else if (id == R.id.nav_map) {
                    startActivity(new Intent(getApplicationContext(), MapActivity.class));
                    return true;
                } else if (id == R.id.nav_about) {
                    startActivity(new Intent(getApplicationContext(), AboutActivity.class));
                    return true;
                }
                return false;
            });
        }

        // Google Sign In & Profile Data
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN).requestEmail().build();
        mGoogleSignInClient = GoogleSignIn.getClient(this, gso);
        GoogleSignInAccount account = GoogleSignIn.getLastSignedInAccount(this);
        if (account != null) {
            tvName.setText(account.getDisplayName());
            tvEmail.setText(account.getEmail());
            tvUserId.setText(getString(R.string.user_id_format, account.getId()));
            if (account.getPhotoUrl() != null) Glide.with(this).load(account.getPhotoUrl()).circleCrop().into(imageView);
        }

        // Listeners
        btnGetCurrentLocation.setOnClickListener(v -> requestLocationPermission());
        btnSignOut.setOnClickListener(v -> signOut());
        btnSubmit.setOnClickListener(v -> submitVendorData());
    }

    private void requestLocationPermission() {
        String[] permissions = {
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
        };

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, permissions, LOCATION_PERMISSION_REQUEST_CODE);
        } else {
            getCurrentLocation();
        }
    }

    private void getCurrentLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {

            Toast.makeText(this, "Acquiring precise GPS fix...", Toast.LENGTH_SHORT).show();

            CancellationTokenSource cts = new CancellationTokenSource();

            // Use PRIORITY_HIGH_ACCURACY to force GPS hardware usage
            fusedLocationClient.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, cts.getToken())
                    .addOnSuccessListener(this, location -> {
                        if (location != null) {
                            // Check accuracy: if accuracy > 100 meters, it might be a cell tower fix
                            Log.d(TAG, "Location Accuracy: " + location.getAccuracy() + "m");

                            etLatitude.setText(String.valueOf(location.getLatitude()));
                            etLongitude.setText(String.valueOf(location.getLongitude()));
                            Toast.makeText(this, "Location Updated (Accurate to " + (int)location.getAccuracy() + "m)", Toast.LENGTH_SHORT).show();
                        } else {
                            // If null, the GPS might be off or indoor
                            fetchLastKnownLocation();
                        }
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Location error: " + e.getMessage());
                        fetchLastKnownLocation();
                    });
        }
    }

    private void fetchLastKnownLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            fusedLocationClient.getLastLocation().addOnSuccessListener(this, lastLoc -> {
                if (lastLoc != null) {
                    etLatitude.setText(String.valueOf(lastLoc.getLatitude()));
                    etLongitude.setText(String.valueOf(lastLoc.getLongitude()));
                    Toast.makeText(this, "Using last known location (Check GPS settings for better accuracy)", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(this, "Could not detect location. Please ensure GPS is ON.", Toast.LENGTH_LONG).show();
                }
            });
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            getCurrentLocation();
        }
    }

    private void submitVendorData() {
        String vendorName = etVendorName.getText().toString().trim();
        String latStr = etLatitude.getText().toString().trim();
        String lngStr = etLongitude.getText().toString().trim();
        String type = spinnerType.getSelectedItem().toString();

        if (vendorName.isEmpty() || latStr.isEmpty() || lngStr.isEmpty()) {
            Toast.makeText(this, R.string.fill_all_fields, Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double lat = Double.parseDouble(latStr);
            double lng = Double.parseDouble(lngStr);
            String email = tvEmail.getText().toString();

            apiService.submitVendor(vendorName, lat, lng, type, email).enqueue(new Callback<>() {
                @Override
                public void onResponse(@NonNull Call<String> call, @NonNull Response<String> response) {
                    if (response.isSuccessful()) {
                        Log.d(TAG, "Server Response: " + response.body());
                        Toast.makeText(ProfileActivity.this, R.string.vendor_reported_success, Toast.LENGTH_LONG).show();
                        etVendorName.setText("");
                        etLatitude.setText("");
                        etLongitude.setText("");
                    } else {
                        Log.e(TAG, "Error: " + response.code() + " " + response.message());
                        Toast.makeText(ProfileActivity.this, getString(R.string.server_error_format, response.code()), Toast.LENGTH_SHORT).show();
                    }
                }

                @Override
                public void onFailure(@NonNull Call<String> call, @NonNull Throwable t) {
                    Log.e(TAG, "Retrofit Error: " + t.getMessage());
                    Toast.makeText(ProfileActivity.this, R.string.network_error_xampp, Toast.LENGTH_LONG).show();
                }
            });
        } catch (NumberFormatException e) {
            Toast.makeText(this, R.string.invalid_coordinates, Toast.LENGTH_SHORT).show();
        }
    }

    private void signOut() {
        mGoogleSignInClient.signOut().addOnCompleteListener(this, task -> {
            Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }
}
