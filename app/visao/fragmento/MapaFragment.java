package com.mindway.app.visao.fragmento;

import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.snackbar.Snackbar;
import com.mindway.app.R;
import com.mindway.app.adaptador.POIAdaptador;
import com.mindway.app.adaptador.SugestaoEnderecoAdaptador;
import com.mindway.app.controlador.GamificacaoControlador;
import com.mindway.app.controlador.MapaControlador;
import com.mindway.app.modelo.CategoriaPOI;
import com.mindway.app.modelo.DadosClima;
import com.mindway.app.modelo.EstacaoBike;
import com.mindway.app.modelo.LocalMapa;
import com.mindway.app.modelo.PontoInteresse;
import com.mindway.app.modelo.RotaCalculada;
import com.mindway.app.modelo.SegmentoRota;
import com.mindway.app.modelo.TipoModal;
import com.mindway.app.modelo.TipoRota;
import com.mindway.app.util.CalculadorSustentabilidade;
import com.mindway.app.util.ConstantesApp;
import com.mindway.app.util.FormatadorTexto;
import com.mindway.app.util.Resultado;

import android.graphics.drawable.Drawable;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.Polyline;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

// A Tela Principal do App. O "Tapete" onde o OSMDroid (Nosso motor de mapa gratuito) é desenhado.
// Aqui gerenciamos os Cliques do Usuário, a busca de endereço, desenhar as linhas no mapa e a BottomSheet (Painel Branco que sobe de baixo p/ cima).
public class MapaFragment extends Fragment {

    private static final String TAG = "MindWay-MapaFrag";

    // ─── Views ───────────────────────────────────────────────────────────────

    // Componente central do OSMDroid (Similar ao GoogleMapsView)
    private MapView mapaView;
    private View cardBusca, cardClima, layoutTopoOverlay;
    private EditText etOrigem, etDestino;
    private RecyclerView rvSugestoesOrigem, rvSugestoesDestino;
    private ChipGroup chipGroupRota;
    private ChipGroup chipGroupFiltroPOI;
    private ProgressBar progressRota;
    private LinearLayout layoutResumoRota;
    private LinearLayout layoutRoteiroPassos;
    private TextView tvTipoRota;
    private TextView tvDistancia, tvDuracao, tvCO2, tvCalorias, tvPontos;
    private TextView tvClimaTemp, tvClimaDesc;
    private MaterialButton btnCalcularRota;
    private MaterialButton btnConcluirRota;
    private RecyclerView rvPOIs;
    private View bottomSheet;
    private BottomSheetBehavior<View> bottomSheetBehavior;

    // ─── Adaptadores ─────────────────────────────────────────────────────────

    private SugestaoEnderecoAdaptador adaptadorOrigem;
    private SugestaoEnderecoAdaptador adaptadorDestino;
    private POIAdaptador adaptadorPOI;

    // ─── Estado ──────────────────────────────────────────────────────────────

    private MapaControlador controlador;
    private GamificacaoControlador gamifControlador;
    private TipoRota tipoSelecionado = TipoRota.VERDE;
    private final List<Polyline> polylinasRota = new ArrayList<>();
    private final List<Marker> marcadoresRota = new ArrayList<>();
    private final List<Marker> marcadoresPOI = new ArrayList<>();
    private final List<Marker> marcadoresBike = new ArrayList<>();

    private List<PontoInteresse> todosOsPOIs = new ArrayList<>();
    private final Set<CategoriaPOI> categoriasFiltro = EnumSet.allOf(CategoriaPOI.class);

    private boolean ignorarMudancaOrigem = false;
    private boolean ignorarMudancaDestino = false;
    private RotaCalculada rotaCalculadaAtual = null;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_mapa, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        controlador = new ViewModelProvider(requireActivity()).get(MapaControlador.class);
        gamifControlador = new ViewModelProvider(requireActivity()).get(GamificacaoControlador.class);

