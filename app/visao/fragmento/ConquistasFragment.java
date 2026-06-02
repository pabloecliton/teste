package com.mindway.app.visao.fragmento;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.mindway.app.R;
import com.mindway.app.adaptador.ConquistaAdaptador;
import com.mindway.app.banco.entidade.ProgressoEntidade;
import com.mindway.app.controlador.GamificacaoControlador;
import com.mindway.app.util.CalculadorSustentabilidade;
import com.mindway.app.util.FormatadorTexto;

// Aba onde estão aqueles badges redondinhos estilo Xbox (Ex: "Primeira Caminhada - Ganhou Bronze")
public class ConquistasFragment extends Fragment {

    private GamificacaoControlador controlador;
    private ConquistaAdaptador adaptador;

    private CircularProgressIndicator progressNivel; // O aro verde redondo q enche quando ganha pontos
    private TextView tvPontosTotal, tvNivel, tvDiasSeguidos, tvKmCaminhados, tvKmBike, tvCO2, tvCalorias;
    private RecyclerView rvConquistas;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_conquistas, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ViewCompat.setOnApplyWindowInsetsListener(view, (v, insets) -> {
            int top = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top;
            v.setPadding(v.getPaddingLeft(), top, v.getPaddingRight(), v.getPaddingBottom());
            return insets;
        });

        // Compartilha o mesmo ViewModel com MainActivity (Senão as conquistas não aparecem aqui se ganhas lá)
        controlador = new ViewModelProvider(requireActivity()).get(GamificacaoControlador.class);

        inicializarViews(view);
        configurarRecyclerView();
        observarControlador();
    }

    private void inicializarViews(View view) {
        progressNivel = view.findViewById(R.id.progress_nivel);
        tvPontosTotal = view.findViewById(R.id.tv_pontos_total);
        tvNivel = view.findViewById(R.id.tv_nivel);
        tvDiasSeguidos = view.findViewById(R.id.tv_dias_seguidos);
        tvKmCaminhados = view.findViewById(R.id.tv_km_caminhados);
        tvKmBike = view.findViewById(R.id.tv_km_bike);
        tvCO2 = view.findViewById(R.id.tv_co2_total);
        tvCalorias = view.findViewById(R.id.tv_calorias_total);
        rvConquistas = view.findViewById(R.id.rv_conquistas);
    }

    private void configurarRecyclerView() {
        adaptador = new ConquistaAdaptador();
        // Grade de 2 colunas para exibir os badges lado-a-lado
        rvConquistas.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        rvConquistas.setAdapter(adaptador);
        rvConquistas.setNestedScrollingEnabled(false);
    }

    private void observarControlador() {
        controlador.progresso.observe(getViewLifecycleOwner(), this::atualizarProgresso);
        controlador.conquistas.observe(getViewLifecycleOwner(), conquistasList ->
                adaptador.atualizarConquistas(conquistasList)
        );
    }

    // A matemáticazinha pra preencher as barrinhas baseadas nos pontos atuais
    private void atualizarProgresso(ProgressoEntidade progresso) {
        if (progresso == null) return;

        tvPontosTotal.setText(FormatadorTexto.formatarPontos(progresso.totalPontos));
        tvNivel.setText(determinarNivel(progresso.totalPontos));
        if (tvDiasSeguidos != null) {
            tvDiasSeguidos.setText("🔥 " + progresso.diasConsecutivos + " dias seguidos"); // O 'Streak' estilo Duolingo
        }

        // Progresso até a próxima conquista (Regra de três pra achar a % do lvl e pintar a border do ciruclo)
        int proximoLimiar = obterProximoLimiar(progresso.totalPontos);
        int limiarAnterior = obterLimiarAnterior(progresso.totalPontos);
        if (proximoLimiar > limiarAnterior) {
            int progressoPct = (int) (((float) (progresso.totalPontos - limiarAnterior)
                    / (proximoLimiar - limiarAnterior)) * 100);
            progressNivel.setProgress(Math.min(progressoPct, 100)); // Corta em 100 max pra barra não quebrar a tela
        } else {
            progressNivel.setProgress(100); // Nível máximo
        }

        tvKmCaminhados.setText(String.format(java.util.Locale.getDefault(), "%.1f km", progresso.kmCaminhados));
        tvKmBike.setText(String.format(java.util.Locale.getDefault(), "%.1f km", progresso.kmBike));
        tvCO2.setText(CalculadorSustentabilidade.formatarCO2(progresso.co2TotalEvitado));
        tvCalorias.setText(FormatadorTexto.formatarCalorias(progresso.caloriasTotal));
    }

    // Regras de Sistema de Patentes do Jogador baseado no total de Pontos ganhos!
    private String determinarNivel(int pontos) {
        if (pontos < 50) return "Iniciante 🌱";
        if (pontos < 200) return "Explorador 🚶";
        if (pontos < 500) return "Ciclista Urbano 🚴";
        if (pontos < 1000) return "Campeão Verde 🏆";
        return "Lenda da Mobilidade 💎";
    }

    // Descobre quantos pontos falta até o próximo marco e pinta a rodela azul
    private int obterProximoLimiar(int pontos) {
        int[] limiares = {50, 200, 500, 1000, 2500};
        for (int limiar : limiares) {
            if (pontos < limiar) return limiar;
        }
        return pontos; // Já está no nível máximo
    }

    private int obterLimiarAnterior(int pontos) {
        int[] limiares = {0, 50, 200, 500, 1000, 2500};
        int anterior = 0;
        for (int limiar : limiares) {
            if (pontos < limiar) return anterior;
            anterior = limiar;
        }
        return 2500;
    }
}
