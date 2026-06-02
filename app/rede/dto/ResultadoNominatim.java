package com.mindway.app.rede.dto;

import com.google.gson.annotations.SerializedName;


public class ResultadoNominatim {

    @SerializedName("lat")
    public String latitude; // String — Nominatim retorna como texto

    @SerializedName("lon")
    public String longitude;

    @SerializedName("display_name")
    public String nomeCompleto;

    @SerializedName("place_id")
    public long placeId;
}
