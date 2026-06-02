package com.mindway.app.rede.servico;

import com.mindway.app.rede.dto.RespostaCityBikes;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;


public interface ServicoCityBikes {

    
    @GET("v2/networks/{redeId}")
    Call<RespostaCityBikes> buscarEstacoes(@Path("redeId") String redeId);
}
