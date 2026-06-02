package com.mindway.app.controlador;

import android.app.Application;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.mindway.app.modelo.DadosClima;
import com.mindway.app.modelo.EstacaoBike;
import com.mindway.app.modelo.LocalMapa;
import com.mindway.app.modelo.PontoInteresse;
import com.mindway.app.modelo.RotaCalculada;
import com.mindway.app.modelo.TipoRota;
import com.mindway.app.repositorio.CityBikesRepositorio;
import com.mindway.app.repositorio.ClimaRepositorio;
import com.mindway.app.repositorio.GeocodificacaoRepositorio;
import com.mindway.app.repositorio.POIRepositorio;
import com.mindway.app.repositorio.RotaRepositorio;
import com.mindway.app.util.Resultado;
import com.mindway.app.util.RepositorioCallback;

import java.util.ArrayList;
import java.util.List;


public class MapaControlador extends AndroidViewModel {

    private static final String TAG = "MindWay-MapaCtrl";
    // Tempo de espera (Debounce) evita que o app busque endereço a cada letra digitada, poupando a API (Delay de 400ms)
    private static final long DEBOUNCE_BUSCA_MS = 400L;

    // ─── LiveData públicas observadas pela View (A Tela Escuta Essas Variáveis) ──────────────────────────────

    // Sugestões do DropDown de origem recebidas pela api do mapa
    private final MutableLiveData<List<LocalMapa>> _sugestoesOrigem = new MutableLiveData<>(new ArrayList<>());
    public final LiveData<List<LocalMapa>> sugestoesOrigem = _sugestoesOrigem;

    // Sugestões do DropDown de onde o cara quer ir
    private final MutableLiveData<List<LocalMapa>> _sugestoesDestino = new MutableLiveData<>(new ArrayList<>());
    public final LiveData<List<LocalMapa>> sugestoesDestino = _sugestoesDestino;

    // A Linha da Rota Matemática, gerada pela api Overpass (Pontos X Y no mapa)
    private final MutableLiveData<Resultado<RotaCalculada>> _rotaAtual = new MutableLiveData<>();
    public final LiveData<Resultado<RotaCalculada>> rotaAtual = _rotaAtual;

    // Marcadores (pinos azuis) que vão cair no mapa mostrando farmácia, banheiro
    private final MutableLiveData<List<PontoInteresse>> _pontosInteresse = new MutableLiveData<>(new ArrayList<>());
    public final LiveData<List<PontoInteresse>> pontosInteresse = _pontosInteresse;

    // Marcadores das biblicetas públicas perto do cara
    private final MutableLiveData<List<EstacaoBike>> _estacoesBike = new MutableLiveData<>(new ArrayList<>());
    public final LiveData<List<EstacaoBike>> estacoesBike = _estacoesBike;

    // Informação do tempo (Chuva/Sol/Temperatura) que influencia as pontuações e a IA
    private final MutableLiveData<DadosClima> _dadosClima = new MutableLiveData<>(null);
    public final LiveData<DadosClima> dadosClima = _dadosClima;

    // Spinners e Loadings pro usuário não achar que travou enquanto busca as rotas
    private final MutableLiveData<Boolean> _carregando = new MutableLiveData<>(false);
    public final LiveData<Boolean> carregando = _carregando;

    // Libera ou trava o botão "IR" ou "CALCULAR" dependendo se tem endereço setado
    private final MutableLiveData<Boolean> _podeCalcularRota = new MutableLiveData<>(false);
    public final LiveData<Boolean> podeCalcularRota = _podeCalcularRota;

    // ─── Repositórios (Pontes de Conexão com os APIs Rest) ───────────────────────────────────────────────────────

    private final GeocodificacaoRepositorio geocodRepo;
    private final RotaRepositorio rotaRepo;
    private final POIRepositorio poiRepo;
    private final CityBikesRepositorio bikesRepo;
    private final ClimaRepositorio climaRepo;

    // ─── Estado interno ─────────────────────────────────────────────────────

    private LocalMapa origemSelecionada;
    private LocalMapa destinoSelecionado;
    private TipoRota tipoSelecionado = TipoRota.VERDE;

    // Handler para debounce da busca de endereços
    private final Handler handlerDebounce = new Handler(Looper.getMainLooper());
    private Runnable tarefaBuscaOrigem;
    private Runnable tarefaBuscaDestino;
    private int versaoBuscaOrigem = 0;
    private int versaoBuscaDestino = 0;

    public MapaControlador(@NonNull Application application) {
        super(application);
        geocodRepo = new GeocodificacaoRepositorio();
        rotaRepo = new RotaRepositorio();
        poiRepo = new POIRepositorio();
        bikesRepo = new CityBikesRepositorio();
        climaRepo = new ClimaRepositorio();
    }

