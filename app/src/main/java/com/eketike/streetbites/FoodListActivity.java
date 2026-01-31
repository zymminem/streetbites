package com.eketike.streetbites;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import java.util.ArrayList;
import java.util.List;

public class FoodListActivity extends AppCompatActivity {

    private RecyclerView rvFoodList;
    private TextView tvTitle;
    private FoodAdapter adapter;
    private ImageButton btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_food_list);

        tvTitle = findViewById(R.id.tvTitle);
        rvFoodList = findViewById(R.id.rvFoodList);
        btnBack = findViewById(R.id.btnBack);

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        rvFoodList.setLayoutManager(new LinearLayoutManager(this));

        String category = getIntent().getStringExtra("CATEGORY");
        tvTitle.setText(category != null ? category : "Food List");

        setupRecyclerView(category);
        setupNavigation();
    }

    private void setupRecyclerView(String category) {
        List<FoodItem> foodItems = new ArrayList<>();
        if ("Junk Food".equals(category)) {
            // West Malaysia
            foodItems.add(new FoodItem("McDonald's Bukit Bintang", "Iconic fast food spot in KL", 3.1475, 101.7100));
            foodItems.add(new FoodItem("KFC Jalan Larut", "Famous heritage-style KFC building", 5.4221, 100.3255));
            foodItems.add(new FoodItem("Marrybrown Jalan TAR", "Popular Malaysian fast food chain", 3.1555, 101.6960));
            
            // Sarawak Street Food (Savory)
            foodItems.add(new FoodItem("Choon Hui Cafe, Kuching", "Famous Sarawak Laksa (Breakfast)", 1.5535, 110.3593));
            foodItems.add(new FoodItem("Lau Ya Keng Food Court", "Kolo Mee and Pork Satay", 1.5583, 110.3470));
            foodItems.add(new FoodItem("Top Spot Food Court", "Fresh Seafood in Kuching", 1.5567, 110.3544));
            foodItems.add(new FoodItem("Lepau Restaurant", "Authentic Dayak Cuisine (Ayam Pansuh)", 1.5512, 110.3556));
            foodItems.add(new FoodItem("Song Kheng Hai Ground", "Kompiang and Tomato Mee", 1.5542, 110.3648));
            foodItems.add(new FoodItem("Siniawan Night Market", "Try Bamboo Chicken in Bau", 1.4172, 110.2215));
            foodItems.add(new FoodItem("Sibu Central Market", "Must try Sibu Kompia & Kampua Mee", 2.2878, 111.8275));
            
            // Sabah Street Food (Savory)
            foodItems.add(new FoodItem("Yee Fung Laksa, KK", "Iconic Curry Laksa and Claypot Chicken Rice", 5.9831, 116.0772));
            foodItems.add(new FoodItem("Welcome Seafood, KK", "Popular seafood destination", 5.9765, 116.0725));
            foodItems.add(new FoodItem("Seng Hing Coffee Shop", "Tuaran Mee and Tom Yam", 5.9815, 116.0742));
            foodItems.add(new FoodItem("Kedai Kopi Melanian", "Famous Sang Nyuk Mee (Pork Noodles)", 5.9850, 116.0790));
            foodItems.add(new FoodItem("D'Place Kinabalu", "Authentic Kadazan-Dusun Food", 5.9720, 116.0680));
            foodItems.add(new FoodItem("Sandakan Central Market", "Fresh Seafood & UFO Tarts", 5.8394, 118.1172));
            foodItems.add(new FoodItem("Beaufort Mee Stall", "Famous handmade Beaufort yellow noodles", 5.3473, 115.7455));
            
        } else if ("Dessert".equals(category)) {
            // West Malaysia
            foodItems.add(new FoodItem("Penang Road Teochew Chendul", "Best Cendol in Penang", 5.4171, 100.3306));
            foodItems.add(new FoodItem("Kwong Wah Ice Kacang", "Famous for ABC and Cendol in PJ", 3.1292, 101.6366));
            foodItems.add(new FoodItem("Inside Scoop Bangsar", "Artisanal Malaysian ice cream", 3.1317, 101.6735));
            
            // Sarawak Desserts
            foodItems.add(new FoodItem("Mira Cake House", "Famous Sarawak Layer Cake (Kek Lapis)", 1.5652, 110.3435));
            foodItems.add(new FoodItem("R.G. Gula Apong Ice Cream", "Famous Sarawak Nipah Palm Sugar Ice Cream", 1.5592, 110.3542));
            
            // Sabah Desserts
            foodItems.add(new FoodItem("Coconut Pudding Tanjung Aru", "Refreshing Sabah Coconut Pudding", 5.9721, 116.0658));
            foodItems.add(new FoodItem("UFO Tarts @ Sandakan", "Traditional custard tarts", 5.8394, 118.1172));
        }

        adapter = new FoodAdapter(foodItems, item -> {
            Intent intent = new Intent(FoodListActivity.this, MapActivity.class);
            intent.putExtra("LATITUDE", item.lat);
            intent.putExtra("LONGITUDE", item.lng);
            intent.putExtra("TITLE", item.name);
            startActivity(intent);
        });
        rvFoodList.setAdapter(adapter);
    }

    private void setupNavigation() {
        BottomNavigationView nav = findViewById(R.id.bottom_navigation);
        if (nav != null) {
            nav.setOnItemSelectedListener(item -> {
                int id = item.getItemId();
                if (id == R.id.nav_home) {
                    startActivity(new Intent(getApplicationContext(), MainActivity.class));
                    return true;
                } else if (id == R.id.nav_map) {
                    startActivity(new Intent(getApplicationContext(), MapActivity.class));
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
    }

    static class FoodItem {
        String name, description;
        double lat, lng;
        FoodItem(String name, String description, double lat, double lng) {
            this.name = name;
            this.description = description;
            this.lat = lat;
            this.lng = lng;
        }
    }

    interface OnItemClickListener {
        void onItemClick(FoodItem item);
    }

    static class FoodAdapter extends RecyclerView.Adapter<FoodAdapter.ViewHolder> {
        private List<FoodItem> items;
        private OnItemClickListener listener;

        FoodAdapter(List<FoodItem> items, OnItemClickListener listener) {
            this.items = items;
            this.listener = listener;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(android.R.layout.simple_list_item_2, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            FoodItem item = items.get(position);
            holder.text1.setText(item.name);
            holder.text2.setText(item.description);
            holder.itemView.setOnClickListener(v -> listener.onItemClick(item));
        }

        @Override
        public int getItemCount() { return items.size(); }

        static class ViewHolder extends RecyclerView.ViewHolder {
            TextView text1, text2;
            ViewHolder(View v) {
                super(v);
                text1 = v.findViewById(android.R.id.text1);
                text2 = v.findViewById(android.R.id.text2);
            }
        }
    }
}