        inicializarViews(view);
        aplicarInsetsJanela(view);
        configurarMapa();
        configurarAdaptadores();
        configurarChipsRota(view);
        configurarFiltrosPOI();
        configurarBuscaEnderecos();
        configurarBotaoRota();
        configurarBotaoConcluirRota();
        configurarBottomSheet();
        observarControlador();

        // Carrega clima de São Paulo ao abrir
        controlador.carregarClima(ConstantesApp.LAT_SAO_PAULO, ConstantesApp.LON_SAO_PAULO);
    }

    private void inicializarViews(View view) {
        mapaView = view.findViewById(R.id.mapa_view);
        cardBusca = view.findViewById(R.id.card_busca);
        cardClima = view.findViewById(R.id.card_clima);
        etOrigem = view.findViewById(R.id.et_origem);
        etDestino = view.findViewById(R.id.et_destino);
        rvSugestoesOrigem = view.findViewById(R.id.rv_sugestoes_origem);
        rvSugestoesDestino = view.findViewById(R.id.rv_sugestoes_destino);
        chipGroupRota = view.findViewById(R.id.chip_group_rota);
        chipGroupFiltroPOI = view.findViewById(R.id.chip_group_filtro_poi);
        progressRota = view.findViewById(R.id.progress_rota);
        layoutResumoRota = view.findViewById(R.id.layout_resumo_rota);
        layoutRoteiroPassos = view.findViewById(R.id.layout_roteiro_passos);
        tvTipoRota = view.findViewById(R.id.tv_tipo_rota);
        tvDistancia = view.findViewById(R.id.tv_distancia);
        tvDuracao = view.findViewById(R.id.tv_duracao);
        tvCO2 = view.findViewById(R.id.tv_co2);
        tvCalorias = view.findViewById(R.id.tv_calorias);
        tvPontos = view.findViewById(R.id.tv_pontos_rota);
        tvClimaTemp = view.findViewById(R.id.tv_clima_temp);
        tvClimaDesc = view.findViewById(R.id.tv_clima_desc);
        btnCalcularRota = view.findViewById(R.id.btn_calcular_rota);
        btnConcluirRota = view.findViewById(R.id.btn_concluir_rota);
        rvPOIs = view.findViewById(R.id.rv_pois);
        bottomSheet = view.findViewById(R.id.bottom_sheet_rota);
        layoutTopoOverlay = view.findViewById(R.id.layout_topo_overlay);
    }

    private void configurarMapa() {
        // TileSource MAPNIK pega o design padrão de mapa do OpenStreetMap.
        mapaView.setTileSource(TileSourceFactory.MAPNIK);
        mapaView.setMultiTouchControls(true); // Permite pinça pra dar zoom
        // Começa em São Paulo pq lá tem POIs mocados e as Rotas ficam mais legais (Ex: Paulista vs Ibirapuera)
        mapaView.getController().setZoom((double) ConstantesApp.ZOOM_CIDADE);
        mapaView.getController().setCenter(
                new GeoPoint(ConstantesApp.LAT_SAO_PAULO, ConstantesApp.LON_SAO_PAULO)
        );
    }

    private void configurarAdaptadores() {
        // Adaptadores pro Autocomplete de busca ("Ao inves de spinner, mostramos uma lista pop-up de sugestoes do Nominatim")
        adaptadorOrigem = new SugestaoEnderecoAdaptador(local -> {
            // Ignoramos a flag pra n disparar o text watcher infinitamente
            ignorarMudancaOrigem = true;
            etOrigem.setText(local.getNome());
            ignorarMudancaOrigem = false;
            rvSugestoesOrigem.setVisibility(View.GONE);
            controlador.selecionarOrigem(local);
        });
        rvSugestoesOrigem.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvSugestoesOrigem.setAdapter(adaptadorOrigem);

        adaptadorDestino = new SugestaoEnderecoAdaptador(local -> {
            ignorarMudancaDestino = true;
            etDestino.setText(local.getNome());
            ignorarMudancaDestino = false;
            rvSugestoesDestino.setVisibility(View.GONE);
            controlador.selecionarDestino(local);
        });
        rvSugestoesDestino.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvSugestoesDestino.setAdapter(adaptadorDestino);

        // A lista de POIs que aparece na BottomSheet (Hospitais, Pontos Turísticos, etc)
        adaptadorPOI = new POIAdaptador(poi ->
                Snackbar.make(requireView(), poi.getNome() + " — " + poi.getCategoria().getRotulo(),
                        Snackbar.LENGTH_SHORT).show()
        );
        rvPOIs.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvPOIs.setAdapter(adaptadorPOI);
    }

    private void configurarChipsRota(View view) {
        // As pílulas de filtro no topo para escolher entre Rota Verde/Rápida/Econômica
        chipGroupRota.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int id = checkedIds.get(0);
            if (id == R.id.chip_rota_verde)          selecionarTipoRota(TipoRota.VERDE);
            else if (id == R.id.chip_rota_rapida)    selecionarTipoRota(TipoRota.RAPIDA);
            else if (id == R.id.chip_rota_economica) selecionarTipoRota(TipoRota.ECONOMICA);
        });
    }

    private void selecionarTipoRota(TipoRota tipo) {
        tipoSelecionado = tipo;
        controlador.selecionarTipoRota(tipo);
    }

    private void configurarBuscaEnderecos() {
        // Dispara request pro Nominatim a cada 3 letras digitadas (Pra não flodar a API de graça ne kk)
        etOrigem.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void afterTextChanged(Editable s) {}
            @Override
            public void onTextChanged(CharSequence texto, int st, int b, int cnt) {
                if (ignorarMudancaOrigem) return;
                if (texto.length() >= 3) {
                    controlador.buscarOrigem(texto.toString());
                    rvSugestoesOrigem.setVisibility(View.VISIBLE);
                } else {
                    rvSugestoesOrigem.setVisibility(View.GONE);
                }
            }
        });

        etDestino.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void afterTextChanged(Editable s) {}
            @Override
            public void onTextChanged(CharSequence texto, int st, int b, int cnt) {
                if (ignorarMudancaDestino) return;
                if (texto.length() >= 3) {
                    controlador.buscarDestino(texto.toString());
                    rvSugestoesDestino.setVisibility(View.VISIBLE);
                } else {
                    rvSugestoesDestino.setVisibility(View.GONE);
                }
            }
        });
    }

    private void configurarBotaoRota() {
        btnCalcularRota.setOnClickListener(v -> controlador.tentarCalcularRota());
    }

    private void configurarBotaoConcluirRota() {
        // Quando o cara terminar a rota (Mock), mandamos pro View Model central pra computar pontos
        btnConcluirRota.setOnClickListener(v -> {
            if (rotaCalculadaAtual != null) {
                gamifControlador.registrarRotaConcluida(rotaCalculadaAtual);
                rotaCalculadaAtual = null;
                btnConcluirRota.setVisibility(View.GONE);
            }
        });
    }

    private void configurarBottomSheet() {
        // Painelzinho deslizante de baixo pra cima
        bottomSheetBehavior = BottomSheetBehavior.from(bottomSheet);
        bottomSheetBehavior.setState(BottomSheetBehavior.STATE_COLLAPSED);
    }

    // Edge To Edge (Mapa por trás da StatusBar do celular e Notch)
    private void aplicarInsetsJanela(View rootView) {
        ViewCompat.setOnApplyWindowInsetsListener(rootView, (v, insets) -> {
            int statusBar = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top;
            int navBar = insets.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom;

            // Empurra a barra de buscar pra baixo se nao fica colada no relogio do cel
            if (layoutTopoOverlay != null) {
                layoutTopoOverlay.setPadding(
                        layoutTopoOverlay.getPaddingLeft(),
                        statusBar,
                        layoutTopoOverlay.getPaddingRight(),
                        layoutTopoOverlay.getPaddingBottom());
            }

            int peekPx = getResources().getDimensionPixelSize(R.dimen.altura_bottom_sheet_peek);
            int paddingPx = getResources().getDimensionPixelSize(R.dimen.padding_pequeno);

            if (bottomSheetBehavior != null) {
                bottomSheetBehavior.setPeekHeight(peekPx, false);
            }
            return insets;
        });
    }

    // ─── Observação do ControladorMapa ──────────────────────────────────────

    private void observarControlador() {
        controlador.sugestoesOrigem.observe(getViewLifecycleOwner(), sugestoes -> {
            adaptadorOrigem.atualizarSugestoes(sugestoes);
            rvSugestoesOrigem.setVisibility(sugestoes.isEmpty() ? View.GONE : View.VISIBLE);
        });

        controlador.sugestoesDestino.observe(getViewLifecycleOwner(), sugestoes -> {
            adaptadorDestino.atualizarSugestoes(sugestoes);
            rvSugestoesDestino.setVisibility(sugestoes.isEmpty() ? View.GONE : View.VISIBLE);
        });

        controlador.carregando.observe(getViewLifecycleOwner(), carregando -> {
            progressRota.setVisibility(carregando ? View.VISIBLE : View.GONE);
            if (btnCalcularRota != null) btnCalcularRota.setEnabled(!carregando);
        });

        controlador.podeCalcularRota.observe(getViewLifecycleOwner(), pode -> {
            if (btnCalcularRota != null) btnCalcularRota.setEnabled(Boolean.TRUE.equals(pode));
        });

        controlador.rotaAtual.observe(getViewLifecycleOwner(), this::tratarResultadoRota);

        controlador.pontosInteresse.observe(getViewLifecycleOwner(), pois -> {
            todosOsPOIs = pois != null ? pois : new ArrayList<>();
            atualizarMarcadoresPOIFiltrados();
        });

        controlador.estacoesBike.observe(getViewLifecycleOwner(), estacoes -> {
            limparMarcadoresBike();
            for (EstacaoBike estacao : estacoes) {
                adicionarMarcadorBike(estacao);
            }
            mapaView.invalidate();
        });

        controlador.dadosClima.observe(getViewLifecycleOwner(), this::atualizarCardClima);
    }

    private void tratarResultadoRota(Resultado<RotaCalculada> resultado) {
        if (resultado == null) return;

        if (resultado.isSucesso()) {
            RotaCalculada rota = resultado.getDados();
            desenharRota(rota);
            atualizarResumoRota(rota);
            montarItinerarioRoteiro(rota);
            layoutResumoRota.setVisibility(View.VISIBLE);
            rotaCalculadaAtual = rota;
            btnConcluirRota.setVisibility(View.VISIBLE);
            if (bottomSheetBehavior != null) {
                bottomSheetBehavior.setState(BottomSheetBehavior.STATE_EXPANDED);
            }

            // Carrega POIs perto da origem da rota calculada
            if (!rota.todasCoordenadas().isEmpty()) {
                double[] origemCoord = rota.todasCoordenadas().get(0);
                controlador.carregarPOIsAoRedor(origemCoord[0], origemCoord[1]);
            }
        } else if (resultado.isErro()) {
            Snackbar.make(requireView(), resultado.getMensagemErro(), Snackbar.LENGTH_LONG)
                    .setAction("OK", v -> {})
                    .show();
        }
    }

    private void desenharRota(RotaCalculada rota) {
        mapaView.getOverlays().removeAll(polylinasRota);
        mapaView.getOverlays().removeAll(marcadoresRota);
        polylinasRota.clear();
        marcadoresRota.clear();

        for (SegmentoRota segmento : rota.getSegmentos()) {
            boolean ehCaminhada = segmento.getTipoModal() == TipoModal.CAMINHADA;

            Polyline polyline = new Polyline();
            polyline.setWidth(ehCaminhada ? 7f : 12f);

            try {
                int cor = Color.parseColor(segmento.getTipoModal().getCorHex());
                polyline.getOutlinePaint().setColor(cor);
            } catch (Exception e) {
                polyline.getOutlinePaint().setColor(Color.GRAY);
            }

            if (ehCaminhada) {
                // Traçado pontilhado para trechos a pé
                polyline.getOutlinePaint().setPathEffect(
                        new DashPathEffect(new float[]{30f, 20f}, 0f));
            }

            List<GeoPoint> pontos = new ArrayList<>();
            for (double[] coord : segmento.getCoordenadas()) {
                pontos.add(new GeoPoint(coord[0], coord[1]));
            }
            polyline.setPoints(pontos);
            mapaView.getOverlays().add(polyline);
            polylinasRota.add(polyline);
            
            // Adicionar marcadores de transferência para embarque e desembarque
            if (!ehCaminhada && !segmento.getCoordenadas().isEmpty()) {
                double[] startCoord = segmento.getCoordenadas().get(0);
                double[] endCoord = segmento.getCoordenadas().get(segmento.getCoordenadas().size() - 1);

                Marker mEmbarque = new Marker(mapaView);
                mEmbarque.setPosition(new GeoPoint(startCoord[0], startCoord[1]));
                mEmbarque.setTitle("Embarque: " + segmento.getTipoModal().getRotulo());
                Drawable iconeStart = obterIconeParaModal(segmento.getTipoModal());
                if (iconeStart != null) mEmbarque.setIcon(iconeStart);
                mEmbarque.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER);
                mapaView.getOverlays().add(mEmbarque);
                marcadoresRota.add(mEmbarque);

                Marker mDesembarque = new Marker(mapaView);
                mDesembarque.setPosition(new GeoPoint(endCoord[0], endCoord[1]));
                mDesembarque.setTitle("Desembarque: " + segmento.getTipoModal().getRotulo());
                Drawable iconeEnd = obterIconeParaModal(segmento.getTipoModal());
                if (iconeEnd != null) mDesembarque.setIcon(iconeEnd);
                mDesembarque.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER);
                mapaView.getOverlays().add(mDesembarque);
                marcadoresRota.add(mDesembarque);
            }
        }

        if (!rota.todasCoordenadas().isEmpty()) {
            List<double[]> todasCoords = rota.todasCoordenadas();
            double[] primeiro = todasCoords.get(0);
            double[] ultimo = todasCoords.get(todasCoords.size() - 1);

            // Marcador de Origem
            Marker markerOrigem = new Marker(mapaView);
            markerOrigem.setPosition(new GeoPoint(primeiro[0], primeiro[1]));
            markerOrigem.setTitle("Origem");
            Drawable iconeOrigem = ContextCompat.getDrawable(requireContext(), R.drawable.ic_pin_origem);
            if (iconeOrigem != null) markerOrigem.setIcon(iconeOrigem);
            markerOrigem.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
            mapaView.getOverlays().add(markerOrigem);
            marcadoresRota.add(markerOrigem);

            // Marcador de Destino
            Marker markerDestino = new Marker(mapaView);
            markerDestino.setPosition(new GeoPoint(ultimo[0], ultimo[1]));
            markerDestino.setTitle("Destino");
            Drawable iconeDestino = ContextCompat.getDrawable(requireContext(), R.drawable.ic_pin_destino);
            if (iconeDestino != null) markerDestino.setIcon(iconeDestino);
            markerDestino.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
            mapaView.getOverlays().add(markerDestino);
            marcadoresRota.add(markerDestino);

            mapaView.getController().animateTo(new GeoPoint(primeiro[0], primeiro[1]));
            mapaView.getController().setZoom((double) ConstantesApp.ZOOM_PADRAO);
        }

        mapaView.invalidate();
    }

    private Drawable obterIconeParaModal(TipoModal modal) {
        int iconeResId = R.drawable.ic_poi_map;
        switch (modal) {
            case BICICLETA:
            case BIKE_COMPARTILHADA:
            case PATINS:
                iconeResId = R.drawable.ic_bike_map; break;
            case METRO:
                iconeResId = R.drawable.ic_metro_map; break;
            case ONIBUS:
                iconeResId = R.drawable.ic_onibus_map; break;
        }
        return ContextCompat.getDrawable(requireContext(), iconeResId);
    }

    private void atualizarResumoRota(RotaCalculada rota) {
        try {
            tvTipoRota.setTextColor(Color.parseColor(rota.getTipo().getCorHex()));
        } catch (Exception e) {
            tvTipoRota.setTextColor(Color.GRAY);
        }
        tvTipoRota.setText(rota.getTipo().getRotulo());
        tvDistancia.setText(FormatadorTexto.formatarDistancia(rota.getDistanciaTotal()));
        tvDuracao.setText(FormatadorTexto.formatarDuracao(rota.getDuracaoTotal()));
        tvCO2.setText(CalculadorSustentabilidade.formatarCO2(rota.getCo2Evitado()));
        tvCalorias.setText(FormatadorTexto.formatarCalorias(rota.getCaloriasQueimadas()));
        tvPontos.setText("+" + rota.getPontosGanhos() + " pts");
    }

    private void montarItinerarioRoteiro(RotaCalculada rota) {
        if (layoutRoteiroPassos == null) return;
        layoutRoteiroPassos.removeAllViews();

        int stepNum = 1;
        for (SegmentoRota seg : rota.getSegmentos()) {
            TextView tvStep = new TextView(requireContext());
            tvStep.setTextSize(14f);
            tvStep.setPadding(0, 8, 0, 8);
            
            String acao = "";
            switch (seg.getTipoModal()) {
                case CAMINHADA:
                    acao = "Caminhe";
                    break;
                case BICICLETA:
                case BIKE_COMPARTILHADA:
                    acao = "Pegue a bike e pedale";
                    break;
                case PATINS:
                    acao = "Vá de patins";
                    break;
                case METRO:
                    acao = "Pegue o metrô";
                    break;
                case ONIBUS:
                    acao = "Pegue o ônibus";
                    break;
                case CARRO:
                    acao = "Dirija";
                    break;
            }
            
            String stepText = stepNum + ". " + acao + " por " + FormatadorTexto.formatarDistancia(seg.getDistancia()) + 
                              " (" + FormatadorTexto.formatarDuracao(seg.getDuracao()) + ").";
            tvStep.setText(stepText);
            layoutRoteiroPassos.addView(tvStep);
            stepNum++;
        }
        
        TextView avisoAI = new TextView(requireContext());
        avisoAI.setTextSize(12f);
        avisoAI.setTextColor(Color.GRAY);
        avisoAI.setPadding(0, 16, 0, 0);
        avisoAI.setText("Dica: Toque no ícone da Luna para dicas personalizadas sobre este trajeto e clima!");
        layoutRoteiroPassos.addView(avisoAI);
    }

    private void configurarFiltrosPOI() {
        for (CategoriaPOI categoria : CategoriaPOI.values()) {
            Chip chip = new Chip(requireContext());
            chip.setText(categoria.getRotulo());
            chip.setCheckable(true);
            chip.setChecked(true);
            chip.setChipBackgroundColorResource(com.google.android.material.R.color.m3_chip_background_color);

            int iconeResId = iconePorCategoria(categoria);
            chip.setChipIconResource(iconeResId);
            chip.setChipIconVisible(true);

            chip.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isChecked) categoriasFiltro.add(categoria);
                else categoriasFiltro.remove(categoria);
                atualizarMarcadoresPOIFiltrados();
            });
            chipGroupFiltroPOI.addView(chip);
        }
    }

    private int iconePorCategoria(CategoriaPOI categoria) {
        switch (categoria) {
            case BEBEDOURO:          return R.drawable.ic_bebedouro;
            case BANHEIRO:           return R.drawable.ic_banheiro;
            case BANCO_DESCANSO:     return R.drawable.ic_descanso;
            case FARMACIA:           return R.drawable.ic_farmacia;
            case BIKE_COMPARTILHADA: return R.drawable.ic_bike_map;
            case METRO:              return R.drawable.ic_metro_map;
            case TERMINAL:           return R.drawable.ic_onibus_map;
            default:                 return R.drawable.ic_poi_map;
        }
    }

    private void atualizarMarcadoresPOIFiltrados() {
        List<PontoInteresse> filtrados = new ArrayList<>();
        for (PontoInteresse poi : todosOsPOIs) {
            if (categoriasFiltro.contains(poi.getCategoria())) {
                filtrados.add(poi);
            }
        }

        adaptadorPOI.atualizarPOIs(filtrados);
        limparMarcadoresPOI();
        for (PontoInteresse poi : filtrados) {
            adicionarMarcadorPOI(poi);
        }
        mapaView.invalidate();
    }

    private void adicionarMarcadorPOI(PontoInteresse poi) {
        Marker marcador = new Marker(mapaView);
        marcador.setPosition(new GeoPoint(poi.getLatitude(), poi.getLongitude()));
        marcador.setTitle(poi.getNome());
        marcador.setSnippet(poi.getCategoria().getRotulo());

        Drawable icone = ContextCompat.getDrawable(requireContext(), iconePorCategoria(poi.getCategoria()));
        if (icone != null) marcador.setIcon(icone);
        marcador.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER);

        mapaView.getOverlays().add(marcador);
        marcadoresPOI.add(marcador);
    }

    private void adicionarMarcadorBike(EstacaoBike estacao) {
        Marker marcador = new Marker(mapaView);
        marcador.setPosition(new GeoPoint(estacao.getLatitude(), estacao.getLongitude()));
        marcador.setTitle(estacao.getNome());
        marcador.setSnippet("🚴 " + estacao.getBikesDisponiveis() + " bikes | "
                + estacao.getVagasDisponiveis() + " vagas");
                
        Drawable icone = ContextCompat.getDrawable(requireContext(), R.drawable.ic_bike_map);
        if (icone != null) marcador.setIcon(icone);
        marcador.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER);

        mapaView.getOverlays().add(marcador);
        marcadoresBike.add(marcador);
    }

    private void limparMarcadoresPOI() {
        mapaView.getOverlays().removeAll(marcadoresPOI);
        marcadoresPOI.clear();
    }

    private void limparMarcadoresBike() {
        mapaView.getOverlays().removeAll(marcadoresBike);
        marcadoresBike.clear();
    }

    private void atualizarCardClima(DadosClima clima) {
        if (tvClimaTemp == null) return;
        if (clima == null) {
            tvClimaTemp.setText("--°C");
            tvClimaDesc.setText("Clima");
            return;
        }
        tvClimaTemp.setText(FormatadorTexto.formatarTemperatura(clima.getTemperatura()));
        tvClimaDesc.setText(clima.getDescricao());
    }

    // ─── Ciclo de vida do MapView (OBRIGATÓRIO para OSMDroid) ────────────────

    @Override
    public void onStop() {
        super.onStop();
        controlador.limparSugestoes();
    }

    @Override
    public void onResume() {
        super.onResume();
        mapaView.onResume();
    }

    @Override
    public void onPause() {
        super.onPause();
        mapaView.onPause();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (mapaView != null) {
            mapaView.onDetach();
        }
    }
}
