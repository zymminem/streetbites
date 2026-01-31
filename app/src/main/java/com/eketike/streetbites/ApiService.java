package com.eketike.streetbites;

import java.util.List;
import retrofit2.Call;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.POST;

public interface ApiService {
    @GET("api.php")
    Call<List<Vendor>> getRecentVendors();

    @FormUrlEncoded
    @POST("insert_vendor.php")
    Call<String> submitVendor(
            @Field("vendor_name") String name,
            @Field("latitude") double lat,
            @Field("longitude") double lng,
            @Field("vendor_type") String type,
            @Field("reporter_name") String reporter
    );
}
