package com.mindway.app.rede.dto;

import com.google.gson.annotations.SerializedName;

import java.util.List;


public class RespostaGraphHopper {

    @SerializedName("paths")
    public List<Caminho> caminhos;

    public static class Caminho {
        @SerializedName("distance")
        public double distancia; // metros

        @SerializedName("time")
        public long tempo; // milissegundos

        @SerializedName("points")
        public GeometriaGH pontos;
    }

    public static class GeometriaGH {
        @SerializedName("coordinates")
        public List<List<Double>> coordenadas; // [lon, lat] — GeoJSON
    }
}
