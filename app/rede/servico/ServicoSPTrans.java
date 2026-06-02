package com.mindway.app.rede.servico;

import com.mindway.app.rede.dto.DtosSPTrans;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Query;


// API oficial da Prefeitura de SP. Para a mágica acontecer, é a unica api que EXIGE LOGIN pra pegar cookie.
public interface ServicoSPTrans {

    // 1º Passo Obrigatório: Mandar nosso Token da prefeitura para virar "VIP" por algumas horas.
    @POST("Login/Autenticar")
    Call<Boolean> autenticar(@Query("token") String token); // Se True -> logado ok!

    // Com o Biscoito mágico guardadinho no ClienteRetrofit, podemos pesquisar Ônibus por nome. ("8700-10", "Term. Lapa")
    @GET("Linha/Buscar")
    Call<List<DtosSPTrans.LinhaOnibus>> buscarLinhas(@Query("termosBusca") String busca);

    // Com a linha encontrada, pedimos a posição real dos ônibus em SP naquele décimo de segundo via GPS!
    @GET("Posicao/Linha")
    Call<DtosSPTrans.RespostaPosicaoLinha> buscarPosicoes(@Query("codigoLinha") int codigoLinha); // Id da SPTrans interno
}
