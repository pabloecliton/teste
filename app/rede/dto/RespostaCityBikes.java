package com.mindway.app.rede.dto;

import com.google.gson.annotations.SerializedName;

import java.util.List;


public class RespostaCityBikes {

    @SerializedName("network")
    public RedeBike rede;

    
    public static class RedeBike {
        @SerializedName("id")
        public String id;

        @SerializedName("name")
        public String nome;

        @SerializedName("stations")
        public List<EstacaoBikeDTO> estacoes;
    }

    
    public static class EstacaoBikeDTO {
        @SerializedName("id")
        public String id;

        @SerializedName("name")
        public String nome;

        @SerializedName("latitude")
        public double latitude;

        @SerializedName("longitude")
        public double longitude;

        @SerializedName("free_bikes")
        public int bikesLivres;

        @SerializedName("empty_slots")
        public int vagasVazias;
    }
}
