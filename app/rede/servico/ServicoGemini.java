package com.mindway.app.rede.servico;

import com.mindway.app.rede.dto.RequisicaoGemini;
import com.mindway.app.rede.dto.RespostaGemini;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;
import retrofit2.http.Query;


// Regras de interface dadas ao Google GSON para entender COMO ele bate numa API remota e qual URL ele navega
public interface ServicoGemini {

    // Diz: Mande um HTTP POST (com texto oculto) para esse sub-diretório. (A url base está lá no ClienteRetrofit.java)
    @POST("v1beta/models/gemini-2.5-flash:generateContent")
    Call<RespostaGemini> gerarConteudo(
            // "key": Parametro da url (ex: ?key=AIzaSy...); Chave secreta escondida via gitignore
            @Query("key") String chaveApi, 
            // Injeta o envelopão grandão com a história, contexto, Prompt (JSON) no ventre invisível do pacote HTTP
            @Body RequisicaoGemini requisicao
    );
}
