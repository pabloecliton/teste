package com.mindway.app.repositorio;

import android.util.Log;

import com.mindway.app.modelo.EstacaoBike;
import com.mindway.app.modelo.LocalMapa;
import com.mindway.app.modelo.PontoInteresse;
import com.mindway.app.modelo.RotaCalculada;
import com.mindway.app.modelo.SegmentoRota;
import com.mindway.app.modelo.TipoModal;
import com.mindway.app.modelo.TipoRota;
import com.mindway.app.rede.ClienteRetrofit;
import com.mindway.app.rede.dto.RespostaGraphHopper;
import com.mindway.app.rede.dto.RespostaOSRM;
import com.mindway.app.util.CalculadorSustentabilidade;
import com.mindway.app.util.ConstantesApp;
import com.mindway.app.util.GeoUtils;
import com.mindway.app.util.RepositorioCallback;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import java.util.Random;

// O Cérebro Matemático do nosso MVP! É aqui que juntamos a pé + bike + trem num só trajeto! (O Diferencial de vocês)
public class RotaRepositorio {

    private static final String TAG = "MindWay-Rota";
    // Trazemos o repo das bikes para saber onde tem bicicleta disponível antes de mandar a pessoa pra lá
    private final CityBikesRepositorio bikesRepositorio;

    public RotaRepositorio() {
        this.bikesRepositorio = new CityBikesRepositorio();
    }

    // O "Interruptor" que decide o tipo de conta que faremos. Rápida (Siga a porrada), Verde (Multimodal Bike) ou Economica (A pé/Ônibus)
    public void calcularRota(LocalMapa origem, LocalMapa destino, TipoRota tipo,
                             RepositorioCallback<RotaCalculada> callback) {
        Log.d(TAG, "Calculando rota " + tipo.getRotulo() + ": "
                + origem.getNome() + " → " + destino.getNome());

        switch (tipo) {
            case VERDE:
                calcularRotaVerde(origem, destino, callback); // A complexa (A pé -> Bike -> A pé)
                break;
            case RAPIDA:
                // Seleciona de forma lógica o modal mais rápido para todo trajeto rápido (Carro)
                TipoModal modeRapida = TipoModal.CARRO;
                // Usa "driving" como proxy para metro/carro na OSRM para manter coerência
                String perfilRapido = "driving"; 
                calcularRotaSimples(origem, destino, tipo, perfilRapido, modeRapida, callback);
                break;
            case ECONOMICA:
                calcularRotaEconomica(origem, destino, callback);
                break;
        }
    }