    // ─── Busca de endereços com debounce (Pra não sobrecarregar API e evitar bloqueio) ────────────────────────────────────

    // Envia o texto da barra "De onde sair?" para o Autocomplete achar as ruas reais
    public void buscarOrigem(String consulta) {
        // Se já mandei buscar e ele digitou de novo, cacela a busca velha e foca na nova
        if (tarefaBuscaOrigem != null) handlerDebounce.removeCallbacks(tarefaBuscaOrigem);
        final int versao = ++versaoBuscaOrigem; // Garante que retornos atrasados da intenet nao estraguem a tela

        tarefaBuscaOrigem = () -> geocodRepo.buscarEnderecos(consulta,
                new RepositorioCallback<List<LocalMapa>>() {
                    @Override
                    public void aoSucesso(List<LocalMapa> resultado) {
                        if (versao == versaoBuscaOrigem) // Só pinta na tela se a versão bater
                            _sugestoesOrigem.postValue(resultado); // Manda o sinal pro FrontEnd
                    }

                    @Override
                    public void aoErro(String mensagemErro) {
                        Log.w(TAG, "Erro ao buscar origem: " + mensagemErro);
                        if (versao == versaoBuscaOrigem)
                            _sugestoesOrigem.postValue(new ArrayList<>());
                    }
                });

        handlerDebounce.postDelayed(tarefaBuscaOrigem, DEBOUNCE_BUSCA_MS); // Espera 400ms antes de disparar o pedido real
    }

    // Mesmo procedimento feito lá na origem, porém engatillhado na barra "Para onde vamos?"
    public void buscarDestino(String consulta) {
        if (tarefaBuscaDestino != null) handlerDebounce.removeCallbacks(tarefaBuscaDestino);
        final int versao = ++versaoBuscaDestino;

        tarefaBuscaDestino = () -> geocodRepo.buscarEnderecos(consulta,
                new RepositorioCallback<List<LocalMapa>>() {
                    @Override
                    public void aoSucesso(List<LocalMapa> resultado) {
                        if (versao == versaoBuscaDestino)
                            _sugestoesDestino.postValue(resultado);
                    }

                    @Override
                    public void aoErro(String mensagemErro) {
                        Log.w(TAG, "Erro ao buscar destino: " + mensagemErro);
                        if (versao == versaoBuscaDestino)
                            _sugestoesDestino.postValue(new ArrayList<>());
                    }
                });

        handlerDebounce.postDelayed(tarefaBuscaDestino, DEBOUNCE_BUSCA_MS);
    }

    // Chamado pelo Adaptador quando o usuário CLICOU numa das linhas da lista Dropdown
    public void selecionarOrigem(LocalMapa origem) {
        if (tarefaBuscaOrigem != null) handlerDebounce.removeCallbacks(tarefaBuscaOrigem);
        versaoBuscaOrigem++;
        this.origemSelecionada = origem;
        _sugestoesOrigem.setValue(new ArrayList<>()); // Apaga a lista suspensa (Esconde)
        // Se as duas caixas tiverem sido escolhidas, ele ativa a cor do Botão "IR" (Pode Calcular = True)
        _podeCalcularRota.setValue(origemSelecionada != null && destinoSelecionado != null);
    }


    public void selecionarDestino(LocalMapa destino) {
        if (tarefaBuscaDestino != null) handlerDebounce.removeCallbacks(tarefaBuscaDestino);
        versaoBuscaDestino++;
        this.destinoSelecionado = destino;
        _sugestoesDestino.setValue(new ArrayList<>());
        _podeCalcularRota.setValue(origemSelecionada != null && destinoSelecionado != null);
    }

    
    public void limparSugestoes() {
        if (tarefaBuscaOrigem != null) handlerDebounce.removeCallbacks(tarefaBuscaOrigem);
        if (tarefaBuscaDestino != null) handlerDebounce.removeCallbacks(tarefaBuscaDestino);
        versaoBuscaOrigem++;
        versaoBuscaDestino++;
        _sugestoesOrigem.setValue(new ArrayList<>());
        _sugestoesDestino.setValue(new ArrayList<>());
    }


    public void selecionarTipoRota(TipoRota tipo) {
        this.tipoSelecionado = tipo;
    }

    // ─── Cálculo de rota Matemática e Polígonos de ruas ────────────────────────────────────────────────────

