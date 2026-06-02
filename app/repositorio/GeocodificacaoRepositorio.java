package com.mindway.app.repositorio;

import android.util.Log;

import com.mindway.app.modelo.LocalMapa;
import com.mindway.app.rede.ClienteRetrofit;
import com.mindway.app.rede.dto.ResultadoNominatim;
import com.mindway.app.util.ConstantesApp;
import com.mindway.app.util.RepositorioCallback;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

// Uma "Pá de Escavação" que pede pro Nominatim cavar o endereço digitado "Rua das flores" e devolver o ouro ({lat: -23, lon: -46})
public class GeocodificacaoRepositorio {

    private static final String TAG = "MindWay-Geocod";
    private static final int LIMITE_SUGESTOES = 5; // Não engasgar o app trazendo 500 ruas parecidas
    private static final int MIN_CARACTERES_BUSCA = 3; // Só procura rua a partir de 3 letras "Av."

    // Recebe o q a pessoa digitou, e dá um Callback (Assovio) na tela quando terminar de achar no servidor
    public void buscarEnderecos(String consulta, RepositorioCallback<List<LocalMapa>> callback) {
        if (consulta == null || consulta.trim().length() < MIN_CARACTERES_BUSCA) {
            callback.aoSucesso(new ArrayList<>()); // Devolve uma lista vazia pra calar a boca do AutoComplete sem erro
            return;
        }

        Log.d(TAG, "Buscando endereços para: " + consulta);

        ClienteRetrofit.getServicoNominatim().buscarEnderecos(
                ConstantesApp.USER_AGENT_NOMINATIM,
                consulta.trim() + ", São Paulo, Brasil",
                "json",
                1,
                LIMITE_SUGESTOES,
                "pt-BR,pt"
        ).enqueue(new Callback<List<ResultadoNominatim>>() {
            @Override
            public void onResponse(Call<List<ResultadoNominatim>> call,
                                   Response<List<ResultadoNominatim>> resposta) {
                if (resposta.isSuccessful() && resposta.body() != null) {
                    List<LocalMapa> locais = converterResultados(resposta.body());
                    Log.d(TAG, locais.size() + " sugestões encontradas para: " + consulta);
                    callback.aoSucesso(locais);
                } else {
                    Log.w(TAG, "Resposta vazia do Nominatim para: " + consulta);
                    callback.aoSucesso(new ArrayList<>());
                }
            }

            @Override
            public void onFailure(Call<List<ResultadoNominatim>> call, Throwable erro) {
                Log.e(TAG, "Erro ao buscar endereços: " + erro.getMessage());
                callback.aoErro("Erro ao buscar endereços. Verifique sua conexão.");
            }
        });
    }

    
    private List<LocalMapa> converterResultados(List<ResultadoNominatim> resultados) {
        List<LocalMapa> locais = new ArrayList<>();
        for (ResultadoNominatim resultado : resultados) {
            try {
                double lat = Double.parseDouble(resultado.latitude);
                double lon = Double.parseDouble(resultado.longitude);

                // Extrai o nome curto do endereço completo (antes da primeira vírgula)
                String nomeCompleto = resultado.nomeCompleto;
                String nome = nomeCompleto;
                if (nomeCompleto != null && nomeCompleto.contains(",")) {
                    nome = nomeCompleto.substring(0, nomeCompleto.indexOf(",")).trim();
                }

                LocalMapa local = new LocalMapa(
                        String.valueOf(resultado.placeId),
                        nome,
                        nomeCompleto,
                        lat,
                        lon
                );
                locais.add(local);
            } catch (NumberFormatException e) {
                Log.w(TAG, "Erro ao converter coordenadas do Nominatim: " + e.getMessage());
            }
        }
        return locais;
    }
}
