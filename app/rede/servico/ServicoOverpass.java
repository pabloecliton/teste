package com.mindway.app.rede.servico;

import com.mindway.app.rede.dto.RespostaOverpass;

import retrofit2.Call;
import retrofit2.http.Field;
import retrofit2.http.FormUrlEncoded;
import retrofit2.http.POST;


// API Super Cérebro que lê mapas OSMs puros e filtra elementos (Pode trazer: "Apenas Árvores dentro de 10 Metros de Mim")
public interface ServicoOverpass {

    // Diz pro retrofit: Eu vou te mandar um formulario oculto na POST
    @FormUrlEncoded
    @POST("api/interpreter")
    // Mandamos um CÓDIGO FONTE inteirinho (Linguagem QL do Overpass) dentro do campo 'data'. O Servidor executa o código e me devolve as árvores!
    Call<RespostaOverpass> buscarPOIs(@Field("data") String query);
}