    // A Mágica do TCC! Como fazemos uma Rota Multimodal Sustentável (Verde)
    private void calcularRotaVerde(LocalMapa origem, LocalMapa destino,
                                   RepositorioCallback<RotaCalculada> callback) {
        // Passo 1: Busca estações de bike (Itaú) disponíveis nas redondezas
        bikesRepositorio.buscarEstacoes(new RepositorioCallback<List<EstacaoBike>>() {
            @Override
            public void aoSucesso(List<EstacaoBike> estacoes) {
                if (estacoes.isEmpty()) {
                    Log.d(TAG, "Sem estações de bike — usando rota verde interpolada");
                    calcularRotaVerdeInterpolada(origem, destino, callback); // Se não tiver bike na cidade, finge que tem uma rota cheia de árvores
                    return;
                }

                // Acha a bike mais Vazia pra EU PEGAR (Perto da Origem e na direção do Destino)
                EstacaoBike estacaoRetirada = bikesRepositorio.encontrarEstacaoParaRetirada(
                        origem.getLatitude(), origem.getLongitude(),
                        destino.getLatitude(), destino.getLongitude(),
                        estacoes
                );
                // Acha a bike mais Vazia pra EU DEVOLVER (Perto do Destino)
                EstacaoBike estacaoDevolucao = bikesRepositorio.encontrarEstacaoParaDevolucao(
                        destino.getLatitude(), destino.getLongitude(),
                        estacoes
                );

                if (estacaoRetirada == null || estacaoDevolucao == null) {
                    Log.d(TAG, "Estações insuficientes — usando rota verde interpolada");
                    calcularRotaVerdeInterpolada(origem, destino, callback);
                    return;
                }

                // Passo 2: Traduz Lats/Lons para o padrão OSRM (Lon,Lat) que é ao contrário (X depois Y)!!
                String coordOrigem = formatarCoordenadas(origem.getLongitude(), origem.getLatitude());
                String coordRetirada = formatarCoordenadas(estacaoRetirada.getLongitude(), estacaoRetirada.getLatitude());
                String coordDevolucao = formatarCoordenadas(estacaoDevolucao.getLongitude(), estacaoDevolucao.getLatitude());
                String coordDestino = formatarCoordenadas(destino.getLongitude(), destino.getLatitude());

                // Calcula os 3 segmentos em sequência (Origem -> Bike -> Destino)
                calcularSegmentoAPe(origem.getLatitude(), origem.getLongitude(),
                        estacaoRetirada.getLatitude(), estacaoRetirada.getLongitude(),
                        new RepositorioCallback<RespostaOSRM.RotaOSRM>() {
                            @Override
                            public void aoSucesso(RespostaOSRM.RotaOSRM segA) {
                                calcularSegmentoOSRM("cycling", coordRetirada + ";" + coordDevolucao,
                                        new RepositorioCallback<RespostaOSRM.RotaOSRM>() {
                                            @Override
                                            public void aoSucesso(RespostaOSRM.RotaOSRM segB) {
                                                calcularSegmentoAPe(estacaoDevolucao.getLatitude(), estacaoDevolucao.getLongitude(),
                                                        destino.getLatitude(), destino.getLongitude(),
                                                        new RepositorioCallback<RespostaOSRM.RotaOSRM>() {
                                                            @Override
                                                            public void aoSucesso(RespostaOSRM.RotaOSRM segC) {
                                                                // Monta a rota verde completa
                                                                RotaCalculada rota = montarRotaVerde(
                                                                        segA, segB, segC,
                                                                        estacaoRetirada, estacaoDevolucao
                                                                );
                                                                callback.aoSucesso(rota);
                                                            }

                                                            @Override
                                                            public void aoErro(String erro) {
                                                                Log.w(TAG, "Erro no segmento 3 da rota verde: " + erro);
                                                                calcularRotaSimples(origem, destino, TipoRota.VERDE,
                                                                        "walking", TipoModal.CAMINHADA, callback);
                                                            }
                                                        });
                                            }

                                            @Override
                                            public void aoErro(String erro) {
                                                Log.w(TAG, "Erro no segmento 2 da rota verde: " + erro);
                                                calcularRotaSimples(origem, destino, TipoRota.VERDE,
                                                        "walking", TipoModal.CAMINHADA, callback);
                                            }
                                        });
                            }

                            @Override
                            public void aoErro(String erro) {
                                Log.w(TAG, "Erro no segmento 1 da rota verde: " + erro);
                                calcularRotaSimples(origem, destino, TipoRota.VERDE,
                                        "walking", TipoModal.CAMINHADA, callback);
                            }
                        });
            }

            @Override
            public void aoErro(String erro) {
                Log.w(TAG, "Erro ao buscar estações — usando rota a pé: " + erro);
                calcularRotaSimples(origem, destino, TipoRota.VERDE,
                        "walking", TipoModal.CAMINHADA, callback);
            }
        });
    }

    // Usado pela Rota Rápida (1 Ponto A -> B Direto)
    private void calcularRotaSimples(LocalMapa origem, LocalMapa destino,
                                     TipoRota tipo, String perfilOsrm,
                                     TipoModal modal,
                                     RepositorioCallback<RotaCalculada> callback) {
        String coordenadas = formatarCoordenadas(origem.getLongitude(), origem.getLatitude())
                + ";" + formatarCoordenadas(destino.getLongitude(), destino.getLatitude());

        // Bate na API de trânsito passando OSRM Walking, Driving ou Cycling
        calcularSegmentoOSRM(perfilOsrm, coordenadas, new RepositorioCallback<RespostaOSRM.RotaOSRM>() {
            @Override
            public void aoSucesso(RespostaOSRM.RotaOSRM rotaOSRM) {
                List<double[]> coords = converterCoordenadas(rotaOSRM.geometria.coordenadas); // Traduz a linguiça {ab`~ para Array[]
                double distanciaKm = rotaOSRM.distancia / 1000.0;

                SegmentoRota segmento = new SegmentoRota(modal, coords,
                        rotaOSRM.distancia, rotaOSRM.duracao);

                List<SegmentoRota> segmentos = new ArrayList<>();
                segmentos.add(segmento);

                // Gameficação! Calculamos na mão (usando as médias oficiais) o CO2, Arvores, Calorias
                double co2 = CalculadorSustentabilidade.calcularCO2Evitado(distanciaKm, tipo);
                double calorias = CalculadorSustentabilidade.calcularCalorias(distanciaKm, tipo);
                int pontos = CalculadorSustentabilidade.calcularPontos(distanciaKm, tipo);
                double[] bbox = GeoUtils.calcularBbox(coords, 0.5); // "BoudingBox", Retângulo q engloba a linha toda pra afastar a câmera da tela.

                callback.aoSucesso(new RotaCalculada(tipo, segmentos,
                        rotaOSRM.distancia, rotaOSRM.duracao,
                        co2, calorias, pontos, bbox));
            }

            @Override
            public void aoErro(String erro) {
                callback.aoErro(erro);
            }
        });
    }

