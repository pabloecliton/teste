package com.mindway.app.rede.servico;

import com.mindway.app.rede.dto.RespostaGraphHopper;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;


// API GraphHopper usada como contingencia de roteamento se o OSRM falhar (também OpenSource)
public interface ServicoGraphHopper {

    @GET("route") // Método Get (pede as coisas pra api em texto legível)
    Call<RespostaGraphHopper> calcularRota(
            // Cada "@Query" vira uma interrogação "&parametro=x" na barra do site
            @Query("point") List<String> pontos, // Ex: ["Lat,Lon_Origem", "Lat,Lon_Dest"]
            @Query("profile") String perfil, // 'foot' ou 'car'
            @Query("locale") String locale, // 'pt-BR'
            @Query("instructions") boolean instrucoes, // Devolver setas passo a passo
            @Query("calc_points") boolean calcularPontos,
            @Query("points_encoded") boolean codificado, // Mandar linha polilyne comprimida ao invés de milhões de Lats/Lons soltas
            @Query("key") String chave
    );
}
