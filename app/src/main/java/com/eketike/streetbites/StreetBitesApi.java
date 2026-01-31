package com.eketike.streetbites;

import java.util.List;
import retrofit2.Call;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.GET;
import retrofit2.http.POST;

public interface StreetBitesApi {
    @GET("api.php")
    Call<List<Vendor>> getRecentVendors();

    @FormUrlEncoded
    @POST("api.php")
    Call<String> submitVendor(
            @Field("name") String name,
            @Field("lat") double lat,
            @Field("lng") double lng,
            @Field("type") String type,
            @Field("reported_by") String reportedBy
    );
}