    // Calcula a rota Ônibus/Metrô + Caminhada
    private void calcularRotaEconomica(LocalMapa origem, LocalMapa destino,
                                       RepositorioCallback<RotaCalculada> callback) {
        double latDiff = destino.getLatitude() - origem.getLatitude();
        double lonDiff = destino.getLongitude() - origem.getLongitude();
        // Pitágoras esférico para descobrir distância em linha reta (Raio da terra)
        double distApproxM = GeoUtils.haversineKm(
                origem.getLatitude(), origem.getLongitude(),
                destino.getLatitude(), destino.getLongitude()) * 1000.0;

        // Distância muito curta — só a pé (Se é 900m compensa ir a pé, pegar onibus so atrapalha)
        if (distApproxM < 900) {
            calcularRotaSimples(origem, destino, TipoRota.ECONOMICA, "walking", TipoModal.CAMINHADA, callback);
            return;
        }

        // Frações para a caminhada: até 400 m da origem e 300 m do destino
        double fracA = Math.min(400.0 / distApproxM, 0.15);
        double fracB = Math.min(300.0 / distApproxM, 0.12);

        final double expectedLat1 = origem.getLatitude() + fracA * latDiff;
        final double expectedLon1 = origem.getLongitude() + fracA * lonDiff;
        final double expectedLat2 = destino.getLatitude() - fracB * latDiff;
        final double expectedLon2 = destino.getLongitude() - fracB * lonDiff;

        // Determina o modal do transporte público com base na distância
        // > 5km usa metrô, senão ônibus (Decisão heurística nossa pro TCC)
        TipoModal modalTransporte;
        if (distApproxM > 5000) {
            modalTransporte = TipoModal.METRO;
        } else {
            modalTransporte = TipoModal.ONIBUS;
        }
        final String perfilTransporte = "driving"; // OSRM driving como aproximação, ja q nao temos chave premium de Rotas do Google p/ metro

        Log.d(TAG, "Rota econômica: dist≈" + (int) distApproxM + "m, modal=" + modalTransporte.getRotulo());

        String amenityFiltro = modalTransporte == TipoModal.METRO ? "subway_entrance" : "bus_station";

        // Tenta buscar um ponto real de embarque (Metrô/PontoOnibus) perto da ORIGEM com um grande raio de 3km no OSM
        POIRepositorio poiRepo = new POIRepositorio();
        poiRepo.buscarPOIsAoRedor(origem.getLatitude(), origem.getLongitude(), 3.0, new RepositorioCallback<List<PontoInteresse>>() {
            @Override
            public void aoSucesso(List<PontoInteresse> dados) {
                double lat1 = origem.getLatitude();
                double lon1 = origem.getLongitude();
                
                // Procura um POI que matche o filtro do modal
                PontoInteresse poiEmbarqueReal = null;
                double menorDist = Double.MAX_VALUE;
                for (PontoInteresse p : dados) {
                    if (p.getCategoria().name().toLowerCase().contains("transporte") || 
                        p.getNome().toLowerCase().contains("estação") || 
                        p.getNome().toLowerCase().contains("terminal") ||
                        (modalTransporte == TipoModal.METRO && p.getNome().toLowerCase().contains("metrô"))) {
                        double dist = GeoUtils.haversineKm(origem.getLatitude(), origem.getLongitude(), p.getLatitude(), p.getLongitude());
                        if (dist < menorDist) {
                            menorDist = dist;
                            poiEmbarqueReal = p;
                        }
                    }
                }

                if (poiEmbarqueReal != null) {
                    lat1 = poiEmbarqueReal.getLatitude();
                    lon1 = poiEmbarqueReal.getLongitude();
                    Log.d(TAG, "Embarque real encontrado: " + poiEmbarqueReal.getNome());
                } else {
                    Log.d(TAG, "Nenhum embarque real encontrado. Convertendo rota para caminhada completa.");
                    calcularRotaSimples(origem, destino, TipoRota.ECONOMICA, "walking", TipoModal.CAMINHADA, callback);
                    return;
                }

                final double finalLat1 = lat1;
                final double finalLon1 = lon1;

                // Agora vamos procurar o desembarque real com grande raio ao redor do DESTINO
                poiRepo.buscarPOIsAoRedor(destino.getLatitude(), destino.getLongitude(), 3.0, new RepositorioCallback<List<PontoInteresse>>() {
                    @Override
                    public void aoSucesso(List<PontoInteresse> dadosDesembarque) {
                        double lat2 = destino.getLatitude();
                        double lon2 = destino.getLongitude();
                        PontoInteresse poiDesembarqueReal = null;
                        double menorDistD = Double.MAX_VALUE;
                        for (PontoInteresse p : dadosDesembarque) {
                            if (p.getCategoria().name().toLowerCase().contains("transporte") || 
                                p.getNome().toLowerCase().contains("estação") || 
                                p.getNome().toLowerCase().contains("terminal") ||
                                (modalTransporte == TipoModal.METRO && p.getNome().toLowerCase().contains("metrô"))) {
                                double dist = GeoUtils.haversineKm(destino.getLatitude(), destino.getLongitude(), p.getLatitude(), p.getLongitude());
                                if (dist < menorDistD) {
                                    menorDistD = dist;
                                    poiDesembarqueReal = p;
                                }
                            }
                        }

                        if (poiDesembarqueReal != null) {
                            lat2 = poiDesembarqueReal.getLatitude();
                            lon2 = poiDesembarqueReal.getLongitude();
                            Log.d(TAG, "Desembarque real encontrado: " + poiDesembarqueReal.getNome());
                        } else {
                            Log.d(TAG, "Nenhum desembarque real encontrado. Convertendo rota para caminhada completa.");
                            calcularRotaSimples(origem, destino, TipoRota.ECONOMICA, "walking", TipoModal.CAMINHADA, callback);
                            return;
                        }

                        final String coord1  = formatarCoordenadas(finalLon1, finalLat1);
                        final String coord2  = formatarCoordenadas(lon2, lat2);
                        final double finalLat2 = lat2;
                        final double finalLon2 = lon2;

                        // Segmento A: caminhada origem → parada de embarque
                        calcularSegmentoAPe(origem.getLatitude(), origem.getLongitude(), finalLat1, finalLon1,
                                new RepositorioCallback<RespostaOSRM.RotaOSRM>() {
                                    @Override
                                    public void aoSucesso(RespostaOSRM.RotaOSRM segA) {
                                        // Segmento B: transporte público parada A → parada B
                                        calcularSegmentoOSRM(perfilTransporte, coord1 + ";" + coord2,
                                                new RepositorioCallback<RespostaOSRM.RotaOSRM>() {
                                                    @Override
                                                    public void aoSucesso(RespostaOSRM.RotaOSRM segB) {
                                                        // Segmento C: caminhada parada de desembarque → destino
                                                        calcularSegmentoAPe(finalLat2, finalLon2,
                                                                destino.getLatitude(), destino.getLongitude(),
                                                                new RepositorioCallback<RespostaOSRM.RotaOSRM>() {
                                                                    @Override
                                                                    public void aoSucesso(RespostaOSRM.RotaOSRM segC) {
                                                                        callback.aoSucesso(montarRotaEconomica(segA, segB, segC, modalTransporte));
                                                                    }
                                                                    @Override
                                                                    public void aoErro(String e) { callback.aoErro(e); }
                                                                });
                                                    }
                                                    @Override
                                                    public void aoErro(String e) { callback.aoErro(e); }
                                                });
                                    }
                                    @Override
                                    public void aoErro(String e) { callback.aoErro(e); }
                                });
                    }

                    @Override
                    public void aoErro(String mensagemErro) {
                        Log.d(TAG, "Erro ao buscar POIs de desembarque. Convertendo rota para caminhada completa.");
                        calcularRotaSimples(origem, destino, TipoRota.ECONOMICA, "walking", TipoModal.CAMINHADA, callback);
                    }
                });
            }

            @Override
            public void aoErro(String mensagemErro) {
                Log.d(TAG, "Erro na API OSM ao buscar POIs. Fallback para caminhada simples.");
                calcularRotaSimples(origem, destino, TipoRota.ECONOMICA, "walking", TipoModal.CAMINHADA, callback);
            }
        });
    }

