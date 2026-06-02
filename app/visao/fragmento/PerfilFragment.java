package com.mindway.app.visao.fragmento;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.auth.FirebaseUser;
import com.mindway.app.R;
import com.mindway.app.banco.entidade.ProgressoEntidade;
import com.mindway.app.controlador.AutenticacaoControlador;
import com.mindway.app.controlador.GamificacaoControlador;
import com.mindway.app.util.CalculadorSustentabilidade;
import com.mindway.app.util.FormatadorTexto;

// Aba onde mostramos as conquistas, perfil do usuário (Login Google) e quantas rotas ele já fez de bike
public class PerfilFragment extends Fragment {

    private GamificacaoControlador gamifControlador; // Cuida de contar Carbonos, Calorias
    private AutenticacaoControlador authControlador; // Cuida de logar e deslogar do Firebase/Google

    // Variáveis que apontam para os Textos de Resumo na UI
    private TextView tvTotalRotas, tvTotalKm, tvTotalCO2, tvTotalCalorias, tvUsuarioLogado;
    private MaterialButton btnLoginGoogle, btnLogoutGoogle;
    private Button btnLimparDados; // Reseta histórico de Viagens salvos no celular

    // "Pescador" moderno de telas: Ele chama a tela nativa do Google "Escolha o seu Email", espera ela fechar, e pega a resposta
    private ActivityResultLauncher<Intent> signInLauncher;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // É obrigatório registrar o lançador de Intent (Firebase Google) aqui na raiz do fragmento antes dele desenhar a tela
        signInLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                this::tratarResultadoLogin
        );
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_perfil, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ViewCompat.setOnApplyWindowInsetsListener(view, (v, insets) -> {
            int top = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top;
            v.setPadding(v.getPaddingLeft(), top, v.getPaddingRight(), v.getPaddingBottom());
            return insets;
        });

        gamifControlador = new ViewModelProvider(requireActivity()).get(GamificacaoControlador.class);
        authControlador = new ViewModelProvider(requireActivity()).get(AutenticacaoControlador.class);

        inicializarViews(view);
        configurarBotoes();
        observarDados();
    }

    private void inicializarViews(View view) {
        tvTotalRotas = view.findViewById(R.id.tv_total_rotas);
        tvTotalKm = view.findViewById(R.id.tv_total_km);
        tvTotalCO2 = view.findViewById(R.id.tv_total_co2);
        tvTotalCalorias = view.findViewById(R.id.tv_total_calorias);
        tvUsuarioLogado = view.findViewById(R.id.tv_usuario_logado);
        btnLoginGoogle = view.findViewById(R.id.btn_login_google);
        btnLogoutGoogle = view.findViewById(R.id.btn_logout_google);
        btnLimparDados = view.findViewById(R.id.btn_limpar_dados);
    }

    private void configurarBotoes() {
        btnLoginGoogle.setOnClickListener(v ->
                signInLauncher.launch(authControlador.getSignInIntent())
        );

        btnLogoutGoogle.setOnClickListener(v ->
                authControlador.logout()
        );

        btnLimparDados.setOnClickListener(v ->
                new AlertDialog.Builder(requireContext())
                        .setTitle("Limpar dados")
                        .setMessage("Deseja apagar todo o seu progresso? Esta ação não pode ser desfeita.")
                        .setPositiveButton("Limpar", (d, w) -> gamifControlador.resetarProgresso())
                        .setNegativeButton("Cancelar", null)
                        .show()
        );
    }

    private void observarDados() {
        // Observa o total de viagens e pontos lá no banco de dados e joga na tela
        gamifControlador.progresso.observe(getViewLifecycleOwner(), this::atualizarEstatisticas);

        // Quando o cara entra/sai no google, isso troca de "Entrar no Google" para "Deslogar de email@..."
        authControlador.usuario.observe(getViewLifecycleOwner(), this::atualizarEstadoAuth);

        authControlador.erro.observe(getViewLifecycleOwner(), erro -> {
            if (erro != null && !erro.isEmpty()) {
                Snackbar.make(requireView(), erro, Snackbar.LENGTH_LONG).show();
            }
        });
    }

    // Parte vital que recebe a resposta do popup nativo do Google após ele clicar em [Permitir meu e-mail]
    private void tratarResultadoLogin(ActivityResult resultado) {
        Intent data = resultado.getData();
        if (data == null) return;
        authControlador.processarResultadoLogin(data);
    }

    private void atualizarEstadoAuth(FirebaseUser usuario) {
        if (usuario != null) {
            tvUsuarioLogado.setText("Sincronizado como " + usuario.getEmail());
            btnLoginGoogle.setVisibility(View.GONE); // Esconde o botão de login (Afina jã logamos ne)
            btnLogoutGoogle.setVisibility(View.VISIBLE); // Mostra o botão de Sair
            // "O Grande Sincronizador": Junta os dados feitos como Convidadolocal no celular + Dados antigos do cara que tavam no Firebase
            gamifControlador.mesclarComNuvem(usuario.getUid());
        } else {
            tvUsuarioLogado.setText("Sincronize seu progresso na nuvem");
            btnLoginGoogle.setVisibility(View.VISIBLE);
            btnLogoutGoogle.setVisibility(View.GONE);
        }
    }

    // Preenche as "caixinhas" com numeros reais das viagens pra dar Orgulho no usuario
    private void atualizarEstatisticas(ProgressoEntidade progresso) {
        if (progresso == null) return;
        tvTotalRotas.setText(String.valueOf(progresso.rotasCompletas));
        // Junta os três modais verdes numa váriavel só KM Total
        tvTotalKm.setText(String.format(java.util.Locale.getDefault(), "%.1f km",
                progresso.kmCaminhados + progresso.kmBike + progresso.kmTransportePublico));
        tvTotalCO2.setText(CalculadorSustentabilidade.formatarCO2(progresso.co2TotalEvitado));
        tvTotalCalorias.setText(FormatadorTexto.formatarCalorias(progresso.caloriasTotal));
    }
}
