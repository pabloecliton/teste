package com.mindway.app.repositorio;

import android.util.Log;

import com.mindway.app.modelo.CategoriaPOI;
import com.mindway.app.modelo.PontoInteresse;
import com.mindway.app.rede.ClienteRetrofit;
import com.mindway.app.rede.dto.ElementoOverpass;
import com.mindway.app.rede.dto.RespostaOverpass;
import com.mindway.app.util.ConstantesApp;
import com.mindway.app.util.RepositorioCallback;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

// Repositório que gerencia os "Pins" Verdes e Azuis no mapa (Parques, Hospitais, Ciclovias)
// Se conecta à Api do Overpass(Alemanha)
public class POIRepositorio {

    private static final String TAG = "MindWay-POI";

    // Classe "Gaveta" interna par não ficarmos baixando os mesmos parques toda hora que dá zoom no mapa
    private static class EntradaCache {
        final List<PontoInteresse> pois;
        final long timestampMs;

        EntradaCache(List<PontoInteresse> pois) {
            this.pois = pois;
            this.timestampMs = System.currentTimeMillis();
        }

        boolean expirou() {
            return System.currentTimeMillis() - timestampMs > ConstantesApp.TTL_CACHE_POI_MS;
        }
    }

    // Cache indexado pela chave "minLat:minLon:maxLat:maxLon"
    private final Map<String, EntradaCache> cache = new HashMap<>();

    
    public void buscarPOIs(double latMin, double lonMin, double latMax, double lonMax,
                           RepositorioCallback<List<PontoInteresse>> callback) {

        String chaveCache = gerarChaveCache(latMin, lonMin, latMax, lonMax);

        // Verifica cache antes de fazer requisição
        EntradaCache entradaCache = cache.get(chaveCache);
        if (entradaCache != null && !entradaCache.expirou()) {
            Log.d(TAG, "POIs retornados do cache (" + entradaCache.pois.size() + " itens)");
            callback.aoSucesso(entradaCache.pois);
            return;
        }

        String query = montarQueryOverpass(latMin, lonMin, latMax, lonMax);
        Log.d(TAG, "Buscando POIs (servidor principal) bbox: " + chaveCache);
        executarQuery(query, chaveCache, callback, 0);
    }

    
    private void executarQuery(String query, String chaveCache,
                               RepositorioCallback<List<PontoInteresse>> callback,
                               int tentativa) {
        retrofit2.Call<RespostaOverpass> call;
        String servidor;
        switch (tentativa) {
            case 1:
                call = ClienteRetrofit.getServicoOverpassBackup().buscarPOIs(query);
                servidor = "backup (kumi)";
                break;
            case 2:
                call = ClienteRetrofit.getServicoOverpassBackup2().buscarPOIs(query);
                servidor = "backup2 (osm.fr)";
                break;
            default:
                call = ClienteRetrofit.getServicoOverpass().buscarPOIs(query);
                servidor = "principal (overpass-api.de)";
                break;
        }

        call.enqueue(new Callback<RespostaOverpass>() {
            @Override
            public void onResponse(retrofit2.Call<RespostaOverpass> c,
                                   Response<RespostaOverpass> resposta) {
                if (resposta.isSuccessful() && resposta.body() != null) {
                    List<PontoInteresse> pois = converterElementos(resposta.body().elementos);
                    Log.d(TAG, pois.size() + " POIs encontrados via " + servidor);
                    cache.put(chaveCache, new EntradaCache(pois));
                    callback.aoSucesso(pois);
                } else {
                    Log.w(TAG, "Overpass " + servidor + " retornou HTTP " + resposta.code());
                    if (tentativa < 2) {
                        Log.d(TAG, "Tentando próximo servidor...");
                        executarQuery(query, chaveCache, callback, tentativa + 1);
                    } else {
                        callback.aoErro("Serviço de POIs indisponível (HTTP " + resposta.code() + ").");
                    }
                }
            }

            @Override
            public void onFailure(retrofit2.Call<RespostaOverpass> c, Throwable erro) {
                Log.e(TAG, "Overpass " + servidor + " falhou: " + erro.getMessage());
                if (tentativa < 2) {
                    Log.d(TAG, "Tentando próximo servidor...");
                    executarQuery(query, chaveCache, callback, tentativa + 1);
                } else {
                    callback.aoErro("Sem conexão com o serviço de POIs.");
                }
            }
        });
    }

    
    private String montarQueryOverpass(double latMin, double lonMin, double latMax, double lonMax) {
        String bbox = String.format(Locale.US, "%.6f,%.6f,%.6f,%.6f",
                latMin, lonMin, latMax, lonMax);

        return "[out:json][timeout:25];\n" +
                "(\n" +
                "  node[\"amenity\"=\"bicycle_rental\"](" + bbox + ");\n" +
                "  node[\"railway\"=\"subway_entrance\"](" + bbox + ");\n" +
                "  node[\"amenity\"=\"bus_station\"](" + bbox + ");\n" +
                "  node[\"amenity\"=\"pharmacy\"](" + bbox + ");\n" +
                "  node[\"amenity\"=\"drinking_water\"](" + bbox + ");\n" +
                "  node[\"amenity\"=\"toilets\"](" + bbox + ");\n" +
                ");\n" +
                "out body;";
    }

    
    public void buscarPOIsAoRedor(double lat, double lon, double raioKm,
                                   RepositorioCallback<List<PontoInteresse>> callback) {
        double delta = raioKm / 111.0;
        buscarPOIs(lat - delta, lon - delta, lat + delta, lon + delta, callback);
    }

    
    private List<PontoInteresse> converterElementos(List<ElementoOverpass> elementos) {
        List<PontoInteresse> pois = new ArrayList<>();
        if (elementos == null) return pois;

        for (ElementoOverpass elemento : elementos) {
            // Ignora elementos sem coordenadas (ways/relations retornados pelo ">")
            if (elemento.latitude == 0 && elemento.longitude == 0) continue;

            PontoInteresse poi = PontoInteresse.fromElementoOverpass(elemento);
            pois.add(poi);
        }
        return pois;
    }

    private String gerarChaveCache(double latMin, double lonMin, double latMax, double lonMax) {
        return String.format(Locale.US, "%.4f:%.4f:%.4f:%.4f", latMin, lonMin, latMax, lonMax);
    }

    
    public void limparCache() {
        cache.clear();
        Log.d(TAG, "Cache de POIs limpo");
    }
}