    private RotaCalculada montarRotaEconomica(RespostaOSRM.RotaOSRM segA,
                                              RespostaOSRM.RotaOSRM segB,
                                              RespostaOSRM.RotaOSRM segC,
                                              TipoModal modalTransporte) {
        // Fator de lentidão: ônibus 1.8×, metrô 1.2× (menos paradas que ônibus)
        double fatorLentidao = (modalTransporte == TipoModal.METRO) ? 1.2 : 1.8;
        double duracaoTransporte = segB.duracao * fatorLentidao;

        List<SegmentoRota> segmentos = new ArrayList<>();
        segmentos.add(new SegmentoRota(TipoModal.CAMINHADA,
                converterCoordenadas(segA.geometria.coordenadas), segA.distancia, segA.duracao));
        segmentos.add(new SegmentoRota(modalTransporte,
                converterCoordenadas(segB.geometria.coordenadas), segB.distancia, duracaoTransporte));
        segmentos.add(new SegmentoRota(TipoModal.CAMINHADA,
                converterCoordenadas(segC.geometria.coordenadas), segC.distancia, segC.duracao));

        double distTotal = segA.distancia + segB.distancia + segC.distancia;
        double durTotal  = segA.duracao + duracaoTransporte + segC.duracao;
        double distanciaKm = distTotal / 1000.0;

        double distWalkKm = (segA.distancia + segC.distancia) / 1000.0;
        double co2     = CalculadorSustentabilidade.calcularCO2Evitado(distanciaKm, TipoRota.ECONOMICA);
        double calorias = distWalkKm * ConstantesApp.CALORIAS_CAMINHADA_POR_KM;
        int pontos      = CalculadorSustentabilidade.calcularPontos(distanciaKm, TipoRota.ECONOMICA);

        List<double[]> todas = new ArrayList<>();
        for (SegmentoRota s : segmentos) todas.addAll(s.getCoordenadas());
        double[] bbox = GeoUtils.calcularBbox(todas, 0.5);

        return new RotaCalculada(TipoRota.ECONOMICA, segmentos, distTotal, durTotal, co2, calorias, pontos, bbox);
    }

    
    private void calcularSegmentoOSRM(String perfil, String coordenadas,
                                      RepositorioCallback<RespostaOSRM.RotaOSRM> callback) {
        ClienteRetrofit.getServicoOSRM()
                .calcularRota(perfil, coordenadas, "full", "geojson")
                .enqueue(new Callback<RespostaOSRM>() {
                    @Override
                    public void onResponse(Call<RespostaOSRM> call, Response<RespostaOSRM> resposta) {
                        if (resposta.isSuccessful() && resposta.body() != null
                                && "Ok".equals(resposta.body().codigo)
                                && resposta.body().rotas != null
                                && !resposta.body().rotas.isEmpty()) {
                            callback.aoSucesso(resposta.body().rotas.get(0));
                        } else {
                            String msg = "Nenhuma rota encontrada pelo OSRM (perfil: " + perfil + ")";
                            Log.w(TAG, msg);
                            callback.aoErro(msg);
                        }
                    }

                    @Override
                    public void onFailure(Call<RespostaOSRM> call, Throwable erro) {
                        Log.e(TAG, "Erro ao calcular rota OSRM: " + erro.getMessage());
                        callback.aoErro("Erro ao calcular rota. Verifique sua conexão.");
                    }
                });
    }

    
    private RotaCalculada montarRotaVerde(RespostaOSRM.RotaOSRM segA,
                                          RespostaOSRM.RotaOSRM segB,
                                          RespostaOSRM.RotaOSRM segC,
                                          EstacaoBike retirada, EstacaoBike devolucao) {
                                              
        TipoModal modeVerde = TipoModal.BIKE_COMPARTILHADA;

        List<SegmentoRota> segmentos = new ArrayList<>();
        segmentos.add(new SegmentoRota(TipoModal.CAMINHADA,
                converterCoordenadas(segA.geometria.coordenadas), segA.distancia, segA.duracao));
        segmentos.add(new SegmentoRota(modeVerde,
                converterCoordenadas(segB.geometria.coordenadas), segB.distancia, segB.duracao));
        segmentos.add(new SegmentoRota(TipoModal.CAMINHADA,
                converterCoordenadas(segC.geometria.coordenadas), segC.distancia, segC.duracao));

        double distTotal = segA.distancia + segB.distancia + segC.distancia;
        double durTotal = segA.duracao + segB.duracao + segC.duracao;
        double distanciaKm = distTotal / 1000.0;

        double distWalkKm = (segA.distancia + segC.distancia) / 1000.0;
        double distBikeKm = segB.distancia / 1000.0;
        double co2 = CalculadorSustentabilidade.calcularCO2Evitado(distanciaKm, TipoRota.VERDE);
        double calorias = distWalkKm * ConstantesApp.CALORIAS_CAMINHADA_POR_KM
                + distBikeKm * ConstantesApp.CALORIAS_BIKE_POR_KM;
        int pontos = CalculadorSustentabilidade.calcularPontos(distanciaKm, TipoRota.VERDE);

        List<double[]> todasCoords = new ArrayList<>();
        for (SegmentoRota s : segmentos) todasCoords.addAll(s.getCoordenadas());
        double[] bbox = GeoUtils.calcularBbox(todasCoords, 0.5);

        return new RotaCalculada(TipoRota.VERDE, segmentos, distTotal, durTotal, co2, calorias, pontos, bbox);
    }

    
    private void calcularRotaVerdeInterpolada(LocalMapa origem, LocalMapa destino,
                                              RepositorioCallback<RotaCalculada> callback) {
        double latDiff = destino.getLatitude() - origem.getLatitude();
        double lonDiff = destino.getLongitude() - origem.getLongitude();
        double distApproxM = GeoUtils.haversineKm(
                origem.getLatitude(), origem.getLongitude(),
                destino.getLatitude(), destino.getLongitude()) * 1000.0;

        // Se muito curto, só caminhada
        if (distApproxM < 500) {
            calcularRotaSimples(origem, destino, TipoRota.VERDE, "walking", TipoModal.CAMINHADA, callback);
            return;
        }

        POIRepositorio poiRepo = new POIRepositorio();
        // Busca bicicletas reais num raio de 2km do embarque (origin)
        poiRepo.buscarPOIsAoRedor(origem.getLatitude(), origem.getLongitude(), 2.0, new RepositorioCallback<List<PontoInteresse>>() {
            @Override
            public void aoSucesso(List<PontoInteresse> dados) {
                PontoInteresse poiBicicletaReal = null;
                double menorDist = Double.MAX_VALUE;
                for (PontoInteresse p : dados) {
                    if (p.getCategoria() == com.mindway.app.modelo.CategoriaPOI.BIKE_COMPARTILHADA || 
                        p.getNome().toLowerCase().contains("bike") || 
                        p.getNome().toLowerCase().contains("bicicleta")) {
                        double dist = GeoUtils.haversineKm(origem.getLatitude(), origem.getLongitude(), p.getLatitude(), p.getLongitude());
                        if (dist < menorDist) {
                            menorDist = dist;
                            poiBicicletaReal = p;
                        }
                    }
                }

                if (poiBicicletaReal == null) {
                    Log.d(TAG, "Nenhuma estação real de embarque encontrada (fallback longo OSM). Rota simples de caminhada.");
                    calcularRotaSimples(origem, destino, TipoRota.VERDE, "walking", TipoModal.CAMINHADA, callback);
                    return;
                }

                final double latEmbarque = poiBicicletaReal.getLatitude();
                final double lonEmbarque = poiBicicletaReal.getLongitude();

                // Busca bicicletas reais num raio de 2km do desembarque (destino)
                poiRepo.buscarPOIsAoRedor(destino.getLatitude(), destino.getLongitude(), 2.0, new RepositorioCallback<List<PontoInteresse>>() {
                    @Override
                    public void aoSucesso(List<PontoInteresse> dadosDesembarque) {
                        PontoInteresse poiDesembarqueReal = null;
                        double menorDistD = Double.MAX_VALUE;
                        for (PontoInteresse p : dadosDesembarque) {
                            if (p.getCategoria() == com.mindway.app.modelo.CategoriaPOI.BIKE_COMPARTILHADA || 
                                p.getNome().toLowerCase().contains("bike") || 
                                p.getNome().toLowerCase().contains("bicicleta")) {
                                double dist = GeoUtils.haversineKm(destino.getLatitude(), destino.getLongitude(), p.getLatitude(), p.getLongitude());
                                if (dist < menorDistD) {
                                    menorDistD = dist;
                                    poiDesembarqueReal = p;
                                }
                            }
                        }

                        if (poiDesembarqueReal == null) {
                            Log.d(TAG, "Nenhuma estação real de desembarque encontrada. Rota simples de caminhada.");
                            calcularRotaSimples(origem, destino, TipoRota.VERDE, "walking", TipoModal.CAMINHADA, callback);
                            return;
                        }

                        final double latDesembarque = poiDesembarqueReal.getLatitude();
                        final double lonDesembarque = poiDesembarqueReal.getLongitude();

                        final String coordO = formatarCoordenadas(origem.getLongitude(), origem.getLatitude());
                        final String coordB1 = formatarCoordenadas(lonEmbarque, latEmbarque);
                        final String coordB2 = formatarCoordenadas(lonDesembarque, latDesembarque);
                        final String coordD = formatarCoordenadas(destino.getLongitude(), destino.getLatitude());

                        // Segmento 1: Caminhada até a bike de embarque
                        calcularSegmentoAPe(origem.getLatitude(), origem.getLongitude(), latEmbarque, lonEmbarque,
                                new RepositorioCallback<RespostaOSRM.RotaOSRM>() {
                                    @Override
                                    public void aoSucesso(RespostaOSRM.RotaOSRM segA) {
                                        // Segmento 2: Ciclismo de uma bike à outra (estação a estação)
                                        calcularSegmentoOSRM("cycling", coordB1 + ";" + coordB2,
                                                new RepositorioCallback<RespostaOSRM.RotaOSRM>() {
                                                    @Override
                                                    public void aoSucesso(RespostaOSRM.RotaOSRM segB) {
                                                        // Segmento 3: Caminhada da bike de desembarque até o destino final
                                                        calcularSegmentoAPe(latDesembarque, lonDesembarque,
                                                                destino.getLatitude(), destino.getLongitude(),
                                                                new RepositorioCallback<RespostaOSRM.RotaOSRM>() {
                                                                    @Override
                                                                    public void aoSucesso(RespostaOSRM.RotaOSRM segC) {
                                                                        // Montamos usando a mesma estrutura de 3 segmentos
                                                                        TipoModal modeVerde = TipoModal.BICICLETA;
                                                                        List<SegmentoRota> segmentos = new ArrayList<>();
                                                                        segmentos.add(new SegmentoRota(TipoModal.CAMINHADA, converterCoordenadas(segA.geometria.coordenadas), segA.distancia, segA.duracao));
                                                                        segmentos.add(new SegmentoRota(modeVerde, converterCoordenadas(segB.geometria.coordenadas), segB.distancia, segB.duracao));
                                                                        segmentos.add(new SegmentoRota(TipoModal.CAMINHADA, converterCoordenadas(segC.geometria.coordenadas), segC.distancia, segC.duracao));

                                                                        double distTotal = segA.distancia + segB.distancia + segC.distancia;
                                                                        double durTotal = segA.duracao + segB.duracao + segC.duracao;
                                                                        double distWalkKm = (segA.distancia + segC.distancia) / 1000.0;
                                                                        double distBikeKm = segB.distancia / 1000.0;
                                                                        double co2 = CalculadorSustentabilidade.calcularCO2Evitado(distTotal/1000.0, TipoRota.VERDE);
                                                                        double calorias = distWalkKm * ConstantesApp.CALORIAS_CAMINHADA_POR_KM
                                                                                + distBikeKm * ConstantesApp.CALORIAS_BIKE_POR_KM;
                                                                        int pontos = CalculadorSustentabilidade.calcularPontos(distTotal/1000.0, TipoRota.VERDE);

                                                                        List<double[]> todas = new ArrayList<>();
                                                                        for(SegmentoRota sr: segmentos) todas.addAll(sr.getCoordenadas());
                                                                        double[] bbox = GeoUtils.calcularBbox(todas, 0.5);

                                                                        callback.aoSucesso(new RotaCalculada(TipoRota.VERDE, segmentos, distTotal, durTotal, co2, calorias, pontos, bbox));
                                                                    }

                                                                    @Override
                                                                    public void aoErro(String erro) {
                                                                        calcularRotaSimples(origem, destino, TipoRota.VERDE, "walking", TipoModal.CAMINHADA, callback);
                                                                    }
                                                                });
                                                    }

                                                    @Override
                                                    public void aoErro(String erro) {
                                                        calcularRotaSimples(origem, destino, TipoRota.VERDE, "walking", TipoModal.CAMINHADA, callback);
                                                    }
                                                });
                                    }

                                    @Override
                                    public void aoErro(String erro) {
                                        calcularRotaSimples(origem, destino, TipoRota.VERDE, "walking", TipoModal.CAMINHADA, callback);
                                    }
                                });
                    }

                    @Override
                    public void aoErro(String erroBusca) {
                        calcularRotaSimples(origem, destino, TipoRota.VERDE, "walking", TipoModal.CAMINHADA, callback);
                    }
                });
            }

            @Override
            public void aoErro(String erroBusca) {
                // Fallback para caminhada simples caso dê erro na API OSM
                Log.d(TAG, "Erro na OSM ao procurar Bicicleta: " + erroBusca);
                calcularRotaSimples(origem, destino, TipoRota.VERDE, "walking", TipoModal.CAMINHADA, callback);
            }
        });
    }

    
    private RotaCalculada montarRotaVerdeInterpolada(RespostaOSRM.RotaOSRM segA,
                                                     RespostaOSRM.RotaOSRM segB) {
        
        TipoModal modeVerde = TipoModal.BICICLETA;

        List<SegmentoRota> segmentos = new ArrayList<>();
        segmentos.add(new SegmentoRota(TipoModal.CAMINHADA,
                converterCoordenadas(segA.geometria.coordenadas), segA.distancia, segA.duracao));
        segmentos.add(new SegmentoRota(modeVerde,
                converterCoordenadas(segB.geometria.coordenadas), segB.distancia, segB.duracao));

        double distTotal = segA.distancia + segB.distancia;
        double durTotal = segA.duracao + segB.duracao;
        double distanciaKm = distTotal / 1000.0;

        double co2 = CalculadorSustentabilidade.calcularCO2Evitado(distanciaKm, TipoRota.VERDE);
        double calorias = CalculadorSustentabilidade.calcularCalorias(distanciaKm, TipoRota.VERDE);
        int pontos = CalculadorSustentabilidade.calcularPontos(distanciaKm, TipoRota.VERDE);

        List<double[]> todasCoords = new ArrayList<>();
        for (SegmentoRota s : segmentos) todasCoords.addAll(s.getCoordenadas());
        double[] bbox = GeoUtils.calcularBbox(todasCoords, 0.5);

        return new RotaCalculada(TipoRota.VERDE, segmentos, distTotal, durTotal, co2, calorias, pontos, bbox);
    }

