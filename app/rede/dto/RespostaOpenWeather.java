package com.mindway.app.rede.dto;

import com.google.gson.annotations.SerializedName;

import java.util.List;


public class RespostaOpenWeather {

    @SerializedName("weather")
    public List<ClimaItem> clima;

    @SerializedName("main")
    public PrincipalClima principal;

    @SerializedName("wind")
    public VentoClima vento;

    @SerializedName("name")
    public String cidade;

    
    public static class ClimaItem {
        @SerializedName("description")
        public String descricao;

        @SerializedName("icon")
        public String icone; // Ex: "01d", "10n"
    }

    
    public static class PrincipalClima {
        @SerializedName("temp")
        public double temperatura; // °C (com units=metric)

        @SerializedName("feels_like")
        public double sensacaoTermica;

        @SerializedName("humidity")
        public int umidade; // %
    }

    
    public static class VentoClima {
        @SerializedName("speed")
        public double velocidade; // m/s — converter para km/h multiplicando por 3.6
    }
}
