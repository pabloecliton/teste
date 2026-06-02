package com.mindway.app.rede.servico;

import com.mindway.app.rede.dto.ResultadoNominatim;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Query;


// API de Busca de Nomes. É quem transforma "Avenida Paulista" em uma Latitude Exata (Geocodificador).
public interface ServicoNominatim {

    @GET("search")
    Call<List<ResultadoNominatim>> buscarEnderecos(
            // Header oculto identificando o App (Eles banem quem esconde isso e suga a DB deles, pq é gratuito)
            @Header("User-Agent") String userAgent,
            @Query("q") String consulta, // O que a pessoa digitou, Ex: 'Barao de Rio Branco'
            @Query("format") String formato, // "json"
            @Query("addressdetails") int detalhes, // (1 = sim) Traz as quebras de bairro separadas inves de um blocão
            @Query("limit") int limite, // Devolve no máx 5 ruas (Drop-down)
            @Query("accept-language") String idioma // "pt-BR"
    );
}
