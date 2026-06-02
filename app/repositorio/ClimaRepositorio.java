package com.mindway.app.repositorio;

import android.util.Log;

import com.mindway.app.modelo.DadosClima;
import com.mindway.app.rede.ClienteRetrofit;
import com.mindway.app.rede.dto.RespostaOpenWeather;
import com.mindway.app.util.ConstantesApp;
import com.mindway.app.util.RepositorioCallback;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

// Vai na nuvem (Literalmente) perguntar se tá chovendo na coordenada do usuário, para o Chat IA recomendar um Guarda-Chuva.
public class ClimaRepositorio {

    private static final String TAG = "MindWay-Clima";

    // Cache interno: Se o app consultou o clima agora, não precisa consultar daqui a 30 segundos! Salva banda de internet.
    private static class EntradaCache {
        final DadosClima dados;
        final long timestampMs; // Marcador temporal do milissegundo de quando salvou a chuva.

        EntradaCache(DadosClima dados) {
            this.dados = dados;
            this.timestampMs = System.currentTimeMillis();
        }

        boolean expirou() {
            return System.currentTimeMillis() - timestampMs > ConstantesApp.TTL_CACHE_CLIMA_MS;
        }
    }

    // Cache indexado por "lat:lon" arredondado a 2 casas decimais
    private final Map<String, EntradaCache> cache = new HashMap<>();

    
    public void buscarClima(double lat, double lon, RepositorioCallback<DadosClima> callback) {
        String chaveCache = String.format(Locale.US, "%.2f:%.2f", lat, lon);

        EntradaCache entrada = cache.get(chaveCache);
        if (entrada != null && !entrada.expirou()) {
            Log.d(TAG, "Clima retornado do cache para " + chaveCache);
            callback.aoSucesso(entrada.dados);
            return;
        }

        Log.d(TAG, "Buscando clima para lat=" + lat + ", lon=" + lon);

        ClienteRetrofit.getServicoOpenWeather()
                .buscarClima(lat, lon, ConstantesApp.CHAVE_OPENWEATHER, "metric", "pt_br")
                .enqueue(new Callback<RespostaOpenWeather>() {
                    @Override
                    public void onResponse(Call<RespostaOpenWeather> call,
                                           Response<RespostaOpenWeather> resposta) {
                        if (resposta.isSuccessful() && resposta.body() != null) {
                            DadosClima clima = converterResposta(resposta.body());
                            cache.put(chaveCache, new EntradaCache(clima));
                            Log.d(TAG, "Clima atualizado: " + clima.getTemperatura()
                                    + "°C em " + clima.getCidade());
                            callback.aoSucesso(clima);
                        } else {
                            Log.w(TAG, "OpenWeather retornou resposta vazia");
                            callback.aoErro("Não foi possível obter dados climáticos.");
                        }
                    }

                    @Override
                    public void onFailure(Call<RespostaOpenWeather> call, Throwable erro) {
                        Log.e(TAG, "Erro ao buscar clima: " + erro.getMessage());
                        callback.aoErro("Erro ao carregar dados do clima.");
                    }
                });
    }

    
    private DadosClima converterResposta(RespostaOpenWeather resposta) {
        String descricao = "";
        String icone = "";
        if (resposta.clima != null && !resposta.clima.isEmpty()) {
            String desc = resposta.clima.get(0).descricao;
            if (desc != null && !desc.isEmpty()) {
                descricao = desc.substring(0, 1).toUpperCase() + desc.substring(1);
            }
            icone = resposta.clima.get(0).icone != null ? resposta.clima.get(0).icone : "";
        }

        double temperatura = resposta.principal != null ? resposta.principal.temperatura : 0;
        double sensacao = resposta.principal != null ? resposta.principal.sensacaoTermica : 0;
        int umidade = resposta.principal != null ? resposta.principal.umidade : 0;

        // Converte velocidade do vento de m/s para km/h
        double ventoKmH = resposta.vento != null ? resposta.vento.velocidade * 3.6 : 0;

        return new DadosClima(descricao, temperatura, sensacao, umidade, ventoKmH,
                icone, resposta.cidade);
    }
}
