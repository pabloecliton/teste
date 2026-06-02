package com.mindway.app.rede.servico;

import com.mindway.app.rede.dto.RespostaOpenWeather;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;


// API de clima (Sol, chuva, temp) baseado numa coordenada exata (GPS)
public interface ServicoOpenWeather {

    // Diz: Pegue (Get) os dados do Clima na versão (2.5) lá no servidor oficial
    @GET("data/2.5/weather")
    Call<RespostaOpenWeather> buscarClima(
            @Query("lat") double latitude, // Pos do usuário Y
            @Query("lon") double longitude, // Pos do usuário X
            @Query("appid") String chaveApi, // ?appid=a1b2c3d4...
            @Query("units") String unidades, // metric (Cº invés de Fº ou Kelvin 💀)
            @Query("lang") String idioma // pt_br pra vir (Chuva Leve invés de Light Rain)
    );
}
