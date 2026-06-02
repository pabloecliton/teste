package com.mindway.app.rede.dto;

import com.google.gson.annotations.SerializedName;

import java.util.List;


public class RespostaOSRM {

    
    @SerializedName("code")
    public String codigo;

    @SerializedName("routes")
    public List<RotaOSRM> rotas;

    
    public static class RotaOSRM {
        @SerializedName("geometry")
        public GeometriaOSRM geometria;

        @SerializedName("distance")
        public double distancia; // metros

        @SerializedName("duration")
        public double duracao;   // segundos

        @SerializedName("legs")
        public List<PernaOSRM> pernas;
    }

    
    public static class GeometriaOSRM {
        @SerializedName("coordinates")
        public List<List<Double>> coordenadas; // Atenção: [lon, lat], não [lat, lon]
    }

    
    public static class PernaOSRM {
        @SerializedName("distance")
        public double distancia;

        @SerializedName("duration")
        public double duracao;
    }
}
