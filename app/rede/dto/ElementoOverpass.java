package com.mindway.app.rede.dto;

import com.google.gson.annotations.SerializedName;

import java.util.Map;


public class ElementoOverpass {

    @SerializedName("id")
    public long id;

    @SerializedName("lat")
    public double latitude;

    @SerializedName("lon")
    public double longitude;

    @SerializedName("tags")
    public Map<String, String> tags;
}
