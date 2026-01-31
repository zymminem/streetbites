package com.eketike.streetbites;

import com.google.gson.annotations.SerializedName;

/**
 * Model class for Street Food Vendors.
 * This class allows Retrofit to map JSON from api.php to Java objects.
 */
public class Vendor {
    @SerializedName("name")
    private String name;

    @SerializedName("lat")
    private double lat;

    @SerializedName("lng")
    private double lng;

    @SerializedName("type")
    private String type;

    @SerializedName("reported_by")
    private String reportedBy;

    // Default constructor for GSON
    public Vendor() {}

    // Getters and Setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getLat() { return lat; }
    public void setLat(double lat) { this.lat = lat; }

    public double getLng() { return lng; }
    public void setLng(double lng) { this.lng = lng; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getReportedBy() { return reportedBy; }
    public void setReportedBy(String reportedBy) { this.reportedBy = reportedBy; }
}