    // Validador pra saber se ele não clicou sem querer no botão de Calcular
    public void tentarCalcularRota() {
        if (origemSelecionada != null && destinoSelecionado != null) {
            calcularRota(origemSelecionada, destinoSelecionado, tipoSelecionado);
        }
    }

    // Acessa o motor de roteamento real pra criar os poligonos azuis da rua e os calculos de CO2
    public void calcularRota(LocalMapa origem, LocalMapa destino, TipoRota tipo) {
        _rotaAtual.setValue(Resultado.carregando()); // Apaga a rota velha se existir
        _carregando.setValue(true); // Exibe loading infinito na tela

        Log.d(TAG, "Calculando rota " + tipo.getRotulo());

        // Injeta nos servidores OSRM todo o contexto (Daqui pra La + Bike ou Pé?)
        rotaRepo.calcularRota(origem, destino, tipo, new RepositorioCallback<RotaCalculada>() {
            @Override
            public void aoSucesso(RotaCalculada rota) {
                _rotaAtual.postValue(Resultado.sucesso(rota)); // Finalizamos a matemática pesada! Repassar pra tela.
                _carregando.postValue(false);
                Log.d(TAG, "Rota calculada: " + rota.getDistanciaTotal() + "m");

                // Carrega automaticamente Pontos de interesse(Farmácias) e clima no local que ele quer chegar após calcular a rota principal
                carregarPOIs(rota);
                carregarClima(origem.getLatitude(), origem.getLongitude());
            }

            @Override
            public void aoErro(String mensagemErro) {
                _rotaAtual.postValue(Resultado.erro(mensagemErro)); // Exibe Snackbar na view.
                _carregando.postValue(false);
                Log.e(TAG, "Erro ao calcular rota: " + mensagemErro);
            }
        });
    }

    // ─── POIs ────────────────────────────────────────────────────────────────

    
    public void carregarPOIsAoRedor(double lat, double lon) {
        poiRepo.buscarPOIsAoRedor(lat, lon, 2.0, new RepositorioCallback<List<PontoInteresse>>() {
            @Override
            public void aoSucesso(List<PontoInteresse> pois) {
                _pontosInteresse.postValue(pois);
                Log.d(TAG, pois.size() + " POIs carregados ao redor de " + lat + "," + lon);
            }

            @Override
            public void aoErro(String mensagemErro) {
                Log.w(TAG, "Erro ao carregar POIs ao redor: " + mensagemErro);
            }
        });
    }

    
    public void carregarPOIs(RotaCalculada rota) {
        double[] bbox = rota.getBbox();
        if (bbox == null || bbox.length < 4) return;

        poiRepo.buscarPOIs(bbox[0], bbox[1], bbox[2], bbox[3],
                new RepositorioCallback<List<PontoInteresse>>() {
                    @Override
                    public void aoSucesso(List<PontoInteresse> pois) {
                        _pontosInteresse.postValue(pois);
                        Log.d(TAG, pois.size() + " POIs carregados na rota");
                    }

                    @Override
                    public void aoErro(String mensagemErro) {
                        Log.w(TAG, "Erro ao carregar POIs na rota: " + mensagemErro);
                        _pontosInteresse.postValue(new ArrayList<>());
                    }
                });
    }

    // ─── Estações de bike ────────────────────────────────────────────────────

    
    public void carregarEstacoesBike() {
        bikesRepo.buscarEstacoes(new RepositorioCallback<List<EstacaoBike>>() {
            @Override
            public void aoSucesso(List<EstacaoBike> estacoes) {
                _estacoesBike.postValue(estacoes);
                Log.d(TAG, estacoes.size() + " estações de bike carregadas");
            }

            @Override
            public void aoErro(String mensagemErro) {
                Log.w(TAG, "Erro ao carregar estações de bike: " + mensagemErro);
                _estacoesBike.postValue(new ArrayList<>());
            }
        });
    }

    // ─── Clima ───────────────────────────────────────────────────────────────

    
    public void carregarClima(double lat, double lon) {
        climaRepo.buscarClima(lat, lon, new RepositorioCallback<DadosClima>() {
            @Override
            public void aoSucesso(DadosClima clima) {
                _dadosClima.postValue(clima);
            }

            @Override
            public void aoErro(String mensagemErro) {
                Log.w(TAG, "Erro ao carregar clima: " + mensagemErro);
                _dadosClima.postValue(null);
            }
        });
    }

    // ─── Limpeza ─────────────────────────────────────────────────────────────

    
    public void limparRota() {
        origemSelecionada = null;
        destinoSelecionado = null;
        _rotaAtual.setValue(null);
        _pontosInteresse.setValue(new ArrayList<>());
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        handlerDebounce.removeCallbacksAndMessages(null);
    }
}
