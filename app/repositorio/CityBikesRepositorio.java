package com.mindway.app.repositorio;

import android.util.Log;

import com.mindway.app.modelo.EstacaoBike;
import com.mindway.app.rede.ClienteRetrofit;
import com.mindway.app.rede.dto.RespostaCityBikes;
import com.mindway.app.util.ConstantesApp;
import com.mindway.app.util.GeoUtils;
import com.mindway.app.util.RepositorioCallback;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

// Sistema que acha as Magrelas nas ruas de SP e verifica os slots disponíveis ao vivo
public class CityBikesRepositorio {

    private static final String TAG = "MindWay-Bikes";
    
    // Na hora que verificamos se a Bike Itaú tá "encaminhada" no rumo natural da Viagem
    // Abrimos uma cone visual de 90° de tolerância para nao precisar achar uma bike numa linha ABSOLUTAMENTE reta pro alvo
    private static final double TOLERANCIA_BEARING_GRAUS = 90.0;

    // Cache de estações com TTL (Time-To-Live/Vida Útil) de 15 minutos (Afinal as pessoas não montam estações de metal na rua td segundo)
    private List<EstacaoBike> cacheEstacoes = null;
    private long timestampCache = 0L;

    
    public void buscarEstacoes(RepositorioCallback<List<EstacaoBike>> callback) {
        // Retorna cache se não expirou
        if (cacheEstacoes != null &&
                System.currentTimeMillis() - timestampCache < ConstantesApp.TTL_CACHE_BIKES_MS) {
            Log.d(TAG, "Estações retornadas do cache (" + cacheEstacoes.size() + " estações)");
            callback.aoSucesso(new ArrayList<>(cacheEstacoes));
            return;
        }

        Log.d(TAG, "Buscando estações da rede: " + ConstantesApp.REDE_BIKE_SP);

        ClienteRetrofit.getServicoCityBikes()
                .buscarEstacoes(ConstantesApp.REDE_BIKE_SP)
                .enqueue(new Callback<RespostaCityBikes>() {
                    @Override
                    public void onResponse(Call<RespostaCityBikes> call,
                                           Response<RespostaCityBikes> resposta) {
                        if (resposta.isSuccessful() && resposta.body() != null
                                && resposta.body().rede != null
                                && resposta.body().rede.estacoes != null) {

                            List<EstacaoBike> estacoes = converterEstacoes(
                                    resposta.body().rede.estacoes
                            );

                            // Atualiza cache
                            cacheEstacoes = new ArrayList<>(estacoes);
                            timestampCache = System.currentTimeMillis();

                            Log.d(TAG, estacoes.size() + " estações carregadas");
                            callback.aoSucesso(estacoes);
                        } else {
                            Log.w(TAG, "CityBikes retornou resposta vazia");
                            callback.aoSucesso(new ArrayList<>());
                        }
                    }

                    @Override
                    public void onFailure(Call<RespostaCityBikes> call, Throwable erro) {
                        Log.e(TAG, "Erro ao buscar estações de bike: " + erro.getMessage());
                        callback.aoErro("Erro ao carregar estações de bike. Verifique sua conexão.");
                    }
                });
    }

    
    public EstacaoBike encontrarEstacaoParaRetirada(
            double latOrigem, double lonOrigem,
            double latDestino, double lonDestino,
            List<EstacaoBike> estacoes) {

        double bearingIdeal = GeoUtils.calcularBearing(latOrigem, lonOrigem, latDestino, lonDestino);

        EstacaoBike melhorDirecional = null;
        EstacaoBike melhorProxima = null;
        double menorDistDirecional = Double.MAX_VALUE;
        double menorDistProxima = Double.MAX_VALUE;

        for (EstacaoBike estacao : estacoes) {
            if (!estacao.temBikesDisponiveis()) continue;

            double distKm = GeoUtils.haversineKm(latOrigem, lonOrigem,
                    estacao.getLatitude(), estacao.getLongitude());

            if (distKm > ConstantesApp.DISTANCIA_MAX_ESTACAO_RETIRADA_KM) continue;

            // Atualiza candidata mais próxima (sem restrição direcional)
            if (distKm < menorDistProxima) {
                menorDistProxima = distKm;
                melhorProxima = estacao;
            }

            // Verifica restrição direcional
            double bearingParaEstacao = GeoUtils.calcularBearing(latOrigem, lonOrigem,
                    estacao.getLatitude(), estacao.getLongitude());

            if (GeoUtils.bearingDentroTolerancia(bearingParaEstacao, bearingIdeal, TOLERANCIA_BEARING_GRAUS)) {
                if (distKm < menorDistDirecional) {
                    menorDistDirecional = distKm;
                    melhorDirecional = estacao;
                }
            }
        }

        // Prefere candidata direcional; fallback para mais próxima
        EstacaoBike selecionada = melhorDirecional != null ? melhorDirecional : melhorProxima;
        if (selecionada != null) {
            Log.d(TAG, "Estação de retirada selecionada: " + selecionada.getNome()
                    + " (" + (melhorDirecional != null ? "direcional" : "mais próxima") + ")");
        } else {
            Log.d(TAG, "Nenhuma estação de retirada disponível no raio de "
                    + ConstantesApp.DISTANCIA_MAX_ESTACAO_RETIRADA_KM + " km");
        }
        return selecionada;
    }

    
    public EstacaoBike encontrarEstacaoParaDevolucao(
            double latDestino, double lonDestino,
            List<EstacaoBike> estacoes) {

        EstacaoBike melhor = null;
        double menorDist = Double.MAX_VALUE;

        for (EstacaoBike estacao : estacoes) {
            if (!estacao.temVagasDisponiveis()) continue;

            double distKm = GeoUtils.haversineKm(latDestino, lonDestino,
                    estacao.getLatitude(), estacao.getLongitude());

            if (distKm <= ConstantesApp.DISTANCIA_MAX_ESTACAO_DEVOLUCAO_KM
                    && distKm < menorDist) {
                menorDist = distKm;
                melhor = estacao;
            }
        }

        if (melhor != null) {
            Log.d(TAG, "Estação de devolução selecionada: " + melhor.getNome());
        } else {
            Log.d(TAG, "Nenhuma estação de devolução disponível no raio de "
                    + ConstantesApp.DISTANCIA_MAX_ESTACAO_DEVOLUCAO_KM + " km");
        }
        return melhor;
    }

    
    private List<EstacaoBike> converterEstacoes(List<RespostaCityBikes.EstacaoBikeDTO> dtos) {
        List<EstacaoBike> estacoes = new ArrayList<>();
        for (RespostaCityBikes.EstacaoBikeDTO dto : dtos) {
            estacoes.add(new EstacaoBike(
                    dto.id,
                    dto.nome,
                    dto.latitude,
                    dto.longitude,
                    dto.bikesLivres,
                    dto.vagasVazias
            ));
        }
        return estacoes;
    }
}