    private void calcularSegmentoAPe(double latA, double lonA, double latB, double lonB,
                                     RepositorioCallback<RespostaOSRM.RotaOSRM> callback) {
        List<String> pontos = new ArrayList<>();
        pontos.add(String.format(Locale.US, "%.6f,%.6f", latA, lonA));
        pontos.add(String.format(Locale.US, "%.6f,%.6f", latB, lonB));

        ClienteRetrofit.getServicoGraphHopper()
                .calcularRota(pontos, "foot", "pt_BR", false, true, false, ConstantesApp.CHAVE_GRAPHHOPPER)
                .enqueue(new Callback<RespostaGraphHopper>() {
                    @Override
                    public void onResponse(Call<RespostaGraphHopper> call,
                                           Response<RespostaGraphHopper> resposta) {
                        if (resposta.isSuccessful() && resposta.body() != null
                                && resposta.body().caminhos != null
                                && !resposta.body().caminhos.isEmpty()) {
                            RespostaGraphHopper.Caminho caminho = resposta.body().caminhos.get(0);
                            RespostaOSRM.RotaOSRM rota = new RespostaOSRM.RotaOSRM();
                            rota.distancia = caminho.distancia;
                            rota.duracao = caminho.tempo / 1000.0;
                            rota.geometria = new RespostaOSRM.GeometriaOSRM();
                            rota.geometria.coordenadas = caminho.pontos.coordenadas;
                            callback.aoSucesso(rota);
                        } else {
                            usarOsrmWalking(lonA, latA, lonB, latB, callback);
                        }
                    }

                    @Override
                    public void onFailure(Call<RespostaGraphHopper> call, Throwable erro) {
                        Log.w(TAG, "GraphHopper falhou, fallback OSRM walking: " + erro.getMessage());
                        usarOsrmWalking(lonA, latA, lonB, latB, callback);
                    }
                });
    }

    private void usarOsrmWalking(double lonA, double latA, double lonB, double latB,
                                  RepositorioCallback<RespostaOSRM.RotaOSRM> callback) {
        String coordenadas = formatarCoordenadas(lonA, latA) + ";" + formatarCoordenadas(lonB, latB);
        calcularSegmentoOSRM("walking", coordenadas, callback);
    }


    private List<double[]> converterCoordenadas(List<List<Double>> coordsGeoJSON) {
        List<double[]> resultado = new ArrayList<>();
        if (coordsGeoJSON == null) return resultado;
        for (List<Double> par : coordsGeoJSON) {
            if (par.size() >= 2) {
                resultado.add(new double[]{par.get(1), par.get(0)}); // [lat, lon]
            }
        }
        return resultado;
    }

    
    private String formatarCoordenadas(double longitude, double latitude) {
        return String.format(Locale.US, "%.6f,%.6f", longitude, latitude);
    }
}
